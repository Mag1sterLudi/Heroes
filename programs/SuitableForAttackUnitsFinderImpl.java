package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> suitableUnits = new ArrayList<>();

        // Проходим по каждому ряду юнитов противника.
        for (List<Unit> row : unitsByRow) {
            for (int i = 0; i < row.size(); i++) {
                Unit unit = row.get(i);

                if (unit == null || !unit.isAlive()) {
                    continue;
                }

                // Логика "стенка на стенку".
                if (isLeftArmyTarget) {
                    // Если атакуем левую армию (компьютера), ищем юнитов, не прикрытых справа.
                    if (isNotBlockedRight(row, i)) {
                        suitableUnits.add(unit);
                    }
                } else {
                    // Если атакуем правую армию (игрока), ищем юнитов, не прикрытых слева.
                    if (isNotBlockedLeft(row, i)) {
                        suitableUnits.add(unit);
                    }
                }
            }
        }
        return suitableUnits;
    }

    // Проверяет, есть ли живые союзники слева от юнита в том же ряду.
    private boolean isNotBlockedLeft(List<Unit> row, int unitIndex) {
        for (int i = 0; i < unitIndex; i++) {
            Unit u = row.get(i);
            if (u != null && u.isAlive()) {
                return false; // Заблокирован
            }
        }
        return true; // Не заблокирован
    }

    // Проверяет, есть ли живые союзники справа от юнита в том же ряду.
    private boolean isNotBlockedRight(List<Unit> row, int unitIndex) {
        for (int i = unitIndex + 1; i < row.size(); i++) {
            Unit u = row.get(i);
            if (u != null && u.isAlive()) {
                return false; // Заблокирован
            }
        }
        return true; // Не заблокирован
    }
}