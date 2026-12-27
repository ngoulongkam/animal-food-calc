# CLAUDE.md

## Overview
See `SPEC.md` for the exact calculations and screen outputs; it is the source of truth for the formulas.

Personal-use native Android app that calculates how much food (in grams) to feed a dog or cat. No auth, network or analytics. Keep it simple; don't over-engineer.

- Package: `com.example.animal_food_calc`
- minSdk 33, compileSdk/targetSdk 35, Kotlin 2.0.21, AGP 8.10.0

## Tech stack
- Kotlin + **Jetpack Compose** (Material 3), single Activity (`@AndroidEntryPoint`), `@HiltAndroidApp` Application class
- Navigation-Compose
- **MVVM + Repository layer**, **Hilt** (with KSP) for dependency injection
- **SharedPreferences** for persistence (lists stored as JSON via Gson or kotlinx-serialization)
- Note: Compose, Navigation, Hilt and KSP are **not yet** in `gradle/libs.versions.toml` / `app/build.gradle.kts`; add them first. The manifest also still needs the Application and Activity declared.

## Screens

### Home
Three buttons centered on screen: **Dog**, **Cat**, **Food**. Dog and Cat open the calculation screen for that animal; Food opens the Food screen.

### Food screen
- Food name (text field)
- kcal per gram (decimal number field)
- Dog / Cat toggle: foods are saved to separate Dog and Cat lists
- Searchable "Standard food" dropdown (built-in Dog/Cat foods, filtered by name prefix) that fills the name and kcal fields; see `SPEC.md` section 1.1
- **Save** button: adds the food to the selected animal's list
- Saved foods list for the selected animal shown at the bottom of the screen (persisted), with a Remove button per food

### Dog / Cat calculation screens
Same layout for both (one composable parameterised by `AnimalType`); only the calculation differs.
- Animal weight (decimal number field)
- Activity dropdown (options differ for Dog and Cat, see `SPEC.md` section 2.2)
- Meals per day (integer field)
- **Add food** button: pick from the foods saved for this animal on the Food screen (Dog screen shows Dog foods, Cat screen shows Cat foods); can add multiple
  - Each added food gets its own **percentage** input field so I can allocate how much of the diet each food provides
  - A switch chooses how the day is split: **Percentage** (must total 100, a single food defaults to 100) or **Meals** (number of meals per food, must total the Meals per day). Calculate is disabled or shows an error otherwise; see `SPEC.md` section 2.1.1
  - Added foods can be removed
- **Calculate** button: computes grams of each food to feed; the result appears at the bottom of the screen
- The last calculated result (per animal) is persisted in SharedPreferences and shown on return

## Calculation logic
Defined in `SPEC.md` (RER = 30 x kg + 70; daily energy = RER x activity multiplier; grams per food = daily energy / kcal per gram x percentage, rounded up). Keep it behind a `FoodCalculator` interface so it is easy to unit test.

## Architecture
Flow: Composable UI -> ViewModel -> Repository -> SharedPreferences data source.

```
com.example.animal_food_calc/
  data/        PreferencesDataSource, FoodRepository, CalculationRepository (interface + impl)
  domain/      Food, AnimalType, ActivityLevel, SelectedFood(food, percentage),
               CalculationResult, FoodCalculator (Dog/Cat impls)
  ui/
    home/        HomeScreen
    food/        FoodScreen + FoodViewModel
    calculation/ CalculationScreen + CalculationViewModel
    navigation/  NavHost + routes
    theme/
  di/          Hilt modules (provide SharedPreferences, bind repositories)
```

Rules:
- ViewModels are `@HiltViewModel`, expose UI state as `StateFlow`, and never touch SharedPreferences directly.
- Repositories are the only layer that talks to SharedPreferences; expose them as interfaces and bind in a Hilt module.
- No business logic in composables.

## Persistence (SharedPreferences)
- Saved foods list (JSON)
- Last calculation result per animal type (Dog, Cat)

## Conventions
- Validate input: non-blank food name, positive decimals/integers, percentages sum to 100
- User-visible text goes in `strings.xml`
- Write unit tests for calculators and ViewModels

## Commands
```
./gradlew assembleDebug        # build
./gradlew installDebug         # install on device/emulator
./gradlew test                 # unit tests
./gradlew connectedAndroidTest # instrumented tests
```

## Open items
Decisions are in section 4 of `SPEC.md`; standard food lists are in section 1.2.
