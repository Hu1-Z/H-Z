package dev.hz.undead;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Stationary, nonpersistent decal. The server sends one clipped footprint to all tracking clients. */
final class AcidPatch extends Entity {
    private static final EntityDataAccessor<Long> FLOOR = SynchedEntityData.defineId(AcidPatch.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> BORN=SynchedEntityData.defineId(AcidPatch.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> END=SynchedEntityData.defineId(AcidPatch.class,EntityDataSerializers.LONG);
    static final int GRID=8;
    static final double STEP=2*CombatMath.POOL_RADIUS/GRID;
    AcidPatch(EntityType<? extends AcidPatch> type,Level level) {
        super(type,level);
        noPhysics=true;
        setNoGravity(true);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder data) { data.define(FLOOR,0L); data.define(BORN,0L); data.define(END,0L); }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override public boolean isAttackable() { return false; }
    // A snow layer's visible top can sit 1/8 block above the supporting collision
    // surface. Only the client adjusts the decal. Damage stays on the server footprint.
    private static final DustParticleOptions FIZZ =
            new DustParticleOptions(new org.joml.Vector3f(.67f,.96f,.12f),.65f);
    private float[] lift;
    private long refresh, lastFizz=Long.MIN_VALUE, cachedMask;
    float lift(int index){ return lift==null?0:lift[index]; }
    private void refreshSnow(long bits,long now){
        if(now<refresh && cachedMask==bits)return;
        cachedMask=bits;
        refresh=now+10;
        if(lift==null)lift=new float[64];
        for(long cells=bits;cells!=0;cells&=cells-1){
            int i=Long.numberOfTrailingZeros(cells);
            var pos=BlockPos.containing(getX()+((i&7)-3.5)*STEP,getY(),getZ()+((i>>3)-3.5)*STEP);
            lift[i]=0;
            if(!level().hasChunkAt(pos))continue;
            var state=level().getBlockState(pos);
            if(state.getBlock() instanceof SnowLayerBlock && state.hasProperty(SnowLayerBlock.LAYERS))
                lift[i]=CombatMath.snowLift(state.getValue(SnowLayerBlock.LAYERS),getY()-.045-pos.getY());
        }
    }
    @Override public void tick() {
        if(!level().isClientSide)return;
        long now=level().getGameTime(), bits=mask();
        if(bits==0 || opacity(0)<=.05f)return;
        refreshSnow(bits,now);
        if(now==lastFizz || (now+getId())%7!=0)return;
        lastFizz=now;
        int n=random.nextInt(Long.bitCount(bits));
        for(int k=0;k<n;k++)bits&=bits-1;
        int i=Long.numberOfTrailingZeros(bits);
        double radius=factor(0);
        double dx=((i&7)-3.5)*STEP, dz=((i>>3)-3.5)*STEP;
        if(dx*dx+dz*dz>CombatMath.POOL_RADIUS*CombatMath.POOL_RADIUS*radius*radius)return;
        level().addParticle(FIZZ,getX()+dx,getY()+lift(i)+.055,getZ()+dz,0,.035,0);
    }
    void lifetime(long start,long expires) { entityData.set(BORN,start);entityData.set(END,expires); }
    float factor(float partial) { return CombatMath.radiusFactor((level().getGameTime()-entityData.get(BORN))+partial); }
    float opacity(float partial) { return CombatMath.opacity((entityData.get(END)-level().getGameTime())-partial); }
    long mask() { return entityData.get(FLOOR); }
    boolean project(ServerLevel level) {
        Vec3 center=position();
        if (!NightVision.loaded(level,center.add(-2,0,-2),center.add(2,0,2))) return false;
        long mask=0;
        for(int z=0;z<GRID;z++)for(int x=0;x<GRID;x++) {
            Vec3 at=center.add((x-3.5)*STEP,0,(z-3.5)*STEP);
            if (at.distanceToSqr(center)>1.43*1.43 || !Bile.support(level,this,at)
                    || !Bile.clear(level,this,center,at)) continue;
            mask|=1L<<(z*GRID+x);
        }
        entityData.set(FLOOR,mask);
        return mask!=0;
    }
    boolean covers(Vec3 feet) {
        int x=(int)Math.floor((feet.x-getX())/STEP+4),z=(int)Math.floor((feet.z-getZ())/STEP+4);
        return x>=0 && x<GRID && z>=0 && z<GRID && (mask() & (1L<<(z*GRID+x)))!=0;
    }
}
