package com.example.remember.fragments;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import com.example.remember.R;
import com.example.remember.database.DatabaseManager;
import com.example.remember.models.Record;
import com.example.remember.utils.SessionManager;

public class AddRecordFragment extends Fragment {

    // 回调接口
    public interface OnRecordSavedListener {
        void onRecordSaved();
    }
    private OnRecordSavedListener listener;

    private static final String ARG_RECORD = "record";

    // 收支分类数据（emoji + 名称）
    private static final String[][] EXPENSE_CATEGORIES = {
            {"🍔", "餐饮"}, {"🚗", "交通"}, {"🛍", "购物"},
            {"🎮", "娱乐"}, {"💊", "医疗"}, {"📚", "教育"}, {"📦", "其他"}
    };
    private static final String[][] INCOME_CATEGORIES = {
            {"💼", "工资"}, {"🧧", "红包"}, {"🛠", "兼职"},
            {"📈", "理财"}, {"📦", "其他"}
    };

    // 控件
    private RadioGroup rgType;
    private RadioButton rbExpense, rbIncome;
    private EditText etAmount, etNote, etConsumeTime;
    private ImageView ivCalendar;
    private Spinner spinnerCategory;   // 保留隐藏，兼容旧逻辑
    private GridLayout glCategory;
    private TextView btnCancel;
    private Button btnSave;

    // 状态
    private String selectedCategory = "餐饮";
    private Calendar consumeTimeCalendar;
    private SimpleDateFormat dateTimeFormat;
    private SimpleDateFormat dateFormat;
    private Record editRecord;

    // 数据库
    private DatabaseManager dbManager;
    private SessionManager sessionManager;

