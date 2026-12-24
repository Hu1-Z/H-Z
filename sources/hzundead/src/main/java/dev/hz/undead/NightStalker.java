package dev.hz.undead;

import java.util.EnumSet;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class NightStalker extends Monster implements GeoEntity {
    static final EntityDimensions LOW=EntityDimensions.scalable(.78f,.89f).withEyeHeight(.58f);
    private StalkerPassage passage;
    static final byte NORMAL = 0, CLIMB = 1, FLIGHT = 2, LAND = 3, ROAR = 4, LEFT = 5, RIGHT = 6, PIN = 7;
    private static final EntityDataAccessor<Byte> ACTION = SynchedEntityData.defineId(NightStalker.class, EntityDataSerializers.BYTE);
    private static final Map<Byte, RawAnimation> ACTIONS = Map.of(
            CLIMB, loop("climb"), PIN, loop("pin"), FLIGHT, loop("flight"), LAND, once("land"),
            ROAR, once("roar"), LEFT, once("left"), RIGHT, once("right"));
    private static final RawAnimation CRAWL=loop("crawl");
    private static final RawAnimation IDLE = loop("idle"), WALK = loop("walk"), RUN = loop("run"),
            HURT = once("hurt"), DEATH = once("death"),
            SPRINT = RawAnimation.begin().thenPlay("crouch").thenLoop("sprint");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private long actionEnd, roarReady;
    long leapReady;
    int leapCount, pins;
    private boolean right;
    String leapStatus = "ожидание";
    NightThreat.Context budget;

    public NightStalker(EntityType<? extends NightStalker> type, Level level) { super(type, level); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder data) {
        super.defineSynchedData(data);
        data.define(ACTION, NORMAL);
    }
    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(0, new StalkerLeap(this));
        passage=new StalkerPassage(this);
        goalSelector.addGoal(0, passage);
        goalSelector.addGoal(0, new StalkerClimb(this));
        goalSelector.addGoal(0, new Shelter());
        goalSelector.addGoal(2, new EliteCombat.Strike(this, 1.43, null));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, .85) {
            @Override public boolean canUse() { return hunting() && super.canUse(); }
        });
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        // NightThreat owns visual acquisition. No independent nearest-player scan.
    }

    @Override protected EntityDimensions getDefaultDimensions(Pose pose) {
        return pose==Pose.SWIMMING ? LOW : super.getDefaultDimensions(pose);
    }
    boolean low() { return getPose()==Pose.SWIMMING; }
    void riseIfClear() {
        if (!low())return;
        var box=getDefaultDimensions(Pose.STANDING).makeBoundingBox(position());
        if (!level().getBlockCollisions(this,box.deflate(.001)).iterator().hasNext()) {
            setPose(Pose.STANDING);
            refreshDimensions();
        }
    }
    boolean hunting() { return EliteRules.darkHours(level().getDayTime()); }
    void pose(byte pose) { entityData.set(ACTION, pose); }
    private byte action() { return entityData.get(ACTION); }
    void strike() {
        right = !right;
        pose(right ? RIGHT : LEFT);
        actionEnd = level().getGameTime() + 9;
    }
    boolean call(long now) {
        if (now < roarReady || !hunting() || action() != NORMAL) return false;
        roarReady = now + 400;
        actionEnd = now + 20;
        pose(ROAR);
        playSound(StalkerTypes.CALL.get(), 3.6f, .94f + random.nextFloat() * .1f);
        return true;
    }
    @Override public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (action() >= ROAR && action() != PIN && level().getGameTime() >= actionEnd) pose(NORMAL);
        if (low() && !passage.running())riseIfClear();
        // Reuse the budgeted visual sample and never request an extra ray every tick.
        boolean chase = budget != null && hunting() && getTarget() instanceof ServerPlayer p && distanceToSqr(p) > 16
                && !low() && action() == NORMAL && hasRecentSight(p);
        if (isSprinting() != chase) setSprinting(chase);
    }
    private boolean hasRecentSight(ServerPlayer player) {
        var brain = budget.brains.get(getUUID());
        return brain != null && player.getUUID().equals(brain.seenPlayer)
                && level().getGameTime() - brain.lastSight <= 25;
    }
    String diagnostic(long now) {
        return "Прыгун | " + (hunting() ? "охота" : "укрытие") + " | " + switch (action()) {
            case CLIMB -> "лазание";
            case PIN -> "удержание";
            case FLIGHT -> "прыжок";
            case LAND -> "восстановление";
            case ROAR -> "рёв";
            case LEFT, RIGHT -> "удар";
            default -> low() ? "ползёт" : isSprinting() ? "спринт" : "обычное движение";
        } + " | прыжков " + leapCount + ", захватов " + pins + ", итог " + leapStatus + " | прыжок через " + Math.max(0, leapReady - now) + " т. | рёв через "
            + Math.max(0, roarReady - now) + " т.";
    }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return StalkerTypes.CALL.get(); }
    @Override protected SoundEvent getDeathSound() { return StalkerTypes.CALL.get(); }
    @Override protected float getSoundVolume() { return .9f; }

    static void exposed(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof NightStalker mob) || mob.level().isClientSide) return;
        if (mob.action() == LAND || mob.action() == PIN)
            event.setNewDamage(event.getNewDamage() * 1.25f);
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putLong("HzNextLeap", leapReady);
        tag.putLong("HzNextRoar", roarReady);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        leapReady = tag.getLong("HzNextLeap");
        roarReady = tag.getLong("HzNextRoar");
    }

    private final class Shelter extends Goal {
        private long retry, until;
        private BlockPos cover;
        Shelter() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() {
            long now = level().getGameTime();
            if (hunting() || now < retry || budget == null || !onGround()) return false;
            retry = now + 40 + random.nextInt(20);
            if (!level().canSeeSky(blockPosition())) return false;
            for (int i = 0; i < 10; i++) {
                BlockPos pos = blockPosition().offset(random.nextInt(21)-10, random.nextInt(5)-2, random.nextInt(21)-10);
                if (!NightVision.loaded(level(), position(), Vec3.atBottomCenterOf(pos)) || level().canSeeSky(pos)
                        || !level().isEmptyBlock(pos) || !level().isEmptyBlock(pos.above())
                        || !level().isEmptyBlock(pos.above(2)) || !level().getBlockState(pos.below()).isSolid()) continue;
                cover = pos;
                return budget.reservePath(now);
            }
            return false;
        }
        @Override public void start() {
            until = level().getGameTime() + 80;
            getNavigation().moveTo(cover.getX()+.5, cover.getY(), cover.getZ()+.5, 1.1);
        }
        @Override public boolean canContinueToUse() {
            return !hunting() && level().getGameTime() < until && !getNavigation().isDone() && level().canSeeSky(blockPosition());
        }
        @Override public void stop() { getNavigation().stop(); }
    }

    private static RawAnimation once(String name) { return RawAnimation.begin().thenPlayAndHold(name); }
    private static RawAnimation loop(String name) { return RawAnimation.begin().thenLoop(name); }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "body", 2, state -> {
            RawAnimation clip = ACTIONS.get(action());
            if (isDeadOrDying()) clip = DEATH;
            else if (low()) clip=CRAWL;
            else if (clip == null && hurtTime > 0) clip = HURT;
            else if (clip == null) clip = !state.isMoving() ? IDLE : isSprinting() ? SPRINT
                    : getDeltaMovement().horizontalDistanceSqr() > .055 ? RUN : WALK;
            return state.setAndContinue(clip);
        }));
    }
}
