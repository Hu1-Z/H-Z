package dev.hz.undead;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import java.util.ArrayList;
import java.util.List;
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
    // Shared server/client top projection; visual tiles respect the actual animated footprint.
    private static final DustParticleOptions FIZZ =
            new DustParticleOptions(new org.joml.Vector3f(.67f,.96f,.12f),.65f);
    record Tile(double x0,double x1,double z0,double z1,double y){}
    private List<Tile> tiles=List.of();
    private long refresh=Long.MIN_VALUE,lastFizz=Long.MIN_VALUE,cachedMask;
    private float cachedRadius=-1;
    List<Tile> tiles(float radius){
        long now=level().getGameTime(),bits=mask();
        if(now<refresh&&cachedMask==bits&&Math.abs(radius-cachedRadius)<.013f)return tiles;
        refresh=now+5;cachedMask=bits;cachedRadius=radius;
        var out=new ArrayList<Tile>();
        double step=STEP*radius,reference=getY()-.045;
        for(long cells=bits;cells!=0;cells&=cells-1){
            int i=Long.numberOfTrailingZeros(cells);
            double x0=getX()+((i&7)-4)*step,x1=x0+step;
            double z0=getZ()+((i>>3)-4)*step,z1=z0+step;
            // Split at half-block planes, including the visible SRM stairs/slabs.
            double x=x0;
            while(x<x1-1e-6){
                double xe=AcidSurface.boundary(x,x1);
                double z=z0;
                while(z<z1-1e-6){
                    double ze=AcidSurface.boundary(z,z1);
                    double y=AcidSurface.top(level(),(x+xe)/2,reference,(z+ze)/2);
                    if(Double.isFinite(y))out.add(new Tile(x-getX(),xe-getX(),z-getZ(),ze-getZ(),y-getY()));
                    z=ze;
                }
                x=xe;
            }
        }
        tiles=List.copyOf(out);return tiles;
    }
    @Override public void tick() {
        if(!level().isClientSide)return;
        long now=level().getGameTime(), bits=mask();
        if(bits==0 || opacity(0)<=.05f)return;
        if(now==lastFizz || (now+getId())%7!=0)return;
        lastFizz=now;
        var visible=tiles(factor(0));if(visible.isEmpty())return;
        var t=visible.get(random.nextInt(visible.size()));
        level().addParticle(FIZZ,getX()+(t.x0+t.x1)*.5,getY()+t.y+.055,getZ()+(t.z0+t.z1)*.5,0,.035,0);
    }
    void lifetime(long start,long expires) { entityData.set(BORN,start);entityData.set(END,expires); }
    float factor(float partial) { return CombatMath.radiusFactor((level().getGameTime()-entityData.get(BORN))+partial); }
    float opacity(float partial) { return CombatMath.opacity((entityData.get(END)-level().getGameTime())-partial); }
    long mask() { return entityData.get(FLOOR); }
    boolean project(ServerLevel level) {
        Vec3 center=position();
        if (!NightVision.loaded(level,center.add(-2,0,-2),center.add(2,0,2))) return false;
        long mask=0;
        double cy=AcidSurface.top(level,center.x,center.y-.045,center.z);
        if(!Double.isFinite(cy))return false;
        for(int z=0;z<GRID;z++)for(int x=0;x<GRID;x++) {
            Vec3 at=center.add((x-3.5)*STEP,0,(z-3.5)*STEP);
            double y=AcidSurface.top(level,at.x,center.y-.045,at.z);
            if (at.distanceToSqr(center)>1.43*1.43 || !Double.isFinite(y)||!Double.isFinite(cy))continue;
            double rayY=Math.max(y,cy)+.06;
            if(!Bile.clear(level,this,new Vec3(center.x,rayY,center.z),new Vec3(at.x,rayY,at.z)))continue;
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
