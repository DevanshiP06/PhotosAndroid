package com.example.photosandroid.ui.album;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.photosandroid.R;
import com.example.photosandroid.data.Storage;
import com.example.photosandroid.model.Album;
import com.example.photosandroid.model.Photo;

import java.util.ArrayList;

public class AlbumActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private PhotoAdapter photoAdapter;
    private Album album;
    private ArrayList<Album> albums;

    private ActivityResultLauncher<String[]> pickImagesLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_album);

        recyclerView = findViewById(R.id.recyclerViewPhotos);
        Button btnAddPhoto = findViewById(R.id.btnAddPhoto);

        albums = Storage.loadAlbums(this);

        String albumName = getIntent().getStringExtra("albumName");
        album = null;
        for (Album a : albums) {
            if (a.getName().equals(albumName)) {
                album = a;
                break;
            }
        }

        if (album == null) {
            Toast.makeText(this, "Album not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        photoAdapter = new PhotoAdapter(album.getPhotos());

        // Click → open full screen
        photoAdapter.setOnPhotoClickListener(position -> {
            if (album.getPhotos().isEmpty()) {
                Toast.makeText(this, "No photos in this album", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(AlbumActivity.this, PhotoViewerActivity.class);
            intent.putExtra("albumIndex", albums.indexOf(album)); // pass index of album in albums list
            intent.putExtra("photoIndex", position);
            PhotoViewerActivity.currentAlbum = album;
            startActivity(intent);
        });

        // Long click → delete photo
        photoAdapter.setOnPhotoLongClickListener(this::confirmDeletePhoto);

        recyclerView.setLayoutManager(new GridLayoutManager(this, 3));
        recyclerView.setAdapter(photoAdapter);

        pickImagesLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri != null) {
                        getContentResolver().takePersistableUriPermission(uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        addPhoto(uri);
                    }
                });

        btnAddPhoto.setOnClickListener(v -> pickImagesLauncher.launch(new String[]{"image/*"}));
    }

    private void addPhoto(Uri photoUri) {
        Photo newPhoto = new Photo(photoUri.toString());

        // Prevent duplicates
        for (Photo p : album.getPhotos()) {
            if (p.getUri().equals(newPhoto.getUri())) {
                Toast.makeText(this, "Photo already exists in album", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        album.addPhoto(newPhoto);
        photoAdapter.notifyItemInserted(album.getPhotos().size() - 1);
        Storage.saveAlbums(this, albums);
    }

    private void confirmDeletePhoto(int position) {
        if (position < 0 || position >= album.getPhotos().size()) return;

        new AlertDialog.Builder(this)
                .setTitle("Delete Photo")
                .setMessage("Are you sure you want to delete this photo?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    album.getPhotos().remove(position);

                    if (album.getPhotos().isEmpty()) {
                        photoAdapter.notifyDataSetChanged(); // Last photo removed
                    } else {
                        photoAdapter.notifyItemRemoved(position);
                        photoAdapter.notifyItemRangeChanged(position, album.getPhotos().size() - position);
                    }

                    Storage.saveAlbums(this, albums);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Just refresh the RecyclerView
        photoAdapter.notifyDataSetChanged();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Storage.saveAlbums(this, albums);
    }

}
