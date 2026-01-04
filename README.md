# Java Challenges: Chapters 1-4

This repository contains a collection of Java programming challenges, each designed to explore different aspects of the Java language and its ecosystems.

---

## Chapter 1: Core Java Fundamentals

This chapter focuses on basic Java syntax, control flow, and object-oriented principles.

### Challenge 1-1: The Code Decryptor
*   **Purpose:** A simple algorithm to practice mathematical operations, string manipulation, and type casting.
*   **Functionality:** The program takes a positive integer (at least 4 digits long), extracts the first, second, second-to-last, and last digits, and performs calculations to generate a "decrypted" code.

### Challenge 1-2: The Lottery Analyzer
*   **Purpose:** Demonstrates array handling, string processing, and calculating averages.
*   **Functionality:** The program analyzes a predefined list of lottery numbers. For each number, it calculates the average of its digits and identifies which number has the highest average.

### Challenge 1-3: The Mini-Dungeon
*   **Purpose:** A text-based adventure game to practice using loops, `switch` statements, and the `Random` class for event generation.
*   **Functionality:** The player navigates through a series of rooms, encountering random events like traps, healing potions, or monsters. The goal is to survive all rooms without health dropping to zero.

### Challenge 1-4: The Configuration Loader
*   **Purpose:** Focuses on robust file I/O and exception handling.
*   **Functionality:** This program attempts to read a `config.txt` file. It is built to handle various potential errors gracefully, such as the file not being found (`FileNotFoundException`), the file containing invalid data (`NumberFormatException`), or other I/O errors.

---

## Chapter 2: Applet Archaeology

### Challenge 2-1: The Bouncing Text Applet
*   **Purpose:** An exploration of deprecated Java Applet technology to understand a part of Java's history.
*   **Functionality:** This project runs a simple animation of bouncing text within an HTML page. It uses the `Applet` lifecycle methods (`init`, `start`, `stop`) and a `Runnable` thread to create the animation. It requires a browser with Java Applet support to run.

---

## Chapter 3: Modern UI with JavaFX

### Challenge 3-1: The EcoLife Weather App
*   **Purpose:** A modern desktop application built with JavaFX that interacts with live web APIs.
*   **Functionality:**
    *   Fetches real-time weather data from either **OpenWeatherMap** or **WeatherAPI** (selectable via a dropdown).
    *   Displays the temperature and current weather conditions.
    *   Provides eco-friendly gardening tips based on the weather (e.g., "Collect rainwater" if it's raining).
    *   Securely manages API keys by loading them from an external `config.properties` file, which is a best practice for handling sensitive data.
    *   The UI is defined in an FXML file, separating the application's logic from its design.

---

## Chapter 4: Desktop Applications with Swing

### Challenge 4-1: My Personal Diary Manager
*   **Purpose:** A complete desktop CRUD (Create, Read, Update, Delete) application using the Java Swing UI toolkit.
*   **Functionality:**
    *   **Create:** Add new diary entries with a title and content.
    *   **Read:** View a list of all entries, sorted with the newest first. Selecting an entry displays its full content.
    *   **Update:** Modify the title and content of any existing entry.
    *   **Delete:** Remove entries from the diary.
    *   **Search:** Filter the list of entries based on a keyword.
    *   **Persistence:** All diary entries are automatically saved to a local file (`diary_data.ser`) using Java Serialization, so your data persists between sessions.

---
