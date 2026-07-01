package com.example.remember.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.remember.R;

public class RecordEntryFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_record_entry, container, false);

        Button btnAddDiary = view.findViewById(R.id.btn_add_diary);
        Button btnAddRecord = view.findViewById(R.id.btn_add_record);

        // 点击写日记 → 跳转到【日记列表+搜索页面】
        btnAddDiary.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.container, new DiaryListFragment())
                    .addToBackStack(null)
                    .commit();
        });

        // 点击记账 → 原有逻辑不变
        btnAddRecord.setOnClickListener(v -> {
            AddRecordFragment recordFragment = new AddRecordFragment();
            recordFragment.setOnRecordSavedListener(() -> {
                requireActivity().getSupportFragmentManager().popBackStack();
            });

            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.container, recordFragment)
                    .addToBackStack(null)
                    .commit();
        });

        return view;
    }
}