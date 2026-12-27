import java.util.*;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.heroes_task.programs.*;

class CrossCheck {
    static int distance(boolean[][] wall) {
        int[][] d = new int[27][21];
        for (int[] row : d) Arrays.fill(row, Integer.MAX_VALUE);
        d[0][0] = 0;
        PriorityQueue<int[]> q = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        q.add(new int[]{0,0,0});
        while (!q.isEmpty()) {
            int[] p = q.remove();
            int x = p[1], y = p[2];
            if (x == 26 && y == 20) return p[0];
            for (int i=-1; i<=1; i++) {
                for (int j=-1; j<=1; j++) {
                    int a=x+i, b=y+j;
                    if (a<0 || a>=27 || b<0 || b>=21 || wall[a][b]) continue;
                    if (d[a][b] > p[0]+1) {
                        d[a][b] = p[0]+1;
                        q.add(new int[]{d[a][b],a,b});
                    }
                }
            }
        }
        return -1;
    }

    static void checkBudgets() {
        var types = List.of(BattleTest.type("Archer",10,2,20),
                BattleTest.type("Swordsman",20,3,40), BattleTest.type("Pikeman",15,4,30),
                BattleTest.type("Knight",30,5,50));
        int[] bestAttack = new int[1541], bestHealth = new int[1541];
        for (int a=0; a<=11; a++)
            for (int k=0; k<=11; k++)
                for (int p=0; p<=11; p++)
                    for (int s=0; s<=11; s++) {
                        int cost = 20*a+50*k+30*p+40*s;
                        int attack = 2*a+5*k+4*p+3*s;
                        int health = 10*a+30*k+15*p+20*s;
                        if (attack > bestAttack[cost] ||
                                (attack == bestAttack[cost] && health > bestHealth[cost])) {
                            bestAttack[cost] = attack;
                            bestHealth[cost] = health;
                        }
                    }
        var generator = new GeneratePresetImpl();
        for (int b = 0; b <= 1540; b++) {
            if (b > 0 && (bestAttack[b-1] > bestAttack[b] ||
                    (bestAttack[b-1] == bestAttack[b] && bestHealth[b-1] > bestHealth[b]))) {
                bestAttack[b] = bestAttack[b-1];
                bestHealth[b] = bestHealth[b-1];
            }
            var army = generator.generate(types,b);
            var units = army.getUnits();
            assert army.getPoints() <= b && army.getPoints() == units.stream().mapToInt(Unit::getCost).sum();
            assert units.stream().mapToInt(Unit::getBaseAttack).sum() == bestAttack[b] : b;
            assert units.stream().mapToInt(Unit::getHealth).sum() == bestHealth[b] : b;
            for (Unit type : types)
                assert units.stream().filter(u -> u.getUnitType().equals(type.getUnitType())).count() <= 11;
        }
        assert bestAttack[1490] == 149 && bestAttack[1500] == 151;
        System.out.println("OK: 20736 compositions, 1541 budgets, attack and health");
    }

    static void run() {
        checkBudgets();
        var finder = new UnitTargetPathFinderImpl();
        Random random = new Random(42);
        int found = 0;
        for (int t=0; t<500; t++) {
            boolean[][] wall = new boolean[27][21];
            List<Unit> units = new ArrayList<>();
            for (int x=0; x<27; x++) {
                for (int y=0; y<21; y++) {
                    if ((x==0 && y==0) || (x==26 && y==20)) continue;
                    if (random.nextInt(100) < t%75) {
                        wall[x][y] = true;
                        units.add(BattleTest.at(x,y));
                    }
                }
            }
            List<Edge> path = finder.getTargetPath(BattleTest.at(0,0), BattleTest.at(26,20), units);
            assert path.size() == distance(wall)+1 : t;
            if (path.isEmpty()) continue;
            found++;
            int x=0, y=0;
            for (Edge e : path) {
                assert !wall[e.getX()][e.getY()];
                assert Math.max(Math.abs(x-e.getX()),Math.abs(y-e.getY())) <= 1;
                x=e.getX();
                y=e.getY();
            }
            assert x==26 && y==20;
        }
        System.out.println("Dijkstra: 500 maps, reachable=" + found + ", blocked=" + (500-found));
    }
}
