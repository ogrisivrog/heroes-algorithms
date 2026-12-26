package com.heroes_task.programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;
import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {
    private static final int TYPE_LIMIT = 11;
    private static final int HEIGHT = 21;

    private int compare(Unit a, Unit b) {
        long ca = a.getCost(), cb = b.getCost();
        int attack = Long.compare(b.getBaseAttack() * ca, a.getBaseAttack() * cb);
        if (attack != 0) return attack;
        int health = Long.compare(b.getHealth() * ca, a.getHealth() * cb);
        return health != 0 ? health : a.getUnitType().compareTo(b.getUnitType());
    }

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> result = new ArrayList<>();
        List<Unit> types = new ArrayList<>(unitList);
        types.sort(this::compare);
        Set<String> used = new HashSet<>();
        int points = 0;
        for (Unit type : types) {
            int cost = type.getCost();
            if (cost <= 0 || !used.add(type.getUnitType())) continue;
            int count = Math.min(TYPE_LIMIT, (maxPoints - points) / cost);
            for (int i = 1; i <= count && result.size() < 3 * HEIGHT; i++) {
                int pos = result.size();
                result.add(new Unit(type.getUnitType() + " " + i, type.getUnitType(),
                        type.getHealth(), type.getBaseAttack(), cost, type.getAttackType(),
                        type.getAttackBonuses(), type.getDefenceBonuses(),
                        2 - pos / HEIGHT, pos % HEIGHT));
                points += cost;
            }
        }
        Army army = new Army();
        army.setUnits(result);
        army.setPoints(points);
        return army;
    }
}
