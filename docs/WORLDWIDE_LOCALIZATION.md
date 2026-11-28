# Worldwide localization status

All 227 interface strings and both plural resources have draft coverage across the 22 target locales. Coverage uses Android inheritance; common text is shared across regional variants. English US spelling and Latin American Spanish terminology have dedicated overlays. Brazilian and European Portuguese have separate catalogs. Traditional Chinese is a locally converted draft using OpenCC s2twp; it requires terminology review alongside every other draft.

The interface languages are English, French, Spanish, German, Italian, Portuguese, Dutch, Polish, Arabic, Hindi, Japanese, Korean, Simplified Chinese, Traditional Chinese, Turkish, Indonesian and Swedish. Regional targets: en-GB, en-US, en-AU, fr-FR, fr-CA, es-ES, es-419, de-DE, it-IT, pt-BR, pt-PT, nl-NL, pl-PL, ar, hi-IN, ja-JP, ko-KR, zh-Hans, zh-Hant, tr-TR, id-ID, sv-SE.

`python tools/localize.py` fails on missing strings, missing plural resources, missing required plural forms, duplicate resources or changed format placeholders. `coverage.json` records structural coverage separately from review and device compatibility. It does not certify linguistic quality, legal terminology, store availability or voice support.

Codex-written base drafts are preserved under `tools/locales/`. `catalog-keys.json` freezes their original key order so source changes cannot silently misassign translations. `workflow_locales.py` supplies additional keyed labels. `write_locale.py` preserves those supplemental keys when reimporting a base draft; when adding a new string, add translations to every catalog before accepting CI.

Device language is detected automatically, with manual selection, English fallback and Arabic RTL configuration. Dates and currency output use the active locale. ISO date entry remains explicit in translated labels. Currency, odometer units and vehicle registration jurisdiction are independent user-entered vehicle settings. Selecting a language does not imply a jurisdiction-specific inspection recommendation.

The native PDF renderer is tested with all target locales by `WorldwideReportTests`, including structured work, itemisation, evidence, pagination and privacy exclusions. Observe the latest validation result before treating those tests as passed. Human translation review, screen-reader testing, voice-provider qualification and finished localized store screenshots/metadata remain release work.
