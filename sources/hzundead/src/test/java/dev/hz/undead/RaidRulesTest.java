package dev.hz.undead;

public final class RaidRulesTest{
    private static void check(boolean yes){if(!yes)throw new AssertionError();}
    public static void main(String[] args){
        check(RaidRules.superior(1,0)&&!RaidRules.superior(1,1));
        check(RaidRules.superior(2,1)&&!RaidRules.superior(2,2)&&!RaidRules.superior(1,2)&&!RaidRules.superior(0,0));
        check(RaidRules.Tool.PICKS.ticks(9)==300&&RaidRules.Tool.PICKS.ticks(27)==600);
        check(RaidRules.Tool.DECODER.ticks(9)==160&&RaidRules.Tool.DECODER.ticks(27)==300);
        check(RaidRules.Tool.CHARGE.ticks(9)==60&&RaidRules.Tool.CHARGE.ticks(27)==100);
        check(RaidRules.SUPPRESSION+RaidRules.CAPTURE>RaidRules.Tool.PICKS.ticks(27));
        check(RaidRules.overlaps(-10,-10,32,22,22,23,23)&&!RaidRules.overlaps(-10,-10,32,23,22,24,23));
        System.out.println("Raid superiority, tool timing, capture phases, protected region boundary passed");
    }
}
