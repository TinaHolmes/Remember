package com.example.remember.fragments;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;  // ✅ 修正：原来是 Banvas
import android.graphics.Paint;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.app.AlertDialog;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.remember.R;
import com.example.remember.models.Diary;
import com.example.remember.models.Record;
import com.example.remember.models.SavingsGoal;
import com.example.remember.models.User;
import com.example.remember.utils.SessionManager;

import java.util.List;

import cn.bmob.v3.BmobQuery;
import cn.bmob.v3.BmobUser;
import cn.bmob.v3.exception.BmobException;
import cn.bmob.v3.listener.FindListener;
import cn.bmob.v3.listener.SaveListener;
import cn.bmob.v3.listener.UpdateListener;

public class ProfileFragment extends Fragment {

    private TextView tvUsername, tvTotalRecords, tvTotalDiaries;
    private SessionManager sessionManager;
    private ImageView ivAvatar;

    private ProgressBar pbSavings;
    private TextView tvSavingsPercent, tvSavingsTarget, tvSavingsCurrent;
    private SavingsGoal currentGoal;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        sessionManager = SessionManager.getInstance(requireContext());

        tvUsername = view.findViewById(R.id.tv_username);
        tvTotalRecords = view.findViewById(R.id.tv_total_records);
        tvTotalDiaries = view.findViewById(R.id.tv_total_diaries);
        ivAvatar = view.findViewById(R.id.iv_avatar);

        Button btnDiary = view.findViewById(R.id.btn_diary);
        btnDiary.setOnClickListener(v -> {
            FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
            transaction.replace(R.id.container, new DiaryFragment());
            transaction.addToBackStack(null);
            transaction.commit();
        });

        Button btnStats = view.findViewById(R.id.btn_stats);
        btnStats.setOnClickListener(v -> {
            FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
            transaction.replace(R.id.container, new StatsFragment2());
            transaction.addToBackStack(null);
            transaction.commit();
        });

        // 储蓄模块
        pbSavings = view.findViewById(R.id.pb_savings);
        tvSavingsPercent = view.findViewById(R.id.tv_savings_percent);
        tvSavingsTarget = view.findViewById(R.id.tv_savings_target);
        tvSavingsCurrent = view.findViewById(R.id.tv_savings_current);

        view.findViewById(R.id.layout_savings).setOnClickListener(v -> showSavingsEditDialog());

        loadSavingsGoal();

