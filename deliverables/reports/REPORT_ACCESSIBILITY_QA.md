# Resale preview layout — 0.2.3 candidate

On the physical KFTRWI / API 28 tablet, a constrained 360 × 640 dp component viewport at 200% text reproduced a missing report page. The German heading was squeezed into a vertical column by the zoom controls, consuming the available height. Four full-tablet checks passed; the compact check failed. Evidence: `report-accessibility-qa/before-compact-2x.png` and `red-device-tests.log`.

The preview now separates zoom from the heading for narrow, short or enlarged-text layouts, preserves the Close control, reserves a report-page area and scrolls the remaining content. Pagination and save/share actions wrap rather than competing for fixed row width. Standard larger layouts retain the fixed page area and footer.

The fixed layout passed all five initial physical-device checks: English landscape and portrait, German landscape, Arabic portrait/RTL, and the constrained German phone-width viewport, all at 200% text. The tests also assert the rendered heading size so the dialog cannot silently fall back to normal text. They verify a visible page and reachable Next, PDF, CSV, share and spoken-feedback controls. Before/after screenshots are in `report-accessibility-qa/`.

These are component/layout checks on a Fire tablet, not certification of phone hardware, TalkBack, human translation quality or successful audio output. No global device font settings or Amazon account settings were changed. The QA activity's resource configuration and orientation are restored after each case.

After policy integration and saving-feedback changes, the combined run passed **all 22 device tests**. Artifact hashes, 40 JVM tests, locale coverage and scope are recorded in `qa-023-device-validation.json`; execution is in `qa-023-regression-device-tests.log`.
