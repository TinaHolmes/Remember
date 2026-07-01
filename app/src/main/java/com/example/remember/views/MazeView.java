package com.example.remember.views;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import androidx.core.content.ContextCompat;
import com.example.remember.R;

public class MazeView extends View {
    private int[][] maze;
    private int gridSize;
    private int cellSize;
    private int[] playerPos;
    private int[] endPos;
    private Paint wallPaint, pathPaint, playerPaint, endPaint;
    private OnMazeCompleteListener listener;
    private boolean gameWon = false;

    public interface OnMazeCompleteListener {
        void onMazeComplete(long timeUsed);
    }

    public MazeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        initPaints(context);
    }

    private void initPaints(Context context) {
        wallPaint = new Paint();
        wallPaint.setColor(ContextCompat.getColor(context, R.color.maze_wall));
        wallPaint.setStyle(Paint.Style.FILL);

        pathPaint = new Paint();
        pathPaint.setColor(ContextCompat.getColor(context, R.color.maze_path));
        pathPaint.setStyle(Paint.Style.FILL);

        playerPaint = new Paint();
        playerPaint.setColor(ContextCompat.getColor(context, R.color.maze_player));
        playerPaint.setStyle(Paint.Style.FILL);
        playerPaint.setAntiAlias(true);

        endPaint = new Paint();
        endPaint.setColor(ContextCompat.getColor(context, R.color.maze_end));
        endPaint.setStyle(Paint.Style.FILL);
    }

    /** 设置迷宫数据 */
    public void setMaze(int[][] maze, int[] start, int[] end) {
        this.maze = maze;
        this.gridSize = maze.length;
        this.playerPos = start.clone();
        this.endPos = end.clone();
        this.gameWon = false;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (maze == null) return;

        // 计算单元格大小（保持正方形）
        int viewSize = Math.min(getWidth(), getHeight());
        cellSize = viewSize / gridSize;

        // 绘制迷宫
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                int left = j * cellSize;
                int top = i * cellSize;
                int right = left + cellSize;
                int bottom = top + cellSize;

                if (maze[i][j] == 1) {
                    canvas.drawRect(left, top, right, bottom, wallPaint);
                } else {
                    canvas.drawRect(left, top, right, bottom, pathPaint);
                }
            }
        }

        // 绘制终点
        drawCell(canvas, endPos[0], endPos[1], endPaint);

        // 绘制玩家（圆形）
        int px = playerPos[1] * cellSize + cellSize / 2;
        int py = playerPos[0] * cellSize + cellSize / 2;
        canvas.drawCircle(px, py, cellSize / 3, playerPaint);
    }

    private void drawCell(Canvas canvas, int row, int col, Paint paint) {
        int left = col * cellSize;
        int top = row * cellSize;
        int padding = cellSize / 6;
        canvas.drawRect(left + padding, top + padding,
                left + cellSize - padding, top + cellSize - padding, paint);
    }

    /** 处理滑动事件移动玩家 */
    private float lastX, lastY;
    private static final int SWIPE_THRESHOLD = 50; // 最小滑动距离

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (gameWon || maze == null) return true;

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                lastX = event.getX();
                lastY = event.getY();
                return true;

            case MotionEvent.ACTION_UP:
                float dx = event.getX() - lastX;
                float dy = event.getY() - lastY;

                // 判断滑动方向
                if (Math.abs(dx) > SWIPE_THRESHOLD || Math.abs(dy) > SWIPE_THRESHOLD) {
                    if (Math.abs(dx) > Math.abs(dy)) {
                        // 水平滑动
                        movePlayer(dx > 0 ? 1 : -1, 0);
                    } else {
                        // 垂直滑动
                        movePlayer(0, dy > 0 ? 1 : -1);
                    }
                }
                return true;
        }
        return super.onTouchEvent(event);
    }

    /** 移动玩家 */
    private void movePlayer(int dx, int dy) {
        int newX = playerPos[0] + dy; // 注意：row 对应 Y
        int newY = playerPos[1] + dx; // col 对应 X

        // 边界检查和墙壁检查
        if (newX >= 0 && newX < gridSize &&
                newY >= 0 && newY < gridSize &&
                maze[newX][newY] == 0) {

            playerPos[0] = newX;
            playerPos[1] = newY;
            invalidate(); // 重绘

            // 检查是否到达终点
            if (playerPos[0] == endPos[0] && playerPos[1] == endPos[1]) {
                gameWon = true;
                if (listener != null) {
                    listener.onMazeComplete(System.currentTimeMillis());
                }
            }
        }
    }

    public void setOnMazeCompleteListener(OnMazeCompleteListener listener) {
        this.listener = listener;
    }

    public void resetPlayer(int[] start) {
        playerPos = start.clone();
        gameWon = false;
        invalidate();
    }
}