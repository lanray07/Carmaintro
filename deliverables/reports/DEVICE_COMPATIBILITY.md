# Device compatibility evidence

Observed configuration: Amazon model KFTRWI, Android API 28 (Android 9), build PS7331.4463N, system locale en-GB. Actual captured UI is landscape 1920×1200. The physical panel reports 1200×1920 before orientation.

PASS: debug APK installation and launch, native Compose interaction, Room persistence/reopen, archive retention, encrypted vault roundtrip, Android PDF generation/rendering, English/French report journeys, optional-speech unavailable fallback, system PDF/CSV creation and share-chooser opening.

BLOCKED: speech recognition success on this configuration; ACTION_RECOGNIZE_SPEECH resolves to no activity.

NOT TESTED: audible TextToSpeech, background reminder delivery, portrait and rotation lifecycle, phone layouts, other Fire OS/model combinations, Android 12+ backup/permission behavior, Android 15+ edge-to-edge behavior, large fonts, screen readers, low-memory conditions and performance profiling.

Minimum SDK is 26. This excludes older Fire tablets below API 26. An installed test on this single device is not a claim of compatibility with every Fire tablet or Amazon marketplace. The application has no mandatory Google Play Services or Play Billing dependency.

The store-release compatibility matrix must be completed before submission. Amazon's Appstore no longer distributes to third-party Android devices; compatible Android builds need a separate distribution route.
