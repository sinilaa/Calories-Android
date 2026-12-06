# Calories Calculator

## Description

This is a simple Android application that calculates calorie consumption based on the user's weight, gender, and physical activity level.

The user enters their weight in kilograms, selects their gender using RadioButtons, and chooses an activity level from a DropdownMenu. By pressing the Calculate button, the application calculates and displays the calorie consumption.

## Calculations

The calorie consumption is calculated using different formulas depending on the selected gender and activity level.

- **Male:** (879 + 10.2 * weight) * intensity
- **Female:** (795 + 7.18 * weight) * intensity

The result is converted to an integer before it is displayed.

The application uses five activity levels:

- **Light:** 1.3
- **Usual:** 1.5
- **Moderate:** 1.7
- **Hard:** 2.0
- **Very hard:** 2.2

## Input validation

If the weight input is empty or contains an invalid value, the application uses 0 as the weight.

The weight input only accepts numeric characters.

## Technologies used

- Kotlin
- Android Studio
- Jetpack Compose
- Material 3

## Running the application

1. Clone the repository.
2. Open the project in Android Studio.
3. Wait for Gradle to sync the project.
4. Connect an Android phone with USB debugging enabled, or start an Android emulator.
5. Click the Run button in Android Studio to launch the application.
