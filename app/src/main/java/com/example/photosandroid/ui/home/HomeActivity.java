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
    private Button btnAddAlbum, btnSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        recyclerView = findViewById(R.id.recyclerViewAlbums);
        btnAddAlbum = findViewById(R.id.btnAddAlbum);
        btnSearch = findViewById(R.id.btnSearch);

        albums = Storage.loadAlbums(this);

        albumAdapter = new AlbumAdapter(albums, new AlbumAdapter.OnAlbumClickListener() {
            @Override
            public void onAlbumClick(Album album) {
                Intent intent = new Intent(HomeActivity.this, AlbumActivity.class);
                intent.putExtra("albumName", album.getName());
                startActivity(intent);
            }

            @Override
            public void onAlbumLongClick(Album album, int position) {
                showAlbumOptionsDialog(album, position);
            }
        });


        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(albumAdapter);

        btnAddAlbum.setOnClickListener(v -> showAddAlbumDialog());

        btnSearch.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, com.example.photosandroid.ui.search.SearchActivity.class);
            startActivity(intent);
        });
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

    private void showAlbumOptionsDialog(Album album, int position) {
        String[] options = {"Rename", "Delete"};
        new AlertDialog.Builder(this)
                .setTitle(album.getName())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showRenameAlbumDialog(album, position);
                    } else if (which == 1) {
                        confirmDeleteAlbum(album, position);
                    }
                })
                .show();
    }

    private void showRenameAlbumDialog(Album album, int position) {
        EditText edt = new EditText(this);
        edt.setText(album.getName());

        new AlertDialog.Builder(this)
                .setTitle("Rename Album")
                .setView(edt)
                .setPositiveButton("Rename", (dialog, which) -> {
                    String newName = edt.getText().toString().trim();
                    if (newName.isEmpty()) {
                        Toast.makeText(this, "Album name cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    // Check duplicate
                    for (Album a : albums) {
                        if (a != album && a.getName().equalsIgnoreCase(newName)) {
                            Toast.makeText(this, "Album already exists", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                    album.setName(newName);
                    //albumAdapter.notifyItemChanged(position);
                    albumAdapter.notifyDataSetChanged();
                    Storage.saveAlbums(this, albums);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDeleteAlbum(Album album, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Album")
                .setMessage("Are you sure you want to delete " + album.getName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    albums.remove(position);
                    albumAdapter.notifyItemRemoved(position);
                    Storage.saveAlbums(this, albums);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // No need to clear and reload; just notify adapter
        albumAdapter.notifyDataSetChanged();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Storage.saveAlbums(this, albums);
    }

}
