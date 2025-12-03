package com.example.photosandroid.data;

import android.content.Context;

import com.example.photosandroid.model.Album;

import java.io.*;
import java.util.ArrayList;

public class Storage {
    private static final String FILE_NAME = "albums.ser";

    public static void saveAlbums(Context context, ArrayList<Album> albums) {
        try (FileOutputStream fos = context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(albums);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static ArrayList<Album> loadAlbums(Context context) {
        ArrayList<Album> albums = new ArrayList<>();
        try (FileInputStream fis = context.openFileInput(FILE_NAME);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            albums = (ArrayList<Album>) ois.readObject();
        } catch (FileNotFoundException e) {
            // first run, ignore
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return albums;
    }
}
