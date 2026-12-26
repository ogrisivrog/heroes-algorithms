package com.heroes_task.programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;
import java.util.*;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {
    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        Unit[] front = new Unit[21];
        for (List<Unit> row : unitsByRow) {
            for (Unit u : row) {
                if (u == null || !u.isAlive()) continue;
                int y = u.getyCoordinate();
                Unit old = front[y];
                if (old == null || (isLeftArmyTarget
                        ? u.getxCoordinate() > old.getxCoordinate()
                        : u.getxCoordinate() < old.getxCoordinate())) {
                    front[y] = u;
                }
            }
        }
        List<Unit> result = new ArrayList<>();
        for (Unit u : front) {
            if (u != null) result.add(u);
        }
        return result;
    }
}
