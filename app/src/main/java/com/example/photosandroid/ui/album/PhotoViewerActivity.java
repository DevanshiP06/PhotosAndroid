package com.example.photosandroid.ui.album;

import android.app.AlertDialog;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;

import com.example.photosandroid.R;
import com.example.photosandroid.data.Storage;
import com.example.photosandroid.model.Album;
import com.example.photosandroid.model.Photo;
import com.example.photosandroid.model.Tag;

import java.util.ArrayList;

public class PhotoViewerActivity extends AppCompatActivity {

    private ImageView imageView;
    private Button btnPrev, btnNext, btnAddTag, btnMovePhoto;
    private LinearLayout tagLayout;

    private ArrayList<Album> albums;   // <--- MAIN FIX #1 (keep one list)
    public static Album currentAlbum;
    private ArrayList<Photo> photos;
    private Photo currentPhoto;
    private int photoIndex;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photo_viewer);

        imageView = findViewById(R.id.imgFullPhoto);
        btnPrev = findViewById(R.id.btnPrev);
        btnNext = findViewById(R.id.btnNext);
        btnAddTag = findViewById(R.id.btnAddTag);
        tagLayout = findViewById(R.id.tagLayout);
        btnMovePhoto = findViewById(R.id.btnMovePhoto);

        // Fix layout for bottom buttons
        View buttonLayout = findViewById(R.id.buttonLayout);
        ViewCompat.setOnApplyWindowInsetsListener(buttonLayout, (v, insets) -> {
            v.setPadding(
                    v.getPaddingLeft(),
                    v.getPaddingTop(),
                    v.getPaddingRight(),
                    insets.getSystemWindowInsetBottom() + 16
            );
            return insets;
        });

        photos = PhotoViewerActivity.currentAlbum.getPhotos();

        String albumName = getIntent().getStringExtra("albumName");
        photoIndex = getIntent().getIntExtra("photoIndex", 0);

        // Load shared albums list
        albums = Storage.loadAlbums(this);

        // Find the correct album reference in the same list
        currentAlbum = null;
        for (Album a : albums) {
            if (a.getName().equals(albumName)) {
                currentAlbum = a;
                photos = a.getPhotos();
                break;
            }
        }

        if (photos == null || photos.isEmpty()) {
            Toast.makeText(this, "No photos in this album", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        showPhoto(photoIndex);

        btnPrev.setOnClickListener(v -> {
            if (photoIndex > 0) {
                photoIndex--;
                showPhoto(photoIndex);
            } else {
                Toast.makeText(this, "This is the first photo", Toast.LENGTH_SHORT).show();
            }
        });

        btnNext.setOnClickListener(v -> {
            if (photoIndex < photos.size() - 1) {
                photoIndex++;
                showPhoto(photoIndex);
            } else {
                Toast.makeText(this, "This is the last photo", Toast.LENGTH_SHORT).show();
            }
        });

        btnAddTag.setOnClickListener(v -> showAddTagDialog());

        btnMovePhoto.setOnClickListener(v -> showMovePhotoDialog());
    }

    private void showPhoto(int index) {
        currentPhoto = photos.get(index);
        imageView.setImageURI(Uri.parse(currentPhoto.getUri()));
        updateTagList();
    }

    private void updateTagList() {
        tagLayout.removeAllViews();
        for (Tag tag : currentPhoto.getTags()) {
            TextView tagView = new TextView(this);
            tagView.setText(tag.getType() + ": " + tag.getValue() + " ✕"); // ✕ shows deletion
            tagView.setPadding(20, 10, 20, 10);
            tagView.setTextSize(14);
            tagView.setTextColor(getResources().getColor(android.R.color.white));
            tagView.setBackgroundResource(R.drawable.tag_background);

            // Delete tag on click
            tagView.setOnClickListener(v -> {
                new AlertDialog.Builder(this)
                        .setTitle("Remove Tag")
                        .setMessage("Do you want to remove this tag?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            currentPhoto.removeTag(tag);
                            updateTagList();
                            saveAlbums();
                        })
                        .setNegativeButton("No", null)
                        .show();
            });

            // Add margin between tags
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(8, 8, 8, 8);
            tagView.setLayoutParams(params);

            tagLayout.addView(tagView);
        }
    }


    private void showAddTagDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Tag");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(16, 16, 16, 16);

        Spinner typeSpinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new String[]{"person", "location"}
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(adapter);

        EditText edtValue = new EditText(this);
        edtValue.setHint("Value");

        layout.addView(typeSpinner);
        layout.addView(edtValue);
        builder.setView(layout);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String type = typeSpinner.getSelectedItem().toString();
            String value = edtValue.getText().toString().trim();

            if (value.isEmpty()) {
                return;
            }

            Tag newTag = new Tag(type, value);

            if (!hasTag(currentPhoto, newTag)) {
                currentPhoto.addTag(newTag);
                updateTagList();
                saveAlbums();
            } else {
                Toast.makeText(this, "Tag already exists", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private boolean hasTag(Photo photo, Tag newTag) {
        for (Tag t : photo.getTags()) {
            if (t.getType().equals(newTag.getType()) &&
                    t.getValue().equalsIgnoreCase(newTag.getValue())) {
                return true;
            }
        }
        return false;
    }

    private void showMovePhotoDialog() {
        // Load all albums
        ArrayList<Album> albums = Storage.loadAlbums(this);

        // Remove current album from list (optional)
        String currentAlbumName = getIntent().getStringExtra("albumName");
        ArrayList<String> albumNames = new ArrayList<>();
        for (Album a : albums) {
            if (!a.getName().equals(currentAlbumName)) {
                albumNames.add(a.getName());
            }
        }

        if (albumNames.isEmpty()) {
            Toast.makeText(this, "No other albums to move to", Toast.LENGTH_SHORT).show();
            return;
        }

        // Build dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Move Photo To");

        String[] namesArray = albumNames.toArray(new String[0]);
        builder.setItems(namesArray, (dialog, which) -> {
            String targetAlbumName = namesArray[which];

            // Find target album
            Album targetAlbum = null;
            for (Album a : albums) {
                if (a.getName().equals(targetAlbumName)) {
                    targetAlbum = a;
                    break;
                }
            }

            if (targetAlbum != null) {
                // Move photo
                targetAlbum.getPhotos().add(currentPhoto);       // Add to new album
                photos.remove(currentPhoto);                     // Remove from current album
                updateTagList();                                 // Refresh UI tags
                Storage.saveAlbums(this, albums);               // Persist changes
                Toast.makeText(this, "Photo moved to " + targetAlbumName, Toast.LENGTH_SHORT).show();
                finish(); // Optional: close current viewer
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void saveAlbums() {
        Storage.saveAlbums(this, albums);
    }
}
