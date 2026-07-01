package com.example.remember.fragments;

import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.remember.R;
import com.example.remember.utils.HilbertMazeGenerator;
import com.example.remember.views.MazeView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MazeGameFragment extends Fragment {
    private MazeView mazeView;
    private TextView tvTimer, tvWinMsg;
    private LinearLayout layoutWin;
    private Button btnRestart;

    private HilbertMazeGenerator generator;
    private long startTime;
    private Handler timerHandler = new Handler();
    private Runnable timerRunnable;
    private boolean isPlaying = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_maze_game, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 初始化视图
        mazeView = view.findViewById(R.id.maze_view);
        tvTimer = view.findViewById(R.id.tv_timer);
        tvWinMsg = view.findViewById(R.id.tv_win_msg);
        layoutWin = view.findViewById(R.id.layout_win);
        btnRestart = view.findViewById(R.id.btn_restart);

        // 生成迷宫（order=2 → 9×9）
        generator = new HilbertMazeGenerator(3);
        setupMaze();

        // 设置迷宫完成监听
        mazeView.setOnMazeCompleteListener(timeUsed -> {
            isPlaying = false;
            timerHandler.removeCallbacks(timerRunnable);
            showWinDialog(timeUsed - startTime);
        });

        // 重新开始按钮
        btnRestart.setOnClickListener(v -> {
            layoutWin.setVisibility(View.GONE);
            setupMaze();
        });
    }

    private void setupMaze() {
        int[][] maze = generator.generate();
        int[] start = generator.getStart();
        int[] end = generator.getEnd();

        mazeView.setMaze(maze, start, end);

        // 启动计时器
        startTime = SystemClock.elapsedRealtime();
        isPlaying = true;
        startTimer();
    }

    private void startTimer() {
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                if (isPlaying) {
                    long elapsed = SystemClock.elapsedRealtime() - startTime;
                    tvTimer.setText(String.format(Locale.getDefault(),
                            "时间: %02d:%02d",
                            elapsed / 60000,
                            (elapsed % 60000) / 1000));
                    timerHandler.postDelayed(this, 1000);
                }
            }
        };
        timerHandler.post(timerRunnable);
    }

    private void showWinDialog(long timeUsed) {
        int seconds = (int) (timeUsed / 1000);
        int minutes = seconds / 60;
        seconds = seconds % 60;

        tvWinMsg.setText(String.format(Locale.getDefault(),
                getString(R.string.maze_win), minutes, seconds));
        layoutWin.setVisibility(View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        timerHandler.removeCallbacks(timerRunnable);
    }
}