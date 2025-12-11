package com.example.photosandroid.ui.search;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.photosandroid.R;
import com.example.photosandroid.model.Photo;
import com.example.photosandroid.ui.album.PhotoViewerActivity;

import java.util.ArrayList;

public class SearchResultsAdapter extends RecyclerView.Adapter<SearchResultsAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<Photo> photos;

    public SearchResultsAdapter(Context context, ArrayList<Photo> photos) {
        this.context = context;
        this.photos = photos;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_photo_thumbnail, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Photo photo = photos.get(position);
        holder.imageView.setImageURI(Uri.parse(photo.getUri()));

        holder.itemView.setOnClickListener(v -> {
            // Open PhotoViewerActivity
            Intent intent = new Intent(context, PhotoViewerActivity.class);
            intent.putExtra("photoIndex", 0); // dummy, you can improve later
            intent.putExtra("albumName", ""); // since search is cross-album, optional
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return photos.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imgThumbnail);
        }
    }
}
