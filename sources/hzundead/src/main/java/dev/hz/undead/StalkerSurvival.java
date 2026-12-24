package dev.hz.undead;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Survival takes precedence over hunting. Positions here are snapshots, never a live hidden target. */
final class StalkerSurvival extends Goal {
    private static final ResourceLocation RAGE=ResourceLocation.fromNamespaceAndPath("hzundead","rage");
    private final NightStalker mob;
    private boolean retreat,day,escaping,rest,raging;
    private Vec3 anchor, danger, sight, destination;
    private long lastHit=Long.MIN_VALUE/2,lastHeal=Long.MIN_VALUE/2,lastTick=Long.MIN_VALUE;
    private long choose,check,swing,watch;
    private int seed;
    StalkerSurvival(NightStalker mob){
        this.mob=mob;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));
    }
    boolean fleeing(){return escaping;}
    boolean running(){return escaping&&!rest;}
    Vec3 destination(){return destination;}
    String state(){return (rest?"отдых":escaping?"отступление": "охота")+(raging?" / ярость":"");}
    void seen(Vec3 point){if(!escaping)sight=point;}
    private void rememberThreat(LivingEntity enemy){
        if(enemy!=null && enemy.level()==mob.level() && mob.distanceToSqr(enemy)<4096
                && NightVision.loaded(mob.level(),mob.position(),enemy.position()) && mob.getSensing().hasLineOfSight(enemy)){
            danger=enemy.getEyePosition();
            if (!escaping || sight==null)sight=enemy.position();
        }
    }
    void hit(long now,LivingEntity enemy){
        lastHit=now;
        rememberThreat(enemy);
        choose=check=now;
        destination=null;
        rest=false;
        if(escaping){
            mob.getNavigation().stop();
            mob.pose(NightStalker.NORMAL);
        }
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
    void step(ServerLevel level){
        long now=level.getGameTime();
        if (lastTick==now || !mob.isAlive() || mob.isNoAi())return;
        lastTick=now;
        boolean wasDay=day;
        day=!EliteRules.darkHours(level.getDayTime());
        double hp=(double)mob.getHealth()/mob.getMaxHealth();
        fury(CombatMath.rage(hp));
        retreat=CombatMath.retreat(retreat,hp);
        boolean hide=day||retreat;
        if(hide && (!escaping || anchor==null || wasDay!=day || mob.getTarget()!=null)){
            rememberThreat(mob.getTarget());
            if(danger==null && sight!=null)danger=sight.add(0,1.4,0);
            if(anchor==null || wasDay!=day || anchor.distanceToSqr(mob.position())>40*40)anchor=mob.position();
            escaping=true;
            choose=check=now;
            destination=null;
            rest=false;
            Clinch.interrupt(mob);
            mob.setTarget(null);
            mob.getNavigation().stop();
            mob.pose(NightStalker.NORMAL);
        }else if(!hide && escaping){
            escaping=false;
            rest=false;
            anchor=danger=destination=null;
            mob.getNavigation().stop();
            mob.pose(NightStalker.NORMAL);
            var b=mob.budget==null?null:mob.budget.brains.get(mob.getUUID());
            if(b!=null && sight!=null){
                b.remember(sight,NightThreat.Kind.SIGHT,now);
                b.lastSight=Long.MIN_VALUE/2;
                b.revengeUntil=0;
                b.nextUpdate=now;
            }
        }
        if(escaping && anchor!=null && anchor.distanceToSqr(mob.position())>40*40){
            anchor=mob.position();
            destination=null;
            choose=check=now;
        }
        if(escaping && now>=check){
            check=now+5;
            if(now>=watch && (rest || danger!=null)){
                watch=now+20;
                // A player who actually comes into view can invalidate the original hiding place.
                var p=NightVision.find(level,mob,NightThreatMath.nightFactor(level.getDayTime()),null);
                if(p!=null){
                    danger=p.getEyePosition();
                    sight=p.position();
                    if(rest)choose=now;
                }
            }
            boolean covered=safe(level,mob.position()) && mob.onGround() && !mob.low() && !mob.isInWaterOrBubble();
            if(covered!=rest){
                rest=covered;
                if(rest){mob.getNavigation().stop();destination=null;}
                else choose=now;
            }
        }
        if(escaping && (rest || now>=swing-5))mob.pose(rest?NightStalker.REST:NightStalker.NORMAL);
        if(mob.getHealth()<mob.getMaxHealth() && CombatMath.heal(now-lastHit,now-lastHeal,day,rest)){
            mob.heal(5);
            lastHeal=now;
        }
        // A cornered, enraged animal can swat a blocker without resuming pursuit.
        LivingEntity enemy=mob.getLastHurtByMob();
        if(retreat && raging && !day && !rest && now>=swing && mob.horizontalCollision
                &&  enemy!=null && enemy.isAlive()
                && enemy.level()==level && mob.canAttack(enemy) && mob.isWithinMeleeAttackRange(enemy)
                && mob.getSensing().hasLineOfSight(enemy)){
            mob.strike();mob.doHurtTarget(enemy);swing=now+14;
        }
    }
    private boolean shade(ServerLevel level,Vec3 p){
        BlockPos head=BlockPos.containing(p.add(0,1.55,0));
        return !level.canSeeSky(head) && level.getBrightness(LightLayer.SKY,head)<14
                && level.getBrightness(LightLayer.BLOCK,head)<=7;
    }
    private boolean screened(ServerLevel level,Vec3 p){
        if(danger==null)return true;
        Vec3 eye=p.add(0,1.35,0);
        if(eye.distanceToSqr(danger)<36)return false;
        if(eye.distanceToSqr(danger)>128*128 || !NightVision.loaded(level,eye,danger))return true;
        return level.clip(new ClipContext(eye,danger,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,mob)).getType()==HitResult.Type.BLOCK;
    }
    private boolean safe(ServerLevel level,Vec3 p){
        if (anchor!=null && p.distanceToSqr(anchor)>32*32)return false;
        return (!day||shade(level,p)) && (danger==null?shade(level,p):screened(level,p));
    }
    @Override public boolean canUse(){return escaping && mob.budget!=null;}
    @Override public boolean canContinueToUse(){return canUse();}
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void stop(){destination=null;mob.getNavigation().stop();}
    @Override public void tick(){
        if(rest || anchor==null || !(mob.level() instanceof ServerLevel l))return;
        long now=l.getGameTime();
        if(now<choose)return;
        choose=now+8;
        if(destination!=null && !mob.getNavigation().isDone() && !mob.horizontalCollision)return;
        Vec3 best=null;
        double score=-Double.MAX_VALUE;
        // Interleave close and wide samples, including up/down changes near cave entrances.
        for(int i=0;i<18;i++){
            int n=++seed;
            double angle=n*2.3999632297;
            double radius=3+Math.floorMod(n*11,28);
            Vec3 aim=anchor.add(radius*Math.cos(angle),0,radius*Math.sin(angle));
            if(!NightVision.loaded(l,mob.position(),aim) || !NightVision.loaded(l,aim.add(-2,0,-2),aim.add(2,0,2)))continue;
            BlockPos pos=BlockPos.containing(aim).above(3);
            for(int k=0;k<8;k++,pos=pos.below()){
                if(!l.getBlockState(pos.below()).isSolid() || !l.getFluidState(pos).isEmpty())continue;
                Vec3 point=Vec3.atBottomCenterOf(pos);
                if(point.distanceToSqr(anchor)>1024 || !l.getWorldBorder().isWithinBounds(pos))continue;
                var box=mob.getBoundingBox().move(point.subtract(mob.position()));
                if(l.getBlockCollisions(mob,box).iterator().hasNext() || l.containsAnyLiquid(box))continue;
                double distance=point.distanceTo(mob.position());
                if(distance<1.6)break;
                boolean dark=shade(l,point),hidden=screened(l,point);
                double away=danger==null?0:Math.clamp(point.distanceTo(danger)-mob.position().distanceTo(danger),-32,32);
                double value=(dark?(day?140:24):0)+(hidden?85:0)+away*1.5-distance;
                if(value>score){score=value;best=point;}
                break;
            }
        }
        if(best==null||!mob.budget.reservePath(now))return;
        destination=best;
        var path=mob.getNavigation().createPath(BlockPos.containing(best),0);
        if(path!=null && path.getNodeCount()>1)mob.getNavigation().moveTo(path,1.78);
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
        put(tag,"HzSeen",sight);put(tag,"HzOrigin",anchor);put(tag,"HzDanger",danger);
    }
    void load(CompoundTag tag){
        escaping=retreat=tag.getBoolean("HzRetreat");
        lastHit=tag.contains("HzWound")?tag.getLong("HzWound"):mob.level().getGameTime();
        lastHeal=tag.getLong("HzHeal");
        sight=read(tag,"HzSeen");anchor=read(tag,"HzOrigin");danger=read(tag,"HzDanger");
    }
}
