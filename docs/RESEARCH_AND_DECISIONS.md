# Evidence and decisions — 27 November 2026

## Verified primary sources

- Amazon discontinued its Appstore for non-Amazon Android devices on 20 August 2025; Fire tablet distribution continues. Compatible Android builds need a separate distribution decision. https://developer.amazon.com/apps-and-games/blogs/2025/02/upcoming-changes-to-amazon-appstore-for-android-devices-and-coins-program
- Amazon's tablet listing guidance currently specifies 3–10 screenshots, enumerated supported sizes, PNG/JPEG, and actual app scenes. It advises against photos of people using the app in screenshots. Lifestyle promotional artwork must remain separate. https://developer.amazon.com/docs/app-submission/add-store-listing-information
- Amazon IAP uses the Appstore SDK and Developer Console catalog, with App Tester and receipt verification workflows. Billing remains unconfigured until actual integration and testing are complete. https://developer.amazon.com/docs/in-app-purchasing/iap-overview
- Amazon's RVS model forwards the receipt to an app server for verification. No verification secret belongs in the APK. https://developer.amazon.com/docs/in-app-purchasing/rvs-overview
- Fuelio describes fuel/cost statistics and reports, local data and exports. https://www.fuel.io/features/stats-reports/
- Drivvo describes vehicle expenses, consumption, history and reporting. https://www.drivvo.com/en-US/faq/

## Product interpretation and hypotheses

Maintenance and cost tracking already exist in competing products. Carmaintro's intended differentiation is the quality of a privacy-controlled resale dossier connecting the owner's stored records, clear provenance and running-cost accounting. This is a product hypothesis, not evidence of commercial demand or a claim that competitors lack resale reports. No search-volume, ranking, revenue, resale-value or market-size assertion has been made.

Primary user: a private owner organizing a vehicle's history, including preparation for sale. Secondary users: families, EV/hybrid owners and people using vans for work. Initial acceptance focus: create vehicle, save record, restart, calculate cost, select report data, inspect every PDF page, explicitly export/share.

The name is provisional. Trademark and marketplace clearance have not been performed. £4.99, carmaintro_premium_lifetime, palette and Premium limits remain recommendations. No app-store account, product registration, paid infrastructure, production deployment or submission has been changed.

## Technical constraints

Minimum SDK 26; compile and target SDK 35. This is a development configuration, not a claim that Amazon's current target policy is satisfied for every device. The connected KFTRWI reports API 28. No Google Play Services or Play Billing dependency. No manufacturer service intervals, government vehicle results, verified garage stamps or AI diagnoses are generated.
