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

    static void run() {
        int best = 0;
        for (int a=0; a<=11; a++)
            for (int k=0; k<=11; k++)
                for (int p=0; p<=11; p++)
                    for (int s=0; s<=11; s++)
                        if (20*a+50*k+30*p+40*s <= 1500)
                            best = Math.max(best,2*a+5*k+4*p+3*s);
        assert best == 151;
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
