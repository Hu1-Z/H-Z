package dev.hz.undead;

import java.util.EnumSet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class StalkerLeap extends Goal {
    private final NightStalker mob;
    private ServerPlayer prey;
    private Vec3 impulse;
    private long nextCheck, deadline, launched;
    private boolean flying, caught;

    StalkerLeap(NightStalker mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }
    private long now() { return mob.level().getGameTime(); }
    private boolean visible(ServerPlayer p) {
        return NightVision.eligible(p) && p.level() == mob.level() && mob.canAttack(p)
                && NightVision.loaded(mob.level(),mob.position(),p.position()) && mob.getSensing().hasLineOfSight(p);
    }
    private boolean reject(String why) { mob.leapStatus = why; return false; }
    @Override public boolean canUse() {
        if (now()<nextCheck || now()<mob.leapReady) return false;
        if (mob.low() || !mob.hunting() || mob.indoors()) return reject("день");
        if (!(mob.getTarget() instanceof ServerPlayer p)) return reject("нет цели");
        if (!mob.onGround() || mob.isInWaterOrBubble() || mob.isPassenger()) return reject("нет опоры");
        nextCheck = now()+2;
        Vec3 delta=p.position().subtract(mob.position());
        if (!CombatMath.canLeap(delta.horizontalDistance(),delta.y)) return reject("вне дистанции");
        if (!visible(p)) return reject("цель скрыта");
        if (mob.accessClimb() || StalkerAccessGeometry.ordinaryClimb(mob,p.position())) return reject("подъём по стене");
        // Resolve an actual landing surface even when the target is jumping.
        Vec3 foot=p.position();
        Vec3 lead=new Vec3(p.getX()-p.xo,0,p.getZ()-p.zo).scale(5);
        if (lead.lengthSqr()>1.44) lead=lead.normalize().scale(1.2);
        impulse=lead.lengthSqr()>.04 ? trajectory(foot.add(lead)) : null;
        if (impulse==null) impulse=trajectory(foot);
        if (impulse==null) { nextCheck=now()+5; return false; }
        prey=p;
        return true;
    }

    private Vec3 trajectory(Vec3 aim) {
        var level=mob.level();
        AABB corridor=mob.getBoundingBox().expandTowards(aim.subtract(mob.position())).inflate(2);
        if (!Sanctuary.clear(level,mob.position(),aim) || !NightVision.loaded(level,new Vec3(corridor.minX,0,corridor.minZ),new Vec3(corridor.maxX,0,corridor.maxZ))) {
            reject("граница чанков"); return null;
        }
        var ground=level.clip(new net.minecraft.world.level.ClipContext(aim.add(0,.25,0),aim.add(0,-2.25,0),
                net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,mob));
        if (ground.getType()!=net.minecraft.world.phys.HitResult.Type.BLOCK) { reject("нет площадки"); return null; }
        Vec3 delta=ground.getLocation().subtract(mob.position());
        double distance=delta.horizontalDistance();
        LeapArc arc=LeapArc.solve(distance,delta.y);
        if (arc==null) { reject("высота или дальность"); return null; }
        Vec3 direction=new Vec3(delta.x/distance,0,delta.z/distance);
        if (!clear(arc,direction)) {
            arc=LeapArc.low(distance,delta.y);
            if (arc==null || !clear(arc,direction)) { reject("препятствие"); return null; }
        }
        return direction.scale(arc.horizontal()).add(0,arc.vertical(),0);
    }
    private boolean clear(LeapArc arc, Vec3 direction) {
        var level=mob.level();
        AABB box=mob.getBoundingBox().deflate(.015);
        Vec3 previous=Vec3.ZERO;
        for (int i=1;i<=arc.ticks();i++) {
            Vec3 point=direction.scale(arc.forward(i)).add(0,arc.up(i),0);
            AABB swept=box.move(previous).expandTowards(point.subtract(previous));
            if (!level.getWorldBorder().isWithinBounds(swept)
                    || level.getBlockCollisions(mob,swept).iterator().hasNext() || level.containsAnyLiquid(swept)) return false;
            previous=point;
        }
        return true;
    }
    @Override public boolean requiresUpdateEveryTick() { return true; }
    @Override public boolean canContinueToUse() {
        return mob.hunting() && !mob.indoors() && mob.isAlive() && (flying || Clinch.busy(mob) || now()<deadline);
    }
    @Override public void start() {
        mob.getNavigation().stop();
        mob.lookAt(prey,180,60);
        mob.setYBodyRot(mob.getYRot());
        mob.setOnGround(false);
        mob.setDeltaMovement(impulse);
        mob.hasImpulse=true;
        mob.pose(NightStalker.FLIGHT);
        launched=now();
        mob.leapReady=launched+80+mob.getRandom().nextInt(41);
        mob.leapCount++;
        mob.leapStatus="в полёте";
        deadline=launched+32;
        flying=true;
        caught=false;
    }
    @Override public void tick() {
        if (!mob.hunting() || !flying || now()==launched) return;
        mob.getNavigation().stop();
        // Catch on actual contact during descent as well as landing, before the victim can leave the old aim point.
        if (mob.getTarget()==prey && mob.getDeltaMovement().y<=.04
                && mob.getBoundingBox().inflate(.45,.25,.45).intersects(prey.getBoundingBox()) && visible(prey)) {
            caught=Clinch.pin(mob,prey);
            mob.setDeltaMovement(0,Math.min(0,mob.getDeltaMovement().y),0);
            if (caught) {
                mob.leapStatus="прижал";
                mob.pins++;
                prey.hurt(mob.damageSources().mobAttack(mob),6f);
            } else {
                mob.leapStatus="контакт";
                mob.doHurtTarget(prey);
            }
            flying=false;
            deadline=now()+EliteRules.RECOVERY;
            if (!caught) mob.pose(NightStalker.LAND);
        } else if (mob.onGround() || now()>=deadline || mob.isInWaterOrBubble()) {
            flying=false;
            mob.leapStatus="промах";
            deadline=now()+EliteRules.RECOVERY;
            mob.pose(NightStalker.LAND);
        }
    }
    @Override public void stop() {
        flying=false; prey=null; impulse=null;
        if (!Clinch.busy(mob)) mob.pose(NightStalker.NORMAL);
    }
}
