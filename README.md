# Photos Android App

## Overview
This is the Android part of the JavaFX Photos project. The app allows a single user to manage photo albums on their device. All data (albums, photos, and tags) are persisted between sessions.  

The app’s key features include:

- Viewing, creating, renaming, and deleting albums  
- Adding, removing, and displaying photos in albums  
- Slideshow view for photos  
- Adding and removing tags (`person` and `location`) to photos  
- Moving photos between albums  
- Searching photos by tag-value pairs with auto-completion  

---

## Features & How to Use

### Home Screen
- Displays **all albums** from the previous session in a scrollable list.  
- **Create a new album**:
  - Tap the "Create Album" button.  
  - Enter a unique album name in the dialog and confirm.  
- **Rename an album**:
  - Long-press an album and select "Rename".  
  - Enter the new name in the dialog.  
- **Delete an album**:
  - Long-press an album and select "Delete".  
  - Confirm deletion. **Note:** All photos in the album will be removed from storage.  
- Tap an album to **open it and view its photos**.

---

### Album Management
- When you open an album:
  - Photos are displayed as **thumbnails** in a grid.  
  - Scroll vertically to browse.  
- **Delete a photo**:
  - Long-press the photo thumbnail.  
  - Confirm deletion.  
- **Add a photo**:
  - Tap the "Add Photo" button.  
  - Pick an image from the device’s gallery.  
- **Move a photo**:
  - Tap the "Move Photo" button under the full-screen photo view.  
  - Select the target album from the list (current album is **excluded**).  
  - The photo will be moved to the selected album.

---

### Photo Management
- **Display photo full-screen**:
  - Tap a photo thumbnail to open it in full-screen mode.  
- **Slideshow navigation**:
  - Use the **Previous** and **Next** buttons to navigate between photos in the album.  
- **Tags**:
  - **Add a tag**:
    - Tap the "Add Tag" button.  
    - Choose a tag type (`person` or `location`) from the dropdown.  
    - Enter the tag value (case-insensitive).  
    - Tap "Add" to attach it to the current photo.  
  - **View tags**:
    - Tags are displayed below the photo in **pill-shaped containers**.  
  - **Remove a tag**:
    - Tap the `✕` on a tag pill.  
    - Confirm removal in the dialog.  

---

### Search
- Tap the **Search** button from the Home screen to open the search interface.  
- **Search photos by tags**:
  - Select the tag type (`person` or `location`).  
  - Start typing a value – **auto-completion** will suggest possible matches.  
  - Pick from the suggestions or type the full tag.  
  - Select **AND** (conjunction) to find photos matching **all entered tags**.  
  - Select **OR** (disjunction) to find photos matching **any entered tag**.  
- Search results display matching photos in a scrollable list. Tap a photo to view it full-screen.

---

### Data Persistence
- All albums, photos, and tags are **saved automatically** on the device using serialization.  
- Data is **loaded automatically** on app start, so no login or manual save is required.  

---

## Notes & Usage Tips
- **Deleting photos or albums** is **long-press based** to avoid accidental deletions.  
- **Tags** are restricted to `person` and `location` only; users cannot add custom types.  
- **Moving photos** to another album will remove it from the original album to prevent duplicates.  
- **Case-insensitive matching** ensures that `New York` is the same as `new york` or `NEW YORK`.  
- No external image libraries (like Picasso) were used; all image handling uses Android’s native APIs.  
- Photos can be stored on the device gallery and viewed outside the app.  
- Auto-completion in search allows fast filtering of large datasets.

---

## How to Run
1. Open the project in **Android Studio**.  
2. Ensure **Java-only** setup (no Kotlin) and target **API 36**.  
3. Build and run on a device or emulator with at least **1080x2400 resolution and 420 dpi** for best layout.  
4. Navigate the Home screen to create albums, add photos, tag photos, and search.  

---

## GenAI Usage
- **ChatGPT & Copilot** were used sparingly for small code snippets, UI hints, and suggestions.  
- **All core app logic, layouts, and flow** were implemented manually.
