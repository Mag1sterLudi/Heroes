package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.EdgeDistance;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    // Возможные направления движения (8 направлений, включая диагонали).
    private static final int[][] DIRECTIONS = {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1},
            {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        // Быстрая проверка - если старт и цель совпадают, возвращаем путь из одной точки.
        if (startX == targetX && startY == targetY) {
            return Collections.singletonList(new Edge(startX, startY));
        }

        // 1. Создаем карту препятствий
        // Заносим в Set координаты всех живых юнитов, кроме атакующего и цели.
        Set<String> occupiedCells = new HashSet<>();
        for (Unit unit : existingUnitList) {
            if (unit.isAlive() && unit != attackUnit && unit != targetUnit) {
                occupiedCells.add(unit.getxCoordinate() + "," + unit.getyCoordinate());
            }
        }

        // 2. Инициализация структур для алгоритма поиска пути (Алгоритм Дейкстры)
        int[][] distances = new int[WIDTH][HEIGHT]; // Массив для хранения кратчайших расстояний
        for (int[] row : distances) {
            Arrays.fill(row, Integer.MAX_VALUE);
        }
        distances[startX][startY] = 0;

        Edge[][] predecessors = new Edge[WIDTH][HEIGHT]; // Массив для восстановления пути

        // Очередь с приоритетом для выбора следующей клетки с наименьшим расстоянием.
        PriorityQueue<EdgeDistance> queue = new PriorityQueue<>(new Comparator<EdgeDistance>() {
            @Override
            public int compare(EdgeDistance o1, EdgeDistance o2) {
                return Integer.compare(o1.getDistance(), o2.getDistance());
            }
        });
        queue.add(new EdgeDistance(startX, startY, 0));

        boolean pathFound = false;

        // Основной цикл алгоритма: пока есть клетки для рассмотрения
        while (!queue.isEmpty()) {
            EdgeDistance current = queue.poll();
            int x = current.getX();
            int y = current.getY();

            // Если достигли цели, выходим из цикла.
            if (x == targetX && y == targetY) {
                pathFound = true;
                break;
            }

            // Оптимизация: если мы уже нашли более короткий путь к этой клетке, пропускаем ее.
            if (current.getDistance() > distances[x][y]) {
                continue;
            }

            // Проверяем все 8 соседних клеток.
            for (int[] dir : DIRECTIONS) {
                int nx = x + dir[0];
                int ny = y + dir[1];

                // Проверка выхода за пределы поля и наличия препятствий.
                if (nx < 0 || nx >= WIDTH || ny < 0 || ny >= HEIGHT || occupiedCells.contains(nx + "," + ny)) {
                    continue;
                }

                // Если нашли более короткий путь к соседу, обновляем информацию.
                int newDistance = distances[x][y] + 1;
                if (newDistance < distances[nx][ny]) {
                    distances[nx][ny] = newDistance;
                    predecessors[nx][ny] = new Edge(x, y); // Запоминаем, откуда пришли.
                    queue.add(new EdgeDistance(nx, ny, newDistance));
                }
            }
        }

        // Если путь не найден, возвращаем пустой список.
        if (!pathFound) {
            return Collections.emptyList();
        }

        // 3. Восстанавливаем путь от цели к старту
        List<Edge> path = new ArrayList<>();
        int currX = targetX;
        int currY = targetY;

        // Идем в обратном порядке по массиву "предшественников" (predecessors).
        while (currX != startX || currY != startY) {
            path.add(new Edge(currX, currY));
            Edge prev = predecessors[currX][currY];
            if (prev == null) break; // Безопасность на случай ошибки
            currX = prev.getX();
            currY = prev.getY();
        }

        path.add(new Edge(startX, startY));
        Collections.reverse(path); // Переворачиваем путь, чтобы он шел от старта к цели.

        return path;
    }
}