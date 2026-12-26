package dev.hz.undead;

import java.util.EnumSet;
import static dev.hz.undead.EliteRules.SoundClass.*;

final class EliteRulesTest {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
    private static double range(double dx,double dy) {
        double y=1.14,x=0;
        for(int i=0;i<60 && y>0;i++){x+=dx;y+=dy;dx*=.91;dy=(dy-.08)*.98;}
        return x;
    }
    private static void recoveryCycle() {
        // 80 HP. Wounded again just before the first heal, then dawn before reaching cover.
        int hp=80,lastHit=0,lastHeal=-20;
        boolean retreat=false;
        for(int t=0;t<=850;t++){
            if(t==239){hp-=5;lastHit=t;}
            boolean day=t>=470 && t<650;
            if(CombatMath.heal(t-lastHit,t-lastHeal,day,t>=500) && hp<160){
                lastHeal=t;
                hp=Math.min(160,hp+5);
            }
            retreat=CombatMath.retreat(retreat,hp/160.0);
            if(t==499)check(hp==75 && retreat,"daylight blocks exposed regeneration");
            if(t==500)check(hp==80 && retreat,"first heal in shade");
            if(t==659)check(hp==115 && retreat,"retreat until 75 percent");
            if(t==660)check(hp==120 && !retreat,"search resumes at 75 percent");
        }
        check(hp==160 && !retreat,"healing continues through search");
    }
    private static void stalkerEscape() {
        check(StalkerRules.withinRadius(32*32) && !StalkerRules.withinRadius(32.001*32.001),
                "inclusive shelter range");
        for (int side : new int[]{-1,1}) {
            check(StalkerRules.missedTurn(.67*side,.32*side,0,false)
                    && StalkerRules.missedTurn(-.24*side,.28*side,0,false),"running across an entrance");
            check(!StalkerRules.missedTurn(.76*side,-.32*side,0,false)
                    && !StalkerRules.missedTurn(.67*side,.12*side,0,false),"unrelated opening");
            check(!StalkerRules.missedTurn(.15*side,.14*side,.34,false)
                    && !StalkerRules.missedTurn(0,0,.35,false),"ordinary entry keeps its pace");
            check(StalkerRules.missedTurn(1.4*side,0,0,true)
                    && !StalkerRules.missedTurn(1.6*side,0,0,true),"limited alignment at a jamb");
        }
        var columns = StalkerRules.COLUMNS;
        var seen = new java.util.HashSet<>(columns);
        check(columns.size()==seen.size(),"each column scanned once");
        check(columns.get(0).distance2()==0 && columns.get(112).distance2()<=36,"dense local scan first");
        for (int x=-32;x<=32;x++) for(int z=-32;z<=32;z++)
            if (x*x+z*z<=1024) check(seen.contains(new StalkerRules.Column(x,z)),"missing shelter column");
        check(!StalkerRules.probeDue(4,false) && StalkerRules.probeDue(5,false)
                && !StalkerRules.probeDue(1,true) && StalkerRules.probeDue(2,true),"depart while searching");
        var probes=StalkerRules.PROBES;
        check(probes.size()==36 && new java.util.HashSet<>(probes).size()==36,"bounded daylight probes");
        check(probes.stream().allMatch(c->c.distance2()>=25 && c.distance2()<24*24),"local daylight sweep");
        check(StalkerRules.DUCK_HEIGHT>1 && StalkerRules.DUCK_HEIGHT<2,"duck through a normal doorway");
        double shade=StalkerRules.probeCost(12,0,0,10,true,false);
        check(shade < StalkerRules.probeCost(12,0,1,15,false,false)
                && shade < StalkerRules.probeCost(12,0,0,13,true,false)
                && shade < StalkerRules.probeCost(12,0,0,10,true,true),"prefer shade, avoid doubling back");
        check(StalkerRules.probeCost(12,5,0,11,true,false)<StalkerRules.probeCost(12,-5,0,11,true,false),
                "prefer moving away from danger");
        check(StalkerRules.cornered(true,0,0,true),"close wall allows immediate defence");
        check(StalkerRules.cornered(false,0,4,false),"no path allows defence without wall contact");
        check(StalkerRules.cornered(true,7,0,false),"blocked path allows defence before replanning");
        check(!StalkerRules.cornered(true,2,35,false),"making progress: keep fleeing");
        check(!StalkerRules.cornered(false,0,2,false),"allow initial search");
        check(StalkerRules.FLEE_SPEED==1.78,"restore uncapped 0.5.3 escape factor");
        check(!StalkerRules.separated(5,10) && !StalkerRules.separated(15.99,0)
                && StalkerRules.separated(16,0),"minimum horizontal concealment distance");
        // Body radii of the Stalker and player are .44 + .30. Verify there is no gap to leap range.
        for(int i=0;i<=225;i++){
            double distance=i/100.;
            check(StalkerRules.clawReach(Math.max(0,distance-.74),0,0,1.8,false)
                    || CombatMath.canLeap(distance,0),"close pursuit gap");
        }
        check(StalkerRules.clawReach(1.70,0,0,1.8,true) && !StalkerRules.clawReach(1.70,0,0,1.8,false),
                "small allowance only for a retreating player");
        check(!StalkerRules.clawReach(1.5,1.5,0,1.8,true)
                && !StalkerRules.clawReach(.1,.1,1.5,3.3,true)
                && !StalkerRules.clawReach(.1,.1,-2,0,true),"no diagonal or vertical overreach");
        double slow=StalkerRules.tempo(.30,10,4.2),fast=StalkerRules.tempo(.60,10,4.2);
        check(Math.abs(fast-2*slow)<1e-8,"double velocity doubles sprint cadence");
        var clock=new StalkerRules.Clock();
        clock.advance(0,1);
        double first=clock.advance(3,fast);
        check(clock.advance(3,slow)==first,"duplicate render");
        check(Math.abs(clock.advance(4,slow)-first-slow)<1e-8,"slowdown cannot rewind phase");
        check(clock.advance(0,slow)==0 && clock.advance(1,1)==1,"reset for attack");
        check(StalkerRules.smooth(.5,12)==0,"teleport is not a stride");
        double v=0;
        for(int i=0;i<10;i++)v=StalkerRules.smooth(v,.6);
        check(Math.abs(v-.6)<.001,"interpolated movement");
        for(int i=0;i<3;i++)v=StalkerRules.smooth(v,0);
        check(v==0,"settles at rest");
    }
    private static void senses() {
        for(double night:new double[]{0,.5,1}) for(int bits=0;bits<32;bits++){
            boolean crouch=(bits&1)!=0,sprint=(bits&2)!=0,invisible=(bits&4)!=0;
            boolean cover=(bits&8)!=0,still=(bits&16)!=0;
            double normal=NightThreatMath.detectionRange(night,crouch,sprint,invisible,cover,still);
            double mutant=HunterRules.sight(false,night,crouch,sprint,invisible,cover,still);
            double hunter=HunterRules.sight(true,night,crouch,sprint,invisible,cover,still);
            check(normal<mutant && mutant<hunter && hunter<=56,"sight hierarchy");
        }
        check(NightThreatMath.detectionRange(0,false,false,false,true,true)==6,"ordinary zombie unchanged");
        check(HunterRules.sight(false,0,false,false,false,true,true)>15,"stationary under foliage");
        check(HunterRules.sight(false,0,false,false,false,false,false)==28 &&
                HunterRules.sight(false,1,false,false,false,false,false)==42 &&
                HunterRules.sight(true,1,false,false,false,false,false)==52,"open sight");
        check(!HunterRules.inView(true,25,-1) && HunterRules.inView(true,25,-.1)
                && !HunterRules.inView(false,25,-.1),"rear blind spot and peripheral vision");
        check(HunterRules.hearing(false,false,true,false,false,0)==0 &&
                HunterRules.hearing(true,true,false,false,false,16)==0,"silent crouch and expired steps");
        check(HunterRules.hearing(false,true,false,false,false,5)==20 &&
                HunterRules.hearing(true,true,false,false,false,5)==28 &&
                HunterRules.hearing(true,true,false,false,true,5)<13,"muffled sprint");
        check(HunterRules.scent(false,0,false,false)==0 && HunterRules.scent(false,160,false,false)==0 &&
                HunterRules.scent(true,160,false,false)>0 && HunterRules.scent(true,280,false,false)==0,
                "scent delay and expiration");
        check(HunterRules.scent(true,10,false,false)>HunterRules.scent(true,100,false,false)
                && HunterRules.scent(true,10,true,true)<4,"fading and stealth");
        System.out.println("Hunter sight, footstep attenuation, scent decay, retreat and claw reach passed");
    }
    static void run() {
        senses();
        stalkerEscape();
        recoveryCycle();
        check(EliteRules.ammo("22wmr") == SMALL && EliteRules.ammo("9mm") == SIDEARM
                && EliteRules.ammo("556x45") == RIFLE && EliteRules.ammo("50bmg") == HEAVY, "TACZ profiles");
        check(EliteRules.ammo(null) == UNKNOWN && EliteRules.ammo("custom") == UNKNOWN
                && UNKNOWN.radius(false) == 80 && UNKNOWN.radius(true) == 40, "unknown ammo");
        for (boolean quiet : new boolean[]{false,true})
            check(SMALL.radius(quiet) < SIDEARM.radius(quiet) && SIDEARM.radius(quiet) < RIFLE.radius(quiet)
                    && RIFLE.radius(quiet) < HEAVY.radius(quiet) && HEAVY.radius(quiet) < NightThreatMath.explosionRange(1),
                    "ordered radii");
        for (var group : EliteRules.SoundClass.values())
            check(group.radius(true) > 0 && group.radius(true) < group.radius(false), "suppression " + group);
        for (int w = -2; w <= 8; w++)
            check(EliteRules.validWeight(w) == (w == 1 || w == 2 || w == 4), "ledger weight " + w);
        for(var role:EliteRules.Mutant.values()){
            boolean common=role!=EliteRules.Mutant.MUTANT_BRUTE;
            check(EliteRules.common(role)==common,"common type "+role);
        }
        for(int total:new int[]{95,135,190,290,400}){
            int[] distributed=EliteRules.commonWeights(total,new boolean[]{true,true,true,true,true,true,true});
            check(java.util.Arrays.stream(distributed).sum()==total,"preserve biome pool mass");
            for(int i=1;i<distributed.length;i++)check(distributed[i-1]>distributed[i],"common spawn ordering");
        }
        int[] outbreak=EliteRules.commonWeights(305,new boolean[]{true,true,true,true,true,true,true});
        check(java.util.Arrays.equals(outbreak,new int[]{100,80,55,35,20,10,5}),"outbreak relative weights");
        for(var role:EliteRules.Mutant.values())for(var region:Preset.values()){
            int expected=role==EliteRules.Mutant.MUTANT_BRUTE?0:switch(region){
                case OUTBREAK -> 1;case MILITARY -> 2;case CITY -> 4;
                case VILLAGE -> role==EliteRules.Mutant.CRAWLER?16:0;
                default -> 0;
            };
            int given=EliteRules.commonRegion(region,role);
            check(given==expected,"common region "+region+"/"+role);
            int accepted=0;
            for(int j=0;j<16;j++)if(given>0&&EliteRules.regionRoll(given,j%given))accepted++;
            check(accepted==(given==0?0:16/given),"precise region suppression "+region+"/"+role);
        }
        check(EliteRules.commonRegion(Preset.VILLAGE,null)==0,"ordinary zombie is not variant");
        int[] absent=EliteRules.commonWeights(290,new boolean[]{true,true,true,true,true,false,false});
        check(java.util.Arrays.equals(absent,new int[]{100,80,55,35,20,0,0}),"optional dependency preserves prior pool");
        check(EliteRules.STALKER_WEIGHT==4 && EliteRules.MUTANT_WEIGHT==2, "resident weights");
        check(EliteRules.savedWeight(3,5)==4 && EliteRules.savedWeight(3,3)==2
                && EliteRules.savedWeight(3,1)==1 && EliteRules.savedWeight(4,4)==4
                && EliteRules.savedWeight(4,2)==2 && EliteRules.savedWeight(3,4)==0, "legacy residents");
        check(Preset.CITY.eliteChance==5 && Preset.MILITARY.eliteChance==8 && Preset.OUTBREAK.eliteChance==12
                && Preset.SAFE.eliteChance==0 && Preset.FOREST.eliteChance==0 && Preset.VILLAGE.eliteChance==0,"region rolls");
        check(CombatMath.alert(0,Long.MIN_VALUE/2,0) && !CombatMath.alert(100,91,0)
                && !CombatMath.alert(130,20,160) && CombatMath.alert(160,20,160),"first sight and call cooldown");
        for(int layers=1;layers<=8;layers++)
            check(CombatMath.snowLift(layers,(layers-1)/8.)==.125f,"snow top");
        check(CombatMath.snowLift(8,1)==0 && CombatMath.snowLift(8,0)==0,"avoid double lift");
        for(int sf=0;sf<16;sf++)for(int sh=0;sh<16;sh++)
            for(int bf=0;bf<16;bf++)for(int bh=0;bh<16;bh++)
                check(StalkerRules.LightLimit.DAY_REST.accepts(sf,sh,bf,bh)
                        == (sf<=8 && sh<=8 && bf<=8 && bh<=8),"day shelter light at feet and head");
        check(StalkerRules.LightLimit.INDOOR_COMBAT.accepts(8,8,8,8)
                && StalkerRules.LightLimit.INDOOR_COMBAT.accepts(9,11,7,5)
                && !StalkerRules.LightLimit.INDOOR_COMBAT.accepts(9,12,7,5)
                && !StalkerRules.LightLimit.INDOOR_COMBAT.accepts(8,8,8,9),"indoor defence");
        check(StalkerRules.LightLimit.NIGHT_COVER.accepts(9,11,7,5)
                && !StalkerRules.LightLimit.NIGHT_COVER.accepts(6,5,8,2),"night cover unchanged");
        check(StalkerRules.discovered(144,.5,false,false) && !StalkerRules.discovered(144,-1,false,false)
                && StalkerRules.discovered(144,-1,true,false) && !StalkerRules.discovered(289,1,true,true),
                "daytime encounter");
        check(CombatMath.headAngle(0,55)==0 && CombatMath.headAngle(180,55)==CombatMath.headAngle(55,55)
                && CombatMath.headAngle(-100,32)==CombatMath.headAngle(-32,32),"bounded brute pose");
        for (Preset p : Preset.values())
            check(EliteRules.stalkerRegion(p) == EnumSet.of(Preset.CITY, Preset.MILITARY, Preset.OUTBREAK).contains(p), "biome " + p);
        check(!EliteRules.darkHours(12999) && EliteRules.darkHours(13000) && EliteRules.darkHours(22999)
                && !EliteRules.darkHours(23000) && !EliteRules.darkHours(24000) && EliteRules.darkHours(42000), "time");
        var profiles = EnumSet.noneOf(EliteRules.Mutant.class);
        for (String name : new String[]{"crawler","blister_zombie","rotten_mutant","split_head_zombie",
                "spitter","zombie_brute","mutant_brute"}) {
            var profile = EliteRules.mutant(name);
            check(profile != null && profiles.add(profile) && profile.interval >= 10, "unique profile " + name);
        }
        check(EliteRules.mutant("zombie") == null, "untouched vanilla mob");
        check(LeapArc.solve(10.01,0) == null && LeapArc.solve(5,3.1) == null && LeapArc.solve(7,-3) == null
                && LeapArc.solve(2,0) == null && LeapArc.solve(Double.NaN,0) == null, "unsafe leap");
        for (double range : new double[]{2.25,3,4,5,6,7,8,9,10}) for (double rise : new double[]{-2,0,1,2,3}) {
            var arc = LeapArc.solve(range, rise);
            check(arc != null, "missing valid arc");
            double x=0, y=0, dx=arc.horizontal(), dy=arc.vertical(), peak=0;
            for(int t=1;t<=arc.ticks();t++) {
                x+=dx; y+=dy; peak=Math.max(peak,y);
                dx*=.91; dy=(dy-.08)*.98;
                check(Math.abs(x-arc.forward(t)) < 1e-6 && Math.abs(y-arc.up(t)) < 1e-6, "sweep integration");
            }
            check(Math.abs(x-range)<1e-6 && Math.abs(y-rise)<1e-6 && peak<3.25, "landing " + range + "/" + rise);
        }
        check(LeapArc.low(5,0).up(4)<LeapArc.solve(5,0).up(4) && LeapArc.low(8,0)==null
                && LeapArc.low(3,2)==null && LeapArc.low(4,-1)==null, "low arc clearance");
        check(CombatMath.inJet(7,3) && !CombatMath.inJet(7.01,0) && !CombatMath.inJet(-.2,.1)
                && !CombatMath.inJet(1,.5) && CombatMath.inJet(3,.5), "cone and reach");
        check(CombatMath.poolDuration(-1)==100 && CombatMath.poolDuration(50)==150
                && CombatMath.poolDuration(101)==200, "puddle lifetime");
        check(!CombatMath.regen(79,20,80) && CombatMath.regen(80,20,80)
                && !CombatMath.regen(90,80,80) && !CombatMath.regen(90,0,80), "regen interruption");
        check(CombatMath.ramSpeed(0)<CombatMath.ramSpeed(5) && CombatMath.ramSpeed(5)<CombatMath.ramSpeed(15)
                && CombatMath.ramSpeed(100)==.82, "ram acceleration");
        check(CombatMath.escapeDamage(true)==7 && CombatMath.escapeDamage(false)==12
                && CombatMath.GRACE>CombatMath.PIN_TICKS && CombatMath.GRACE>CombatMath.LIFT_TICKS, "grab bounds");
        check(CombatMath.phase(.6501)==0 && CombatMath.phase(.65)==1 && CombatMath.phase(.3001)==1
                && CombatMath.phase(.3)==2 && CombatMath.beastSpeed(2)>CombatMath.beastSpeed(1), "rage thresholds");
        check(CombatMath.CRIT==3 && CombatMath.BLAST==1.5f,"head and blast multipliers");
        check(!CombatMath.retreat(false,.5001) && CombatMath.retreat(false,.5)
                && CombatMath.retreat(true,.7499) && !CombatMath.retreat(true,.75),"retreat hysteresis");
        check(CombatMath.rage(.2) && !CombatMath.rage(.2001) && !CombatMath.retreat(true,.20)
                && !CombatMath.retreat(false,.12) && CombatMath.retreat(true,.2001),"rage cancels retreat");
        check(!CombatMath.heal(239,300,false,true) && CombatMath.heal(240,300,false,false)
                && !CombatMath.heal(259,19,false,true) && CombatMath.heal(260,20,false,false)
                && !CombatMath.heal(260,20,true,false) && CombatMath.heal(260,20,true,true),"regen after damage and at dawn");
        check(Math.abs(CombatMath.turn(0,180,5))==5 && CombatMath.turn(179,-179,5)==181
                && CombatMath.turn(-179,179,5)==-181 && CombatMath.turn(12,80,0)==12,"shortest idle turn");
        check(CombatMath.radiusFactor(0)==.14f && CombatMath.radiusFactor(7)==1
                && CombatMath.opacity(16)==1 && CombatMath.opacity(8)==.5f && CombatMath.opacity(-1)==0,"pool growth/fade");
        for(int i=0;i<20;i++)check(CombatMath.radiusFactor(i)<=CombatMath.radiusFactor(i+1)
                && CombatMath.opacity(i)<=CombatMath.opacity(i+1),"monotonic sprite");
        check(CombatMath.splitSpeed(0)>1 && CombatMath.splitSpeed(6)>.68 && CombatMath.splitSpeed(6)<CombatMath.splitSpeed(0), "dash");
        check(CombatMath.pressure(0)==0 && CombatMath.pressure(.16)>.99 && CombatMath.pressure(1)==0, "pose envelope");
        double y=1.14,peakY=y,vy=CombatMath.THROW_UP;
        for(int i=0;i<60 && y>0;i++){ y+=vy; peakY=Math.max(peakY,y); vy=(vy-.08)*.98; }
        check(y<=0 && peakY>7 && peakY<8, "clear-floor throw apex");
        double old=range(1.14,.88), current=range(CombatMath.THROW_FORWARD,CombatMath.THROW_UP);
        double impulse=Math.hypot(CombatMath.THROW_FORWARD,CombatMath.THROW_UP)/Math.hypot(1.14,.88);
        check(current/old>=2 && current/old<=2.5 && impulse>=2 && impulse<=2.5,"throw strength and range");
        System.out.println("Level ground reference: "+old+" -> "+current+", impulse x"+impulse);
        int vertices=0;
        for(var part:StalkerMesh.PARTS.entrySet()){
            check(part.getValue().length>0 && part.getValue().length%4==0, "mesh topology "+part.getKey());
            for(var v:part.getValue()){
                check(Float.isFinite(v.x()+v.y()+v.z()) && v.u()>=0 && v.u()<=1 && v.v()>=0 && v.v()<=1,"mesh UV or position");
                check(Math.abs(v.nx()*v.nx()+v.ny()*v.ny()+v.nz()*v.nz()-1)<.001, "mesh normals");
                vertices++;
            }
        }
        check(StalkerMesh.PARTS.size()==17 && vertices/4<2000, "articulated mesh budget");
        System.out.println("Retreat, regeneration, pool, turn, dash, pose timing, throw and "+vertices/4+" mesh quads passed");
        System.out.println("Elite profiles, noise, weights, spawn, 45 leap arcs, low arc, bile, regen, ram and grab rules passed");
    }
}
