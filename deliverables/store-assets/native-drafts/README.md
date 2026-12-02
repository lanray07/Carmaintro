# Native localized screenshot drafts

Real Fire-tablet UI captures from the isolated 0.2.5 QA application. Four screens per locale: dashboard, report choices/privacy, first resale-report page and chronological history. These show fictional data; they are not owner records or a finished promotional design package.

The capture test waits for an actual rendered PDF-page image, closes the preview between languages and verifies the localized latest-mileage metric. `manifest.json` records build provenance, file dimensions and SHA-256 values. All 22 app locale targets have their own rendered UI; this is not translated text placed over English screenshots.

Recreate on the authorized physical QA device:

```powershell
.\gradlew.bat :app:connectedQaAndroidTest '-Pcarmaintro.qaTests=true' '-Pandroid.testInstrumentationRunnerArguments.class=com.carmaintro.app.StoreScreenshotTest'
```

Copy the 88 PNGs from the QA app's external `files/store-ui` directory into this folder, then run `python tools/package_store_screenshots.py`. Do not use the Amazon-installed package for instrumentation, clear its data or replace its APK. Keep Gradle device-test runs sequential on Windows to avoid locked UTP output files.

Amazon's current form offers 15 description locales but only 11 image locales. English India uses the UK-English capture and Spanish Mexico uses the Latin-American Spanish capture; both need regional review. Native assets for the other app locales remain available here even where this console provides no matching upload slot.

Human automotive terminology review, visual approval, polished headline compositions, phone screenshots and broader-device testing remain pending. A successful automated capture does not establish translation quality, accessibility certification or store acceptance.

Capture provenance: these images were generated before the later backup-operation and privacy-link changes in the same unreleased 0.2.5 candidate. The four pictured screens are unaffected. The manifest identifies the capture APK, not the later signed upload.
