package dev.hz.undead;

import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import net.minecraft.world.entity.LivingEntity;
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
    static final EntityDimensions LOW=EntityDimensions.scalable(.78f,.82f).withEyeHeight(.58f);
    private static final EntityDimensions DUCK=EntityDimensions.scalable(.88f,StalkerRules.DUCK_HEIGHT).withEyeHeight(1.65f);
    private StalkerPassage passage;
    private StalkerAccess access;
    private EliteCombat.Strike melee;
    private StalkerSurvival instinct;
    static final byte NORMAL = 0, CLIMB = 1, FLIGHT = 2, LAND = 3, ROAR = 4, LEFT = 5, RIGHT = 6, PIN = 7, REST = 8;
    private static final EntityDataAccessor<Byte> ACTION = SynchedEntityData.defineId(NightStalker.class, EntityDataSerializers.BYTE);
    private static final Map<Byte, RawAnimation> ACTIONS = Map.of(
            REST, loop("rest"), CLIMB, loop("climb"), PIN, loop("pin"), FLIGHT, loop("flight"), LAND, once("land"),
            ROAR, once("roar"), LEFT, once("left"), RIGHT, once("right"));
    private static final RawAnimation CRAWL=loop("crawl");
    private static final RawAnimation IDLE = loop("idle"), WALK = loop("walk"), RUN = loop("run"),
            HURT = once("hurt"), DEATH = once("death"),
            SPRINT = loop("sprint");
    private double previousX, previousZ, travelSpeed, cadence = 1;
    private boolean sampled, moving, running;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private long actionEnd, roarReady;
    long leapReady,lipUntil;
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
        access=new StalkerAccess(this);
        goalSelector.addGoal(0, access);
        goalSelector.addGoal(1, new StalkerLedge(this));
        goalSelector.addGoal(1, new StalkerLeap(this));
        passage=new StalkerPassage(this);
        goalSelector.addGoal(1, passage);
        goalSelector.addGoal(2, new StalkerClimb(this));
        instinct=new StalkerSurvival(this);
        goalSelector.addGoal(2, instinct);
        melee = new EliteCombat.Strike(this, 1.43, null);
        goalSelector.addGoal(3, melee);
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, .85) {
            @Override public boolean canUse() { return hunting() && super.canUse(); }
        });
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        // NightThreat owns visual acquisition. No independent nearest-player scan.
    }

    @Override protected EntityDimensions getDefaultDimensions(Pose pose) {
        if(pose==Pose.CROUCHING)return DUCK;
        return pose==Pose.SWIMMING ? LOW : super.getDefaultDimensions(pose);
    }
    boolean accessRunning(){return access!=null&&access.running();}
    boolean accessClimb(){return access!=null&&access.climbPending();}
    Vec3 accessCoverHint(){return instinct==null?null:instinct.accessCoverHint();}
    Vec3 accessLedge(){return access==null?null:access.ledgeHint();}
    boolean accessSeeking(){return instinct!=null&&instinct.accessSeeking();}
    boolean accessShelter(Vec3 point){return instinct!=null&&instinct.accessShelter(point);}
    void accessPassed(long now,Vec3 shelter){if(instinct!=null)instinct.accessPassed(now,shelter);}
    boolean low() { return getPose()==Pose.SWIMMING; }

    // Minecraft plans a three-block-tall route for the normal 2.1-block body.
    // Duck before pathfinding and keep the smaller pose until standing is physically safe.
    void daylightPose(boolean seeking){
        if(seeking && getPose()==Pose.STANDING && !isPassenger()){
            setPose(Pose.CROUCHING);
            refreshDimensions();
        }else if(!seeking && getPose()==Pose.CROUCHING)riseIfClear();
    }
    void riseIfClear() {
        if (!low() && getPose()!=Pose.CROUCHING)return;
        Pose next=low() && escaping() && !EliteRules.darkHours(level().getDayTime()) ? Pose.CROUCHING : Pose.STANDING;
        var box=getDefaultDimensions(next).makeBoundingBox(position());
        if (!level().getBlockCollisions(this,box.deflate(.001)).iterator().hasNext()) {
            setPose(next);
            refreshDimensions();
        }else if(low() && next==Pose.STANDING){
            var duck=getDefaultDimensions(Pose.CROUCHING).makeBoundingBox(position()).deflate(.001);
            if(!level().getBlockCollisions(this,duck).iterator().hasNext()){
                setPose(Pose.CROUCHING);refreshDimensions();
            }
        }
    }
    boolean hunting() { return !escaping() && (EliteRules.darkHours(level().getDayTime()) || indoors()); }
    boolean indoors(){return instinct!=null && instinct.indoorTarget()!=null;}
    boolean accepts(LivingEntity target){return hunting() && (!indoors() || target==instinct.indoorTarget());}
    boolean escaping(){return instinct!=null && instinct.fleeing();}
    Vec3 fleePoint(){return instinct==null ? null : instinct.destination();}
    void seen(Vec3 pos){if(instinct!=null)instinct.seen(pos);}
    void wounded(long now,LivingEntity enemy){if(instinct!=null)instinct.hit(now,enemy);}
    void pose(byte pose) { entityData.set(ACTION, pose); }
    private byte action() { return entityData.get(ACTION); }
    boolean canClaw(LivingEntity target) {
        if (target instanceof ServerPlayer player && !NightVision.eligible(player)) return false;
        var a = getBoundingBox();
        var b = target.getBoundingBox();
        double dx = Math.max(0, Math.max(a.minX-b.maxX, b.minX-a.maxX));
        double dz = Math.max(0, Math.max(a.minZ-b.maxZ, b.minZ-a.maxZ));
        double away = (target.getX()-target.xo)*(target.getX()-getX())
                + (target.getZ()-target.zo)*(target.getZ()-getZ());
        if (!StalkerRules.clawReach(dx,dz,b.minY-a.minY,b.maxY-a.minY,away>.04)) return false;
        return NightVision.loaded(level(),position(),target.position()) && hasLineOfSight(target);
    }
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
        if(level() instanceof ServerLevel l && instinct!=null)instinct.step(l);
        super.tick();
        if (level().isClientSide) {
            // Client interpolation can move the body even when getDeltaMovement() is zero.
            if (sampled) {
                travelSpeed = StalkerRules.smooth(travelSpeed, Math.hypot(getX()-previousX,getZ()-previousZ));
                moving = travelSpeed > (moving ? .022 : .048);
                running = travelSpeed > (running ? .18 : .245);
            }
            previousX = getX();
            previousZ = getZ();
            sampled = true;
            return;
        }
        if (action() >= ROAR && action() != PIN && action() != REST && level().getGameTime() >= actionEnd) pose(NORMAL);
        if (low() && !passage.running() && !accessRunning())riseIfClear();
        // A fast approach can cross into reach during travel, after the melee goal tick.
        // Recheck the new position with the same cooldown. Never interrupt a special action.
        if (hunting() && !isNoAi() && isAlive() && !low() && !passage.running() && !accessRunning() && onGround()
                && action()==NORMAL && getTarget()!=null && !Clinch.busy(this))
            melee.afterTravel(getTarget());
        boolean chase = budget != null && hunting() && getTarget() instanceof ServerPlayer p && distanceToSqr(p) > 2.56
                && !low() && (action() == NORMAL || action() == ROAR) && hasRecentSight(p);
        chase |= instinct!=null && instinct.running() && !low();
        if (isSprinting() != chase) setSprinting(chase);
    }
    private boolean hasRecentSight(ServerPlayer player) {
        var brain = budget.brains.get(getUUID());
        return brain != null && player.getUUID().equals(brain.seenPlayer)
                && level().getGameTime() - brain.lastSight <= 25;
    }
    String diagnostic(long now) {
        return "Прыгун | " + (instinct==null ? "ожидание" : instinct.state()) + " | " + switch (action()) {
            case REST -> "отдых";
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
        if(instinct!=null)instinct.save(tag);
        tag.putLong("HzNextLeap", leapReady);
        tag.putLong("HzNextRoar", roarReady);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if(instinct!=null)instinct.load(tag);
        leapReady = tag.getLong("HzNextLeap");
        roarReady = tag.getLong("HzNextRoar");
    }

    private static RawAnimation once(String name) { return RawAnimation.begin().thenPlayAndHold(name); }
    private static RawAnimation loop(String name) { return RawAnimation.begin().thenLoop(name); }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<NightStalker>(this, "body", 2, state -> {
            RawAnimation clip = ACTIONS.get(action());
            cadence = 1;
            if (isDeadOrDying()) clip = DEATH;
            else if (low() && (action()!=LEFT && action()!=RIGHT && action()!=CLIMB)) {
                clip = CRAWL;
                cadence = moving ? StalkerRules.tempo(travelSpeed,10,4.3) : 0;
            } else if (clip == null) {
                if (!moving) clip = hurtTime>0 ? HURT : IDLE;
                else if (isSprinting()) {
                    clip = SPRINT;
                    cadence = StalkerRules.tempo(travelSpeed,10,4.2);
                } else if (running) {
                    clip = RUN;
                    cadence = StalkerRules.tempo(travelSpeed,12,3.5);
                } else {
                    clip = WALK;
                    cadence = StalkerRules.tempo(travelSpeed,20,2.6);
                }
            }
            return state.setAndContinue(clip);
        }) {
            private final StalkerRules.Clock clock = new StalkerRules.Clock();
            @Override protected double adjustTick(double tick) {
                double elapsed = super.adjustTick(tick);
                return clock.advance(elapsed, getAnimationState()==AnimationController.State.RUNNING ? cadence : 1);
            }
        });
    }
}
