# Overview

Mobile Action Notes is an Android mobile app for creating and saving reusable action note cards. Each card includes a title, category, priority, and steps. The app allows the user to add a new card, select an existing card, edit it, delete it, and clear the input fields. It also validates required input so blank titles and blank steps are not saved.

To use the app, run it in Android Studio using an Android emulator or a connected Android phone. The main screen displays input fields at the top and saved cards below. Enter a title and steps, optionally enter a category and priority, and press Add Card. Tap a saved card to load it back into the input fields. After selecting a card, the user can update it, delete it, or clear the fields. Saved cards are stored locally with SharedPreferences, so the data remains after the app is closed and reopened.

My purpose for creating this app was to learn the basics of Android mobile app development using Kotlin and Android Studio. I wanted to practice building an interactive mobile interface, handling user input, validating data, and saving information locally on the device.

[Software Demo Video](https://youtu.be/w_Ms2hCYqL0)

# Development Environment

I developed this app using Android Studio on Windows. I used the Android Emulator with a Pixel 9 Pro XL virtual device to run and test the app. The project was created as an Android application using Kotlin and Jetpack Compose.

The programming language used for this project was Kotlin. The app uses Jetpack Compose for the user interface and Android SharedPreferences for local persistent storage. SharedPreferences stores the saved card data so the cards remain available after the app closes or restarts.

# Useful Websites

* [Android Studio Documentation](https://developer.android.com/studio)
* [Build Your First Android App](https://developer.android.com/codelabs/basic-android-kotlin-compose-first-app)
* [Android Basics with Compose](https://developer.android.com/courses/android-basics-compose/course)
* [Save Key-Value Data with SharedPreferences](https://developer.android.com/training/data-storage/shared-preferences)
* [Jetpack Compose Text Input](https://developer.android.com/develop/ui/compose/text/user-input)

# Future Work

* Add a second screen for viewing card details separately from the edit form.
* Add priority choices with a dropdown instead of plain text input.
* Improve the visual design with better spacing, colors, and card styling.
* Add search or filtering by category and priority.