package dev.hz.undead;

final class SiegeRulesTest {
    private static void check(boolean b,String label){if(!b)throw new AssertionError(label);}
    static void run(){
        for(String glass:new String[]{"glass","glass_pane","tinted_glass","red_stained_glass","blue_stained_glass_pane"})
            check(SiegeRules.glass("minecraft",glass),"allowed "+glass);
        for(String block:new String[]{"iron_door","oak_fence","stone","oak_trapdoor","glass_bottle","sea_lantern"})
            check(!SiegeRules.glass("minecraft",block),"protected "+block);
        check(!SiegeRules.glass("othermod","glass"),"explicit vanilla glass only");
        check(!SiegeRules.allowedRegion(true,true,true)&&!SiegeRules.allowedRegion(false,true,false)
                &&SiegeRules.allowedRegion(false,true,true)&&SiegeRules.allowedRegion(false,false,false),"zone permissions");
        check(SiegeRules.stage(1,4)==2&&SiegeRules.stage(4,4)==9,"cracks");
        check(SiegeRules.strength(null,false)==1&&SiegeRules.strength(EliteRules.Mutant.BRUTE,false)==3
                &&SiegeRules.strength(EliteRules.Mutant.MUTANT_BRUTE,false)==4,"siege strength");
        check(SiegeRules.crosses(-2,.5,3,.5,0,0,1,1)&&!SiegeRules.crosses(-2,2,3,2,0,0,1,1)
                &&SiegeRules.crosses(.5,.5,.5,.5,0,0,1,1),"SAFE sweep through 1 block");
        check(!SiegeRules.crosses(-2,1.01,2,1.01,0,0,1,1),"parallel outside");
        check(LeapArc.ledge(6,6,22)==null&&LeapArc.ledge(12,3,26)==null,"bounded high jump");
        // Side-view geometry: 3-block wall and raised one-block lip, then a 4-block high landing.
        // Stalker width .86 and height 2.1. Check each swept step, as the game goal does.
        boolean feasible=false;
        for(double back=2;back<=5;back+=.25)for(int ticks:new int[]{18,22,26,28}){
            LeapArc a=LeapArc.ledge(back+1.5,4,ticks);
            if(a==null)continue;
            double prevX=-back,prevY=0;boolean clear=true;
            for(int i=1;i<=ticks;i++){
                double x=-back+a.forward(i),y=a.up(i);
                double minX=Math.min(prevX,x)-.43,maxX=Math.max(prevX,x)+.43;
                double minY=Math.min(prevY,y)+.012,maxY=Math.max(prevY,y)+2.088;
                if(maxX>0&&minX<2&&minY<3&&maxY>0 || maxX>-1&&minX<2&&minY<4&&maxY>3){clear=false;break;}
                prevX=x;prevY=y;
            }
            if(clear)feasible=true;
        }
        check(feasible,"physical arc over a 4-block lip");
        System.out.println("Siege rules, SAFE boundary, high jump geometry passed");
    }
}
