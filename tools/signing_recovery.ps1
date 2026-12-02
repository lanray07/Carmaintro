param(
    [ValidateSet('Export','Restore','SelfTest')][string]$Mode='Export',
    [string]$Path,
    [string]$RestoreDirectory
)
$ErrorActionPreference='Stop'
# Run with PowerShell 7. Never pass a password as a command-line argument.
function PasswordBytes([Security.SecureString]$Password) {
    $pointer=[Runtime.InteropServices.Marshal]::SecureStringToBSTR($Password)
    try {return ,([Text.Encoding]::UTF8.GetBytes([Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointer)))}
    finally {[Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointer)}
}
function RecoveryKey([Security.SecureString]$Password,[byte[]]$Salt) {
    $bytes=PasswordBytes $Password
    try {
        $kdf=[Security.Cryptography.Rfc2898DeriveBytes]::new($bytes,$Salt,600000,[Security.Cryptography.HashAlgorithmName]::SHA256)
        try {return ,$kdf.GetBytes(32)} finally {$kdf.Dispose()}
    } finally {[Array]::Clear($bytes,0,$bytes.Length)}
}
function ProtectRecovery([byte[]]$Data,[Security.SecureString]$Password) {
    $salt=[byte[]]::new(16);$nonce=[byte[]]::new(12);$tag=[byte[]]::new(16);$cipher=[byte[]]::new($Data.Length)
    [Security.Cryptography.RandomNumberGenerator]::Fill($salt);[Security.Cryptography.RandomNumberGenerator]::Fill($nonce)
    $key=RecoveryKey $Password $salt
    try {
        $aes=[Security.Cryptography.AesGcm]::new($key,16)
        try {$aes.Encrypt($nonce,$Data,$cipher,$tag,[Text.Encoding]::UTF8.GetBytes('Carmaintro signing recovery v1'))} finally {$aes.Dispose()}
        return (@{format='CarmaintroSigningRecovery1';salt=[Convert]::ToBase64String($salt);nonce=[Convert]::ToBase64String($nonce);tag=[Convert]::ToBase64String($tag);cipher=[Convert]::ToBase64String($cipher)} | ConvertTo-Json -Compress)
    } finally {[Array]::Clear($key,0,$key.Length)}
}
function UnprotectRecovery([string]$Envelope,[Security.SecureString]$Password) {
    if($Envelope.Length -gt 1048576){throw 'Recovery bundle is too large.'}
    $record=$Envelope | ConvertFrom-Json
    if($record.format -ne 'CarmaintroSigningRecovery1'){throw 'Unsupported recovery format.'}
    $salt=[Convert]::FromBase64String($record.salt);$nonce=[Convert]::FromBase64String($record.nonce);$tag=[Convert]::FromBase64String($record.tag);$cipher=[Convert]::FromBase64String($record.cipher)
    if($salt.Length -ne 16 -or $nonce.Length -ne 12 -or $tag.Length -ne 16){throw 'Invalid recovery bundle.'}
    $key=RecoveryKey $Password $salt;$plain=[byte[]]::new($cipher.Length)
    try {
        $aes=[Security.Cryptography.AesGcm]::new($key,16)
        try {$aes.Decrypt($nonce,$cipher,$tag,$plain,[Text.Encoding]::UTF8.GetBytes('Carmaintro signing recovery v1'))} finally {$aes.Dispose()}
        return ,$plain
    } catch {[Array]::Clear($plain,0,$plain.Length);throw 'Recovery authentication failed; no signing files were written.'}
    finally {[Array]::Clear($key,0,$key.Length)}
}
if($Mode -eq 'SelfTest') {
    $password=ConvertTo-SecureString 'fictional-self-test-passphrase' -AsPlainText -Force
    $data=[Text.Encoding]::UTF8.GetBytes('fictional signing payload')
    $envelope=ProtectRecovery $data $password
    if([Convert]::ToBase64String((UnprotectRecovery $envelope $password)) -ne [Convert]::ToBase64String($data)){throw 'Roundtrip failed.'}
    $wrong=ConvertTo-SecureString 'different-self-test-passphrase' -AsPlainText -Force
    $rejected=$false;try {$null=UnprotectRecovery $envelope $wrong} catch {$rejected=$true};if(-not $rejected){throw 'Wrong password accepted.'}
    $changed=$envelope | ConvertFrom-Json;$bytes=[Convert]::FromBase64String($changed.cipher);$bytes[0]=$bytes[0] -bxor 1;$changed.cipher=[Convert]::ToBase64String($bytes)
    $rejected=$false;try {$null=UnprotectRecovery ($changed | ConvertTo-Json -Compress) $password} catch {$rejected=$true};if(-not $rejected){throw 'Tampered bundle accepted.'}
    Write-Output 'PASS: authenticated roundtrip, wrong-password rejection and tamper rejection. No owner signing material read.'
    exit
}
if([string]::IsNullOrWhiteSpace($Path)){throw 'Provide -Path to an encrypted recovery bundle outside the source workspace.'}
$bundlePath=[IO.Path]::GetFullPath($Path);$projectRoot=[IO.Path]::GetFullPath((Split-Path $PSScriptRoot -Parent)).TrimEnd('\','/')
if([IO.Path]::GetExtension($bundlePath) -ne '.crmsigning'){throw 'Use the .crmsigning extension for signing recovery bundles.'}
if($bundlePath.StartsWith($projectRoot+[IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase)){throw 'Keep signing recovery bundles outside the source workspace.'}
$password=Read-Host 'Recovery passphrase (16-256 characters; keep it in an owner-controlled password manager)' -AsSecureString
if($password.Length -lt 16 -or $password.Length -gt 256){throw 'Use a recovery passphrase of 16-256 characters.'}
if($Mode -eq 'Export') {
    if(Test-Path -LiteralPath $bundlePath){throw 'Refusing to overwrite an existing bundle.'}
    $confirmation=Read-Host 'Confirm recovery passphrase' -AsSecureString
    $a=PasswordBytes $password;$b=PasswordBytes $confirmation
    try {$difference=$a.Length -bxor $b.Length;for($i=0;$i -lt [Math]::Min($a.Length,$b.Length);$i++){$difference=$difference -bor ($a[$i] -bxor $b[$i])};if($difference -ne 0){throw 'Passphrases did not match.'}}
    finally {[Array]::Clear($a,0,$a.Length);[Array]::Clear($b,0,$b.Length)}
    $signing=Join-Path $env:USERPROFILE '.carmaintro/signing'
    $existing=ConvertTo-SecureString (Get-Content -LiteralPath (Join-Path $signing 'carmaintro-password.dpapi') -Raw).Trim()
    $pointer=[Runtime.InteropServices.Marshal]::SecureStringToBSTR($existing)
    try {$payload=@{alias='carmaintro';keystore=[Convert]::ToBase64String([IO.File]::ReadAllBytes((Join-Path $signing 'carmaintro-release.jks')));password=[Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointer)} | ConvertTo-Json -Compress;$data=[Text.Encoding]::UTF8.GetBytes($payload)}
    finally {[Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointer);$payload=$null}
    try {$envelope=ProtectRecovery $data $password;$null=UnprotectRecovery $envelope $password;[IO.File]::WriteAllText($bundlePath,$envelope)} finally {[Array]::Clear($data,0,$data.Length)}
    Write-Output 'Encrypted recovery bundle created. Store it off this computer and retain its passphrase separately. This does not confirm off-device backup.'
} else {
    if([string]::IsNullOrWhiteSpace($RestoreDirectory)){throw 'Provide -RestoreDirectory outside the source workspace.'}
    $destination=[IO.Path]::GetFullPath($RestoreDirectory)
    if($destination.StartsWith($projectRoot+[IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase) -or $destination -eq $projectRoot){throw 'Restore outside the source workspace.'}
    $keyPath=Join-Path $destination 'carmaintro-release.jks';$passwordPath=Join-Path $destination 'carmaintro-password.dpapi'
    if((Test-Path -LiteralPath $keyPath) -or (Test-Path -LiteralPath $passwordPath)){throw 'Refusing to overwrite existing signing files.'}
    $data=UnprotectRecovery ([IO.File]::ReadAllText($bundlePath)) $password
    try {$payload=[Text.Encoding]::UTF8.GetString($data) | ConvertFrom-Json;if($payload.alias -ne 'carmaintro' -or [string]::IsNullOrEmpty($payload.password)){throw 'Invalid signing payload.'};$keystore=[Convert]::FromBase64String($payload.keystore);$protectedPassword=$payload.password | ConvertTo-SecureString -AsPlainText -Force | ConvertFrom-SecureString;[IO.Directory]::CreateDirectory($destination) | Out-Null;[IO.File]::WriteAllBytes($keyPath,$keystore);[IO.File]::WriteAllText($passwordPath,$protectedPassword)}
    finally {[Array]::Clear($data,0,$data.Length);$payload=$null}
    Write-Output 'Signing files restored. The keystore password is DPAPI-protected for this Windows user. Alias: carmaintro. Verify its certificate fingerprint before use.'
}
