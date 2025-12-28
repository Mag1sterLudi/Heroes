package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_UNITS_PER_TYPE = 11;
    private static final int BOARD_HEIGHT = 21;

    private Random random = new Random();

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        // Инициализация
        Army army = new Army();
        List<Unit> generatedUnits = new ArrayList<>();
        int totalCost = 0;

        // 1. Сортировка юнитов по эффективности
        // Сначала по атаке/стоимости, затем по здоровью/стоимости для выбора лучших.
        List<Unit> sortedUnits = new ArrayList<>(unitList);
        Collections.sort(sortedUnits, new Comparator<Unit>() {
            @Override
            public int compare(Unit a, Unit b) {
                double effA = (a.getCost() == 0) ? Double.MAX_VALUE : (double) a.getBaseAttack() / a.getCost();
                double effB = (b.getCost() == 0) ? Double.MAX_VALUE : (double) b.getBaseAttack() / b.getCost();
                if (Double.compare(effB, effA) != 0) {
                    return Double.compare(effB, effA);
                }

                double healthEffA = (a.getCost() == 0) ? Double.MAX_VALUE : (double) a.getHealth() / a.getCost();
                double healthEffB = (b.getCost() == 0) ? Double.MAX_VALUE : (double) b.getHealth() / b.getCost();
                return Double.compare(healthEffB, healthEffA);
            }
        });

        // 2. "Жадный" набор армии (жадный алгоритм)
        // Набираем самых эффективных юнитов, пока есть очки и не достигнут лимит на тип.
        Map<String, Integer> typeCount = new HashMap<>();
        for (Unit unit : sortedUnits) {
            String baseType = unit.getUnitType();
            int count = typeCount.getOrDefault(baseType, 0);

            while (count < MAX_UNITS_PER_TYPE && totalCost + unit.getCost() <= maxPoints) {
                Unit newUnit = createUnitCopy(unit, count, -1, -1);
                generatedUnits.add(newUnit);
                totalCost += unit.getCost();
                count++;
                typeCount.put(baseType, count);
            }
        }

        // 3. Подготовка позиций для расстановки
        // Армия компьютера располагается в первых трех колонках (x = 0, 1, 2).
        List<String> availablePositions = new ArrayList<>();
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < BOARD_HEIGHT; y++) {
                availablePositions.add(x + "," + y);
            }
        }

        // 4. Расстановка юнитов на случайные позиции
        Collections.shuffle(availablePositions, random);
        for (Unit unit : generatedUnits) {
            if (!availablePositions.isEmpty()) {
                String pos = availablePositions.remove(0);
                String[] parts = pos.split(",");
                unit.setxCoordinate(Integer.parseInt(parts[0]));
                unit.setyCoordinate(Integer.parseInt(parts[1]));
            } else {
                // На случай, если юнитов больше, чем доступных клеток.
                System.out.println("Warning: Не хватило места для юнита " + unit.getName());
            }
        }

        // Финальное формирование армии
        army.setUnits(generatedUnits);
        army.setPoints(totalCost);
        return army;
    }

    private Unit createUnitCopy(Unit original, int id, int x, int y) {
        String unitName = original.getUnitType() + " " + id;
        return new Unit(
                unitName,
                original.getUnitType(),
                original.getHealth(),
                original.getBaseAttack(),
                original.getCost(),
                original.getAttackType(),
                original.getAttackBonuses(),
                original.getDefenceBonuses(),
                x, y
        );
    }
}