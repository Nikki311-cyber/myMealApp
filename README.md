# MyMealApp

A native Android app for planning your weekly meals and figuring out what you actually need to buy.

Plan lunch and dinner for each day, choose how many people are eating, and let the app work out the ingredient quantities. The goal: at the start of the week you know exactly what's already at home and what still needs to go on the shopping list.

> **Status:** Early development. The recipe management is working; meal planning, pantry, shopping list and reminders are in progress. The UI is intentionally plain for now — design comes once the core features are in place.

---

## Features

### Available
- **Recipe collection** – add, edit, duplicate and delete recipes (with confirmation before deleting)
- **Ingredients per recipe** – add, edit and remove ingredients, with autocomplete and reuse of existing products
- **Flexible quantities** – ingredient amounts are stored per person, so any recipe can be scaled to any number of people. You can enter ingredients exactly as listed in the source ("for 4 people") and the app converts them.
- **Mains and sides** – recipes are either a main dish or a side dish. Mains can be marked as "includes a side" and/or "includes a sauce"
- **Local storage** – all data stays on the device; no account, no server

### Planned
- **Weekly plan** – lunch and dinner for every day, each with its own number of people
- **Side dish selection** – pick a side from a dropdown of suggestions that fit the main (e.g. schnitzel with potato salad, fries or spätzle, or in a bread roll). Complete dishes skip this step.
- **Sauce reminder** – a simple toggle per meal; the shopping list reminds you that day X needs a sauce
- **Pantry** – keep track of what's already at home
- **Shopping list** – generated from the weekly plan minus what's in the pantry
- **Reminders**
  - Sunday evening: plan the coming week
  - Monday at noon: time to go shopping
- **Suggestions** – recipes that match what's currently in your pantry
- **Recipe import via link** – read structured recipe data (JSON-LD) from recipe websites; only title, ingredients and a link to the original are stored
- **Later:** finding current supermarket deals to shop more cheaply

---

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose (Material 3) |
| Architecture | MVVM |
| Database | Room (SQLite) with KSP |
| Background tasks | WorkManager (planned, for reminders) |
| Recipe import | Jsoup (planned) |
| Min SDK | 26 (Android 8.0) |

---

## Data model (overview)

- **Product** – a shared ingredient/item (name, category, default unit), used by recipes, pantry and shopping list
- **Recipe** – main or side dish, with flags for "includes side" and "includes sauce"
- **RecipeIngredient** – product + amount per person
- **SideSuggestion** – which sides fit which main dish
- **MealPlanEntry** – a planned meal for a day and slot (lunch/dinner) with its number of people
- **PantryItem** – what's at home
- **ShoppingListItem** – what needs to be bought

---

## Getting started

1. Clone the repository
   ```bash
   git clone <repository-url>
   ```
2. Open the project in a recent version of Android Studio
3. Let Gradle sync
4. Run the app on an emulator or a device with Android 8.0 or newer

---

## Roadmap

- [x] Project setup and data model
- [x] Room database and DAOs
- [x] Recipe list (add, view, delete)
- [x] Recipe details with ingredients and per-person scaling
- [x] Edit and duplicate recipes
- [x] Bottom navigation (Recipes, Products, Plan, Pantry)
- [x] Product overview (fix names, categories, units)
- [x] Weekly meal plan
- [x] Pantry
- [x] Shopping list
- [ ] Reminders
- [x] Pantry-based suggestions
- [ ] Recipe import via link
- [ ] UI design
- [ ] Possible release on Google Play

---

## Note

The app's interface is currently in German.
