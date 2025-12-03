# Photos Android App

## Overview
This is the Android port of the JavaFX Photos project. The app allows a single user to manage photo albums on their device. The main features include:

- Viewing, creating, renaming, and deleting albums
- Adding, removing, and displaying photos in albums
- Slideshow view for photos
- Adding and removing tags (`person` and `location`) to photos
- Moving photos between albums
- Searching photos by tag-value pairs with auto-completion
- Persisting albums and photos between app sessions

---

## Features

### Home Screen
- Displays all albums from the previous session
- Allows creating new albums via a dialog
- Automatically saves album data to storage

### Album Management
- Open, rename, or delete albums
- View album contents as a list of thumbnails

### Photo Management
- Add or remove photos in an album
- Display photos with a slideshow
- Add or delete tags (person/location)
- Move photos between albums

### Search
- Search photos across all albums by tag-value pairs
- Supports conjunction (AND) and disjunction (OR)
- Auto-completion based on starting substring

### Data Persistence
- Albums, photos, and tags are serialized and saved to device storage
- Data is loaded automatically on app start

---

## How to Run

1. Open the project in Android Studio.
2. Ensure the app is set to **Java only** (no Kotlin) and targets **API 36**.
3. Build and run on a device or emulator with **1080x2400 resolution and 420 dpi**.
4. Use the Home screen to navigate through albums and photos.

---

## GenAI Usage

- GenAI tools - ChatGPT & Copilot were used **sparingly** to generate small snippets of code and UI components.
- All core logic, layouts, and app flow were implemented manually.
---

## Notes

- The app does not require user login or admin functionality.
- Photo filenames serve as captions; explicit captions and dates are not required.
- No external image libraries (e.g., Picasso) were used.
- Photos can be saved to the device gallery.

