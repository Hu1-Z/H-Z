package dev.hz.undead;

public final class Alpha5RulesTest {
    private static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);}
    public static void main(String[] args){
        int zombie=0,infected=0;
        for(int i=0;i<100;i++){
            if(ZombieMix.next(zombie,infected))infected++;else zombie++;
            check(infected==ZombieMix.target(i+1),"rounded body ratio "+i);
        }
        check(zombie==80&&infected==20,"100 bodies");
        check(ZombieMix.next(80,10)&&!ZombieMix.next(60,40),"natural filling corrects deficit, not forced removal");
        check(BileArc.choose(3,0,true)==BileArc.Attack.SPRAY,"near");
        check(BileArc.choose(12,0,true)==BileArc.Attack.DIRECT,"visible far");
        check(BileArc.choose(8,0,false)==BileArc.Attack.LOB,"remembered target");
        check(BileArc.choose(2.0,0,false)==BileArc.Attack.LOB,"close obstructed fence");
        check(BileArc.lobAllowed(10,9)&&BileArc.lobAllowed(10,-9),"roofs and low ground");
        check(!BileArc.lobAllowed(16,0)&&!BileArc.lobAllowed(3,30),"bounded trajectory");
        for(double rise:new double[]{-9,0,9})for(double h:new double[]{2,3.8,5.6,7.2}){
            check(BileArc.lift(0,h)==0&&BileArc.lift(1,h)==0,"arc endpoints");
            check(Math.abs(rise*.5+BileArc.lift(.5,h)-(rise*.5+h))<1e-8,"arc relative to target elevation");
            check(BileArc.steps(15,h)<=48,"bounded collision samples");
        }
        int[] counts={0,0,1,2,3,4,1};
        int[] totals={1,5,7,10,12,14,1};
        for(int i=0;i<totals.length;i++){
            var members=HordePlan.members(i);
            check(members.size()==totals[i]&&java.util.Collections.frequency(members,HordePlan.INFECTED)==counts[i],"horde "+i);
        }
        System.out.println("Alpha 5 rounded regional ratio, exact horde totals, and bounded relative acid arc passed");
    }
}
