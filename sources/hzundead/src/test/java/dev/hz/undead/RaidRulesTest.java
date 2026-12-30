package dev.hz.undead;

public final class RaidRulesTest{
    private static void check(boolean yes){if(!yes)throw new AssertionError();}
    public static void main(String[] args){
        check(RaidRules.PHASE==400&&RaidRules.PHASES==3&&RaidRules.CAPTURE==1200&&RaidRules.WINDOW==6000&&RaidRules.RESPAWN==2400);
        check(RaidRules.Tool.PICKS.ticks(0)==600&&RaidRules.Tool.PICKS.ticks(9)==900&&RaidRules.Tool.PICKS.ticks(27)==1200);
        check(RaidRules.Tool.DECODER.ticks(0)==400&&RaidRules.Tool.DECODER.ticks(9)==600&&RaidRules.Tool.DECODER.ticks(27)==800);
        check(RaidRules.Tool.CHARGE.ticks(0)==160&&RaidRules.Tool.CHARGE.ticks(9)==200&&RaidRules.Tool.CHARGE.ticks(27)==300);
        check(RaidRules.overlaps(-10,-10,32,22,22,23,23)&&!RaidRules.overlaps(-10,-10,32,23,22,24,23));
        System.out.println("Three capture phases, tool timing, raid expiry and bed delay passed");
    }
}
