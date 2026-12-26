package dev.hz.undead;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/** Survival takes precedence over hunting. Navigation uses snapshots, never a live hidden target. */
final class StalkerSurvival extends Goal {
    private static final ResourceLocation RAGE=ResourceLocation.fromNamespaceAndPath("hzundead","rage");
    private final NightStalker mob;
    private final StalkerCover cover;
    private final StalkerEntrance entrance;
    private boolean retreat,day,escaping,rest,raging,suspended;
    private Vec3 danger, sight, destination;
    private LivingEntity aggressor;
    private ServerPlayer indoor;
    private long nextIndoorCheck;
    ServerPlayer indoorTarget(){return indoor;}
    private long lastHit=Long.MIN_VALUE/2,lastHeal=Long.MIN_VALUE/2,lastTick=Long.MIN_VALUE;
    private long check,swing,watch,alertUntil,progress,waiting;
    private int node, exposedChecks;
    private double best;
    StalkerSurvival(NightStalker mob){
        this.mob=mob;
        cover=new StalkerCover(mob);
        entrance=new StalkerEntrance(mob);
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));
    }
    boolean fleeing(){return escaping;}
    boolean accessSeeking(){return escaping&&!rest&&!entrance.active();}
    boolean accessShelter(Vec3 point){
        return mob.level() instanceof ServerLevel level && accessSeeking() && cover.inRange(point)
                && StalkerCover.usable(level,point,day,danger) && cover.screened(level,point,danger);
    }
    Vec3 accessCoverHint(){return cover.passageHint(mob.level().getGameTime());}
    void accessPassed(long now,Vec3 shelter){
        clearPath(now);check=now;
        if(shelter!=null)cover.prefer(shelter);
    }
    boolean running(){return escaping && !rest && destination!=null && !mob.getNavigation().isDone();}
    Vec3 destination(){
        if(rest || entrance.active())return null;
        return destination!=null ? destination : cover.passageHint(mob.level().getGameTime());
    }
    String state(){
        String state=indoor!=null?"бой под крышей":!escaping?"охота":swing>0 && lastTick<swing-5?"самооборона":rest?"отдых":
                entrance.active()?"проходит в укрытие":
                destination==null?(day?"ищет тень":"ищет укрытие"):cover.scouting()?"ищет путь в тень через "+BlockPos.containing(destination).toShortString():
                cover.breakingAway()?"разрывает дистанцию":
                "отступление к "+BlockPos.containing(destination).toShortString();
        return state+(raging?" / ярость":"");
    }
    void seen(Vec3 point){if(!escaping)sight=point;}
    private void rememberThreat(LivingEntity enemy){
        if(enemy!=null && enemy.level()==mob.level() && mob.distanceToSqr(enemy)<4096
                && NightVision.loaded(mob.level(),mob.position(),enemy.position()) && mob.hasLineOfSight(enemy)){
            danger=enemy.getEyePosition();
            sight=enemy.position();
        }
    }
    void hit(long now,LivingEntity enemy){
        lastHit=now;
        entrance.cancel(now);
        nextIndoorCheck=check=now;
        if(enemy!=null && enemy!=mob){
            rememberThreat(enemy);
            aggressor=enemy;
            alertUntil=now+120;
            if(escaping && destination==null && (rest || now>=watch))cover.reset();
        }
        // Damage interrupts sleep, never a working route or a counterstrike.
        if(rest){ rest=false; waiting=now; mob.pose(NightStalker.NORMAL); }
    }
    private void fury(boolean on) {
        if (raging==on)return;
        raging=on;
        var speed=mob.getAttribute(Attributes.MOVEMENT_SPEED);
        var attack=mob.getAttribute(Attributes.ATTACK_DAMAGE);
        speed.removeModifier(RAGE); attack.removeModifier(RAGE);
        if(on){
            speed.addTransientModifier(new AttributeModifier(RAGE,.115,AttributeModifier.Operation.ADD_VALUE));
            attack.addTransientModifier(new AttributeModifier(RAGE,2,AttributeModifier.Operation.ADD_VALUE));
        }
    }
    private void clearPath(long now){
        entrance.cancel(now);
        destination=null;
        suspended=false;
        waiting=now;
        mob.getNavigation().stop();
        cover.reset();
    }
    private void begin(long now){
        var target=mob.getTarget();
        if(target!=null){
            rememberThreat(target);
            if(now>=alertUntil){aggressor=target; alertUntil=now+80;}
        }
        if(danger==null && sight!=null)danger=sight.add(0,1.4,0);
        escaping=true;
        check=now;
        rest=false;
        Clinch.interrupt(mob);
        mob.setTarget(null);
        clearPath(now);
        mob.pose(NightStalker.NORMAL);
    }
    private void resumeHunt(long now){
        escaping=rest=false;
        danger=null;
        aggressor=null;
        alertUntil=0;
        clearPath(now);
        mob.pose(NightStalker.NORMAL);
        var b=mob.budget==null?null:mob.budget.brains.get(mob.getUUID());
        if(b!=null && sight!=null){
            b.remember(sight,NightThreat.Kind.SIGHT,now);
            b.lastSight=Long.MIN_VALUE/2;
            b.revengeUntil=0;
            b.nextUpdate=now;
        }
    }
    private boolean pressure(long now){
        return danger!=null && (now<alertUntil || (!day && retreat) || mob.position().distanceToSqr(danger)<256);
    }
    private boolean sheltered(ServerLevel level,long now){
        if(!mob.onGround() || mob.low() || mob.isInWaterOrBubble())
            return false;
        if(!StalkerCover.usable(level,mob.position(),day,danger))return false;
        return cover.screened(level,mob.position(),danger);
    }
    private void checkShelter(ServerLevel level,long now){
        check=now+4;
        if(now>=watch){
            watch=now+12;
            // Keep a threat snapshot even when dawn has already cleared the combat target.
            var p=NightVision.observer(level,mob);
            if(p!=null){
                danger=p.getEyePosition();
                sight=p.position();
            }else if(day && now>=alertUntil) danger=null;
        }
        if(destination!=null && !cover.breakingAway() && !mob.accessRunning()){
            exposedChecks=cover.screened(level,destination,danger)?0:exposedChecks+1;
            if(exposedChecks>=2){
                Vec3 exposed=destination;
                clearPath(now);
                cover.reject(exposed,now);
            }
        }
        boolean covered=!entrance.active() && !mob.accessRunning() && sheltered(level,now);
        if(covered!=rest){
            rest=covered;
            clearPath(now);
        }
    }
    private boolean intruder(ServerLevel level,ServerPlayer p, long now){
        if(!NightVision.eligible(p) || p.level()!=level || !mob.canAttack(p)
                || mob.distanceToSqr(p)>256 || !NightVision.loaded(level,mob.position(),p.position()))return false;
        boolean attacked=p==aggressor && now<alertUntil;
        double gaze=p.getLookAngle().dot(mob.getEyePosition().subtract(p.getEyePosition()).normalize());
        if(!StalkerRules.discovered(mob.distanceToSqr(p),gaze,attacked,indoor==p))return false;
        // A reach across the threshold is allowed. Never select a chase into the open.
        if(!StalkerCover.shaded(level,p.position()) && !mob.canClaw(p))return false;
        return attacked ? mob.hasLineOfSight(p) :
                NightVision.canSee(mob,p,NightThreatMath.nightFactor(level.getDayTime()),false);
    }
    private ServerPlayer indoorOpponent(ServerLevel level,long now){
        if(indoor==null && now<nextIndoorCheck)return null;
        nextIndoorCheck=now+5;
        if(!StalkerCover.dark(level,mob.position(),StalkerRules.LightLimit.INDOOR_COMBAT))return null;
        if(indoor!=null && intruder(level,indoor,now))return indoor;
        ServerPlayer best=null;
        double distance=257;
        for(var p:level.players()){
            double d=mob.distanceToSqr(p);
            if(d<distance && intruder(level,p,now)){best=p;distance=d;}
        }
        return best;
    }
    void step(ServerLevel level){
        long now=level.getGameTime();
        if (lastTick==now || !mob.isAlive() || mob.isNoAi())return;
        lastTick=now;
        boolean wasDay=day;
        day=!EliteRules.darkHours(level.getDayTime());
        double hp=(double)mob.getHealth()/mob.getMaxHealth();
        boolean enteredRage=!raging && CombatMath.rage(hp);
        fury(CombatMath.rage(hp));
        retreat=CombatMath.retreat(retreat,hp);
        if(day && !wasDay){
            nextIndoorCheck=now;
            Clinch.interrupt(mob);
        }
        indoor=day && !retreat ? indoorOpponent(level,now) : null;
        mob.daylightPose(day && indoor==null);
        if((day && indoor==null)||retreat){
            if(!escaping || wasDay!=day)begin(now);
            if(mob.getTarget()!=null)mob.setTarget(null);
            if(now>=check)checkShelter(level,now);
            if(now>=swing-5 && !mob.accessRunning())mob.pose(rest?NightStalker.REST:NightStalker.NORMAL);
            defend(level,now);
        }else{
            // The first rage tick can occur mid-retreat, facing away from the shooter.
            // Reacquire only visible players, otherwise investigate the saved sighting.
            ServerPlayer prey=indoor;
            if(enteredRage && !day){
                if(aggressor instanceof ServerPlayer p && p.level()==level && NightVision.eligible(p)
                        && mob.distanceToSqr(p)<=56*56 && NightVision.loaded(level,mob.position(),p.position())
                        && mob.hasLineOfSight(p))prey=p;
                else prey=NightVision.observer(level,mob);
            }
            if(escaping)resumeHunt(now);
            if(prey!=null && prey!=mob.getTarget() && mob.canAttack(prey))
                NightThreat.focus(mob,prey,now);
        }
        if(now>=alertUntil)aggressor=null;
        if(mob.getHealth()<mob.getMaxHealth() && CombatMath.heal(now-lastHit,now-lastHeal,day,
                rest && StalkerCover.usable(level,mob.position(),day,danger))){
            mob.heal(5);
            lastHeal=now;
        }
    }

    private boolean blocked(ServerLevel level, LivingEntity enemy){
        if(mob.horizontalCollision)return true;
        Vec3 away=mob.position().subtract(enemy.position()).multiply(1,0,1).normalize();
        if(away.lengthSqr()<.01)return true;
        var body=mob.getBoundingBox().deflate(.01);
        for(int turn=-1;turn<=1;turn++){
            Vec3 step=away.add(-turn*away.z,0,turn*away.x).normalize().scale(1.15);
            var end=body.move(step);
            if(NightVision.loaded(level,mob.position(),mob.position().add(step))
                    && level.getWorldBorder().isWithinBounds(end)
                    && !level.getBlockCollisions(mob,body.expandTowards(step)).iterator().hasNext()
                    && !level.containsAnyLiquid(end)
                    && level.getBlockCollisions(mob,end.move(0,-.4,0)).iterator().hasNext())return false;
        }
        return true;
    }
    private void defend(ServerLevel level,long now){
        var enemy=aggressor;
        if(now<swing || now>=alertUntil || enemy==null || !enemy.isAlive() || enemy.level()!=level
                || (enemy instanceof ServerPlayer p && !NightVision.eligible(p)) || !mob.canAttack(enemy)
                || !mob.canClaw(enemy))return;
        if(!StalkerRules.cornered(running(),now-progress,now-waiting,blocked(level,enemy)))return;
        // Face and push off the attacker. No target assignment, chase, leap or pin.
        rest=false;
        mob.lookAt(enemy,180,60);
        mob.setYBodyRot(mob.getYRot());
        mob.getLookControl().setLookAt(enemy,90,60);
        mob.strike();
        mob.swing(InteractionHand.MAIN_HAND);
        if(mob.doHurtTarget(enemy))enemy.knockback(.55,mob.getX()-enemy.getX(),mob.getZ()-enemy.getZ());
        swing=now+14;
    }

    @Override public boolean canUse(){return escaping && mob.budget!=null;}
    @Override public boolean canContinueToUse(){return canUse();}
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void stop(){
        // A higher-priority crawl/vault may take over. Revalidate the same route on return.
        entrance.cancel(mob.level().getGameTime());
        suspended=escaping && destination!=null;
        mob.getNavigation().stop();
    }
    private double speed(){
        return StalkerRules.FLEE_SPEED;
    }
    private void track(long now){
        exposedChecks=0;
        node=-1;
        best=Double.MAX_VALUE;
        progress=now;
        suspended=false;
    }
    private boolean follow(ServerLevel level,long now){
        var nav=mob.getNavigation();
        if(destination.distanceToSqr(mob.position())<.64){
            if(cover.scouting())finishProbe(null,now);
            else clearPath(now);
            checkShelter(level,now);
            return true;
        }
        if(!cover.inRange(destination) || !NightVision.loaded(level,mob.position(),destination) ||
                (!cover.breakingAway() && !StalkerCover.usable(level,destination,day,danger)))return false;
        if(suspended){
            if(!mob.budget.reservePath(now))return true;
            var again=nav.createPath(BlockPos.containing(destination),0);
            if(again==null || !again.canReach() || !nav.moveTo(again,speed()))return false;
            track(now);
        }
        var path=nav.getPath();
        if(path==null || nav.isDone() || !path.canReach())return false;
        nav.setSpeedModifier(speed());
        int index=path.getNextNodeIndex();
        double distance=mob.position().distanceTo(path.getNextEntityPos(mob));
        if(index>node || distance<best-.18){
            node=index;
            best=distance;
            progress=now;
        }
        return now-progress<StalkerRules.STALL;
    }
    private void finishProbe(Vec3 rejected,long now){
        destination=null;
        suspended=false;
        mob.getNavigation().stop();
        cover.endProbe(rejected,now);
    }
    @Override public void tick(){
        if(!escaping || rest || mob.low() || !(mob.level() instanceof ServerLevel level))return;
        long now=level.getGameTime();
        if(day && now-lastHit>4 && now>=swing-5){
            boolean correcting=entrance.active();
            boolean stuck=mob.horizontalCollision || (destination!=null && now-progress>=4);
            if(entrance.assist(level,cover,danger,destination==null || cover.scouting(),stuck)){
                // Keep a confirmed shelter. A scouting leg may have led past the door.
                if(cover.scouting())finishProbe(null,now);
                suspended=destination!=null;
                return;
            }
            if(correcting){
                // Start the next local scan inside the room before taking a new scouting leg.
                if(destination==null){cover.reset();waiting=now;}
                checkShelter(level,now);
                if(rest)return;
            }
        }else entrance.cancel(now);
        if(destination!=null){
            if(follow(level,now)){
                if(!cover.scouting() || suspended || rest)return;
            }else if(cover.scouting())finishProbe(destination,now);
            else{
                Vec3 failed=destination;
                clearPath(now);
                cover.reject(failed,now);
            }
        }
        boolean urgent=pressure(now);
        Vec3 chosen=cover.search(level,danger,day,urgent,speed());
        if(chosen==null && day && destination==null && StalkerRules.probeDue(now-waiting,urgent))
            chosen=cover.probe(level,danger,speed());
        if(chosen!=null){
            destination=chosen;
            track(now);
        }
    }
    private static void put(CompoundTag tag,String key,Vec3 p){
        if(p!=null){tag.putDouble(key+"X",p.x);tag.putDouble(key+"Y",p.y);tag.putDouble(key+"Z",p.z);}
    }
    private static Vec3 read(CompoundTag tag,String key){
        return tag.contains(key+"X")?new Vec3(tag.getDouble(key+"X"),tag.getDouble(key+"Y"),tag.getDouble(key+"Z")):null;
    }
    void save(CompoundTag tag){
        tag.putBoolean("HzRetreat",retreat);
        tag.putLong("HzWound",lastHit);tag.putLong("HzHeal",lastHeal);
        put(tag,"HzSeen",sight);put(tag,"HzDanger",danger);
    }
    void load(CompoundTag tag){
        escaping=retreat=tag.getBoolean("HzRetreat");
        lastHit=tag.contains("HzWound")?tag.getLong("HzWound"):mob.level().getGameTime();
        lastHeal=tag.getLong("HzHeal");
        sight=read(tag,"HzSeen");danger=read(tag,"HzDanger");
    }
}
