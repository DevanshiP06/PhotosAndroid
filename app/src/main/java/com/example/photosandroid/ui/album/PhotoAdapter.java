package com.example.photosandroid.ui.album;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.photosandroid.R;
import com.example.photosandroid.model.Photo;

import java.util.ArrayList;

public class PhotoAdapter extends RecyclerView.Adapter<PhotoAdapter.PhotoViewHolder> {

    private final ArrayList<Photo> photos;
    private OnPhotoClickListener clickListener;
    private OnPhotoLongClickListener longClickListener;

    public interface OnPhotoClickListener { void onPhotoClick(int position); }
    public interface OnPhotoLongClickListener { void onPhotoLongClick(int position); }

    public void setOnPhotoClickListener(OnPhotoClickListener listener) { clickListener = listener; }
    public void setOnPhotoLongClickListener(OnPhotoLongClickListener listener) { longClickListener = listener; }

    public PhotoAdapter(ArrayList<Photo> photos) { this.photos = photos; }

    @NonNull
    @Override
    public PhotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_photo, parent, false);
        return new PhotoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PhotoViewHolder holder, int position) {
        Photo photo = photos.get(position);
        holder.imageView.setImageURI(Uri.parse(photo.getUri()));

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) clickListener.onPhotoClick(position);
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) longClickListener.onPhotoLongClick(position);
            return true;
        });
    }

    @Override
    public int getItemCount() { return photos.size(); }

    static class PhotoViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        public PhotoViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imgThumbnail);
        }
    }
}
