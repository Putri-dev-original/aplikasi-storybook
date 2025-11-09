package id.putri.storybookapps.ui;

import android.content.res.AssetFileDescriptor;
import android.graphics.drawable.Drawable;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

import id.putri.storybookapps.R;
import id.putri.storybookapps.model.DataStory;
import id.putri.storybookapps.util.Constans;

public class DetailStoryActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    TextView tvDetailJudul;
    ImageView imgCover;
    WebView webViewDetail;
    FloatingActionButton btnPlay;

    MaterialToolbar detailToolbar;

    DataStory story;
    String storyText;

    MediaPlayer mediaPlayer;
    boolean isAudioFileReady = false;
    TextToSpeech textToSpeech;
    boolean isTTSReady = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_story_detail);

        tvDetailJudul = findViewById(R.id.tvDetailJudul);
        imgCover = findViewById(R.id.imgCover);
        webViewDetail = findViewById(R.id.webViewDetail);
        btnPlay = findViewById(R.id.btnPlay);
        detailToolbar = findViewById(R.id.detailToolbar);
        story = (DataStory) getIntent().getSerializableExtra(Constans.KEY_STORY_DATA);

        if (story == null) {
            Toast.makeText(this, "Gagal memuat cerita", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        storyText = story.getTts_text();

        String storyHtml = story.getStory_text();

        tvDetailJudul.setText(story.getTitle());

        try {
            InputStream is = getAssets().open("image/" + story.getImage());
            Drawable d = Drawable.createFromStream(is, null);
            imgCover.setImageDrawable(d);
            is.close();
        } catch (IOException e) {
            e.printStackTrace();
            imgCover.setImageResource(R.mipmap.ic_launcher);
        }
        webViewDetail.getSettings().setJavaScriptEnabled(true);

        if (storyHtml == null || storyHtml.isEmpty()) {
            storyHtml = "<html><body>Cerita tidak ditemukan.</body></html>";
        }

        webViewDetail.loadDataWithBaseURL(null, storyHtml, "text/html; charset=utf-8", "UTF-8", null);

        textToSpeech = new TextToSpeech(this, this);

        if (story.getAudio().equals("GT")) {
        } else {
            setupMediaPlayer(story.getAudio());
        }

        detailToolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Cek tipe audio di dalam listener
                if (story.getAudio().equals("GT")) {
                    playTextToSpeech();
                } else {
                    playAudioFile();
                }
            }
        });
        // --- Akhir Perubahan ---
    }

    // --- Logika Text-to-Speech (GT) ---
    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int result = textToSpeech.setLanguage(new Locale("id", "ID")); // Bahasa Indonesia
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(this, "Bahasa tidak didukung!", Toast.LENGTH_SHORT).show();
            } else {
                isTTSReady = true;
            }
        } else {
            Log.e("TTS", "Initialization Failed!");
        }
    }

    private void playTextToSpeech() {
        if (!isTTSReady) {
            Toast.makeText(this, "Text-to-Speech belum siap.", Toast.LENGTH_SHORT).show();
            return;
        }
        textToSpeech.setPitch(1.0f);
        textToSpeech.setSpeechRate(1.0f);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            textToSpeech.speak(storyText, TextToSpeech.QUEUE_FLUSH, null, null);
        } else {
            textToSpeech.speak(storyText, TextToSpeech.QUEUE_FLUSH, null);
        }
    }

    private void setupMediaPlayer(String fileName) {
        mediaPlayer = new MediaPlayer();
        try {
            AssetFileDescriptor afd = getAssets().openFd("audio/" + fileName);
            mediaPlayer.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            afd.close();
            mediaPlayer.prepare();
            isAudioFileReady = true;

            mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    mediaPlayer.seekTo(0);
                }
            });

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Gagal memuat file audio", Toast.LENGTH_SHORT).show();
        }
    }

    private void playAudioFile() {
        if (isAudioFileReady) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
            } else {
                mediaPlayer.start();
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
        super.onDestroy();
    }
}
