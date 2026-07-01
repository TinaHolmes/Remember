package com.example.remember.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.remember.R;
import com.example.remember.database.DatabaseManager;
import com.example.remember.models.Record;
import com.example.remember.utils.SessionManager;
import com.example.remember.network.DeepSeekService;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import android.widget.Toast;

public class StatsFragment extends Fragment {

    // 控件声明
    private TextView tvTotalIncome, tvTotalExpense, tvBalance;
    private LinearLayout categoryContainer;

    // 数据管理类
    private DatabaseManager dbManager;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_stats, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbManager = DatabaseManager.getInstance(requireContext());
        sessionManager = SessionManager.getInstance(requireContext());

        initViews(view);
        loadAllStats();

        // ===== 去记账按钮 =====
        view.findViewById(R.id.btn_go_record).setOnClickListener(v -> {
            AddRecordFragment recordFragment = new AddRecordFragment();
            recordFragment.setOnRecordSavedListener(() -> {
                requireActivity().getSupportFragmentManager().popBackStack();
                loadAllStats();
            });
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .hide(this)
                    .add(R.id.container, recordFragment)
                    .addToBackStack(null)
                    .commit();
        });

        // ===== 详细分析按钮 =====
        view.findViewById(R.id.btn_view_detail).setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .hide(this)
                    .add(R.id.container, new RecordListFragment())
                    .addToBackStack(null)
                    .commit();
        });

        // ===== AI 控件 =====
        Button btnAI = view.findViewById(R.id.btn_ai_analysis);
        TextView tvResult = view.findViewById(R.id.tv_ai_result);
        ProgressBar progressBar = view.findViewById(R.id.progress_ai);

        // ===== AI 点击 =====
        btnAI.setOnClickListener(v -> {
            progressBar.setVisibility(View.VISIBLE);

            com.example.remember.models.User currentUser =
                    cn.bmob.v3.BmobUser.getCurrentUser(com.example.remember.models.User.class);

            if (currentUser == null) {
                progressBar.setVisibility(View.GONE);
                tvResult.setText("用户未登录");
                return;
            }

            cn.bmob.v3.BmobQuery<Record> query = new cn.bmob.v3.BmobQuery<>();
            query.addWhereEqualTo("user", currentUser);

            query.findObjects(new cn.bmob.v3.listener.FindListener<Record>() {
                @Override
                public void done(List<Record> records, cn.bmob.v3.exception.BmobException e) {
                    if (e != null) {
                        progressBar.setVisibility(View.GONE);
                        tvResult.setText("读取失败");
                        return;
                    }

                    String prompt = buildPrompt(records);

                    new DeepSeekService().analyze(prompt, new DeepSeekService.Callback() {
                        @Override
                        public void onSuccess(String result) {
                            requireActivity().runOnUiThread(() -> {
                                progressBar.setVisibility(View.GONE);
                                tvResult.setText(result);
                            });
                        }

                        @Override
                        public void onFailure(String error) {
                            requireActivity().runOnUiThread(() -> {
                                progressBar.setVisibility(View.GONE);
                                tvResult.setText("分析失败：" + error);
                            });
                        }
                    });
                }
            });
        });
    }

    private void initViews(@NonNull View view) {
        // 绑定控件ID
        tvTotalIncome = view.findViewById(R.id.tv_total_income);
        tvTotalExpense = view.findViewById(R.id.tv_total_expense);
        tvBalance = view.findViewById(R.id.tv_balance);
        categoryContainer = view.findViewById(R.id.category_container);
    }

    /**
     * 加载全部统计数据
     */
    private void loadAllStats() {
        com.example.remember.models.User currentUser = cn.bmob.v3.BmobUser.getCurrentUser(com.example.remember.models.User.class);
        if (currentUser == null) return;

        cn.bmob.v3.BmobQuery<Record> query = new cn.bmob.v3.BmobQuery<>();
        query.addWhereEqualTo("user", currentUser);

        query.findObjects(new cn.bmob.v3.listener.FindListener<Record>() {
            @Override
            public void done(List<Record> list, cn.bmob.v3.exception.BmobException e) {
                if (e == null) {
                    processStats(list);
                } else {
                    Toast.makeText(getContext(), "数据加载失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void processStats(List<Record> records) {
        double totalIncome = 0;
        double totalExpense = 0;
        Map<String, Double> categoryExpenseMap = new LinkedHashMap<>();

        for (Record record : records) {
            if ("income".equals(record.getType())) {
                totalIncome += record.getAmount();
            } else if ("expense".equals(record.getType())) {
                double amount = record.getAmount();
                totalExpense += amount;
                String category = record.getCategory();
                Double existing = categoryExpenseMap.get(category);
                if (existing != null) {
                    categoryExpenseMap.put(category, existing + amount);
                } else {
                    categoryExpenseMap.put(category, amount);
                }
            }
        }

        double balance = totalIncome - totalExpense;

        // 更新 UI
        tvTotalIncome.setText(String.format(Locale.CHINA, "¥%.2f", totalIncome));
        tvTotalExpense.setText(String.format(Locale.CHINA, "¥%.2f", totalExpense));
        tvBalance.setText(String.format(Locale.CHINA, "¥%.2f", balance));

        // 更新分类列表
        renderCategoryStats(categoryExpenseMap, totalExpense);
    }

    private void renderCategoryStats(Map<String, Double> categoryExpenseMap, double totalExpense) {
        categoryContainer.removeAllViews();
        if (categoryExpenseMap.isEmpty()) {
            TextView emptyTip = new TextView(requireContext());
            emptyTip.setText("暂无支出记录");
            emptyTip.setPadding(16, 16, 16, 16);
            categoryContainer.addView(emptyTip);
            return;
        }

        for (Map.Entry<String, Double> entry : categoryExpenseMap.entrySet()) {
            View categoryItemView = LayoutInflater.from(requireContext())
                    .inflate(R.layout.item_category_stat, categoryContainer, false);

            String categoryName = entry.getKey();
            categoryItemView.setBackgroundColor(getCategoryColor(categoryName));

            TextView tvCategoryName = categoryItemView.findViewById(R.id.tv_category_name);
            TextView tvCategoryAmount = categoryItemView.findViewById(R.id.tv_category_amount);
            TextView tvCategoryPercent = categoryItemView.findViewById(R.id.tv_category_percent);
            ProgressBar pbCategory = categoryItemView.findViewById(R.id.pb_category);

            double amount = entry.getValue();
            int percent = totalExpense > 0 ? (int) (amount / totalExpense * 100) : 0;

            tvCategoryName.setText(categoryName);
            tvCategoryAmount.setText(String.format(Locale.CHINA, "¥%.2f", amount));
            tvCategoryPercent.setText(String.format(Locale.CHINA, "%d%%", percent));
            pbCategory.setProgress(percent);

            categoryContainer.addView(categoryItemView);
        }
    }

    private int getCategoryColor(String category) {
        switch (category) {
            case "餐饮": return 0xFFFFF0E6;
            case "交通": return 0xFFE6EEF8;
            case "购物": return 0xFFF3E8F5;
            case "娱乐": return 0xFFFFF8E1;
            case "医疗": return 0xFFE8F5E9;
            case "教育": return 0xFFE3F0FB;
            case "工资": return 0xFFEAF4EA;
            case "红包": return 0xFFFFEBEE;
            case "兼职": return 0xFFE0F2F1;
            case "理财": return 0xFFFFF3E0;
            default: return 0xFFF5F5F5;
        }
    }

    private String buildPrompt(List<Record> records) {
        StringBuilder sb = new StringBuilder();
        sb.append("请分析以下用户的消费情况，并给出：\n");
        sb.append("1. 消费习惯\n");
        sb.append("2. 最大支出类别\n");
        sb.append("3. 是否存在冲动消费\n");
        sb.append("4. 给出理财建议\n\n");

        // 只取最近的50条记录进行分析
        int maxRecords = Math.min(50, records.size());
        int startIndex = Math.max(0, records.size() - maxRecords);
        for (int i = startIndex; i < records.size(); i++) {
            Record r = records.get(i);
            sb.append("类型:")
                    .append(r.getType())
                    .append(" 金额:")
                    .append(r.getAmount())
                    .append(" 分类:")
                    .append(r.getCategory())
                    .append(" 日期:")
                    .append(r.getDate())
                    .append("\n");
        }
        return sb.toString();
    }
}