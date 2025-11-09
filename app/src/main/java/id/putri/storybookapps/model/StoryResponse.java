package id.putri.storybookapps.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class StoryResponse {
    @SerializedName("Data")
    private List<DataStory> Data;

    public List<DataStory> getData() {
        return Data;
    }
}

