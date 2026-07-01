package com.example.remember.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.remember.R;
import com.example.remember.adapters.RecordAdapter;
import com.example.remember.models.Record;
import com.example.remember.models.User;
import java.util.ArrayList;
import java.util.List;
import cn.bmob.v3.BmobQuery;
import cn.bmob.v3.BmobUser;
import cn.bmob.v3.exception.BmobException;
import cn.bmob.v3.listener.FindListener;
import cn.bmob.v3.listener.UpdateListener;

public class RecordListFragment extends Fragment {

    private RecyclerView rvRecords;
    private Button btnBack;
    private List<Object> mixedRecordList;
    private RecordAdapter adapter;

    public RecordListFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_record_list, container, false);

        rvRecords = view.findViewById(R.id.rv_records);
        btnBack = view.findViewById(R.id.btn_back);

        btnBack.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager().popBackStack();
            }
        });

        loadRealRecords();

        return view;
    }

    private void loadRealRecords() {
        if (getContext() == null) return;

        User currentUser = BmobUser.getCurrentUser(User.class);
        if (currentUser == null) {
            Toast.makeText(getContext(), "请先登录", Toast.LENGTH_SHORT).show();
            return;
        }

        BmobQuery<Record> query = new BmobQuery<>();
        query.addWhereEqualTo("user", currentUser);
        query.order("-date"); // 按日期降序，最新的在最上面
        query.findObjects(new FindListener<Record>() {
            @Override
            public void done(List<Record> recordList, BmobException e) {
                if (e == null) {
                    // 核心：按日期分组
                    mixedRecordList = groupByDate(recordList);
                    setupRecyclerView();
                } else {
                    Toast.makeText(getContext(), "加载失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // 【关键】按日期分组：把同一天的记录前面只加一次日期头（yyyy-MM-dd）
    private List<Object> groupByDate(List<Record> recordList) {
        List<Object> mixedList = new ArrayList<>();
        if (recordList == null || recordList.isEmpty()) {
            return mixedList;
        }

        String lastDateHeader = null;
        for (Record record : recordList) {
            if (record == null || record.getDate() == null) continue;

            // 从完整日期时间（yyyy-MM-dd HH:mm:ss）里截取纯日期部分（yyyy-MM-dd）
            String fullDateTime = record.getDate();
            String dateOnly = fullDateTime.split(" ")[0]; // 取空格前的年月日

            // 如果和上一条记录的日期不一样，就先加一个日期头
            if (!dateOnly.equals(lastDateHeader)) {
                mixedList.add(dateOnly); // 日期头：yyyy-MM-dd
                lastDateHeader = dateOnly;
            }

            // 再加当前记录
            mixedList.add(record);
        }
        return mixedList;
    }

    private void setupRecyclerView() {
        if (mixedRecordList == null) {
            mixedRecordList = new ArrayList<>();
        }

        rvRecords.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new RecordAdapter(
                getContext(),
                mixedRecordList,
                record -> openEditFragment(record),
                record -> showDeleteDialog(record)
        );
        rvRecords.setAdapter(adapter);
    }

    private void openEditFragment(Record record) {
        if (getActivity() == null) return;
        AddRecordFragment editFragment = AddRecordFragment.newInstance(record);
        editFragment.setOnRecordSavedListener(this::loadRealRecords);
        getActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.container, editFragment)
                .addToBackStack(null)
                .commit();
    }

    private void showDeleteDialog(Record record) {
        if (getContext() == null) return;
        new AlertDialog.Builder(getContext())
                .setTitle("确认删除")
                .setMessage("确定要删除这条记录吗？")
                .setPositiveButton("删除", (dialog, which) -> deleteRecord(record))
                .setNegativeButton("取消", null)
                .show();
    }

    private void deleteRecord(Record record) {
        if (getContext() == null) return;
        record.delete(new UpdateListener() {
            @Override
            public void done(BmobException e) {
                if (e == null) {
                    Toast.makeText(getContext(), "删除成功", Toast.LENGTH_SHORT).show();
                    loadRealRecords();
                } else {
                    Toast.makeText(getContext(), "删除失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}