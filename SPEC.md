# SPEC.md

Functional spec for the calculations and the screen outputs. See `CLAUDE.md` for architecture and stack.

## 1. Food screen

### Inputs
| Field | Type | Validation |
|---|---|---|
| Animal toggle | **Dog / Cat** toggle | one is always selected (default Dog) |
| Standard food | searchable dropdown (optional, section 1.1) | none; picking one fills the two fields below |
| Food name | text | not blank |
| kcal per gram | decimal | greater than 0 |

### Behaviour
- The toggle chooses which animal the food is for. **Save** adds the food to the **selected animal's** list and clears the inputs.
- Foods are kept in **two separate lists**, one for Dog and one for Cat. A food saved under Dog does not appear in the Cat list, and the other way round. The same food has to be saved once for each animal if it is used for both.
- The saved list is displayed at the **bottom of the Food screen**, one row per food showing name and kcal per gram. The list shown follows the toggle (Dog toggle shows the Dog list, Cat toggle shows the Cat list).
- Each row has a **Remove** button that deletes the food from that animal's list.
- Both lists are persisted in SharedPreferences.
- Foods can still be entered manually by typing the name and kcal per gram, exactly as before. The standard food dropdown is an optional shortcut.

### 1.1 Standard foods
A built-in list of standard foods, each with a **name** and **kcal per gram**. There is one list for Dog and one for Cat. The list shown follows the Dog / Cat toggle, and changing the toggle clears any standard food that was picked.

**Dropdown**
- Shown on the Food screen above the Food name field, labelled "Standard food".
- When expanded, it shows a **text field at the top** and the list of standard foods for the selected animal below it.
- Typing in the text field **filters the list** to the foods whose name **begins with** the typed text, ignoring upper/lower case. Example: typing "Roy" leaves only names starting with "Roy", such as "Royal Canin".
- Clearing the text field shows the whole list again. If nothing matches, the list shows "No matching foods".
- The list is sorted alphabetically.

**Picking a standard food**
- Selecting a food closes the dropdown and **fills the Food name and kcal per gram fields** with that food's values.
- The filled fields can still be edited before saving (for example to change the name).
- The food is only added to the saved list when **Save** is pressed, using the normal rules above. A standard food is not saved automatically.
- Standard foods are read-only. They are not shown in, and cannot be removed from, the saved list, and saving a copy does not change the standard list.
- Saving the same standard food twice is allowed (no duplicate check).

**Data**
- The standard foods are bundled with the app (not entered by the user and not stored in SharedPreferences).
- The Dog and Cat lists are in section 1.2. Names start with the brand so that searching by brand works.

### 1.2 Standard food lists

**Dog** (Royal Canin, Purina Canine, Hills Canine, Burns, Chappie, Cooked in House)
| Name | kcal per gram |
|---|---|
| Royal Canin Gastrointestinal Dry | 4.1 |
| Royal Canin Gastrointestinal Tin | 0.94 |
| Royal Canin Gastrointestinal Tin Loaf | 1.1 |
| Royal Canin Recovery Liquid 200ml | 1.0 |
| Royal Canin Recovery Ultra Soft Mousse 195g Can | 1.15 |
| Purina Canine EN Gastrointestinal Dry | 3.7 |
| Purina Canine EN Gastrointestinal Wet | 1.1 |
| Hill I/D Gastrointestinal Biome Chicken Tin | 0.86 |
| Hill I/D Digestive Care Dry | 3.5 |
| Hills A/D Wet Tin | 1.17 |
| Burns Wild Fish with Carrots and Rice | 0.91 |
| Burns Lamb with Carrot and Rice | 0.9 |
| Chappie Original Wet | 1.18 |
| Freshly Cooked Chicken | 1.17 |
| Freshly Cooked Fish | 0.64 |

**Cat** (Royal Canin Feline, Purina Feline Diets, Hills Feline Diets, Applaws, Felix, Cooked in House)
| Name | kcal per gram |
|---|---|
| Royal Canin Feline Gastrointestinal Dry | 4.0 |
| Royal Canin Feline Gastrointestinal Pouch 85g | 0.9 |
| Royal Canin Feline Sensitivity Control Dry | 3.49 |
| Royal Canin Feline Sensitivity Control Chicken (Gravy) 85g | 0.96 |
| Royal Canin Feline Recovery Ultra Soft Mousse 195g Can | 1.15 |
| Purina Feline EN Gastrointestinal Dry | 4.1 |
| Purina Feline EN Gastrointestinal Wet Can | 1.0 |
| Purina Feline EN Gastrointestinal Wet Pouch Chicken/Salmon | 1.1 |
| Purina Feline EN Gastrointestinal Mousse | 1.0 |
| Hills Gastrointestinal Biome Wet Pouch | 0.96 |
| Hills Gastrointestinal Biome Digestive Care Dry | 3.8 |
| Hills A/D Wet Tin | 1.17 |
| Applaws Chicken Breast in Broth | 0.82 |
| Applaws Chicken Breast with Pumpkin in Broth | 0.57 |
| Applaws Ocean Fish in Broth | 0.95 |
| Felix Meat Flavours in Gravy | 0.71 |
| Felix Meat Flavours in Jelly | 0.73 |
| Freshly Cooked Chicken | 1.17 |
| Freshly Cooked Fish | 0.64 |

