package com.example.photosandroid.ui.search;

import android.os.Bundle;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.photosandroid.R;
import com.example.photosandroid.data.Storage;
import com.example.photosandroid.model.Album;
import com.example.photosandroid.model.Photo;
import com.example.photosandroid.model.Tag;
import java.util.ArrayList;
import java.util.HashSet;

public class SearchActivity extends AppCompatActivity {

    private Spinner spinnerTagType;
    private AutoCompleteTextView autoCompleteTagValue;
    private RadioGroup radioGroupLogic;
    private Button btnSearch;
    private RecyclerView recyclerSearchResults;

    private ArrayList<Album> albums;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        spinnerTagType = findViewById(R.id.spinnerTagType);
        autoCompleteTagValue = findViewById(R.id.autoCompleteTagValue);
        radioGroupLogic = findViewById(R.id.radioGroupLogic);
        btnSearch = findViewById(R.id.btnSearch);
        recyclerSearchResults = findViewById(R.id.recyclerSearchResults);

        recyclerSearchResults.setLayoutManager(new GridLayoutManager(this, 3));

        // Load all albums
        albums = Storage.loadAlbums(this);

        // Setup tag type spinner
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new String[]{"person", "location"}
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTagType.setAdapter(spinnerAdapter);

        // Setup auto-complete suggestions dynamically
        autoCompleteTagValue.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(String text) {
                updateAutoCompleteSuggestions(text);
            }
        });

        // Search button
        btnSearch.setOnClickListener(v -> performSearch());
    }

    private void updateAutoCompleteSuggestions(String query) {
        if (query.isEmpty()) return;

        HashSet<String> suggestions = new HashSet<>();
        String selectedType = spinnerTagType.getSelectedItem().toString();

        for (Album album : albums) {
            for (Photo photo : album.getPhotos()) {
                for (Tag tag : photo.getTags()) {
                    if (tag.getType().equalsIgnoreCase(selectedType) &&
                            tag.getValue().toLowerCase().startsWith(query.toLowerCase())) {
                        suggestions.add(tag.getValue());
                    }
                }
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                new ArrayList<>(suggestions)
        );
        autoCompleteTagValue.setAdapter(adapter);
        autoCompleteTagValue.showDropDown();
    }

    private void performSearch() {
        String searchType = spinnerTagType.getSelectedItem().toString();
        String searchValue = autoCompleteTagValue.getText().toString().trim();
        if (searchValue.isEmpty()) {
            Toast.makeText(this, "Enter a tag value", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isConjunction = radioGroupLogic.getCheckedRadioButtonId() == R.id.radioConjunction;

        ArrayList<Photo> results = new ArrayList<>();

        for (Album album : albums) {
            for (Photo photo : album.getPhotos()) {
                boolean match = false;

                if (isConjunction) {
                    // AND: must match all selected tags — here only one tag input, so just match
                    match = photoHasTag(photo, searchType, searchValue);
                } else {
                    // OR: match if any tag matches
                    match = photoHasTag(photo, searchType, searchValue);
                }

                if (match) {
                    results.add(photo);
                }
            }
        }

        if (results.isEmpty()) {
            Toast.makeText(this, "No photos found", Toast.LENGTH_SHORT).show();
        }

        recyclerSearchResults.setAdapter(new SearchResultsAdapter(this, results));
    }

    private boolean photoHasTag(Photo photo, String type, String value) {
        for (Tag tag : photo.getTags()) {
            if (tag.getType().equalsIgnoreCase(type) &&
                    tag.getValue().toLowerCase().startsWith(value.toLowerCase())) {
                return true;
            }
        }
        return false;
    }
}
