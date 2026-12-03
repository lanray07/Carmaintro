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

## Private Cloudflare R2 option — checked 3 December 2026

R2 can hold the locally encrypted `.crmsigning` bundle, not an unencrypted keystore or its passphrase. The authenticated CLI returned Cloudflare error 10042: R2 is not enabled on the existing account. The owner requested the activation checkout for review; no subscription or backup upload has been completed. Cloudflare requires an R2 subscription checkout, with included free usage and metered charges beyond it. See [R2 setup](https://developers.cloudflare.com/r2/get-started/) and [pricing](https://developers.cloudflare.com/r2/pricing/).

After owner activation and local secure passphrase entry:

1. Create a dedicated private bucket, for example `carmaintro-signing-recovery`. Leave public `r2.dev` access and custom domains disabled; add no Worker binding or public download endpoint.
2. Export a uniquely named encrypted bundle outside this repository with the existing recovery tool. Keep its passphrase separately and independently recoverable from this Windows profile and Cloudflare account.
3. Upload only that encrypted bundle using `npx wrangler r2 object put <bucket>/<unique-object-key> --remote --file <absolute-bundle-path> --content-type application/octet-stream`. Use a new object key rather than overwriting any existing recovery copy.
4. Download it to a different local file with `npx wrangler r2 object get <bucket>/<unique-object-key> --remote --file <absolute-download-path>`. Compare SHA-256 hashes. Restore into a new empty private directory using secure input and verify the expected signing certificate above.
5. Record the encrypted object's identifier, hashes, actual recovery result and date without recording its passphrase, signing password or decrypted payload. This gate is complete only after the remote copy and recovery verification succeed.

An encrypted USB drive stored separately, or an existing private cloud drive with the same locally encrypted bundle, are alternatives that do not require activating R2. Losing the independent recovery passphrase makes every encrypted copy unusable.