    public static AddRecordFragment newInstance(Record record) {
        AddRecordFragment fragment = new AddRecordFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_RECORD, record);
        fragment.setArguments(args);
        return fragment;
    }

    public void setOnRecordSavedListener(OnRecordSavedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_record, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbManager = DatabaseManager.getInstance(requireContext());
        sessionManager = SessionManager.getInstance(requireContext());

        initViews(view);
        initTimePicker();
        // 默认显示支出分类卡片
        buildCategoryCards(true);
        loadEditData();

        // 时间点击
        View.OnClickListener timeClick = v -> showDateTimePicker();
        etConsumeTime.setOnClickListener(timeClick);
        ivCalendar.setOnClickListener(timeClick);

        // 返回 / 保存
        btnCancel.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());
        btnSave.setOnClickListener(v -> saveRecord());

        // 收支Tab切换
        initTypeChangeListener();
    }

    private void initViews(View view) {
        rgType         = view.findViewById(R.id.rg_type);
        rbExpense      = view.findViewById(R.id.rb_expense);
        rbIncome       = view.findViewById(R.id.rb_income);
        etAmount       = view.findViewById(R.id.et_amount);
        etNote         = view.findViewById(R.id.et_note);
        etConsumeTime  = view.findViewById(R.id.et_consume_time);
        ivCalendar     = view.findViewById(R.id.iv_calendar);
        spinnerCategory= view.findViewById(R.id.spinner_category);
        glCategory     = view.findViewById(R.id.gl_category);
        btnCancel      = view.findViewById(R.id.btn_cancel);
        btnSave        = view.findViewById(R.id.btn_save);
    }

    // ─── 动态构建分类卡片 ───────────────────────────────────────────
    private void buildCategoryCards(boolean isExpense) {
        glCategory.removeAllViews();
        String[][] categories = isExpense ? EXPENSE_CATEGORIES : INCOME_CATEGORIES;

        // 根据数量决定列数（≤4 用实际数量，否则用4）
        int cols = Math.min(categories.length, 4);
        glCategory.setColumnCount(cols);

        // 默认选中第一项
        selectedCategory = categories[0][1];

        for (int i = 0; i < categories.length; i++) {
            final String emoji = categories[i][0];
            final String name  = categories[i][1];

            // 外层卡片
            LinearLayout card = new LinearLayout(requireContext());
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER);
            int pad = dp(12);
            card.setPadding(pad, pad, pad, pad);
            card.setBackgroundResource(i == 0
                    ? R.drawable.bg_category_selected
                    : R.drawable.bg_category_normal);

            // GridLayout LayoutParams：等宽
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED, 1f),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f));
            lp.width  = 0;
            lp.height = GridLayout.LayoutParams.WRAP_CONTENT;
            lp.setMargins(0, 0, i < categories.length - 1 ? dp(8) : 0, dp(8));
            card.setLayoutParams(lp);

            // Emoji
            TextView tvEmoji = new TextView(requireContext());
            tvEmoji.setText(emoji);
            tvEmoji.setTextSize(28);
            LinearLayout.LayoutParams eLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            eLp.bottomMargin = dp(4);
            tvEmoji.setLayoutParams(eLp);

            // 名称
            TextView tvName = new TextView(requireContext());
            tvName.setText(name);
            tvName.setTextSize(12);
            tvName.setTextColor(0xFF5C3D1E);

            card.addView(tvEmoji);
            card.addView(tvName);

            // 点击：高亮当前卡片
            final LinearLayout finalCard = card;
            card.setOnClickListener(v -> {
                selectedCategory = name;
                for (int j = 0; j < glCategory.getChildCount(); j++) {
                    glCategory.getChildAt(j)
                            .setBackgroundResource(R.drawable.bg_category_normal);
                }
                finalCard.setBackgroundResource(R.drawable.bg_category_selected);
            });

            glCategory.addView(card);
        }
    }

    // ─── 收支Tab切换 ────────────────────────────────────────────────
    private void initTypeChangeListener() {
        rgType.setOnCheckedChangeListener((group, checkedId) -> {
            boolean isExpense = (checkedId == R.id.rb_expense);

            // 更新Tab背景
            rbExpense.setBackgroundResource(
                    isExpense ? R.drawable.bg_tab_selected_orange : android.R.color.transparent);
            rbIncome.setBackgroundResource(
                    isExpense ? android.R.color.transparent : R.drawable.bg_tab_selected_orange);
            rbExpense.setTextColor(isExpense ? 0xFFFFFFFF : 0xFF9C7A58);
            rbIncome.setTextColor(isExpense  ? 0xFF9C7A58 : 0xFFFFFFFF);

            // 重建分类卡片
            buildCategoryCards(isExpense);

            // 同步隐藏的 Spinner（供 saveRecord 兼容使用）
            updateCategorySpinner(isExpense);
        });
    }

    // ─── 隐藏Spinner同步（保留以兼容旧逻辑） ─────────────────────────
    private void updateCategorySpinner(boolean isExpense) {
        String[] cats = isExpense ? Record.EXPENSE_CATEGORIES : Record.INCOME_CATEGORIES;
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, cats);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    // ─── 时间选择器 ─────────────────────────────────────────────────
    private void initTimePicker() {
        consumeTimeCalendar = Calendar.getInstance();
        dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        dateFormat     = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        updateTimeDisplay();
    }

    private void showDateTimePicker() {
        new DatePickerDialog(requireContext(), (v, y, m, d) -> {
            consumeTimeCalendar.set(Calendar.YEAR, y);
            consumeTimeCalendar.set(Calendar.MONTH, m);
            consumeTimeCalendar.set(Calendar.DAY_OF_MONTH, d);
            new TimePickerDialog(requireContext(), (v2, h, min) -> {
                consumeTimeCalendar.set(Calendar.HOUR_OF_DAY, h);
                consumeTimeCalendar.set(Calendar.MINUTE, min);
                updateTimeDisplay();
            }, consumeTimeCalendar.get(Calendar.HOUR_OF_DAY),
                    consumeTimeCalendar.get(Calendar.MINUTE), true).show();
        }, consumeTimeCalendar.get(Calendar.YEAR),
                consumeTimeCalendar.get(Calendar.MONTH),
                consumeTimeCalendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateTimeDisplay() {
        etConsumeTime.setText(dateTimeFormat.format(consumeTimeCalendar.getTime()));
    }

    // ─── 加载编辑数据 ───────────────────────────────────────────────
    private void loadEditData() {
        if (getArguments() == null) return;
        editRecord = (Record) getArguments().getSerializable(ARG_RECORD);
        if (editRecord == null) return;

        etAmount.setText(String.valueOf(editRecord.getAmount()));
        etNote.setText(editRecord.getNote());

        boolean isExpense = editRecord.isExpense();
        if (isExpense) {
            rgType.check(R.id.rb_expense);
        } else {
            rgType.check(R.id.rb_income);
        }
        buildCategoryCards(isExpense);

        // 时间
        long ts = editRecord.getConsumeTime();
        if (ts != 0) {
            consumeTimeCalendar.setTimeInMillis(ts);
        } else {
            String ds = editRecord.getDate();
            if (ds != null && !ds.isEmpty()) {
                try {
                    java.util.Date pd = new SimpleDateFormat("yyyy-MM-dd HH:mm",
                            Locale.getDefault()).parse(ds);
                    if (pd != null) consumeTimeCalendar.setTime(pd);
                } catch (Exception ignored) {}
            }
        }
        updateTimeDisplay();

        // 选中原来的分类
        selectedCategory = editRecord.getCategory();
        for (int i = 0; i < glCategory.getChildCount(); i++) {
            View child = glCategory.getChildAt(i);
            if (child instanceof LinearLayout) {
                // 找到名称 TextView（第二个子 View）
                View nameView = ((LinearLayout) child).getChildAt(1);
                if (nameView instanceof TextView) {
                    String cardName = ((TextView) nameView).getText().toString();
                    child.setBackgroundResource(cardName.equals(selectedCategory)
                            ? R.drawable.bg_category_selected
                            : R.drawable.bg_category_normal);
                }
            }
        }
    }

    // ─── 保存记录 ────────────────────────────────────────────────────
    private void saveRecord() {
        String amountStr = etAmount.getText().toString().trim();
        String note      = etNote.getText().toString().trim();
        boolean isExpense = rgType.getCheckedRadioButtonId() == R.id.rb_expense;

        if (amountStr.isEmpty()) {
            Toast.makeText(requireContext(), "请输入金额", Toast.LENGTH_SHORT).show();
            return;
        }
        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                Toast.makeText(requireContext(), "金额必须大于0", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "请输入有效的金额", Toast.LENGTH_SHORT).show();
            return;
        }

        long   consumeTs   = consumeTimeCalendar.getTimeInMillis();
        String dateTimeStr = dateTimeFormat.format(consumeTimeCalendar.getTime());

        // 获取当前 Bmob 用户
        com.example.remember.models.User currentUser = cn.bmob.v3.BmobUser.getCurrentUser(com.example.remember.models.User.class);
        if (currentUser == null) {
            Toast.makeText(requireContext(), "请先登录", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = currentUser.getObjectId(); // 获取Bmob用户ID

        if (editRecord != null) {
            // 更新逻辑
            editRecord.setAmount(amount);
            editRecord.setCategory(selectedCategory);
            editRecord.setNote(note);
            editRecord.setConsumeTime(consumeTs);
            editRecord.setDate(dateTimeStr);
            editRecord.setType(isExpense ? "expense" : "income");
            editRecord.setUser(currentUser);

            editRecord.update(new cn.bmob.v3.listener.UpdateListener() {
                @Override
                public void done(cn.bmob.v3.exception.BmobException e) {
                    if (e == null) {
                        // ✅ 同时更新本地数据库
                        Record localRecord = new Record();
                        localRecord.setId(editRecord.getId());
                        localRecord.setType(editRecord.getType());
                        localRecord.setAmount(editRecord.getAmount());
                        localRecord.setCategory(editRecord.getCategory());
                        localRecord.setNote(editRecord.getNote());
                        localRecord.setDate(editRecord.getDate());
                        localRecord.setConsumeTime(editRecord.getConsumeTime());
                        localRecord.setUserId(userId);
                        dbManager.updateRecord(localRecord);

                        Toast.makeText(requireContext(), "记录更新成功", Toast.LENGTH_SHORT).show();
                        if (listener != null) listener.onRecordSaved();
                        requireActivity().getSupportFragmentManager().popBackStack();
                    } else {
                        Toast.makeText(requireContext(), "更新失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        } else {
            // 新增逻辑
            Record newRecord = new Record();
            newRecord.setType(isExpense ? "expense" : "income");
            newRecord.setAmount(amount);
            newRecord.setCategory(selectedCategory);
            newRecord.setNote(note);
            newRecord.setDate(dateTimeStr);
            newRecord.setConsumeTime(consumeTs);
            newRecord.setUser(currentUser);

            newRecord.save(new cn.bmob.v3.listener.SaveListener<String>() {
                @Override
                public void done(String objectId, cn.bmob.v3.exception.BmobException e) {
                    if (e == null) {
                        // ✅ 保存成功后，同时保存到本地数据库
                        Record localRecord = new Record();
                        localRecord.setType(newRecord.getType());
                        localRecord.setAmount(newRecord.getAmount());
                        localRecord.setCategory(newRecord.getCategory());
                        localRecord.setNote(newRecord.getNote());
                        localRecord.setDate(newRecord.getDate());
                        localRecord.setConsumeTime(newRecord.getConsumeTime());
                        localRecord.setUserId(userId);
                        dbManager.addRecord(localRecord);

                        Toast.makeText(requireContext(), "记录已保存", Toast.LENGTH_SHORT).show();
                        if (listener != null) listener.onRecordSaved();
                        requireActivity().getSupportFragmentManager().popBackStack();
                    } else {
                        Toast.makeText(requireContext(), "保存失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }

    // ─── 工具方法 ────────────────────────────────────────────────────
    private int dp(int dp) {
        return Math.round(dp * requireContext().getResources()
                .getDisplayMetrics().density);
    }
}
