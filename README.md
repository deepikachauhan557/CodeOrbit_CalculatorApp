# Calculator App

An Android calculator application developed in **Kotlin** and **XML** using **ViewBinding** with a dark-themed interface (`#000000`) and coral accents (`#F05A5A`).

## Features
- **Basic Mode (`123`):** Addition (`+`), subtraction (`-`), multiplication (`×`), division (`÷`), decimal input (`.`), sign toggle (`+/-`), percentage (`%`), backspace (`⌫`), and all clear (`AC`), with safe handling for division by zero and invalid inputs.
- **Memory Operations:** Supports `mc` (memory clear), `m+` (memory add), `m-` (memory subtract), and `mr` (memory recall).
- **Scientific Mode (`f(x)`):** Includes trigonometric functions (`sin`, `cos`, `tan` with `Deg`/`Rad` toggle), powers and roots (`x²`, `x³`, `x^y`, `10^x`, `√`), logarithms (`ln`, `log`), factorial (`x!`), reciprocal (`1/x`), constants (`π`, `e`), and random number generation (`Rand`).
- **Currency Exchange Mode (`₹/$`):** Supports currency selection, swap (`⇅`), double-zero (`00`) input, and calculated conversion display across currencies.
- **Calculation History (`Hist`):** Displays session calculation history with a clear-history option.
- **Settings:** Includes a persistent button-sound toggle saved via `SharedPreferences` and an open-source software statement dialog.
- **Custom Launcher Icon:** Configured with adaptive/legacy launcher icon resources (`ic_launcher` and `ic_launcher_round`).

## Tech Stack
- **Language:** Kotlin
- **UI & Layout:** XML (`LinearLayout`, `GridLayout`, `FrameLayout`, custom shape/ripple drawables, and `ViewBinding`)
- **Storage:** `SharedPreferences`
- **IDE:** Android Studio

