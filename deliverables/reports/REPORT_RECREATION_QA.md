# Resale report activity recreation

## Reproduction

On KFTRWI / Android API 28, the isolated `com.carmaintro.app.qa` variant reproduced the original defect. After opening report options, entering both date boundaries and calling `ActivityScenario.recreate()`, the assertion for “Choose what to share” failed because the dialog had disappeared. One test ran, one failed. The Amazon-distributed installation was kept separate.

## Change

Report options, date filters, selected vehicle and navigation now use saved instance state. The preview retains its generated PDF basename, page and zoom choice. Only a constrained generated basename under the report cache is restored; missing or expired files are not reopened. Existing report cache expiry still applies. Provider/amount and other sharing choices are serialized through the existing versioned report-preset format. Switches expose their localized label to accessibility services. Preview loading no longer displays “Page 1 of 0”.

This scope does not preserve unfinished vehicle/record forms or an interrupted generation operation. This is not a guarantee that cache files survive system deletion.

## Repeatable device check

Build `:app:assembleQa :app:assembleQaAndroidTest` with `-Pcarmaintro.qaTests=true`, install the two QA APKs and run `com.carmaintro.app.ReportRecreationTest` using the `com.carmaintro.app.qa.test/androidx.test.runner.AndroidJUnitRunner` instrumentation target. On PowerShell, quote the entire `'-Pcarmaintro.qaTests=true'` argument. Never install a debug APK over the LAT package.

The test seeds and deletes a single fictional vehicle, uses provider exclusion and amount inclusion, recreates the options dialog, generates PDF/CSV, changes page and zoom, recreates the preview, and saves evidence under the QA package's external-files directory. Purchasing is unconfigured in this QA variant. Its results must be reported separately from Amazon-distributed billing tests.

Fixed 0.2.2/code 4 QA build: **PASS, one device test**. Both dates, provider exclusion, amount inclusion, page 2 and zoom survived recreation. Extracted PDF/CSV exclude the fictional VIN, registration and provider; both include GBP 180.00. Two rendered pages were visually reviewed with readable text and disclosures. Artifacts and variant hash: `deliverables/sample-reports/recreation-qa/validation.json`; execution: `deliverables/reports/report-recreation-device-tests.log`.

Additional 0.2.2 isolated-QA regression run: **8 tests passed**, covering database persistence/archive, vault encryption, schema migration, encrypted backup roundtrip/authentication/tampering, the vehicle-to-report journey, mixed-currency long-history PDF/CSV and the Premium icon. Log: `qa-022-regression-device-tests.log`.

Worldwide 0.2.2 QA regression: **5 tests passed**, exercising UI/privacy controls and report rendering across 22 locale targets (including Arabic RTL), document replacement, preset privacy/image fallbacks and the French report journey. Log: `qa-022-worldwide-device-tests.log`. Translation drafts still require human terminology and accessibility review. Total physical QA tests this change: 14.
