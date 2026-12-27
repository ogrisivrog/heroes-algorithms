import com.battle.heroes.loader.ClassLoader;
import com.battle.heroes.army.*;
import com.battle.heroes.army.programs.*;
import com.battle.heroes.army.programs.computer.*;
import com.battle.heroes.army.programs.user.*;
import com.battle.heroes.util.GameSpeedUtil;
import java.util.*;
class Integration {
  public static void main(String[] args) throws Exception {
    var g=ClassLoader.getGeneratePreset();
    var f=ClassLoader.getSuitableForAttackUnitsFinder();
    var p=ClassLoader.getUnitTargetPathFinder();
    var s=ClassLoader.getSimulateBattle();
    System.out.println(List.of(g,f,p,s));
    var speed = new GameSpeedUtil(0);
    List<Unit> types = new ArrayList<>();
    types.add(new Unit("Knight","Knight",30,5,50,"Close combat",Map.of(),Map.of(),0,0));
    types.add(new Unit("Archer","Archer",10,2,20,"Range combat",Map.of(),Map.of(),0,0));
    types.add(new Unit("Swordsman","Swordsman",20,3,40,"Close combat",Map.of(),Map.of(),0,0));
    types.add(new Unit("Pikeman","Pikeman",15,4,30,"Close combat",Map.of(),Map.of(),0,0));
    Army x=new Army(), y=g.generate(types,1500);
    // У игрока на одного всадника меньше и на одного мечника больше.
    for (Unit t : types) {
        int count = t.getUnitType().equals("Knight") ? 10 : 11;
        for (int i=1; i<=count; i++) {
            int pos = x.getUnits().size();
            x.getUnits().add(new Unit("Player " + t.getUnitType() + " " + i,
                    t.getUnitType(),t.getHealth(),t.getBaseAttack(),t.getCost(),
                    t.getAttackType(),Map.of(),Map.of(),pos / 21,pos % 21));
            x.setPoints(x.getPoints() + t.getCost());
        }
    }
    if (x.getPoints()!=1490 || x.getUnits().size()!=43) throw new AssertionError();
    if (y.getPoints()!=1500 || y.getUnits().size()!=43) throw new AssertionError();
    for(Unit u:x.getUnits()){
        u.setxCoordinate(26-u.getxCoordinate());
        u.setProgram(switch (u.getUnitType()) {
            case "Archer" -> new UserArcherProgram(u,x,y,speed);
            case "Knight" -> new UserKnightProgram(u,x,y,speed,f,p);
            case "Swordsman" -> new UserSwordsmanProgram(u,x,y,speed,f,p);
            default -> new UserPikemanProgram(u,x,y,speed,f,p);
        });
    }
    for(Unit u:y.getUnits()){
        u.setProgram(switch (u.getUnitType()) {
            case "Archer" -> new ComputerArcherProgram(u,y,x,speed);
            case "Knight" -> new ComputerKnightProgram(u,y,x,speed,f,p);
            case "Swordsman" -> new ComputerSwordsmanProgram(u,y,x,speed,f,p);
            default -> new ComputerPikemanProgram(u,y,x,speed,f,p);
        });
    }
    var log=s.getClass().getDeclaredField("printBattleLog");
    log.setAccessible(true);
    int[] count={0};
    log.set(s,(PrintBattleLog)(a,t)->count[0]++);
    s.simulate(x,y);
    if (count[0] == 0 || (x.getUnits().stream().anyMatch(Unit::isAlive) &&
            y.getUnits().stream().anyMatch(Unit::isAlive))) throw new AssertionError("Incomplete battle");
    System.out.println("Attacks "+count[0]+"; survivors: "+x.getUnits().stream().filter(Unit::isAlive).count()+" vs "+y.getUnits().stream().filter(Unit::isAlive).count());
  }
}
