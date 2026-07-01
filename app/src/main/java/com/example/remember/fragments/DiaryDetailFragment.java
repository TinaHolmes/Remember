package com.example.remember.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.remember.R;
import com.example.remember.database.DatabaseManager;
import com.example.remember.models.Diary;

public class DiaryDetailFragment extends Fragment {

    private TextView tvTitle, tvDate, tvContent, tvWeather, tvMood;
    private Button btnEdit, btnDelete, btnClose;

    private Diary diary;
    private DatabaseManager dbManager;

    private OnDiaryDeletedListener deleteListener;
    private OnDiaryEditedListener editListener;

    public interface OnDiaryDeletedListener {
        void onDiaryDeleted();
    }

    public interface OnDiaryEditedListener {
        void onDiaryEdited();
    }

    public static DiaryDetailFragment newInstance(Diary diary) {
        DiaryDetailFragment fragment = new DiaryDetailFragment();
        Bundle args = new Bundle();
        args.putSerializable("diary", diary);
        fragment.setArguments(args);
        return fragment;
    }

    public void setOnDiaryDeletedListener(OnDiaryDeletedListener listener) {
        this.deleteListener = listener;
    }

    public void setOnDiaryEditedListener(OnDiaryEditedListener listener) {
        this.editListener = listener;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            diary = (Diary) getArguments().getSerializable("diary");
        }
        dbManager = DatabaseManager.getInstance(requireContext());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_diary_detail, container, false);
        initViews(view);
        displayDiary();
        setupListeners();
        return view;
    }

    private void initViews(View view) {
        tvTitle = view.findViewById(R.id.tv_title);
        tvDate = view.findViewById(R.id.tv_date);
        tvContent = view.findViewById(R.id.tv_content);
        tvWeather = view.findViewById(R.id.tv_weather);
        tvMood = view.findViewById(R.id.tv_mood);
        btnEdit = view.findViewById(R.id.btn_edit);
        btnDelete = view.findViewById(R.id.btn_delete);
        btnClose = view.findViewById(R.id.btn_close);
    }

    private void displayDiary() {
        if (diary != null) {
            tvTitle.setText(diary.getTitle());

            // 美化日期格式
            String rawDate = diary.getDate();
            String formattedDate = formatDate(rawDate);
            tvDate.setText(formattedDate);

            tvContent.setText(diary.getContent());

            // 美化天气显示（添加emoji）
            tvWeather.setText(getWeatherEmoji(diary.getWeather()) + " " + diary.getWeather());

            // 美化心情显示（添加emoji）
            tvMood.setText(getMoodEmoji(diary.getMood()) + " " + diary.getMood());
        }
    }

    /**
     * 格式化日期：2024-01-15 -> 2024年01月15日
     */
    private String formatDate(String date) {
        if (date == null || date.isEmpty()) return "日期未知";
        try {
            String[] parts = date.split("-");
            if (parts.length == 3) {
                return parts[0] + "年" + parts[1] + "月" + parts[2] + "日";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return date;
    }

    /**
     * 获取天气对应的emoji
     */
    private String getWeatherEmoji(String weather) {
        if (weather == null) return "🌤️";
        if (weather.contains("晴")) return "☀️";
        if (weather.contains("多云")) return "⛅";
        if (weather.contains("阴")) return "☁️";
        if (weather.contains("雨")) return "🌧️";
        if (weather.contains("雪")) return "❄️";
        if (weather.contains("雾")) return "🌫️";
        return "🌤️";
    }

    /**
     * 获取心情对应的emoji
     */
    private String getMoodEmoji(String mood) {
        if (mood == null) return "😊";
        if (mood.contains("开心") || mood.contains("高兴")) return "😊";
        if (mood.contains("悲伤") || mood.contains("难过")) return "😢";
        if (mood.contains("愤怒") || mood.contains("生气")) return "😠";
        if (mood.contains("平静")) return "😌";
        if (mood.contains("兴奋")) return "🤩";
        if (mood.contains("疲惫")) return "😴";
        if (mood.contains("紧张")) return "😰";
        return "😊";
    }

    private void setupListeners() {
        btnEdit.setOnClickListener(v -> {
            AddDiaryFragment editFragment = AddDiaryFragment.newInstance(diary);
            editFragment.setOnDiarySavedListener(() -> {
                if (editListener != null) {
                    editListener.onDiaryEdited();
                }
                getParentFragmentManager().popBackStack();
            });
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.container, editFragment)
                    .addToBackStack(null)
                    .commit();
        });

        btnDelete.setOnClickListener(v -> {
            if (diary == null) return;

            new AlertDialog.Builder(requireContext())
                    .setTitle("确认删除")
                    .setMessage("确定要删除这篇日记吗？")
                    .setPositiveButton("删除", (dialog, which) -> {
                        diary.delete(new cn.bmob.v3.listener.UpdateListener() {
                            @Override
                            public void done(cn.bmob.v3.exception.BmobException e) {
                                if (e == null) {
                                    dbManager.deleteDiary(diary.getId());
                                    Toast.makeText(requireContext(), "删除成功", Toast.LENGTH_SHORT).show();
                                    if (deleteListener != null) {
                                        deleteListener.onDiaryDeleted();
                                    }
                                    getParentFragmentManager().popBackStack();
                                } else {
                                    Toast.makeText(requireContext(), "删除失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });

        btnClose.setOnClickListener(v -> {
            getParentFragmentManager().popBackStack();
        });
    }
}