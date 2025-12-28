package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.*;

public class SimulateBattleImpl implements SimulateBattle {

    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        List<Unit> playerUnits = playerArmy.getUnits();
        List<Unit> computerUnits = computerArmy.getUnits();

        // Основной цикл боя: продолжается, пока в обеих армиях есть живые юниты.
        while (hasAliveUnits(playerUnits) && hasAliveUnits(computerArmy.getUnits())) {

            // Подготовка к раунду
            List<Unit> allUnits = new ArrayList<>();
            allUnits.addAll(playerUnits);
            allUnits.addAll(computerArmy.getUnits());

            // Удаляем мертвых юнитов с помощью итератора, чтобы они не участвовали в раунде.
            Iterator<Unit> iterator = allUnits.iterator();
            while (iterator.hasNext()) {
                Unit u = iterator.next();
                if (!u.isAlive()) {
                    iterator.remove();
                }
            }

            // Сортируем юнитов по инициативе (атаке), чтобы самые сильные ходили первыми.
            Collections.sort(allUnits, new Comparator<Unit>() {
                @Override
                public int compare(Unit u1, Unit u2) {
                    return Integer.compare(u2.getBaseAttack(), u1.getBaseAttack());
                }
            });

            // Фаза атак в раунде
            for (Unit attacker : allUnits) {
                // Пропускаем ход, если юнит был убит до своей очереди в этом раунде.
                if (!attacker.isAlive()) {
                    continue;
                }

                // Юнит выполняет логику атаки.
                Unit target = attacker.getProgram().attack();

                if (printBattleLog != null) {
                    printBattleLog.printBattleLog(attacker, target);
                }

                // Проверяем после каждой атаки, не закончился ли бой, чтобы прервать раунд.
                if (!hasAliveUnits(playerUnits) || !hasAliveUnits(computerUnits)) {
                    return; // Завершаем симуляцию.
                }
            }
        }
    }

    // Вспомогательный метод для проверки, есть ли живые юниты в списке.
    private boolean hasAliveUnits(List<Unit> units) {
        for (Unit unit : units) {
            if (unit.isAlive()) {
                return true;
            }
        }
        return false;
    }
}