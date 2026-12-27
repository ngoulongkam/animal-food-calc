# SPEC.md

Functional spec for the calculations and the screen outputs. See `CLAUDE.md` for architecture and stack.

## 1. Food screen

### Inputs
| Field | Type | Validation |
|---|---|---|
| Animal toggle | **Dog / Cat** toggle | one is always selected (default Dog) |
| Food name | text | not blank |
| kcal per gram | decimal | greater than 0 |

### Behaviour
- The toggle chooses which animal the food is for. **Save** adds the food to the **selected animal's** list and clears the inputs.
- Foods are kept in **two separate lists**, one for Dog and one for Cat. A food saved under Dog does not appear in the Cat list, and the other way round. The same food has to be saved once for each animal if it is used for both.
- The saved list is displayed at the **bottom of the Food screen**, one row per food showing name and kcal per gram. The list shown follows the toggle (Dog toggle shows the Dog list, Cat toggle shows the Cat list).
- Each row has a **Remove** button that deletes the food from that animal's list.
- Both lists are persisted in SharedPreferences.

## 2. Calculation screens (Dog and Cat)

The Dog and Cat screens have the same layout and the same output. They differ only in the activity level options and multipliers (section 2.2) and in which foods are offered (section 2.3).

### 2.1 Inputs
| Field | Type | Validation |
|---|---|---|
| Animal weight (kg) | decimal | greater than 0 |
| Activity level | dropdown | one of the 4 levels for that animal (section 2.2) |
| Meals per day | integer | 1 or more |
| Foods | one or more saved foods, each with a percentage | at least 1 food; percentages total 100 |

A single food defaults to 100%. Each further food defaults to the percentage still left.

### 2.2 Activity levels and multipliers

**Dog**
| Activity level | Multiplier |
|---|---|
| Active | 1.8 |
| Less Active | 1.4 |
| Weight Maintain | 1.2 |
| Weight Loss | 1.0 |

**Cat**
| Activity level | Multiplier |
|---|---|
| Adult Entire cats | 1.4 |
| Neutered Adult | 1.2 |
| Weight Maintain | 1.0 |
| Weight Loss | 0.8 |

### 2.3 Food selection
- The **Add food** picker on the Dog screen lists **only the Dog foods** from the Food screen.
- The **Add food** picker on the Cat screen lists **only the Cat foods**.
- Foods already added to the calculation are not offered again.
- If the animal's list is empty, the picker says there are no saved foods for that animal.

### 2.4 Formulas (same for Dog and Cat)
1. **RER (Resting Energy Requirement)** = `30 x weight_kg + 70`
2. **Daily energy requirement (kcal)** = `RER x activity multiplier`
3. **Grams of a food per day** = `(daily energy requirement / food kcal per gram) x (food percentage / 100)`, **rounded up** to the next whole gram.
4. **Grams of a food per meal** = `(unrounded grams per day / meals per day)`, **rounded up**.

With one food at 100% step 3 reduces to `daily energy requirement / kcal per gram`. With several foods, step 3 is applied to each food using its own kcal per gram and percentage.

### 2.5 Output (shown at the bottom of the screen)
1. Animal's weight in kg (as entered)
2. Selected activity level (as entered)
3. RER (kcal)
4. Daily energy requirement (kcal)
5. For each selected food: name, percentage, grams to feed per day, and grams per meal

The last result for each animal (Dog, Cat) is persisted separately in SharedPreferences and shown again when that screen is reopened.

### 2.6 Worked example: dog, one food
Dog, 5 kg, Less Active, one food at 100% with 3.256 kcal/g.
- RER = 30 x 5 + 70 = **220**
- Daily energy = 220 x 1.4 = **308**
- Food = 308 / 3.256 = 94.59 -> **95 g per day**

### 2.7 Worked example: dog, two foods
Same dog (daily energy 308). Food 1 at 80% with 3.256 kcal/g, Food 2 at 20% with 3.16 kcal/g.
- Food 1 = (308 / 3.256) x 0.8 = 75.67 -> **76 g**
- Food 2 = (308 / 3.16) x 0.2 = 19.49 -> **20 g**

### 2.8 Worked example: cat, one food
Cat, 4 kg, Neutered Adult (1.2), one food at 100% with 4.0 kcal/g.
- RER = 30 x 4 + 70 = **190**
- Daily energy = 190 x 1.2 = **228**
- Food = 228 / 4.0 = **57 g per day**

## 3. Rounding
- Only the final grams values are rounded, and they are rounded **up** (ceiling) per food. RER and daily energy are not rounded in the calculation. Round them only for display.

## 4. Decisions
1. The 98 g in the first dog example was a typo. The correct result is **95 g**.
2. Cats use the same RER formula as dogs (`30 x kg + 70`).
3. No migration of foods saved by earlier versions of the app is needed (the app will be reinstalled).
