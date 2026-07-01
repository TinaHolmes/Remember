package com.example.remember.fragments;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.remember.R;
import com.example.remember.models.Diary;
import com.example.remember.models.Record;
import com.example.remember.models.User;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import cn.bmob.v3.BmobQuery;
import cn.bmob.v3.BmobUser;
import cn.bmob.v3.exception.BmobException;
import cn.bmob.v3.listener.FindListener;

public class StatsFragment2 extends Fragment {

    private TextView tvDiaryCount, tvRecordCount;
    private TextView tvTotalIncome, tvTotalExpense, tvBalance;
    private TextView tvCurrentFilter;
    private Button btnDayMode, btnMonthMode, btnSelectDate;

    private String currentDateFilter = null;
    private int currentMode = 1; // 1:日模式 2:月模式

    // 存储所有数据
    private List<Record> allRecords = new ArrayList<>();
    private List<Diary> allDiaries = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_stats2, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupListeners();
        loadAllData();
    }

    private void initViews(View view) {
        tvDiaryCount = view.findViewById(R.id.tv_diary_count);
        tvRecordCount = view.findViewById(R.id.tv_record_count);
        tvTotalIncome = view.findViewById(R.id.tv_total_income);
        tvTotalExpense = view.findViewById(R.id.tv_total_expense);
        tvBalance = view.findViewById(R.id.tv_balance);
        tvCurrentFilter = view.findViewById(R.id.tv_current_filter);
        btnDayMode = view.findViewById(R.id.btn_date_mode_day);
        btnMonthMode = view.findViewById(R.id.btn_date_mode_month);
        btnSelectDate = view.findViewById(R.id.btn_select_date);
    }

    private void setupListeners() {
        btnDayMode.setOnClickListener(v -> {
            currentMode = 1;
            showDatePicker(true);
        });

        btnMonthMode.setOnClickListener(v -> {
            currentMode = 2;
            showDatePicker(false);
        });

        btnSelectDate.setOnClickListener(v -> {
            if (currentMode == 1) showDatePicker(true);
            else if (currentMode == 2) showDatePicker(false);
            else {
                currentMode = 1;
                showDatePicker(true);
            }
        });
    }

    private void showDatePicker(boolean isDayMode) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        if (isDayMode) {
            DatePickerDialog datePicker = new DatePickerDialog(requireContext(),
                    (view, year1, month1, dayOfMonth) -> {
                        String selectedDate = String.format(Locale.CHINA, "%d-%02d-%02d",
                                year1, month1 + 1, dayOfMonth);
                        currentDateFilter = selectedDate;
                        tvCurrentFilter.setText("📅 日期：" + selectedDate);
                        filterAndDisplay();
                    }, year, month, day);
            datePicker.show();
        } else {
            DatePickerDialog monthPicker = new DatePickerDialog(requireContext(),
                    (view, year1, month1, dayOfMonth) -> {
                        String selectedMonth = String.format(Locale.CHINA, "%d-%02d",
                                year1, month1 + 1);
                        currentDateFilter = selectedMonth;
                        tvCurrentFilter.setText("📆 月份：" + selectedMonth);
                        filterAndDisplay();
                    }, year, month, day);
            monthPicker.show();
        }
    }

    private void loadAllData() {
        User currentUser = BmobUser.getCurrentUser(User.class);
        if (currentUser == null) {
            Toast.makeText(requireContext(), "请先登录", Toast.LENGTH_SHORT).show();
            return;
        }

        tvDiaryCount.setText("...");
        tvRecordCount.setText("...");
        tvTotalIncome.setText("...");
        tvTotalExpense.setText("...");
        tvBalance.setText("...");

        // 加载日记
        BmobQuery<Diary> diaryQuery = new BmobQuery<>();
        diaryQuery.addWhereEqualTo("user", currentUser);
        diaryQuery.findObjects(new FindListener<Diary>() {
            @Override
            public void done(List<Diary> list, BmobException e) {
                if (e == null && list != null) {
                    allDiaries.clear();
                    allDiaries.addAll(list);
                }
                filterAndDisplay();
            }
        });

        // 加载记账
        BmobQuery<Record> recordQuery = new BmobQuery<>();
        recordQuery.addWhereEqualTo("user", currentUser);
        recordQuery.findObjects(new FindListener<Record>() {
            @Override
            public void done(List<Record> list, BmobException e) {
                if (e == null && list != null) {
                    allRecords.clear();
                    allRecords.addAll(list);
                }
                filterAndDisplay();
            }
        });
    }

    private void filterAndDisplay() {
        if (getActivity() == null) return;

        // 筛选日记
        int diaryCount = 0;
        for (Diary diary : allDiaries) {
            if (matchesFilter(diary.getDate())) {
                diaryCount++;
            }
        }

        // 筛选记账
        double totalIncome = 0;
        double totalExpense = 0;
        int recordCount = 0;

        for (Record record : allRecords) {
            if (matchesFilter(record.getDate())) {
                Double amount = record.getAmount();
                if (amount != null) {
                    recordCount++;
                    if ("income".equals(record.getType())) {
                        totalIncome += amount;
                    } else if ("expense".equals(record.getType())) {
                        totalExpense += amount;
                    }
                }
            }
        }

        final int finalDiaryCount = diaryCount;
        final int finalRecordCount = recordCount;
        final double finalIncome = totalIncome;
        final double finalExpense = totalExpense;

        getActivity().runOnUiThread(() -> {
            tvDiaryCount.setText(String.valueOf(finalDiaryCount));
            tvRecordCount.setText(String.valueOf(finalRecordCount));
            tvTotalIncome.setText(String.format(Locale.CHINA, "%.2f", finalIncome));
            tvTotalExpense.setText(String.format(Locale.CHINA, "%.2f", finalExpense));
            tvBalance.setText(String.format(Locale.CHINA, "%.2f", finalIncome - finalExpense));
        });
    }

    private boolean matchesFilter(String dateStr) {
        if (currentDateFilter == null) {
            return true; // 没有筛选条件，显示全部
        }

        if (dateStr == null || dateStr.isEmpty()) {
            return false;
        }

        if (currentMode == 1) {
            // 日模式：比较日期部分（前10个字符）
            String datePart = dateStr.length() >= 10 ? dateStr.substring(0, 10) : dateStr;
            return datePart.equals(currentDateFilter);
        } else {
            // 月模式：比较年月部分（前7个字符）
            String monthPart = dateStr.length() >= 7 ? dateStr.substring(0, 7) : dateStr;
            return monthPart.equals(currentDateFilter);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAllData();
    }
}