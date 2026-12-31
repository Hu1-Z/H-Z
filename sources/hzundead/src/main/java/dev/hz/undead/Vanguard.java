package dev.hz.undead;

import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;

/** Turn to meet visible gunfire. Step into a line of fire only when a nearby ally is behind us. */
final class Vanguard extends Goal {
    private final Mob mob;
    private final NightThreat.Context budget;
    private long ready, until;
    private ServerPlayer shooter;
    private Vec3 cover;
    Vanguard(Mob mob,NightThreat.Context budget) {
        this.mob=mob; this.budget=budget;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    static int phase(Mob mob) { return CombatMath.phase((double)mob.getHealth()/mob.getMaxHealth()); }
    static boolean ranged(DamageSource source) {
        return !source.is(DamageTypeTags.IS_EXPLOSION) && !source.is(DamageTypeTags.BYPASSES_ARMOR)
                && (source.is(DamageTypeTags.IS_PROJECTILE) || source.getDirectEntity() instanceof Projectile);
    }
    private static Vec3 flat(Vec3 v) { return v.multiply(1,0,1).normalize(); }
    private BruteHead crown,second;
    private long retryHead;
    Entity bullet;
    long bulletTick;
    DamageSource direct,normalPart,piercingPart;
    void follow(ServerLevel level,long now){
        if (!mob.isAlive() || mob.isRemoved()) { detach();return; }
        if (now>=retryHead && (crown==null||crown.isRemoved()||second==null||second.isRemoved())) {
            retryHead=now+20;
            if (crown==null||crown.isRemoved())crown=BruteHead.spawn(level,mob,this,false);
            if (second==null||second.isRemoved())second=BruteHead.spawn(level,mob,this,true);
        }
        if(crown!=null)crown.follow();
        if(second!=null)second.follow();
        if(now>bulletTick){bullet=null;normalPart=piercingPart=null;}
    }
    void detach(){
        if (crown!=null&&!crown.isRemoved())crown.discard();
        if (second!=null&&!second.isRemoved())second.discard();
        crown=second=null; bullet=null;normalPart=piercingPart=null;
    }
    void shield(LivingIncomingDamageEvent event) {
        var source=event.getSource();
        if (source.is(DamageTypes.GENERIC_KILL)||source.is(DamageTypes.FELL_OUT_OF_WORLD))return;
        if (source.is(DamageTypeTags.IS_EXPLOSION)) {
            event.setAmount(event.getAmount()*CombatMath.BLAST);
            return;
        }
        if (source==direct || (bullet!=null && (source==normalPart || source==piercingPart)
                && source.getDirectEntity()==bullet && mob.level().getGameTime()==bulletTick))return;
        event.setCanceled(true);
        if (source.getEntity() instanceof ServerPlayer p && mob.level() instanceof ServerLevel level
                && NightVision.eligible(p) && mob.canAttack(p) && p.level()==level
                && NightVision.canSee(mob,p,NightThreatMath.nightFactor(level.getDayTime()),false)){
            mob.setTarget(p);
            if (mob.getTarget()==p && ranged(source))intercept(level,p,level.getGameTime());
        }
    }
    void intercept(ServerLevel level,ServerPlayer p,long now) {
        if (now<ready || mob.distanceToSqr(p)<16 || mob.isNoAi()) return;
        ready=now+40;
        mob.lookAt(p,180,48);
        mob.setYBodyRot(mob.getYRot());
        level.broadcastEntityEvent(mob,CombatMath.GUARD);
        Vec3 forward=flat(p.position().subtract(mob.position()));
        double best=36;
        cover=null;
        for (Mob ally : level.getEntitiesOfClass(Mob.class,mob.getBoundingBox().inflate(6,2,6),
                m->m!=mob && NightVision.applicable(m))) {
            Vec3 offset=ally.position().subtract(mob.position());
            if (offset.dot(forward)>-.35 || Math.abs(offset.y)>1.1) continue;
            Vec3 screen=ally.position().add(flat(p.position().subtract(ally.position())).scale(2.4));
            double distance=mob.distanceToSqr(screen);
            if (distance<.6 || distance>=best || !NightVision.loaded(level,mob.position(),screen)) continue;
            best=distance; cover=screen;
        }
        shooter=cover==null ? null : p;
        until=now+16;
    }
    private boolean valid() {
        return cover!=null && mob.level().getGameTime()<until && mob.getTarget()==shooter
                && NightVision.eligible(shooter) && shooter.level()==mob.level() && mob.distanceToSqr(shooter)>12
                && mob.getSensing().hasLineOfSight(shooter);
    }
    @Override public boolean canUse() { return valid() && budget.reservePath(mob.level().getGameTime()); }
    @Override public void start() { mob.getNavigation().moveTo(cover.x,cover.y,cover.z,1.26); }
    @Override public boolean canContinueToUse() { return valid()&&!mob.getNavigation().isDone(); }
    @Override public void tick() {
        mob.getLookControl().setLookAt(shooter,65,35);
        mob.setYBodyRot((float)Math.toDegrees(Math.atan2(shooter.getZ()-mob.getZ(),shooter.getX()-mob.getX()))-90);
    }
    @Override public void stop() { cover=null; shooter=null; mob.getNavigation().stop(); }

    static void sweep(Mob mob,ServerPlayer primary) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 forward=flat(primary.position().subtract(mob.position()));
        int count=0;
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class,mob.getBoundingBox().inflate(3.8,1,3.8),NightVision::eligible)) {
            if (p==primary || !mob.canAttack(p) || p.distanceToSqr(mob)>3.8*3.8 || Math.abs(mob.getY()-p.getY())>1.8) continue;
            Vec3 dir=flat(p.position().subtract(mob.position()));
            if (dir.dot(forward)<.5 || !NightVision.loaded(level,mob.position(),p.position()) || !mob.getSensing().hasLineOfSight(p)) continue;
            if (p.hurt(mob.damageSources().mobAttack(mob),(float)(mob.getAttributeValue(Attributes.ATTACK_DAMAGE)*.55))) {
                p.push(dir.x*.78,.28,dir.z*.78); p.hurtMarked=true;
            }
            if (++count>=3) break;
        }
    }
}
