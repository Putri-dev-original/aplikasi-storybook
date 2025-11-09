package id.putri.storybookapps.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import id.putri.storybookapps.R;
// --- IMPORT BARU ---
import id.putri.storybookapps.adapter.PastStoriesAdapter;
import id.putri.storybookapps.adapter.TodaysStoryAdapter;
// --- StoryAdapter lama tidak dipakai di sini ---
import id.putri.storybookapps.model.DataStory;
import id.putri.storybookapps.model.StoryResponse;

public class StoryListActivity extends AppCompatActivity {

    Toolbar toolbar;

    // --- DIUBAH ---
    // Menggunakan dua RecyclerView dan dua Adapter
    RecyclerView rvTodaysStory;
    RecyclerView rvPastStories;
    TodaysStoryAdapter todaysStoryAdapter;
    PastStoriesAdapter pastStoriesAdapter;
    ImageView imgMenuIcon;

    List<DataStory> storyList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_story);

        toolbar = findViewById(R.id.materialToolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        imgMenuIcon = findViewById(R.id.imgMenuIcon);

        imgMenuIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        rvTodaysStory = findViewById(R.id.rvTodaysStory);
        rvPastStories = findViewById(R.id.rvPastStories);
        rvTodaysStory.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvPastStories.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));

        loadJsonData();

        List<DataStory> todaysStories = new ArrayList<>();
        List<DataStory> pastStories = new ArrayList<>();

        if (storyList != null && !storyList.isEmpty()) {
            todaysStories.add(storyList.get(0));

            if (storyList.size() > 1) {
                pastStories.addAll(storyList.subList(1, storyList.size()));
            }
        }

        todaysStoryAdapter = new TodaysStoryAdapter(this, todaysStories);
        rvTodaysStory.setAdapter(todaysStoryAdapter);

        pastStoriesAdapter = new PastStoriesAdapter(this, pastStories);
        rvPastStories.setAdapter(pastStoriesAdapter);
    }

    private void loadJsonData() {
        String json = null;
        try {
            InputStream is = getAssets().open("Story.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            ex.printStackTrace();
        }

        if (json != null) {
            Gson gson = new Gson();
            Type type = new TypeToken<StoryResponse>() {}.getType();
            StoryResponse response = gson.fromJson(json, type);
            if (response != null && response.getData() != null) {
                storyList.clear();
                storyList.addAll(response.getData());
            }
        }
    }
}