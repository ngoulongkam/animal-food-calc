# Animal Food Calc

A small, personal-use Android app that works out how much food (in grams) to feed a dog or a cat each day, and per meal.

You save the foods you use (name and kcal per gram), then enter the animal's weight, activity level and meals per day, choose one or more foods, and the app shows the daily energy requirement and the grams of each food to feed.

## Features

- **Home screen** with three buttons: Dog, Cat and Food.
- **Food screen**
  - Save foods with a name and kcal per gram.
  - A Dog / Cat toggle keeps two separate lists. Each saved food can be removed.
  - A searchable **Standard food** dropdown with built-in dog and cat foods. Typing filters names that begin with your text (for example "Roy" finds "Royal Canin ..."). Picking one fills in the name and kcal fields, which you can still edit before saving.
- **Dog and Cat calculation screens** (same layout, different activity options)
  - Inputs: weight (kg), activity level, meals per day, and one or more of your saved foods for that animal.
  - Share the day between foods either by **percentage** (must total 100) or by **number of meals** (must total the meals per day), using a switch.
  - Output: weight, activity level, RER, daily energy requirement, and for each food the grams per day and grams per meal.
  - The last result for each animal is saved and shown again when you reopen the screen.
- All data is stored on the device in SharedPreferences. There is no network access, account or analytics.

## How the calculation works

```
RER                  = 30 x weight_kg + 70
Daily energy (kcal)  = RER x activity multiplier
Food percentage      = percentage entered, or (food meals / meals per day) x 100
Grams per day        = (daily energy / food kcal per gram) x (food percentage / 100)   rounded up
Grams per meal       = grams per day / meals for that food                             rounded up
```

Activity multipliers:

| Dog | | Cat | |
|---|---|---|---|
| Active | 1.8 | Adult Entire cats | 1.4 |
| Less Active | 1.4 | Neutered Adult | 1.2 |
| Weight Maintain | 1.2 | Weight Maintain | 1.0 |
| Weight Loss | 1.0 | Weight Loss | 0.8 |

Example: a 5 kg dog, Less Active, on one food of 3.256 kcal/g. RER = 220, daily energy = 308 kcal, food = 308 / 3.256 = 94.59, so **95 g per day**.

The full behaviour, worked examples and the standard food lists are in [`SPEC.md`](SPEC.md).

## Tech stack

- Kotlin, Jetpack Compose (Material 3), Navigation-Compose
- MVVM with a repository layer
- Hilt for dependency injection (KSP)
- SharedPreferences for persistence, with Gson for storing lists as JSON
- minSdk 33, compileSdk / targetSdk 35, AGP 8.10.0, Kotlin 2.0.21

## Project structure

```
app/src/main/java/com/example/animal_food_calc/
  data/        PreferencesDataSource, FoodRepository, CalculationRepository
  domain/      models, FoodCalculator (Dog/Cat), StandardFoods
  ui/
    home/        HomeScreen
    food/        FoodScreen + FoodViewModel
    calculation/ CalculationScreen + CalculationViewModel
    navigation/  NavHost and routes
    theme/       Material 3 theme (dynamic colour)
    common/      shared helpers (number formatting, input filters, top bar)
  di/          Hilt modules
```

Data flows from the Compose screens to a ViewModel, then to a repository, then to SharedPreferences. ViewModels never touch SharedPreferences directly.

## Building and running

You need Android Studio (or the Android SDK) and JDK 17 or newer.

```
./gradlew assembleDebug         # build the debug APK
./gradlew installDebug          # install on a connected device or emulator
./gradlew testDebugUnitTest     # run the unit tests
./gradlew connectedAndroidTest  # run instrumented tests (needs a device or emulator)
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Opening the project in Android Studio and pressing Run also works.

## Project documents

- [`SPEC.md`](SPEC.md): what the app does, the formulas, worked examples and the standard food lists.
- [`CLAUDE.md`](CLAUDE.md): notes for working on the project with Claude Code (stack, architecture rules, conventions).

## Disclaimer

This is a personal tool. The formulas and the standard food values are used as supplied by the owner and are not veterinary advice. Check feeding amounts with your vet, especially for animals on a prescription diet.
