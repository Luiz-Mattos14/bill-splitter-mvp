# Bill Splitter

<img src="docs/screenshots/app-icon.png" alt="Bill Splitter icon" width="96" align="right">

An Android app to split a restaurant bill among friends. Register who is at the table, add the shared and the individual expenses, and the app shows how much each person pays.

Built as the final assignment of the **Applied Android** postgraduate course (UTFPR) — *Life Cycle, SQLite and Lists*. It is written in **Kotlin** with **XML layouts**, **ViewBinding** and a local **SQLite** database.

## Screenshots

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/01-menu.png" width="230"><br><sub><b>Main menu</b></sub></td>
    <td align="center"><img src="docs/screenshots/02-register-person.png" width="230"><br><sub><b>Register person</b></sub></td>
    <td align="center"><img src="docs/screenshots/03-name-suggestions.png" width="230"><br><sub><b>Name suggestions</b></sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/04-add-expense.png" width="230"><br><sub><b>Add expenses</b></sub></td>
    <td align="center"><img src="docs/screenshots/05-split-bill.png" width="230"><br><sub><b>Split the bill</b></sub></td>
    <td align="center"><img src="docs/screenshots/06-new-bill-dialog.png" width="230"><br><sub><b>New bill (asks before erasing)</b></sub></td>
  </tr>
</table>

## Features

| Screen | What it does |
|---|---|
| **Main menu** | Entry point with three cards: Register People, Add Expenses, Split the Bill. |
| **Register person** | Name field (`AutoCompleteTextView`) with suggestions taken from the names already used, a **Register** button and the list of people at the table. Blank names and repeated names (ignoring case) are rejected. |
| **Add expenses** | Amount (accepts `10`, `10.5` and `10,50`), optional description, a **Shared Expense** `CheckBox` and a **Who Pays** `Spinner` that is disabled while the expense is shared. The launched expenses are listed below. |
| **Split the bill** | Bill total, the shared part divided by the number of people, and how much each one pays. People with individual expenses are highlighted. A **New Bill** button clears the table (after a confirmation). |

### The split rule

* A **shared** expense is divided equally among everybody.
* An **individual** expense is charged only to the person who paid it.

Example: dinner `45` + shared drinks `15` split among 3 people is `20` each. If José also has an individual expense of `10`, the result is **Maria 20 · José 30 · Pedro 20** (total `70`).

The rule works in cents, so the shares always add up to the total: `10.00 ÷ 3` becomes `3.34 + 3.33 + 3.33`.

## Architecture

MVC with a Singleton `SQLiteOpenHelper`, split in three packages:

```
app/src/main/java/br/edu/utfpr/bill_splitter_mvp/
├── model/                  pure Kotlin, no Android classes in the rules
│   ├── Person.kt
│   ├── Expense.kt
│   ├── BillSplitter.kt     the split rule (+ the Share result)
│   └── Money.kt            parse "10,50" and format "R$ 10,50"
├── data/
│   └── DatabaseHandler.kt  SQLite: tables, queries and migration
└── ui/                     one Activity per screen
    ├── MainActivity.kt
    ├── RegisterPersonActivity.kt
    ├── AddExpenseActivity.kt
    ├── SplitBillActivity.kt
    ├── WindowInsets.kt     edge-to-edge helper shared by the screens
    └── adapter/            list adapters (people, expenses, shares, suggestions)
```

### Database

`dbfile.sqlite`, version 2.

| Table | Columns | Purpose |
|---|---|---|
| `todasAsPessoas` | `_id`, `name` | Name history, used as autocomplete suggestions |
| `pessoaParaRatear` | `_id`, `name` | Only the people taking part in the current bill |
| `Despesas` | `_id`, `amount`, `shared`, `payer`, `description` | Launched expenses (`payer` is null when shared) |

Version 2 added the `description` column. `onUpgrade` only runs an `ALTER TABLE`, so a version 1 database keeps its data (covered by an instrumented test).

### Code conventions

