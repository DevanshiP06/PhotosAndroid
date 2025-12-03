package com.example.photosandroid.ui.home;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.photosandroid.R;
import com.example.photosandroid.data.Storage;
import com.example.photosandroid.model.Album;
import com.example.photosandroid.ui.album.AlbumActivity;

import java.util.ArrayList;

public class HomeActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AlbumAdapter albumAdapter;
    private ArrayList<Album> albums;
    private Button btnAddAlbum;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        recyclerView = findViewById(R.id.recyclerViewAlbums);
        btnAddAlbum = findViewById(R.id.btnAddAlbum);

        albums = Storage.loadAlbums(this);

        albumAdapter = new AlbumAdapter(albums, album -> {
            // Open album activity
            Intent intent = new Intent(HomeActivity.this, AlbumActivity.class);
            intent.putExtra("albumName", album.getName());
            startActivity(intent);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(albumAdapter);

        btnAddAlbum.setOnClickListener(v -> showAddAlbumDialog());
    }

    private void showAddAlbumDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_album, null);
        EditText edtAlbumName = dialogView.findViewById(R.id.edtAlbumName);

        new AlertDialog.Builder(this)
                .setTitle("Add Album")
                .setView(dialogView)
                .setPositiveButton("Add", (dialog, which) -> {
                    String albumName = edtAlbumName.getText().toString().trim();
                    if (albumName.isEmpty()) {
                        Toast.makeText(this, "Album name cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Check for duplicate
                    for (Album a : albums) {
                        if (a.getName().equalsIgnoreCase(albumName)) {
                            Toast.makeText(this, "Album already exists", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }

                    Album newAlbum = new Album(albumName);
                    albums.add(newAlbum);
                    albumAdapter.notifyItemInserted(albums.size() - 1);
                    Storage.saveAlbums(this, albums);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Storage.saveAlbums(this, albums);
    }
}
