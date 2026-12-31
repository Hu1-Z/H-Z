package dev.hz.undead;

public final class HearthMathTest {
    private static void check(boolean value,String label){if(!value)throw new AssertionError(label);}
    public static void main(String[] args){
        EliteRulesTest.run();
        SiegeRulesTest.run();
        check(HearthMath.covers(32,16,-32),"inclusive protection boundaries");
        check(!HearthMath.covers(33,0,0)&&!HearthMath.covers(0,17,0),"outside protection");
        check(HearthMath.overlaps(64,32,-64)&&!HearthMath.overlaps(65,0,0),"overlap boundaries");
        check(HearthMath.normalize(180000)==180600,"warm");
        check(HearthMath.normalize(252000)==251400,"cool");
        check(HearthMath.normalize(215999)==216000&&HearthMath.normalize(216001)==216000,"no overshoot");
        check(HearthMath.normalize(216000)==216000,"normal stable");
        check(Math.abs(HearthMath.percent(2,574,25)-30.96)<0.00001,"infection sample");
        check(HearthMath.percent(2,0,25)==8.0&&HearthMath.percent(8,0,0)==0&&HearthMath.percent(30,0,25)==100,"diagnostic bounds");
        double noon=NightThreatMath.nightFactor(6000),midnight=NightThreatMath.nightFactor(18000);
        check(noon<0.001&&midnight>0.999,"smooth day/night endpoints");
        check(Math.abs(NightThreatMath.nightFactor(0)-0.5)<0.001,"dawn transition");
        check(NightThreatMath.detectionRange(0,false,false,false)==16.0,"day sight range");
        check(NightThreatMath.detectionRange(1,false,false,false)==36.0,"night sight range");
        check(NightThreatMath.detectionRange(1,true,false,false)<36.0,"crouch reduces visibility");
        check(NightThreatMath.detectionRange(1,false,true,false)>36.0,"sprinting increases visibility");
        check(NightThreatMath.detectionRange(1,false,false,true)<16.0,"invisibility reduces visibility");
        check(NightThreatMath.memoryTicks(1)>NightThreatMath.memoryTicks(0),"night memory lasts longer");
        check(NightThreatMath.alertRadius(1)>NightThreatMath.alertRadius(0),"night group alert radius");
        check(NightThreatMath.detectionRange(1,true,false,false,true,true)==6.75,"combined cover and stealth");
        check(NightThreatMath.detectionRange(0,true,false,false,true,true)==3.0,"day cover and stealth");
        check(NightThreatMath.speedBonus(noon)==0&&NightThreatMath.speedBonus(midnight)==0.35,"night movement modifier");
        check(NightThreatMath.damageBonus(noon)==0&&NightThreatMath.damageBonus(midnight)==0.15,"night attack modifier");
        check(NightThreatMath.memoryTicks(noon)==300&&NightThreatMath.memoryTicks(midnight)==800,"search duration");
        check(NightThreatMath.searchRadius(noon)==8&&NightThreatMath.searchRadius(midnight)==16,"search radius");
        check(NightThreatMath.explosionRange(2)==112&&NightThreatMath.explosionRange(4)==128&&NightThreatMath.explosionRange(8)==144,"detonation alert radius");
        check(NightThreatMath.explosionRange(Float.NaN)==0&&NightThreatMath.explosionRange(0)==0,"invalid detonation");
        System.out.println("Hearth and NightThreat math tests passed");
    }
}
