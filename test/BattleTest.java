import com.battle.heroes.army.*;
import com.battle.heroes.army.programs.*;
import com.battle.heroes.army.programs.computer.ComputerArcherProgram;
import com.battle.heroes.army.programs.user.UserArcherProgram;
import com.battle.heroes.util.GameSpeedUtil;
import com.heroes_task.programs.*;
import java.util.*;

public class BattleTest {
    static Unit type(String name, int hp, int attack, int cost) {
        return new Unit(name, name, hp, attack, cost, "Close combat", Map.of(), Map.of(), 0, 0);
    }

    static Unit at(int x, int y) {
        Unit u = type("Test", 10, 2, 20);
        u.setxCoordinate(x);
        u.setyCoordinate(y);
        return u;
    }

    static void preset() {
        var g = new GeneratePresetImpl();
        Unit archer = type("Archer", 10, 2, 20);
        var types = List.of(archer, type("Swordsman",20,3,40),
                type("Pikeman",15,4,30), type("Knight",30,5,50));
        assert g.generate(types, 19).getUnits().isEmpty();
        assert g.generate(List.of(), 1500).getPoints() == 0;
        assert g.generate(List.of(archer,archer), 1000).getUnits().size() == 11;
        Army a = g.generate(types, 1500);
        Set<String> names = new HashSet<>(), cells = new HashSet<>();
        Map<String,Integer> counts = new HashMap<>();
        int attack = 0, cost = 0;
        for (Unit u : a.getUnits()) {
            assert names.add(u.getName());
            assert cells.add(u.getxCoordinate()+","+u.getyCoordinate());
            assert u.getxCoordinate() >= 0 && u.getxCoordinate() <= 2;
            assert u.getyCoordinate() >= 0 && u.getyCoordinate() <= 20;
            assert counts.merge(u.getUnitType(),1,Integer::sum) <= 11;
            attack += u.getBaseAttack();
            cost += u.getCost();
        }
        assert cost == a.getPoints() && cost == 1500 && attack == 151;
        assert a.getUnits().get(0).getUnitType().equals("Pikeman");
        assert a.getUnits().get(11).getUnitType().equals("Knight");
        System.out.println(counts + " points=" + cost + " attack=" + attack);
    }

    static void front() {
        var f = new SuitableForAttackUnitsFinderImpl();
        Unit a = at(0,0), b = at(2,0), c = at(1,1);
        assert f.getSuitableUnits(List.of(List.of(a),List.of(c),List.of(b)), true).equals(List.of(b,c));
        b.setAlive(false);
        assert f.getSuitableUnits(List.of(List.of(b),List.of(a)),true).equals(List.of(a));
        Unit d = at(24,20), e = at(26,20);
        assert f.getSuitableUnits(List.of(List.of(e),List.of(),List.of(d)),false).equals(List.of(d));
        assert f.getSuitableUnits(List.of(),false).isEmpty();
    }

    static void path() {
        var f = new UnitTargetPathFinderImpl();
        Unit a = at(0,0), b = at(2,2), wall = at(1,1);
        assert f.getTargetPath(a,a,List.of(a)).size() == 1;
        var path = f.getTargetPath(a,b,List.of(a,b,wall));
        assert path.size() == 4;
        assert path.get(0).getX()==0 && path.get(0).getY()==0;
        assert path.get(3).getX()==2 && path.get(3).getY()==2;
        for (int i=1; i<path.size(); i++) {
            Edge p = path.get(i-1), q = path.get(i);
            assert Math.max(Math.abs(p.getX()-q.getX()),Math.abs(p.getY()-q.getY())) == 1;
            assert q.getX()!=1 || q.getY()!=1;
        }
        assert f.getTargetPath(a,b,List.of(wall,at(0,1),at(1,0))).isEmpty();
        wall.setAlive(false);
        assert f.getTargetPath(a,b,List.of(wall)).size()==3;
        assert f.getTargetPath(a,at(26,20),List.of()).size()==27;
    }

    static void simulate() throws Exception {
        var battle = new SimulateBattleImpl();
        var field = battle.getClass().getDeclaredField("printBattleLog");
        field.setAccessible(true);
        List<String> log = new ArrayList<>();
        field.set(battle, (PrintBattleLog)(u,t) -> log.add(u.getName()));
        Unit a = type("A",10,6,1), b = type("B",10,2,1), c = type("C",10,4,1);
        Army first = new Army(List.of(b,a)), second = new Army(List.of(c));
        var speed = new GameSpeedUtil(0);
        for (Unit u : first.getUnits()) u.setProgram(new UserArcherProgram(u,first,second,speed));
        c.setProgram(new ComputerArcherProgram(c,second,first,speed));
        battle.simulate(first,new Army());
        assert log.isEmpty();
        battle.simulate(first,second);
        assert log.equals(List.of("A","C","B","A")) : log;
        assert !c.isAlive();
        Unit idle = at(0,0);
        idle.setProgram(new Program(idle,first,second,speed) {
            public Unit attack() { return null; }
        });
        Unit other = at(26,0);
        other.setProgram(new Program(other,second,first,speed) {
            public Unit attack() { return null; }
        });
        battle.simulate(new Army(List.of(idle)),new Army(List.of(other)));
        log.clear();
        Unit weak = type("weak",1,1,1), fast = type("fast",2,3,1), slow = type("slow",5,2,1);
        Army team = new Army(List.of(fast,weak)), enemy = new Army(List.of(slow));
        fast.setProgram(new UserArcherProgram(fast,team,enemy,speed));
        weak.setProgram(new UserArcherProgram(weak,team,enemy,speed));
        slow.setProgram(new Program(slow,enemy,team,speed) {
            public Unit attack() {
                weak.setHealth(0);
                return weak;
            }
        });
        battle.simulate(team,enemy);
        assert log.equals(List.of("fast","slow","fast")) && !weak.isAlive();
        log.clear();
        Unit last = type("last",1,5,1), guard = type("guard",1,2,1);
        Army one = new Army(List.of(last)), two = new Army(List.of(guard));
        last.setProgram(new Program(last,one,two,speed) {
            public Unit attack() {
                last.setHealth(0);
                guard.setHealth(0);
                return guard;
            }
        });
        guard.setProgram(new UserArcherProgram(guard,two,one,speed));
        battle.simulate(one,two);
        assert !last.isAlive() && !guard.isAlive() && log.equals(List.of("last"));
        for (int i=0;i<100;i++) {
            Army x = new Army(), y = new Army();
            for (int k=0;k<44;k++) {
                Unit u=at(26-k/21,k%21), v=at(k/21,k%21);
                x.getUnits().add(u);
                y.getUnits().add(v);
                u.setProgram(new UserArcherProgram(u,x,y,speed));
                v.setProgram(new ComputerArcherProgram(v,y,x,speed));
            }
            battle.simulate(x,y);
            assert x.getUnits().stream().noneMatch(Unit::isAlive) != y.getUnits().stream().noneMatch(Unit::isAlive);
            log.clear();
        }
    }

    public static void main(String[] args) throws Exception {
        preset();
        front();
        path();
        simulate();
        CrossCheck.run();
        System.out.println("OK: preset, front, path, battle, 100 battles (44 vs 44)");
    }
}
