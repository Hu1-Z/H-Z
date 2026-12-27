package dev.hz.undead;

import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Ephemeral server-side holds. Never mount, teleport or persist a captive. */
final class Clinch {
    private static final ResourceLocation LOCK = ResourceLocation.fromNamespaceAndPath("hzundead", "grapple");
    private static final Map<UUID, Clinch> victims = new HashMap<>();
    private static final Map<UUID, Clinch> holders = new HashMap<>();
    private static final String IMMUNITY = "hzundead_escape", LIFT = "hzundead_lift";
    private final Mob mob;
    private final ServerPlayer player;
    private final boolean pin;
    private final long start;
    private final Vec3 axis;
    private float damage;
    private double struggles;
    private boolean crouching;

    private Clinch(Mob mob, ServerPlayer player, boolean pin) {
        this.mob = mob;
        this.player = player;
        this.pin = pin;
        start = mob.level().getGameTime();
        Vec3 line=player.position().subtract(mob.position()).multiply(1,0,1);
        axis=line.lengthSqr()<.001 ? Vec3.directionFromRotation(0,mob.yBodyRot) : line.normalize();
        crouching = player.isShiftKeyDown();
    }

    static boolean busy(Mob mob) { return holders.containsKey(mob.getUUID())||CrowdCombat.holding(mob); }
    static boolean hasVictim(ServerPlayer p){return victims.containsKey(p.getUUID());}
    static boolean protectedFromGrab(ServerPlayer p){
        return hasVictim(p)||p.getPersistentData().getLong(IMMUNITY)>p.level().getGameTime();
    }
    static boolean tryLift(Mob mob, ServerPlayer p) {
        long now = mob.level().getGameTime();
        if (now < mob.getPersistentData().getLong(LIFT) || !start(mob,p,false)) return false;
        mob.getPersistentData().putLong(LIFT,now+180);
        return true;
    }
    static boolean pin(NightStalker mob, ServerPlayer p) { return start(mob,p,true); }
    private static boolean start(Mob mob, ServerPlayer p, boolean pin) {
        long now = mob.level().getGameTime();
        if (!NightVision.eligible(p) || p.level()!=mob.level() || !mob.canAttack(p) || !p.onGround()
                || p.isPassenger() || p.isSleeping() || p.isFallFlying() || p.isInWaterOrBubble()
                || p.getForcedPose()!=null || busy(mob) || victims.containsKey(p.getUUID())
                || p.getPersistentData().getLong(IMMUNITY)>now || !mob.getSensing().hasLineOfSight(p)) return false;
        if (!pin && !p.level().noCollision(p,p.getBoundingBox().expandTowards(0,1.3,0))) return false;
        CrowdCombat.special(p);
        Clinch hold = new Clinch(mob,p,pin);
        holders.put(mob.getUUID(),hold);
        victims.put(p.getUUID(),hold);
        mob.getNavigation().stop();
        hold.lock(true);
        if (pin) {
            p.setForcedPose(Pose.SWIMMING);
            p.setPose(Pose.SWIMMING);
            ((NightStalker)mob).pose(NightStalker.PIN);
        } else {
            mob.lookAt(p,180,45);
            mob.setYBodyRot(mob.getYRot());
            mob.level().broadcastEntityEvent(mob, (byte)-97);
        }
        p.displayClientMessage(net.minecraft.network.chat.Component.translatable("hint.hzundead.escape"), true);
        return true;
    }