        return view;
    }

    /**
     * 从 Bmob 云端获取日记数量
     */
    private void loadDiaryCountFromBmob() {
        User currentUser = BmobUser.getCurrentUser(User.class);
        if (currentUser == null) return;

        BmobQuery<Diary> query = new BmobQuery<>();
        query.addWhereEqualTo("user", currentUser);
        query.findObjects(new FindListener<Diary>() {
            @Override
            public void done(List<Diary> list, BmobException e) {
                if (e == null && getActivity() != null) {
                    int count = list != null ? list.size() : 0;
                    getActivity().runOnUiThread(() -> {
                        tvTotalDiaries.setText(String.valueOf(count));
                    });
                } else if (e != null) {
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * 从 Bmob 云端获取记账数量
     */
    private void loadRecordCountFromBmob() {
        User currentUser = BmobUser.getCurrentUser(User.class);
        if (currentUser == null) return;

        BmobQuery<Record> query = new BmobQuery<>();
        query.addWhereEqualTo("user", currentUser);
        query.findObjects(new FindListener<Record>() {
            @Override
            public void done(List<Record> list, BmobException e) {
                if (e == null && getActivity() != null) {
                    int count = list != null ? list.size() : 0;
                    getActivity().runOnUiThread(() -> {
                        tvTotalRecords.setText(String.valueOf(count));
                    });
                } else if (e != null) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void loadAvatar() {
        User currentUser = BmobUser.getCurrentUser(User.class);
        if (currentUser != null && currentUser.getAvatarData() != null) {
            try {
                byte[] bytes = Base64.decode(currentUser.getAvatarData(), Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                ivAvatar.setImageBitmap(bitmap);
            } catch (Exception e) {
                setDefaultAvatar();
            }
        } else {
            setDefaultAvatar();
        }
    }

    private void loadUsername() {
        User currentUser = BmobUser.getCurrentUser(User.class);
        if (currentUser != null && currentUser.getUsername() != null) {
            tvUsername.setText(currentUser.getUsername());
            sessionManager.updateUsername(currentUser.getUsername());
        } else {
            String username = sessionManager.getUsername();
            tvUsername.setText(username != null ? username : "用户");
        }
    }

    private void setDefaultAvatar() {
        User currentUser = BmobUser.getCurrentUser(User.class);
        String username;
        if (currentUser != null && currentUser.getUsername() != null) {
            username = currentUser.getUsername();
        } else {
            username = sessionManager.getUsername();
        }
        char firstLetter = username != null && !username.isEmpty() ? username.charAt(0) : 'U';
        ivAvatar.setImageBitmap(createDefaultAvatar(firstLetter));
    }

    private Bitmap createDefaultAvatar(char letter) {
        int width = 200, height = 200;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);  // ✅ 修正：Canvas 不是 Banvas
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0xFFB0BEC5);
        canvas.drawCircle(width / 2f, height / 2f, width / 2f, paint);
        paint.setColor(0xFFFFFFFF);
        paint.setTextSize(100);
        paint.setTextAlign(Paint.Align.CENTER);
        Paint.FontMetrics fm = paint.getFontMetrics();
        float textY = height / 2f - (fm.ascent + fm.descent) / 2f;
        canvas.drawText(String.valueOf(letter), width / 2f, textY, paint);
        return bitmap;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUsername();
        loadAvatar();
        loadDiaryCountFromBmob();
        loadRecordCountFromBmob();
        loadSavingsGoal();
    }

    private boolean goalCompleted = false;

    private void loadSavingsGoal() {
        User user = BmobUser.getCurrentUser(User.class);
        if (user == null) return;

        BmobQuery<SavingsGoal> query = new BmobQuery<>();
        query.addWhereEqualTo("user", user);
        query.findObjects(new FindListener<SavingsGoal>() {
            @Override
            public void done(List<SavingsGoal> list, BmobException e) {
                if (e == null && list != null && !list.isEmpty()) {
                    currentGoal = list.get(0);
                } else {
                    currentGoal = null;
                }
                calculateMonthlySurplus();
            }
        });
    }

    private void calculateMonthlySurplus() {
        User user = BmobUser.getCurrentUser(User.class);
        if (user == null) return;

        final String monthPrefix = String.format(java.util.Locale.getDefault(), "%d-%02d",
                java.util.Calendar.getInstance().get(java.util.Calendar.YEAR),
                java.util.Calendar.getInstance().get(java.util.Calendar.MONTH) + 1);

        BmobQuery<Record> query = new BmobQuery<>();
        query.addWhereEqualTo("user", user);
        query.findObjects(new FindListener<Record>() {
            @Override
            public void done(List<Record> list, BmobException e) {
                double inc = 0, exp = 0;
                if (e == null && list != null) {
                    for (Record r : list) {
                        String date = r.getDate();
                        if (date == null || !date.startsWith(monthPrefix)) continue;
                        Double amt = r.getAmount();
                        if (amt == null) continue;
                        if ("income".equals(r.getType())) inc += amt;
                        else if ("expense".equals(r.getType())) exp += amt;
                    }
                }
                final double income = inc;
                final double expense = exp;
                final double surplus = income - expense;
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> updateSavingsUI(income, expense, surplus));
                }
            }
        });
    }

    private void updateSavingsUI(double income, double expense, double surplus) {
        tvSavingsCurrent.setText(String.format("¥%.0f", surplus));

        if (currentGoal != null) {
            double target = currentGoal.getTargetAmount() != null ? currentGoal.getTargetAmount() : 0;
            tvSavingsTarget.setText(String.format("¥%.0f", target));

            int pct = target > 0 ? (int) (surplus / target * 100) : 0;
            pct = Math.max(0, Math.min(pct, 100));
            pbSavings.setProgress(pct);
            tvSavingsPercent.setText(pct + "%");

            // 消费反馈
            if (surplus >= target && target > 0) {
                if (!goalCompleted) {
                    goalCompleted = true;
                    new AlertDialog.Builder(requireContext())
                            .setTitle("🛡️ 余额保卫战 — 胜利！")
                            .setMessage("本月收入 ¥" + (int) income
                                    + "\n本月支出 ¥" + (int) expense
                                    + "\n本月结余 ¥" + (int) surplus
                                    + "\n\n你成功守住了 ¥" + (int) target + " 的目标！\n猫咪为你感到骄傲 🐱")
                            .setPositiveButton("继续守护！", null)
                            .show();
                }
            } else if (target > 0 && surplus > target * 0.5) {
                goalCompleted = false;
            } else if (target > 0) {
                goalCompleted = false;
            }
        } else {
            tvSavingsTarget.setText("未设置");
            tvSavingsPercent.setText("—");
            pbSavings.setProgress(0);
        }
    }

    private void showSavingsEditDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("🛡️ 余额保卫战 — 设定守卫目标");

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 24, 32, 8);

        final TextView tvHint = new TextView(requireContext());
        tvHint.setText("设定本月希望保留下来的结余金额\n系统自动追踪收入-支出，实时反馈进度");
        tvHint.setTextColor(0xFF9C7A58);
        tvHint.setTextSize(13);
        tvHint.setPadding(0, 0, 0, 16);
        layout.addView(tvHint);

        final EditText etTarget = new EditText(requireContext());
        etTarget.setHint("希望保留金额（如：2000）");
        etTarget.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

        if (currentGoal != null) {
            etTarget.setText(String.valueOf((int) (double) (currentGoal.getTargetAmount() != null ? currentGoal.getTargetAmount() : 0)));
        }

        layout.addView(etTarget);

        builder.setView(layout);
        builder.setPositiveButton("开始守卫", (dialog, which) -> {
            String targetStr = etTarget.getText().toString().trim();
            double target = 0;
            try { if (!targetStr.isEmpty()) target = Double.parseDouble(targetStr); } catch (NumberFormatException ignored) {}
            saveGoal(target);
        });
        builder.setNegativeButton("取消", null);
        builder.show();
    }

    private void saveGoal(double target) {
        User user = BmobUser.getCurrentUser(User.class);
        if (user == null) return;

        SavingsGoal goal;
        if (currentGoal != null) {
            goal = currentGoal;
        } else {
            goal = new SavingsGoal();
            goal.setUserId(user.getObjectId());
            goal.setUser(user);
        }
        goal.setTitle("余额保卫战");
        goal.setTargetAmount(target);

        if (currentGoal != null) {
            goal.update(new UpdateListener() {
                @Override
                public void done(BmobException e) {
                    if (e == null && getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(getContext(), "守卫目标已更新", Toast.LENGTH_SHORT).show();
                            calculateMonthlySurplus();
                        });
                    }
                }
            });
        } else {
            goal.save(new SaveListener<String>() {
                @Override
                public void done(String objectId, BmobException e) {
                    if (e == null && getActivity() != null) {
                        currentGoal = goal;
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(getContext(), "守卫目标已设定", Toast.LENGTH_SHORT).show();
                            calculateMonthlySurplus();
                        });
                    }
                }
            });
        }
    }
}