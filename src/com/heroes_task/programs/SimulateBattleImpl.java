package com.heroes_task.programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;
import java.util.*;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog;

    private List<Unit> fighters(Army army) {
        List<Unit> units = new ArrayList<>();
        for (Unit unit : army.getUnits()) {
            if (unit.isAlive() && unit.getProgram() != null) units.add(unit);
        }
        return units;
    }

    private Queue<Unit> order(List<Unit> units) {
        units.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());
        return new ArrayDeque<>(units);
    }

    private Unit next(Queue<Unit> queue) {
        while (!queue.isEmpty()) {
            Unit u = queue.remove();
            if (u.isAlive()) return u;
        }
        return null;
    }

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        List<Unit> players = fighters(playerArmy);
        List<Unit> computers = fighters(computerArmy);
        while (!players.isEmpty() && !computers.isEmpty()) {
            Queue<Unit> left = order(players), right = order(computers);
            int p = players.size(), c = computers.size();
            boolean playerTurn = left.element().getBaseAttack() >= right.element().getBaseAttack();
            boolean hit = false;
            while (p > 0 && c > 0) {
                Unit attacker = next(playerTurn ? left : right);
                if (attacker == null) {
                    playerTurn = !playerTurn;
                    attacker = next(playerTurn ? left : right);
                }
                if (attacker == null) break;
                Unit target = attacker.getProgram().attack();
                if (target != null) {
                    hit = true;
                    if (target.getHealth() <= 0) target.setAlive(false);
                    if (!target.isAlive() && target.getProgram() != null) {
                        if (playerTurn) c--;
                        else p--;
                    }
                    if (printBattleLog != null) printBattleLog.printBattleLog(attacker, target);
                }
                if (attacker.getHealth() <= 0) attacker.setAlive(false);
                if (!attacker.isAlive()) {
                    if (playerTurn) p--;
                    else c--;
                }
                playerTurn = !playerTurn;
            }
            if (!hit) break;
            players.removeIf(u -> !u.isAlive());
            computers.removeIf(u -> !u.isAlive());
        }
    }
}
