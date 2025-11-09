package id.putri.storybookapps.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import id.putri.storybookapps.R;
import id.putri.storybookapps.model.DataStory;
import id.putri.storybookapps.ui.DetailStoryActivity;
import id.putri.storybookapps.util.Constans;

public class TodaysStoryAdapter extends RecyclerView.Adapter<TodaysStoryAdapter.StoryViewHolder> {

    Context context;
    List<DataStory> storyList;

    public TodaysStoryAdapter(Context context, List<DataStory> storyList) {
        this.context = context;
        this.storyList = storyList;
    }

    @NonNull
    @Override
    public StoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Menggunakan layout list_story_today.xml
        View view = LayoutInflater.from(context).inflate(R.layout.list_story_today, parent, false);
        return new StoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StoryViewHolder holder, int position) {
        DataStory story = storyList.get(position);
        holder.tvStoryTitle.setText(story.getTitle());

        // PERHATIAN: Model DataStory Anda tidak memiliki 'date'
        // Anda perlu menambahkannya ke DataStory.java jika ingin menampilkannya.
        // Untuk saat ini, saya beri komentar:
        // holder.tvStoryDate.setText("10 Oct, 2023"); // Ganti dengan story.getDate()

        // Logika memuat gambar dari assets
        try {
            InputStream is = context.getAssets().open("image/" + story.getImage());
            Drawable d = Drawable.createFromStream(is, null);
            holder.imgStoryThumbnail.setImageDrawable(d);
            is.close();
        } catch (IOException e) {
            e.printStackTrace();
            // Fallback jika gagal (Anda bisa ganti dengan placeholder)
            // holder.imgStoryThumbnail.setImageResource(R.mipmap.ic_launcher);
        }

        // Click listener untuk membuka detail
        View.OnClickListener detailClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, DetailStoryActivity.class);
                intent.putExtra(Constans.KEY_STORY_DATA, story);
                context.startActivity(intent);
            }
        };

        // Terapkan listener ke seluruh item dan tombol play
        holder.itemView.setOnClickListener(detailClickListener);
        holder.btnPlay.setOnClickListener(detailClickListener);
    }

    @Override
    public int getItemCount() {
        return storyList.size();
    }

    public static class StoryViewHolder extends RecyclerView.ViewHolder {
        // ID dari list_story_today.xml
        ImageView imgStoryThumbnail;
        TextView tvStoryTitle;
        TextView tvStoryDate;
        ImageButton btnPlay;

        public StoryViewHolder(@NonNull View itemView) {
            super(itemView);
            imgStoryThumbnail = itemView.findViewById(R.id.imgStoryThumbnail);
            tvStoryTitle = itemView.findViewById(R.id.tvStoryTitle);
            tvStoryDate = itemView.findViewById(R.id.tvStoryDate);
            btnPlay = itemView.findViewById(R.id.btnPlay);
        }
    }
}