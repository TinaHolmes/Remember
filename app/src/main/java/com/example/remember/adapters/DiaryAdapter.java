package com.example.remember.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.remember.R;
import com.example.remember.models.Diary;
import java.util.List;

public class DiaryAdapter extends RecyclerView.Adapter<DiaryAdapter.ViewHolder> {

    private Context context;
    private List<Diary> diaries;
    private OnItemClickListener clickListener;

    public interface OnItemClickListener {
        void onClick(Diary diary);
    }

    public DiaryAdapter(Context context, List<Diary> diaries, OnItemClickListener clickListener) {
        this.context = context;
        this.diaries = diaries;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_diary, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Diary diary = diaries.get(position);

        holder.tvTitle.setText(diary.getTitle());
        holder.tvDate.setText(diary.getDate());
        holder.tvPreview.setText(diary.getContent().length() > 50 ?
                diary.getContent().substring(0, 50) + "..." : diary.getContent());
        holder.tvWeather.setText(diary.getWeather());
        holder.tvMood.setText(diary.getMood());

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) clickListener.onClick(diary);
        });
    }

    @Override
    public int getItemCount() {
        return diaries.size();
    }

    public void updateData(List<Diary> newDiaries) {
        this.diaries = newDiaries;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDate, tvPreview, tvWeather, tvMood;

        ViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvPreview = itemView.findViewById(R.id.tv_preview);
            tvWeather = itemView.findViewById(R.id.tv_weather);
            tvMood = itemView.findViewById(R.id.tv_mood);
        }
    }
}