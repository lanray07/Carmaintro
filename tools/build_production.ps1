$ErrorActionPreference='Stop'
$projectRoot=Split-Path $PSScriptRoot -Parent
$signingDirectory=Join-Path $env:USERPROFILE '.carmaintro/signing'
$keystorePath=Join-Path $signingDirectory 'carmaintro-release.jks'
$passwordPath=Join-Path $signingDirectory 'carmaintro-password.dpapi'
if(-not(Test-Path -LiteralPath $keystorePath) -or -not(Test-Path -LiteralPath $passwordPath)){throw 'Owner signing key/DPAPI password unavailable.'}
$names=@('CARMAINTRO_KEYSTORE_PATH','CARMAINTRO_KEY_ALIAS','CARMAINTRO_STORE_PASSWORD','CARMAINTRO_KEY_PASSWORD')
$previous=@{};foreach($name in $names){$previous[$name]=[Environment]::GetEnvironmentVariable($name,'Process')}
$pointer=[IntPtr]::Zero
try {
    $secure=ConvertTo-SecureString (Get-Content -LiteralPath $passwordPath -Raw).Trim()
    $pointer=[Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
    $env:CARMAINTRO_STORE_PASSWORD=[Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointer)
    $env:CARMAINTRO_KEY_PASSWORD=$env:CARMAINTRO_STORE_PASSWORD
    $env:CARMAINTRO_KEYSTORE_PATH=$keystorePath
    $env:CARMAINTRO_KEY_ALIAS='carmaintro'
    Push-Location $projectRoot
    try {
        & .\gradlew.bat assembleRelease '-Pcarmaintro.amazonEnvironment=production' '-Pcarmaintro.verificationUrl=https://carmaintro-amazon-production-verification.lanraybanks.workers.dev/verify-amazon' '-Pcarmaintro.requireReleaseSigning=true' --console=plain
        if($LASTEXITCODE -ne 0){throw 'Production release build failed.'}
        $destination=Join-Path $projectRoot 'deliverables/android/production'
        New-Item -ItemType Directory -Path $destination -Force | Out-Null
        Copy-Item -LiteralPath 'app/build/outputs/apk/release/app-release.apk' -Destination (Join-Path $destination 'Carmaintro-production.apk')
    } finally {Pop-Location}
} finally {
    if($pointer -ne [IntPtr]::Zero){[Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointer)}
    foreach($name in $names){[Environment]::SetEnvironmentVariable($name,$previous[$name],'Process')}
}