## 2. Calculation screens (Dog and Cat)

The Dog and Cat screens have the same layout and the same output. They differ only in the activity level options and multipliers (section 2.2) and in which foods are offered (section 2.3).

### 2.1 Inputs
| Field | Type | Validation |
|---|---|---|
| Animal weight (kg) | decimal | greater than 0 |
| Activity level | dropdown | one of the 4 levels for that animal (section 2.2) |
| Meals per day | integer | 1 or more |
| Split by | switch: **Percentage** / **Meals** | default Percentage (section 2.1.1) |
| Foods | one or more saved foods, each with a percentage **or** a number of meals, depending on the switch | at least 1 food; the values must add up (section 2.1.1) |

### 2.1.1 Splitting the day between foods
A switch above the food list chooses how the day is shared between the foods. Only one way is used at a time.

| Split by | Each food has | Must add up to | Defaults |
|---|---|---|---|
| **Percentage** (default) | a percentage (decimal) | 100 | first food 100, each further food the percentage still left |
| **Meals** | a number of meals (whole number, 1 or more) | the **Meals per day** value | first food gets all the meals, each further food the meals still left (0 if none left, which must be corrected) |

- Switching between Percentage and Meals **resets** the food values to the defaults above (the foods themselves stay).
- In Meals mode, changing **Meals per day** re-checks the total. For example with 4 meals per day, 3 + 1 is valid, 3 + 2 is not.
- Calculate is disabled and a message shows the current total (for example "Meals must total 4, currently 5") until the values add up.
- Meals mode is converted to a percentage before calculating: `food percentage = food meals / meals per day x 100`. For 4 meals per day, 3 meals is 75% and 1 meal is 25%, so the grams per day are the same as entering 75% and 25%.
- The meals-mode values are only used when the switch is on Meals. Meals per day must be filled in in both modes.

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
3. **Food percentage** = the percentage entered (Percentage mode), or `food meals / meals per day x 100` (Meals mode, section 2.1.1).
4. **Grams of a food per day** = `(daily energy requirement / food kcal per gram) x (food percentage / 100)`, **rounded up** to the next whole gram.
5. **Number of meals for a food** = **meals per day** (Percentage mode), or the **food's own number of meals** (Meals mode).
6. **Grams of a food per meal** = `(unrounded grams per day / number of meals for that food)`, **rounded up**.

With one food at 100% step 4 reduces to `daily energy requirement / kcal per gram`. With several foods, step 4 is applied to each food using its own kcal per gram and percentage.

### 2.5 Output (shown at the bottom of the screen)
1. Animal's weight in kg (as entered)
2. Selected activity level (as entered)
3. RER (kcal)
4. Daily energy requirement (kcal)
5. For each selected food: name, percentage, grams to feed per day, and grams per meal with the number of meals it is split over (for example "14 g per meal x 4")
6. In Meals mode, the food's number of meals is also shown (for example "3 of 4 meals, 75%")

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

### 2.9 Worked example: splitting by percentage or by meals
Dog with daily energy 308 kcal, **4 meals per day**. Food A has 4.4 kcal/g and Food B has 4.9 kcal/g.

**Split by Percentage:** Food A 75%, Food B 25%.
- Food A = (308 / 4.4) x 0.75 = 52.5 -> **53 g/day**, per meal 52.5 / 4 = 13.13 -> **14 g per meal x 4**
- Food B = (308 / 4.9) x 0.25 = 15.71 -> **16 g/day**, per meal 15.71 / 4 = 3.93 -> **4 g per meal x 4**

**Split by Meals:** Food A 3 meals, Food B 1 meal (3 + 1 = 4 meals per day, so 75% and 25%).
- Food A = **53 g/day** (same as above), per meal 52.5 / 3 = 17.5 -> **18 g per meal x 3**
- Food B = **16 g/day** (same as above), per meal 15.71 / 1 = **16 g per meal x 1**

The grams per day are the same in both modes. Only the grams per meal differ, because in Meals mode each food is divided by its own number of meals.

## 3. Rounding
- Only the final grams values are rounded, and they are rounded **up** (ceiling) per food. RER and daily energy are not rounded in the calculation. Round them only for display.

## 4. Decisions
1. The 98 g in the first dog example was a typo. The correct result is **95 g**.
2. Cats use the same RER formula as dogs (`30 x kg + 70`).
3. No migration of foods saved by earlier versions of the app is needed (the app will be reinstalled).

## 5. Decisions on the standard foods
1. Matching is **begins with** the typed text, as in the "Roy" example. Typing "Canin" does not find "Royal Canin".
2. Dog and Cat have separate lists. Foods that are the same for both (Hills A/D Wet Tin, Freshly Cooked Chicken, Freshly Cooked Fish) are listed in both.
3. Typos in the supplied lists were corrected: "Applaw" -> "Applaws", "Pumplin" -> "Pumpkin", "Glavours" -> "Flavours", "0/73" -> 0.73 and "195k Can" -> "195g Can".
