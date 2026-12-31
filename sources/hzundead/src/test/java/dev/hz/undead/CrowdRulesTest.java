package dev.hz.undead;

import static dev.hz.undead.CrowdRules.*;

public final class CrowdRulesTest {
    private static void check(boolean value,String what){if(!value)throw new AssertionError(what);}
    private static void near(double a,double b,String what){check(Math.abs(a-b)<.00001,what+": "+a+" != "+b);}
    public static void main(String[] args){
        int front=0b00000111, encircled=0b01010101;
        check(!surrounded(front)&&surrounded(encircled),"same count differs by distribution");
        for(int i=0;i<8;i++){
            int rotated=((encircled<<i)|(encircled>>(8-i)))&255;
            check(surrounded(rotated),"rotation invariance");
            near(pressure(6,6,rotated),.35,"surrounded six");
        }
        check(sector(1,0)==0&&sector(0,1)==2&&sector(-1,0)==4&&sector(0,-1)==6,"world directions");
        near(pressure(2,7,encircled),0,"even heavy solo/duo no crowd slow");
        check(pressure(6,6,front)<pressure(6,6,encircled),"open retreat lane");
        near(pressure(4,4,encircled),.15,"small crowd");
        near(pressure(8,8,encircled),.50,"large crowd");
        near(pressure(12,12,encircled),.60,"critical crowd");
        near(slow(.60,3,true),.80,"movement remains possible");
        near(slow(0,1,false),.18,"single grip");
        near(slow(0,1,true),.30,"leg grip");
        near(chance(1,false,true,false,0,false),.08,"moving solo still low chance");
        near(chance(1,false,false,false,0,false),.18,"stationary solo can grab front");
        near(chance(2,false,false,false,0,false),.22,"pair chance");
        check(!rollSucceeds(.99,3,false,true,false,0,false,1),"two misses allowed");
        check(rollSucceeds(.99,3,false,true,false,0,false,2),"third valid group attempt succeeds");
        check(!rollSucceeds(.99,1,false,true,false,0,false,99),"solo stays probabilistic");
        check(!rollSucceeds(0,8,true,false,true,MAX_HOLDS,true,99),"no override holder cap");
        check(HOLD_TOLERANCE>0,"hold hysteresis");
        check(chance(6,true,false,true,0,false)>chance(6,false,false,false,0,false),"rear/group bonus");
        near(chance(12,true,false,true,MAX_HOLDS,true),0,"fourth holder prohibited");
        check(escapeRequired(1)==3&&escapeRequired(3)==5,"escape budget");
        near(effort(0,0,false),1,"healthy effort");
        check(effort(2,3,true)<effort(2,3,false)&&effort(3,3,true)>=.45,"limb penalty never blocks escape");
        check(canPress(105,100)&&!canPress(104,100),"server input limiter");
        check(!expired(159,100,100)&&expired(160,100,100)&&expired(180,170,100),"holder/group timeout");
        check(ESCAPE_GRACE>=40&&REUSE_TICKS>=HOLD_TICKS,"anti-chain recovery");
        check(ease(0)==0&&ease(1)==1&&ease(.5f)==.5f&&POSE_TIMEOUT>POSE_REFRESH,"animation envelope and fail-safe");
        near(CrowdPoseMath.localX(1,0,0),1,"model left at yaw 0");
        near(CrowdPoseMath.localZ(0,1,0),-1,"model forward at yaw 0");
        near(CrowdPoseMath.localZ(-1,0,Math.PI/2),-1,"model forward at yaw 90");
        near(CrowdPoseMath.aim(0,0,-10,false,11,1.4).pitch(),-Math.PI/2,"forward reach");
        near(CrowdPoseMath.aim(0,0,10,true,11,1.4).pitch(),Math.PI/2,"rear reach");
        check(CrowdPoseMath.aim(5,0,-10,false,11,1.4).yaw()<0,"left arm target");
        var extension=CrowdPoseMath.aim(0,0,-30,false,11,1.4);
        near(extension.dz(),-1.4,"bounded model correction");
        near(CrowdPoseMath.spacing(.6,.6),.86,"humanoid contact spacing");
        near(CrowdPoseMath.approach(2,.86),.11,"bounded approach");
        near(CrowdPoseMath.approach(.2,.86),-.085,"bounded separation");
        near(CrowdPoseMath.approach(.86,.86),0,"stable contact");
        System.out.println("Crowd rules: direction, weight, cap, grip odds, effort, timers, recovery and animation passed");
    }
}
