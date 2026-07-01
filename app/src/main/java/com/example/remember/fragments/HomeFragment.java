package com.example.remember.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.remember.R;
import com.example.remember.adapters.RecordAdapter;
import com.example.remember.database.DatabaseManager;
import com.example.remember.models.Record;
import com.example.remember.utils.SessionManager;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private TextView tvTotalIncome;
    private TextView tvTotalExpense;
    private TextView tvBalance;
    private RecyclerView recyclerView;
    private Button btnAddRecord;
    private DatabaseManager dbManager;
    private SessionManager sessionManager;
    private RecordAdapter adapter;
    private List<Record> recordList;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        dbManager = DatabaseManager.getInstance(getContext());
        sessionManager = SessionManager.getInstance(requireContext());

        initViews(view);
        setupRecyclerView();
        setupClickListeners();
        loadData();


        TextView btnViewDetail = view.findViewById(R.id.btn_view_detail);
        btnViewDetail.setOnClickListener(v -> {
            RecordListFragment fragment = new RecordListFragment();
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.container, fragment) // 用你activity_main.xml里的容器ID
                    .addToBackStack(null)
                    .commit();
        });

        return view;
    }

    private void initViews(View view) {
        tvTotalIncome = view.findViewById(R.id.tv_total_income);
        tvTotalExpense = view.findViewById(R.id.tv_total_expense);
        tvBalance = view.findViewById(R.id.tv_balance);
        //TextView tvCurrentDate = view.findViewById(R.id.tv_current_date);
        recyclerView = view.findViewById(R.id.recycler_view);
        btnAddRecord = view.findViewById(R.id.btn_add_record);

        // 显示当前日期
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日", Locale.CHINA);
        //tvCurrentDate.setText(sdf.format(new Date()));
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    }

    private void setupClickListeners() {
        btnAddRecord.setOnClickListener(v -> {
            // ✅ 修改：使用 Fragment 事务替换，而不是 .show()
            AddRecordFragment addFragment = new AddRecordFragment();
            addFragment.setOnRecordSavedListener(() -> {
                loadData(); // 刷新列表
                // 返回到首页
                requireActivity().getSupportFragmentManager().popBackStack();
            });

            // 使用事务替换
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, addFragment)
                    .addToBackStack(null)
                    .commit();
        });
    }

    private void loadData() {
        // 获取当前月份的记录
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM", Locale.CHINA);
        String currentMonth = sdf.format(new Date());

        String userId = sessionManager.getUserId();
        recordList = dbManager.getRecordsByDate(userId, currentMonth);

        // 计算统计
        double totalIncome = dbManager.getTotalIncome(userId, currentMonth);
        double totalExpense = dbManager.getTotalExpense(userId, currentMonth);

        tvTotalIncome.setText(String.format("¥%.2f", totalIncome));
        tvTotalExpense.setText(String.format("¥%.2f", totalExpense));
        tvBalance.setText(String.format("¥%.2f", totalIncome - totalExpense));

        if (adapter == null) {
            adapter = new RecordAdapter(getContext(), recordList, record -> {
                AddRecordFragment editFragment = AddRecordFragment.newInstance(record);
                editFragment.setOnRecordSavedListener(() -> {
                    loadData();
                    requireActivity().getSupportFragmentManager().popBackStack();
                });

                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.container, editFragment)
                        .addToBackStack(null)
                        .commit();
            });
            recyclerView.setAdapter(adapter); // 补充这一行！
        } else {
            adapter.updateData(recordList);
        }
    }
}