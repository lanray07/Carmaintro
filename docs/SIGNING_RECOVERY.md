# Owner-controlled signing recovery

The existing release keystore and its Windows-DPAPI-protected password remain outside Git. DPAPI protection depends on the Windows profile; copying that password file alone does not provide portable recovery.

`tools/signing_recovery.ps1` prepares an independently passphrase-encrypted recovery bundle containing the existing keystore, alias and password. It uses PBKDF2-HMAC-SHA256 (600,000 iterations) and AES-256-GCM, authenticates before writing restored signing files, and refuses to overwrite existing bundles or signing files. It requires PowerShell 7. Passwords are entered interactively, not passed through shell arguments or chat. Temporary sensitive data exists in process memory; the script does not claim complete erasure of managed-runtime string copies.

The local self-test passed authenticated roundtrip, wrong-password rejection and tamper rejection with fictional data. It did not read the owner's signing material or establish an off-device backup.

The owner must perform the remaining secure-input step in a local PowerShell 7 terminal, using an existing owner-controlled destination outside this project:

```powershell
.\tools\signing_recovery.ps1 -Mode Export -Path 'E:\Carmaintro-signing.crmsigning'
```

Replace the example drive/path with your chosen backup location. Use a strong recovery passphrase held separately in your password manager. Keep a copy of the encrypted bundle off this computer; do not add it to Git or share its passphrase in chat.

Verify recovery into a new empty private directory (never over the active signing directory):

```powershell
.\tools\signing_recovery.ps1 -Mode Restore -Path 'E:\Carmaintro-signing.crmsigning' -RestoreDirectory 'C:\Users\User\.carmaintro\recovery-check'
$recoveryPasswordSecure=ConvertTo-SecureString (Get-Content -LiteralPath 'C:\Users\User\.carmaintro\recovery-check\carmaintro-password.dpapi' -Raw).Trim()
$recoveryPointer=[Runtime.InteropServices.Marshal]::SecureStringToBSTR($recoveryPasswordSecure)
try {
    $env:CARMAINTRO_RECOVERY_PASSWORD=[Runtime.InteropServices.Marshal]::PtrToStringBSTR($recoveryPointer)
    keytool -list -v -keystore 'C:\Users\User\.carmaintro\recovery-check\carmaintro-release.jks' -alias carmaintro -storepass:env CARMAINTRO_RECOVERY_PASSWORD
} finally {
    $env:CARMAINTRO_RECOVERY_PASSWORD=$null
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($recoveryPointer)
}
```

The verification command above passes the recovered password through a temporary process environment value without printing it. The expected SHA-256 certificate fingerprint is `E5:0B:F5:01:5B:9C:AB:40:EA:0C:07:6F:E8:90:EF:65:54:8F:BA:DA:8B:81:BC:9E:CD:13:AA:17:50:EC:FD:96`. Restored password protection belongs to the Windows account doing the restore. Keep the recovery bundle/passphrase available independently of that account.

Off-device storage and an owner-approved recovery check remain release gates until actually completed.
