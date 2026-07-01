package com.example.remember.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.remember.R;
import com.example.remember.adapters.DiaryAdapter;
import com.example.remember.models.Diary;
import com.example.remember.models.User;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.bmob.v3.BmobQuery;
import cn.bmob.v3.BmobUser;
import cn.bmob.v3.exception.BmobException;
import cn.bmob.v3.listener.FindListener;

public class DiaryFragment extends Fragment {

    private RecyclerView recyclerView;
    private FloatingActionButton btnAddDiary;
    private DiaryAdapter adapter;
    private List<Diary> allDiaryList = new ArrayList<>();  // ✅ 保持引用
    private List<Diary> displayList = new ArrayList<>();   // ✅ 保持引用

    // 统计相关控件
    private TextView btnTotal, btnYear, btnMonth;
    private LinearLayout statContainer;
    private TextView tvStatResult;

    private int currentStatType = 0;
    private String selectedYear = null;
    private String selectedMonth = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_diary, container, false);

        initViews(view);
        setupRecyclerView();  // ✅ 只初始化一次
        setupClickListeners();
        loadData();

        return view;
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recycler_view);
        btnAddDiary = view.findViewById(R.id.btn_add_diary);
        btnTotal = view.findViewById(R.id.btn_total);
        btnYear = view.findViewById(R.id.btn_year);
        btnMonth = view.findViewById(R.id.btn_month);
        statContainer = view.findViewById(R.id.stat_container);
        tvStatResult = view.findViewById(R.id.tv_stat_result);
        statContainer.setVisibility(View.VISIBLE);
    }

    /**
     * ✅ 关键：只初始化一次 RecyclerView 和 Adapter（参考第一个代码）
     */
    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        // 创建 adapter 时传入 displayList
        adapter = new DiaryAdapter(requireContext(), displayList, diary -> {
            DiaryDetailFragment detailFragment = DiaryDetailFragment.newInstance(diary);
            // ✅ 关键：设置监听器，操作完成后重新加载数据
            detailFragment.setOnDiaryDeletedListener(() -> {
                loadData();  // 删除后重新加载
            });
            detailFragment.setOnDiaryEditedListener(() -> {
                loadData();  // 编辑后重新加载
            });
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.container, detailFragment)
                    .addToBackStack(null)
                    .commit();
        });
        recyclerView.setAdapter(adapter);
    }

    private void setupClickListeners() {
        btnAddDiary.setOnClickListener(v -> {
            AddDiaryFragment addFragment = new AddDiaryFragment();
            // ✅ 关键：设置监听器，添加完成后重新加载数据
            addFragment.setOnDiarySavedListener(() -> {
                loadData();  // 添加后重新加载
            });
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.container, addFragment)
                    .addToBackStack(null)
                    .commit();
        });

        btnTotal.setOnClickListener(v -> {
            updateButtonStyle(0);
            currentStatType = 0;
            selectedYear = null;
            selectedMonth = null;
            showTotalStat();
            filterDiariesByTime(null, null);
        });

        btnYear.setOnClickListener(v -> {
            updateButtonStyle(1);
            currentStatType = 1;
            showYearStatDialog();
        });

        btnMonth.setOnClickListener(v -> {
            updateButtonStyle(2);
            currentStatType = 2;
            showMonthStatDialog();
        });
    }

    private void updateButtonStyle(int type) {
        btnTotal.setBackgroundResource(R.drawable.stat_button_normal);
        btnTotal.setTextColor(getResources().getColor(android.R.color.black));
        btnYear.setBackgroundResource(R.drawable.stat_button_normal);
        btnYear.setTextColor(getResources().getColor(android.R.color.black));
        btnMonth.setBackgroundResource(R.drawable.stat_button_normal);
        btnMonth.setTextColor(getResources().getColor(android.R.color.black));

        TextView selectedBtn = null;
        switch (type) {
            case 0:
                selectedBtn = btnTotal;
                break;
            case 1:
                selectedBtn = btnYear;
                break;
            case 2:
                selectedBtn = btnMonth;
                break;
        }
        if (selectedBtn != null) {
            selectedBtn.setBackgroundResource(R.drawable.stat_button_selected);
            selectedBtn.setTextColor(getResources().getColor(android.R.color.white));
        }
    }

    /**
     * ✅ 关键：加载数据的方法（参考第一个代码的成功模式）
     */
    private void loadData() {
        User currentUser = BmobUser.getCurrentUser(User.class);
        if (currentUser == null) {
            Toast.makeText(requireContext(), "请先登录", Toast.LENGTH_SHORT).show();
            return;
        }

        BmobQuery<Diary> query = new BmobQuery<>();
        query.addWhereEqualTo("user", currentUser);
        query.order("-date");
        query.findObjects(new FindListener<Diary>() {
            @Override
            public void done(List<Diary> list, BmobException e) {
                if (e == null && isAdded() && getActivity() != null) {
                    // ✅ 关键：保持引用不变，只更新内容
                    allDiaryList.clear();
                    if (list != null) {
                        allDiaryList.addAll(list);
                    }

                    // ✅ 在主线程更新 UI
                    getActivity().runOnUiThread(() -> {
                        // 刷新统计显示
                        if (currentStatType == 0) {
                            showTotalStat();
                            filterDiariesByTime(null, null);
                        } else if (currentStatType == 1 && selectedYear != null) {
                            int count = getYearStatistics().getOrDefault(selectedYear, 0);
                            tvStatResult.setText("📅 " + selectedYear + "年\n📝 共 " + count + " 篇日记");
                            filterDiariesByTime(selectedYear, null);
                        } else if (currentStatType == 2 && selectedYear != null && selectedMonth != null) {
                            int count = getMonthStatistics().getOrDefault(selectedYear + "-" + selectedMonth, 0);
                            tvStatResult.setText("📅 " + selectedYear + "年" + selectedMonth + "月\n📝 共 " + count + " 篇日记");
                            filterDiariesByTime(selectedYear, selectedMonth);
                        } else {
                            showTotalStat();
                            filterDiariesByTime(null, null);
                        }
                    });

                } else if (e != null && isAdded()) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(requireContext(), "加载失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
                }
            }
        });
    }

    private void showTotalStat() {
        statContainer.setVisibility(View.VISIBLE);
        int totalCount = allDiaryList.size();

        StringBuilder statText = new StringBuilder();
        statText.append("📝 总计：").append(totalCount).append(" 篇日记\n\n");

        if (totalCount > 0) {
            String earliestDate = getEarliestDate();
            String latestDate = getLatestDate();
            statText.append("📅 时间跨度：").append(earliestDate).append(" 至 ").append(latestDate).append("\n");
            statText.append("💪 继续坚持记录生活，让美好永存！");
        } else {
            statText.append("✨ 还没有日记，点击右下角按钮开始记录吧！");
        }

        tvStatResult.setText(statText.toString());
    }

    private void showYearStatDialog() {
        Map<String, Integer> yearCount = getYearStatistics();
        if (yearCount.isEmpty()) {
            Toast.makeText(requireContext(), "暂无日记数据", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] years = yearCount.keySet().toArray(new String[0]);
        String[] displayItems = new String[years.length];
        for (int i = 0; i < years.length; i++) {
            displayItems[i] = years[i] + "年 (" + yearCount.get(years[i]) + "篇)";
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("选择年份")
                .setItems(displayItems, (dialog, which) -> {
                    selectedYear = years[which];
                    selectedMonth = null;
                    currentStatType = 1;
                    updateButtonStyle(1);
                    int count = yearCount.get(selectedYear);
                    statContainer.setVisibility(View.VISIBLE);
                    tvStatResult.setText("📅 " + selectedYear + "年\n📝 共 " + count + " 篇日记");
                    filterDiariesByTime(selectedYear, null);
                })
                .show();
    }

    private void showMonthStatDialog() {
        Map<String, Integer> monthCount = getMonthStatistics();
        if (monthCount.isEmpty()) {
            Toast.makeText(requireContext(), "暂无日记数据", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] months = monthCount.keySet().toArray(new String[0]);
        String[] displayItems = new String[months.length];
        for (int i = 0; i < months.length; i++) {
            String[] parts = months[i].split("-");
            displayItems[i] = parts[0] + "年" + parts[1] + "月 (" + monthCount.get(months[i]) + "篇)";
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("选择月份")
                .setItems(displayItems, (dialog, which) -> {
                    String selected = months[which];
                    String[] parts = selected.split("-");
                    selectedYear = parts[0];
                    selectedMonth = parts[1];
                    currentStatType = 2;
                    updateButtonStyle(2);
                    int count = monthCount.get(selected);
                    statContainer.setVisibility(View.VISIBLE);
                    tvStatResult.setText("📅 " + selectedYear + "年" + selectedMonth + "月\n📝 共 " + count + " 篇日记");
                    filterDiariesByTime(selectedYear, selectedMonth);
                })
                .show();
    }

    private Map<String, Integer> getYearStatistics() {
        Map<String, Integer> yearMap = new HashMap<>();
        for (Diary diary : allDiaryList) {
            String date = diary.getDate();
            if (date != null && date.length() >= 4) {
                String year = date.substring(0, 4);
                yearMap.put(year, yearMap.getOrDefault(year, 0) + 1);
            }
        }
        return yearMap;
    }

    private Map<String, Integer> getMonthStatistics() {
        Map<String, Integer> monthMap = new HashMap<>();
        for (Diary diary : allDiaryList) {
            String date = diary.getDate();
            if (date != null && date.length() >= 7) {
                String month = date.substring(0, 7);
                monthMap.put(month, monthMap.getOrDefault(month, 0) + 1);
            }
        }
        return monthMap;
    }

    private String getEarliestDate() {
        if (allDiaryList.isEmpty()) return "";
        String earliest = allDiaryList.get(0).getDate();
        for (Diary diary : allDiaryList) {
            if (diary.getDate() != null && diary.getDate().compareTo(earliest) < 0) {
                earliest = diary.getDate();
            }
        }
        return earliest;
    }

    private String getLatestDate() {
        if (allDiaryList.isEmpty()) return "";
        String latest = allDiaryList.get(0).getDate();
        for (Diary diary : allDiaryList) {
            if (diary.getDate() != null && diary.getDate().compareTo(latest) > 0) {
                latest = diary.getDate();
            }
        }
        return latest;
    }

    /**
     * ✅ 关键：筛选并更新列表显示
     */
    private void filterDiariesByTime(String year, String month) {
        displayList.clear();

        for (Diary diary : allDiaryList) {
            String date = diary.getDate();
            if (date == null) continue;

            boolean shouldAdd = false;
            if (year == null && month == null) {
                shouldAdd = true;
            } else if (month != null) {
                if (date.startsWith(year + "-" + month)) {
                    shouldAdd = true;
                }
            } else if (year != null) {
                if (date.startsWith(year)) {
                    shouldAdd = true;
                }
            }

            if (shouldAdd) {
                displayList.add(diary);
            }
        }

        // ✅ 关键：通知 adapter 数据已更新
        adapter.updateData(displayList);

        if (displayList.isEmpty() && (year != null || month != null)) {
            Toast.makeText(requireContext(), "该时间段没有日记", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * ✅ 关键：onResume 中重新加载数据（参考第一个代码）
     */
    @Override
    public void onResume() {
        super.onResume();
        loadData();  // 每次返回都重新加载
    }
}