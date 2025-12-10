package com.example.photosandroid.data;

import android.content.Context;
import com.example.photosandroid.model.Album;
import java.io.*;
import java.util.ArrayList;

public class Storage {
    private static final String FILE_NAME = "albums.dat";
    private static ArrayList<Album> albumsCache = null;

    public static ArrayList<Album> loadAlbums(Context context) {
        if (albumsCache != null) return albumsCache;

        albumsCache = new ArrayList<>();
        try {
            FileInputStream fis = context.openFileInput(FILE_NAME);
            ObjectInputStream ois = new ObjectInputStream(fis);
            albumsCache = (ArrayList<Album>) ois.readObject();
            ois.close();
            fis.close();
        } catch (FileNotFoundException e) {
            // no saved albums yet
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return albumsCache;
    }

    public static void saveAlbums(Context context, ArrayList<Album> albums) {
        albumsCache = albums; // always update cache
        try {
            FileOutputStream fos = context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE);
            ObjectOutputStream oos = new ObjectOutputStream(fos);
            oos.writeObject(albums);
            oos.close();
            fos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
