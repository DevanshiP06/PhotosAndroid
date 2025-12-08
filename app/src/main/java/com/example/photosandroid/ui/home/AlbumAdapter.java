package com.example.photosandroid.ui.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.photosandroid.R;
import com.example.photosandroid.model.Album;

import java.util.ArrayList;

public class AlbumAdapter extends RecyclerView.Adapter<AlbumAdapter.AlbumViewHolder> {

    public interface OnAlbumClickListener {
        void onAlbumClick(Album album);
        void onAlbumLongClick(Album album, int position);
    }

    private final ArrayList<Album> albums;
    private final OnAlbumClickListener listener;

    public AlbumAdapter(ArrayList<Album> albums, OnAlbumClickListener listener) {
        this.albums = albums;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AlbumViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_album, parent, false);
        return new AlbumViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AlbumViewHolder holder, int position) {
        Album album = albums.get(position);
        holder.txtAlbumName.setText(album.getName());

        holder.itemView.setOnClickListener(v -> listener.onAlbumClick(album));

        holder.itemView.setOnLongClickListener(v -> {
            listener.onAlbumLongClick(album, position);
            return true;
        });
    }


    @Override
    public int getItemCount() {
        return albums.size();
    }

    static class AlbumViewHolder extends RecyclerView.ViewHolder {
        TextView txtAlbumName;

        public AlbumViewHolder(@NonNull View itemView) {
            super(itemView);
            txtAlbumName = itemView.findViewById(R.id.txtAlbumName);
        }
    }
}
