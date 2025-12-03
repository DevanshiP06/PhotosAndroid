package com.example.photosandroid.model;

import java.io.Serializable;
import java.util.ArrayList;

public class Photo implements Serializable {
    private String uri;
    private ArrayList<Tag> tags;

    public Photo(String uri) {
        this.uri = uri;
        this.tags = new ArrayList<>();
    }

    public String getUri() {
        return uri;
    }

    public ArrayList<Tag> getTags() {
        return tags;
    }

    public void addTag(Tag tag) {
        tags.add(tag);
    }

    public void removeTag(Tag tag) {
        tags.remove(tag);
    }
}
