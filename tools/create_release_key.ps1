param([switch]$Create)
$ErrorActionPreference='Stop'
if(-not $Create){throw 'Pass -Create only after the owner authorizes creating the Carmaintro key.'}
$signingDirectory=Join-Path $env:USERPROFILE '.carmaintro/signing'
$keystorePath=Join-Path $signingDirectory 'carmaintro-release.jks'
$passwordPath=Join-Path $signingDirectory 'carmaintro-password.dpapi'
if((Test-Path -LiteralPath $keystorePath) -or (Test-Path -LiteralPath $passwordPath)){throw 'Signing material already exists; it will not be overwritten.'}
New-Item -ItemType Directory -Path $signingDirectory -Force | Out-Null
$account=[System.Security.Principal.WindowsIdentity]::GetCurrent().Name
& icacls.exe $signingDirectory /inheritance:r /grant:r "${account}:(OI)(CI)F" 'SYSTEM:(OI)(CI)F' | Out-Null
if($LASTEXITCODE -ne 0){throw 'Unable to restrict signing-directory access.'}
$bytes=New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$previousPassword=$env:CARMAINTRO_NEW_KEY_PASSWORD
try {
    $env:CARMAINTRO_NEW_KEY_PASSWORD=[Convert]::ToHexString($bytes)
    $secure=ConvertTo-SecureString $env:CARMAINTRO_NEW_KEY_PASSWORD -AsPlainText -Force
    ConvertFrom-SecureString $secure | Set-Content -LiteralPath $passwordPath
    & keytool.exe -genkeypair -keystore $keystorePath -storetype JKS -alias carmaintro -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=Carmaintro' -storepass:env CARMAINTRO_NEW_KEY_PASSWORD -keypass:env CARMAINTRO_NEW_KEY_PASSWORD
    if($LASTEXITCODE -ne 0){throw 'Key creation failed; inspect local signing material before retrying.'}
    Write-Output "Created owner-controlled Carmaintro signing key at $keystorePath. Password is protected with Windows DPAPI for this user."
} finally {
    $env:CARMAINTRO_NEW_KEY_PASSWORD=$previousPassword
    [Array]::Clear($bytes,0,$bytes.Length)
}
