package com.heroes_task.programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;
import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27, HEIGHT = 21;

    private int index(Unit u) {
        return u.getyCoordinate() * WIDTH + u.getxCoordinate();
    }

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int start = index(attackUnit), end = index(targetUnit);
        int[] prev = new int[WIDTH * HEIGHT];
        Arrays.fill(prev, -1);
        for (Unit u : existingUnitList) {
            if (u.isAlive()) prev[index(u)] = -2;
        }
        prev[end] = -1;
        prev[start] = start;
        // Свободный прямой маршрут уже достигает нижней границы числа шагов.
        List<Edge> direct = new ArrayList<>();
        int sx = start % WIDTH, sy = start / WIDTH;
        direct.add(new Edge(sx, sy));
        while (sy * WIDTH + sx != end) {
            sx += Integer.compare(end % WIDTH, sx);
            sy += Integer.compare(end / WIDTH, sy);
            if (prev[sy * WIDTH + sx] == -2) break;
            direct.add(new Edge(sx, sy));
        }
        if (sy * WIDTH + sx == end) return direct;

        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(start);
        while (!queue.isEmpty() && prev[end] == -1) {
            int cur = queue.remove();
            int x = cur % WIDTH, y = cur / WIDTH;
            for (int ny = Math.max(0, y - 1); ny <= Math.min(HEIGHT - 1, y + 1); ny++) {
                for (int nx = Math.max(0, x - 1); nx <= Math.min(WIDTH - 1, x + 1); nx++) {
                    int next = ny * WIDTH + nx;
                    if (prev[next] != -1) continue;
                    prev[next] = cur;
                    queue.add(next);
                }
            }
        }
        List<Edge> path = new ArrayList<>();
        if (prev[end] == -1) return path;
        for (int i = end; i != start; i = prev[i]) {
            path.add(new Edge(i % WIDTH, i / WIDTH));
        }
        path.add(new Edge(start % WIDTH, start / WIDTH));
        Collections.reverse(path);
        return path;
    }
}