* **ViewBinding** in every screen; no `findViewById` except inside list rows.
* View ids have a type prefix: `tv`, `et`, `ac`, `bt`, `cb`, `sp`, `lv`, `iv`, `cv`, `v`. Row views get the layout name as suffix (`tvNameListElement`).
* Click handlers are wired in `setButtonListener()` and each action lives in its own `btXxxOnClick()`.
* Texts only in `strings.xml`. One button style (`Widget.BillSplitter.Button`) is applied by the theme.
* Code documented with **KDoc** (`/** ... */`, `@param`, `@return`).

### Design

The UI follows a Material 3 prototype: teal and amber palette, light and dark themes, **Instrument Sans** and **Wix Madefor Display** fonts embedded in the app (SIL Open Font License). Amounts are always shown in reais (`R$`).

### Languages

English (default), Portuguese (Brazil) and Spanish, including plurals.

## Development steps

The project was built in small steps, each one tested on a real device before the commit.

| # | Step | Result |
|---|---|---|
| 1 | Repository and project setup | Android Studio project, `main` branch on GitHub |
| 2 | Architecture | MVC packages `model`, `data`, `ui` |
| 3 | SQLite | `DatabaseHandler` (Singleton) with the three tables and the models |
| 4 | Main menu | Three cards, theme, colors, fonts and the standard button |
| 5 | **Register person** (Q2) | Screen, `Register` button, participants list and counter, name suggestions |
| 6 | **Add expenses** (Q3) | Amount, `CheckBox`, `Spinner` disabled when shared, expenses list |
| 7 | **Split rule** (Q4) | `BillSplitter`, a pure function, with the examples of the assignment as unit tests |
| 8 | **Split the bill** (Q4) | Summary, amount per person, empty states |
| 9 | Polish | i18n, launcher icon, prototype details, KDoc, refactoring |
| 10 | Extras | Optional expense description (database migration), **New Bill** button with confirmation |

## Tests

**66 tests**, all passing.

| Kind | Where | Count | Covers |
|---|---|---|---|
| Unit (JVM) | `app/src/test` | 23 | models, `Money` parsing and formatting, the split rule |
| Instrumented (device) | `app/src/androidTest` | 43 | SQLite (temporary database, including the version 1 → 2 migration), navigation, and the register, add expense and split screens with Espresso |

The database tests never touch the real app data: each test creates its own temporary database.

## Installation

### Requirements

* [Android Studio](https://developer.android.com/studio) (recent version, it already bundles the JDK and the Android SDK)
* An Android 11 (API 30) or newer device or emulator

### Run from Android Studio

1. Clone the repository:
   ```bash
   git clone https://github.com/Luiz-Mattos14/bill-splitter-mvp.git
   ```
2. In Android Studio choose **File > Open** and select the cloned folder. Wait for the Gradle sync to finish (the first one downloads the dependencies).
3. Pick a target:
   * **Emulator:** *Device Manager > Create device*, with an API 30+ system image.
   * **Real device:** enable *Developer options* and *USB debugging* in the phone settings and connect it with a cable.
4. Press **Run** (the green triangle, or `Shift + F10`). The app installs and opens on the main menu.

No account, API key or internet connection is needed: all data stays in a local SQLite database.

### Run from the command line

```bash
./gradlew installDebug      # build and install on the connected device or emulator
adb shell am start -n br.edu.utfpr.bill_splitter_mvp/.ui.MainActivity
```

The debug APK is also written to `app/build/outputs/apk/debug/app-debug.apk` by `./gradlew assembleDebug`, and can be copied to a phone and installed manually (allow *Install unknown apps* for the file manager you use).

## Running the tests

```bash
./gradlew testDebugUnitTest          # unit tests (JVM, no device needed)
./gradlew connectedDebugAndroidTest  # instrumented tests (device or emulator, unlocked and awake)
```

The instrumented tests need an unlocked, awake device: with the lock screen on, Espresso finds no active screen. Gradle also uninstalls the app (and its data) when they finish, so run them on a device that does not hold bills you want to keep.

## Tech stack

Kotlin · XML layouts · ViewBinding · Material 3 · ConstraintLayout · SQLite · JUnit 4 · Espresso · `minSdk` 30 · `targetSdk` 37
