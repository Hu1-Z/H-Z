package dev.hz.undead;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The two heads project in front of the original 3.4-wide body. They need their own real hit surfaces. */
final class BruteHead extends Entity {
    private Mob owner;
    private Vanguard guard;
    BruteHead(EntityType<? extends BruteHead> type,Level level) {
        super(type,level);
        noPhysics=true;
        setNoGravity(true);
    }
    static BruteHead spawn(ServerLevel world,Mob mob,Vanguard guard,boolean small) {
        var head=new BruteHead((small?StalkerTypes.SECOND:StalkerTypes.CROWN).get(),world);
        head.owner=mob; head.guard=guard;
        head.follow();
        return !head.isRemoved() && world.addFreshEntity(head) ? head : null;
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder data) {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override public boolean isPickable(){return !isRemoved();}
    @Override public boolean canBeHitByProjectile(){return isPickable();}
    @Override public void tick() {
        if (!level().isClientSide && (owner==null || !owner.isAlive() || owner.level()!=level()))discard();
    }
    void follow() {
        if(isRemoved() || owner==null)return;
        boolean small=getType()==StalkerTypes.SECOND.get();
        Vec3 front=Vec3.directionFromRotation(0,owner.yBodyRot);
        Vec3 side=new Vec3(front.z,0,-front.x);
        Vec3 pivot=owner.position().add(front.scale(1.625)).add(side.scale(.0625)).add(0,2.94,0);
        Vec3 facing=Vec3.directionFromRotation(owner.getXRot(),owner.getYHeadRot());
        Vec3 local=new Vec3(Math.cos(Math.toRadians(owner.getYHeadRot())),0,Math.sin(Math.toRadians(owner.getYHeadRot())));
        Vec3 center=pivot.add(local.scale(small?-.69:.15)).add(facing.scale(small?.31:.69))
                .add(0,small?-.05:-.21,0);
        Vec3 foot=center.add(0,-getBbHeight()/2,0);
        if(!level().hasChunkAt(net.minecraft.core.BlockPos.containing(foot))){discard();return;}
        setPos(foot.x,foot.y,foot.z);
    }
    private boolean available() {
        return !level().isClientSide && !isRemoved() && owner!=null && owner.isAlive() && owner.level()==level();
    }
    @Override public boolean hurt(DamageSource source,float amount) {
        if (!available() || amount<=0 || source.is(DamageTypeTags.IS_EXPLOSION)) return false;
        if (!(source.getDirectEntity() instanceof Projectile) && !source.is(DamageTypeTags.IS_PROJECTILE)
                && !source.is(DamageTypes.PLAYER_ATTACK) && !source.is(DamageTypes.MOB_ATTACK))return false;
        // The parent alone processes damage, armour, loot and hit reactions. Never forward a blast twice.
        var previous=guard.direct;
        guard.direct=source;
        try { return owner.hurt(source,amount*CombatMath.CRIT); }
        finally { guard.direct=previous; }
    }

    /** TaCZ splits one impact into normal and penetrating damage. Keep it on the original living target. */
    static final class Tacz {
        static void connect() {net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Tacz::impact);}
        private static void impact(com.tacz.guns.api.event.common.EntityHurtByGunEvent.Pre event) {
            if (!(event.getHurtEntity() instanceof BruteHead head) || !head.available())return;
            // A piercing round can cross both heads and then the hull in one sweep.
            // Authorize the two original sources, never another collision of the same bullet.
            if(event.getBullet()==null)return;
            if(head.guard.bullet==event.getBullet()){event.setCanceled(true);return;}
            head.guard.normalPart=event.getDamageSource(com.tacz.guns.api.event.common.GunDamageSourcePart.NON_ARMOR_PIERCING);
            head.guard.piercingPart=event.getDamageSource(com.tacz.guns.api.event.common.GunDamageSourcePart.ARMOR_PIERCING);
            head.guard.bullet=event.getBullet();
            head.guard.bulletTick=head.level().getGameTime();
            event.setHurtEntity(head.owner);
            event.setHeadshot(true);
            event.setHeadshotMultiplier(CombatMath.CRIT);
        }
    }
}
