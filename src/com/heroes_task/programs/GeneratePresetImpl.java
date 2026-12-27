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

    private int[] chooseCounts(List<Unit> types, int budget) {
        int n = types.size();
        int[] best = new int[n];
        long bestAttack = -1, bestHealth = -1;
        // Для четырёх типов есть три решения до последней покупки.
        int choices = Math.min(3, Math.max(0, n - 1));
        for (int mask = 0; mask < (1 << choices); mask++) {
            int[] counts = new int[n];
            int money = budget, slots = 3 * HEIGHT;
            long attack = 0, health = 0;
            for (int i = 0; i < n && slots > 0; i++) {
                Unit type = types.get(i);
                int count = Math.min(Math.min(slots, TYPE_LIMIT), money / type.getCost());
                // Оставляем деньги на следующий тип, если это улучшает весь отряд.
                if (count > 0 && i < choices && (mask & (1 << i)) != 0) count--;
                counts[i] = count;
                slots -= count;
                money -= count * type.getCost();
                attack += (long) count * type.getBaseAttack();
                health += (long) count * type.getHealth();
            }
            if (attack > bestAttack || (attack == bestAttack && health > bestHealth)) {
                bestAttack = attack;
                bestHealth = health;
                best = counts;
            }
        }
        return best;
    }

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        Map<String, Unit> unique = new TreeMap<>();
        for (Unit u : unitList) {
            if (u.getCost() > 0) unique.merge(u.getUnitType(), u,
                    (a, b) -> compare(a, b) <= 0 ? a : b);
        }
        List<Unit> types = new ArrayList<>(unique.values());
        types.sort(this::compare);
        int[] counts = chooseCounts(types, Math.max(0, maxPoints));
        List<Unit> result = new ArrayList<>();
        int points = 0;
        for (int k = 0; k < types.size(); k++) {
            Unit type = types.get(k);
            int cost = type.getCost();
            for (int i = 1; i <= counts[k]; i++) {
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
