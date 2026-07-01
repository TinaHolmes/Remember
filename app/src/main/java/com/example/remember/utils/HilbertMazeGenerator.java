package com.example.remember.utils;

import java.util.*;

public class HilbertMazeGenerator {
    private final int order;
    private int size; // 2^order
    private List<int[]> curve;
    private Map<String, Integer> coordMap;
    private int[][] maze;
    private int[] start, end;

    public HilbertMazeGenerator(int order) {
        if (order <= 0) throw new IllegalArgumentException("Order must be > 0");
        this.order = order;
        this.size = 1 << order; // 2^order
    }

    /** 生成迷宫，返回 9×9 的二维数组（0=路径, 1=墙壁） */
    public int[][] generate() {
        buildCurve(order);
        createMazeGrid();
        connectCurvePath();
        setEntranceExit();
        return maze;
    }

    private void buildCurve(int order) {
        curve = new ArrayList<>();
        coordMap = new HashMap<>();
        buildRecursive(order, 0, 0, size, 1, 0, 0, 1, 0);
    }

    // 递归生成希尔伯特曲线坐标
    private void buildRecursive(int order, int x, int y, int rot, int step, int rx, int ry, int dx, int dy) {
        if (order == 0) {
            curve.add(new int[]{x, y});
            coordMap.put(x + "," + y, curve.size() - 1);
            return;
        }
        // 简化版：使用迭代方式生成（更稳定）
        generateCurveIterative();
    }

    // 迭代生成希尔伯特曲线（推荐）
    private void generateCurveIterative() {
        curve = new ArrayList<>();
        coordMap = new HashMap<>();

        // 使用位运算生成希尔伯特曲线坐标
        int total = size * size;
        for (int i = 0; i < total; i++) {
            int[] pos = d2xy(size, i);
            curve.add(pos);
            coordMap.put(pos[0] + "," + pos[1], i);
        }
    }

    // 将希尔伯特距离 d 转换为 (x,y) 坐标
    private int[] d2xy(int n, int d) {
        int x = 0, y = 0, t = d;
        for (int s = 1; s < n; s *= 2) {
            int rx = 1 & (t / 2);
            int ry = 1 & (t ^ rx);
            int[] rotated = rot(s, x, y, rx, ry);
            x = rotated[0] + s * rx;
            y = rotated[1] + s * ry;
            t /= 4;
        }
        return new int[]{x, y};
    }

    // 旋转/翻转坐标
    private int[] rot(int n, int x, int y, int rx, int ry) {
        if (ry == 0) {
            if (rx == 1) {
                x = n - 1 - x;
                y = n - 1 - y;
            }
            // 交换 x 和 y
            return new int[]{y, x};
        }
        return new int[]{x, y};
    }

    private void createMazeGrid() {
        // 创建 (2*size+1) × (2*size+1) 的迷宫网格
        maze = new int[2 * size + 1][2 * size + 1];

        // 初始化：全部设为墙壁(1)
        for (int i = 0; i < maze.length; i++) {
            Arrays.fill(maze[i], 1);
        }

        // 标记所有单元格中心为路径(0)
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                maze[2 * i + 1][2 * j + 1] = 0;
            }
        }
    }

    private void connectCurvePath() {
        Random random = new Random();
        int totalCells = size * size;

        for (int idx = 0; idx < curve.size(); idx++) {
            if (idx == totalCells - 1) continue;

            int[] cell = curve.get(idx);
            int x = cell[0], y = cell[1];

            // 查找前方邻居（在曲线中索引更大的相邻单元格）
            List<int[]> forwardNeighbors = new ArrayList<>();
            int[][] dirs = {{-1,0}, {1,0}, {0,-1}, {0,1}};

            for (int[] dir : dirs) {
                int nx = x + dir[0], ny = y + dir[1];
                if (nx >= 0 && nx < size && ny >= 0 && ny < size) {
                    Integer neighborIdx = coordMap.get(nx + "," + ny);
                    if (neighborIdx != null && neighborIdx > idx) {
                        forwardNeighbors.add(new int[]{dir[0], dir[1], nx, ny});
                    }
                }
            }

            // 随机选择一个前方邻居打通墙壁
            if (!forwardNeighbors.isEmpty()) {
                int[] choice = forwardNeighbors.get(random.nextInt(forwardNeighbors.size()));
                int wallX = 2 * x + 1 + choice[0];
                int wallY = 2 * y + 1 + choice[1];
                maze[wallX][wallY] = 0; // 打通墙壁
            }
        }
    }

    private void setEntranceExit() {
        start = curve.get(0);
        end = curve.get(curve.size() - 1);

        // 设置入口（起点边界打通）
        if (start[1] == 0) {
            maze[2 * start[0] + 1][0] = 0; // 左边界
        } else if (start[0] == 0) {
            maze[0][2 * start[1] + 1] = 0; // 上边界
        }

        // 设置出口（终点边界打通）
        if (end[1] == size - 1) {
            maze[2 * end[0] + 1][2 * size] = 0; // 右边界
        } else if (end[0] == size - 1) {
            maze[2 * size][2 * end[1] + 1] = 0; // 下边界
        }
    }

    // Getter 方法
    public int[][] getMaze() { return maze; }
    public int[] getStart() {
        return new int[]{2 * start[0] + 1, 2 * start[1] + 1};
    }
    public int[] getEnd() {
        return new int[]{2 * end[0] + 1, 2 * end[1] + 1};
    }
    public int getGridSize() { return 2 * size + 1; } // 9 for order=2
}