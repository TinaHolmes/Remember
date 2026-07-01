package com.example.remember.fragments;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.remember.R;
import com.example.remember.database.DatabaseManager;
import com.example.remember.models.Diary;
import com.example.remember.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddDiaryFragment extends Fragment {

    private EditText etTitle;
    private EditText etContent;
    private Spinner spinnerWeather;
    private Spinner spinnerMood;
    private TextView tvDate;
    private Button btnSave;
    private Button btnCancel;

    private DatabaseManager dbManager;
    private String selectedDate;
    private Diary editingDiary;
    private OnDiarySavedListener listener;

    public interface OnDiarySavedListener {
        void onDiarySaved();
    }

    public void setOnDiarySavedListener(OnDiarySavedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_diary, container, false);

        dbManager = DatabaseManager.getInstance(requireContext());

        initViews(view);
        setupSpinners();
        setupListeners();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA);
        selectedDate = sdf.format(Calendar.getInstance().getTime());
        tvDate.setText(selectedDate);

        // 获取传递的日记对象（编辑模式）
        if (getArguments() != null) {
            editingDiary = (Diary) getArguments().getSerializable("diary");
            if (editingDiary != null) {
                etTitle.setText(editingDiary.getTitle());
                etContent.setText(editingDiary.getContent());
                selectedDate = editingDiary.getDate();
                tvDate.setText(selectedDate);
                setSpinnerSelection(spinnerWeather, editingDiary.getWeather());
                setSpinnerSelection(spinnerMood, editingDiary.getMood());
            }
        }
        return view;
    }

    private void initViews(View view) {
        etTitle = view.findViewById(R.id.et_title);
        etContent = view.findViewById(R.id.et_content);
        spinnerWeather = view.findViewById(R.id.spinner_weather);
        spinnerMood = view.findViewById(R.id.spinner_mood);
        tvDate = view.findViewById(R.id.tv_date);
        btnSave = view.findViewById(R.id.btn_save);
        btnCancel = view.findViewById(R.id.btn_cancel);
    }

    private void setupSpinners() {
        ArrayAdapter<String> weatherAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                Diary.WEATHERS
        );
        weatherAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerWeather.setAdapter(weatherAdapter);

        ArrayAdapter<String> moodAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                Diary.MOODS
        );
        moodAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMood.setAdapter(moodAdapter);
    }

    private void setupListeners() {
        tvDate.setOnClickListener(v -> showDatePicker());
        btnSave.setOnClickListener(v -> saveDiary());
        btnCancel.setOnClickListener(v -> {
            getParentFragmentManager().popBackStack();
        });
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, day) -> {
                    selectedDate = String.format(Locale.CHINA, "%d-%02d-%02d", year, month + 1, day);
                    tvDate.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void saveDiary() {
        String title = etTitle.getText().toString().trim();
        if (title.isEmpty()) {
            Toast.makeText(requireContext(), "请输入标题", Toast.LENGTH_SHORT).show();
            return;
        }

        com.example.remember.models.User currentUser = cn.bmob.v3.BmobUser.getCurrentUser(com.example.remember.models.User.class);
        if (currentUser == null) {
            Toast.makeText(requireContext(), "请先登录", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = currentUser.getObjectId();

        if (editingDiary != null) {
            // 更新日记
            editingDiary.setTitle(title);
            editingDiary.setContent(etContent.getText().toString().trim());
            editingDiary.setWeather(spinnerWeather.getSelectedItem().toString());
            editingDiary.setMood(spinnerMood.getSelectedItem().toString());
            editingDiary.setDate(selectedDate);
            editingDiary.setUser(currentUser);

            editingDiary.update(new cn.bmob.v3.listener.UpdateListener() {
                @Override
                public void done(cn.bmob.v3.exception.BmobException e) {
                    if (e == null) {
                        // 更新本地数据库
                        Diary localDiary = new Diary();
                        localDiary.setId(editingDiary.getId());
                        localDiary.setTitle(editingDiary.getTitle());
                        localDiary.setContent(editingDiary.getContent());
                        localDiary.setWeather(editingDiary.getWeather());
                        localDiary.setMood(editingDiary.getMood());
                        localDiary.setDate(editingDiary.getDate());
                        localDiary.setUserId(userId);
                        dbManager.updateDiary(localDiary);

                        Toast.makeText(requireContext(), "日记修改成功", Toast.LENGTH_SHORT).show();

                        // 通知监听器刷新数据
                        if (listener != null) {
                            listener.onDiarySaved();
                        }

                        // 返回上一页
                        getParentFragmentManager().popBackStack();
                    } else {
                        Toast.makeText(requireContext(), "修改失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        } else {
            // 新增日记
            Diary diary = new Diary();
            diary.setTitle(title);
            diary.setContent(etContent.getText().toString().trim());
            diary.setWeather(spinnerWeather.getSelectedItem().toString());
            diary.setMood(spinnerMood.getSelectedItem().toString());
            diary.setDate(selectedDate);
            diary.setUser(currentUser);

            diary.save(new cn.bmob.v3.listener.SaveListener<String>() {
                @Override
                public void done(String objectId, cn.bmob.v3.exception.BmobException e) {
                    if (e == null) {
                        // 保存到本地数据库
                        Diary localDiary = new Diary();
                        localDiary.setObjectId(objectId);
                        localDiary.setTitle(diary.getTitle());
                        localDiary.setContent(diary.getContent());
                        localDiary.setWeather(diary.getWeather());
                        localDiary.setMood(diary.getMood());
                        localDiary.setDate(diary.getDate());
                        localDiary.setUserId(userId);
                        dbManager.addDiary(localDiary);

                        Toast.makeText(requireContext(), "日记保存成功", Toast.LENGTH_SHORT).show();

                        // 通知监听器刷新数据
                        if (listener != null) {
                            listener.onDiarySaved();
                        }

                        // 返回上一页
                        getParentFragmentManager().popBackStack();
                    } else {
                        Toast.makeText(requireContext(), "保存失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        ArrayAdapter adapter = (ArrayAdapter) spinner.getAdapter();
        for (int i = 0; i < adapter.getCount(); i++) {
            if (adapter.getItem(i).toString().equals(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    public static AddDiaryFragment newInstance(Diary diary) {
        AddDiaryFragment fragment = new AddDiaryFragment();
        Bundle args = new Bundle();
        args.putSerializable("diary", diary);
        fragment.setArguments(args);
        return fragment;
    }
}