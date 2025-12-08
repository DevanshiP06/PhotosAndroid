package com.example.photosandroid.ui.album;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;

import com.example.photosandroid.data.Storage;
import com.example.photosandroid.model.Album;
import com.example.photosandroid.model.Photo;
import com.example.photosandroid.R;
import java.util.ArrayList;

public class PhotoViewerActivity extends AppCompatActivity {

    private ImageView imageView;
    private Button btnPrev, btnNext;
    private ArrayList<Photo> photos;
    private int photoIndex;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photo_viewer);

        imageView = findViewById(R.id.imgFullPhoto);
        btnPrev = findViewById(R.id.btnPrev);
        btnNext = findViewById(R.id.btnNext);
        View buttonLayout = findViewById(R.id.buttonLayout);
        ViewCompat.setOnApplyWindowInsetsListener(buttonLayout, (v, insets) -> {
            v.setPadding(
                    v.getPaddingLeft(),
                    v.getPaddingTop(),
                    v.getPaddingRight(),
                    insets.getSystemWindowInsetBottom() + 16 // add extra margin
            );
            return insets;
        });

        // Load album and photos
        String albumName = getIntent().getStringExtra("albumName");
        ArrayList<Album> albums = Storage.loadAlbums(this);
        photos = new ArrayList<>();
        for (Album a : albums) {
            if (a.getName().equals(albumName)) {
                photos = a.getPhotos();
                break;
            }
        }

        photoIndex = getIntent().getIntExtra("photoIndex", 0);

        if (photos.isEmpty()) {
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
    }

    private void showPhoto(int index) {
        Photo photo = photos.get(index);
        imageView.setImageURI(Uri.parse(photo.getUri()));
    }
}