    private void lock(boolean enable) {
        for (var key : List.of(Attributes.MOVEMENT_SPEED, Attributes.JUMP_STRENGTH)) {
            var a = player.getAttribute(key);
            if (a == null) continue;
            a.removeModifier(LOCK);
            if (enable) a.addTransientModifier(new AttributeModifier(LOCK,-1,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    static void tick(ServerLevel level, long now) {
        if (holders.isEmpty()) return;
        for (Clinch c : List.copyOf(holders.values()))
            if (c.mob.level() == level && busy(c.mob)) c.update(now);
    }
    private void update(long now) {
        long age = now-start;
        if (!mob.isAlive() || mob.isRemoved() || mob.isNoAi() || mob.getTarget()!=player
                || !NightVision.eligible(player) || player.isRemoved() || player.isPassenger()
                || player.level()!=mob.level() || player.distanceToSqr(mob)>12.25 || player.isInWaterOrBubble()
                || player.isSleeping() || !mob.getSensing().hasLineOfSight(player)
                || (pin && player.getForcedPose()!=Pose.SWIMMING)) {
            release(false);
            return;
        }
        if (!crouching && player.isShiftKeyDown()) struggles+=dev.fieldmed.Stamina.resist(player);
        crouching = player.isShiftKeyDown();
        if (struggles >= (pin ? 3 : 2)) { release(false); return; }
        if (age >= (pin ? CombatMath.PIN_TICKS : CombatMath.LIFT_TICKS)) { release(!pin); return; }
        mob.getNavigation().stop();
        mob.getLookControl().setLookAt(player,60,45);
        if (pin) {
            if (age == 14 || age == 28) player.hurt(mob.damageSources().mobAttack(mob), 3f);
        } else {
            // Lift towards the hands with a bounded velocity. Collision always wins.
            float t=CombatMath.ease(age/11f);
            Vec3 delta = mob.position().add(axis.scale(1.72-.26*t)).add(0,.31+1.05*t,0).subtract(player.position());
            Vec3 lift = delta.scale(.46);
            if (lift.length() > .33) lift=lift.normalize().scale(.33);
            if (!player.level().noCollision(player,player.getBoundingBox().expandTowards(lift))) { release(false); return; }
            player.setDeltaMovement(lift);
            player.hurtMarked = true;
        }
    }
    private void release(boolean launch) {
        if (!holders.remove(mob.getUUID(), this)) return;
        victims.remove(player.getUUID(),this);
        lock(false);
        player.getPersistentData().putLong(IMMUNITY,player.level().getGameTime()+CombatMath.GRACE);
        if (pin) {
            if (player.getForcedPose()==Pose.SWIMMING) player.setForcedPose(null);
            ((NightStalker)mob).pose(NightStalker.NORMAL);
        } else if (!mob.isRemoved()) {
            mob.level().broadcastEntityEvent(mob,(byte)-98);
            if (launch) {
                mob.level().broadcastEntityEvent(mob,(byte)4);
                player.hurt(mob.damageSources().mobAttack(mob), 6f);
                player.setDeltaMovement(axis.scale(CombatMath.THROW_FORWARD).add(0,CombatMath.THROW_UP,0));
                player.hurtMarked = true;
            }
        }
    }
    static void damage(LivingDamageEvent.Post event) {
        if (event.getEntity().level().isClientSide || holders.isEmpty()) return;
        var c = holders.get(event.getEntity().getUUID());
        if (c != null && event.getNewDamage()>0 && (c.damage+=event.getNewDamage()) >= CombatMath.escapeDamage(c.pin))
            c.release(false);
    }
    private static void cancel(Entity entity) {
        CrowdCombat.cancel(entity);
        var holder = holders.get(entity.getUUID());
        var victim = victims.get(entity.getUUID());
        if (holder != null && holder.mob==entity) holder.release(false);
        if (victim != null && victim.player==entity) victim.release(false);
    }
    static void leave(EntityLeaveLevelEvent e) { if (!e.getLevel().isClientSide()) cancel(e.getEntity()); }
    static void death(LivingDeathEvent e) { if (!e.getEntity().level().isClientSide) cancel(e.getEntity()); }
    static void logout(PlayerEvent.PlayerLoggedOutEvent e) { if (!e.getEntity().level().isClientSide) cancel(e.getEntity()); }
    static void interrupt(Mob mob) { cancel(mob); }
    static void clear() { for (Clinch c : List.copyOf(holders.values())) c.release(false); }
}
