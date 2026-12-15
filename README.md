# Pascal Fitness Android project

A native Android starter project designed for phone-only building through GitHub Actions.

## Included in this version
- Home dashboard and daily water counter
- Five-day workout plan with completion checkboxes
- Per-exercise sets, reps and weight logging
- Local SQLite storage
- Nutrition diary with portion-based protein, carbohydrate and fat estimates
- Starter Kenyan/common food list
- Packaged-food barcode lookup through Open Food Facts
- Photo food-label suggestions using on-device ML Kit image labeling; this is not nutrition analysis
- Body weight and circumference entries
- Weekly workout chart and workout log
- Rest timer
- JSON export and restore

## Important limitations
- Food values are starter estimates per 100 g, not a complete copy of the Kenya Food Composition Tables. Values vary by food variety, recipe and preparation.
- Barcode data may be missing or incorrect. Always compare with the package label.
- Photo labeling identifies visual labels only. It cannot calculate protein, calories or portion size. Confirm the food and enter the portion yourself.
- Meal planning and reminders are basic guidance, not scheduled automated features yet.
- This source project has not been compiled or device-tested in this environment. Build it with the included GitHub Actions workflow and test before relying on it.

## Build on a phone
1. Create a GitHub repository and upload this project.
2. Add the workflow file from `.github/workflows/android.yml`.
3. Run the workflow from the Actions tab.
4. Download the `Pascal-Fitness-debug-apk` artifact, extract it, and install the APK.

Requires Java 17 and Android SDK 35 on the build runner.
