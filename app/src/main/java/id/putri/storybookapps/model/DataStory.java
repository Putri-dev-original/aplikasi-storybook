package id.putri.storybookapps.model;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;


public class DataStory implements Serializable {
    @SerializedName("title")
    private String title;
    @SerializedName("story_text")
    private String story_text;
    @SerializedName("tts_text")
    private String tts_text;
    @SerializedName("audio")
    private String audio;
    @SerializedName("image")
    private String image;

    public String getTitle() {
        return title;
    }
    public String getStory_text() { // Mengembalikan HTML
        return story_text;
    }
    public String getTts_text() { // Getter baru untuk TTS
        return tts_text;
    }
    public String getAudio() {
        return audio;
    }
    public String getImage() {
        return image;
    }
}
