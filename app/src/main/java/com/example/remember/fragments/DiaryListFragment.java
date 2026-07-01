package com.example.remember.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.remember.R;
import com.example.remember.adapters.DiaryAdapter;
import com.example.remember.database.DatabaseHelper;
import com.example.remember.models.Diary;
import java.util.ArrayList;
import java.util.List;

public class DiaryListFragment extends Fragment {

    private RecyclerView recyclerView;
    private DiaryAdapter adapter;
    private List<Diary> allDiaries = new ArrayList<>();
    private DatabaseHelper dbHelper;
    private TextView btnBack;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_diary_list, container, false);

        dbHelper = new DatabaseHelper(getActivity());
        recyclerView = view.findViewById(R.id.recyclerView);
        SearchView searchView = view.findViewById(R.id.searchView);
        btnBack = view.findViewById(R.id.btn_back);

        // 返回按钮点击事件 - 返回上一个页面
        btnBack.setOnClickListener(v -> {
            if (getParentFragmentManager().getBackStackEntryCount() > 0) {
                getParentFragmentManager().popBackStack();
            } else {
                // 如果没有返回栈，退出Fragment
                requireActivity().getSupportFragmentManager().popBackStack();
            }
        });

        view.findViewById(R.id.btn_goto_write).setOnClickListener(v -> {
            AddDiaryFragment fragment = new AddDiaryFragment();
            fragment.setOnDiarySavedListener(this::loadDiaries);
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.container, fragment)
                    .addToBackStack(null)
                    .commit();
        });

        loadDiaries();
        setupSearch(searchView);
        return view;
    }

    private void loadDiaries() {
        com.example.remember.models.User currentUser = cn.bmob.v3.BmobUser.getCurrentUser(com.example.remember.models.User.class);
        if (currentUser == null) return;

        cn.bmob.v3.BmobQuery<Diary> query = new cn.bmob.v3.BmobQuery<>();
        query.addWhereEqualTo("user", currentUser);
        query.order("-date");
        query.findObjects(new cn.bmob.v3.listener.FindListener<Diary>() {
            @Override
            public void done(List<Diary> list, cn.bmob.v3.exception.BmobException e) {
                if (e == null) {
                    allDiaries = list;
                    updateRecyclerView();
                }
            }
        });
    }

    private void updateRecyclerView() {
        if (allDiaries == null) allDiaries = new ArrayList<>();
        adapter = new DiaryAdapter(getActivity(), allDiaries, diary -> {
            DiaryDetailFragment detailFragment = DiaryDetailFragment.newInstance(diary);
            detailFragment.setOnDiaryDeletedListener(this::loadDiaries);
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.container, detailFragment)
                    .addToBackStack(null)
                    .commit();
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        recyclerView.setAdapter(adapter);
    }

    private void setupSearch(SearchView searchView) {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return true;
            }
        });
    }

    private void filter(String keyword) {
        List<Diary> filtered = new ArrayList<>();
        for (Diary d : allDiaries) {
            if (d.getDate().contains(keyword)
                    || d.getTitle().contains(keyword)
                    || d.getContent().contains(keyword)) {
                filtered.add(d);
            }
        }
        adapter.updateData(filtered);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDiaries();
    }
}