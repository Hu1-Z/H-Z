package dev.hz.undead;

import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

final class NightVision {
    private static final TagKey<Block> COVER=TagKey.create(Registries.BLOCK,ResourceLocation.fromNamespaceAndPath("hzundead","visual_cover"));
    private NightVision(){}
    static boolean eligible(ServerPlayer p){return p!=null&&p.isAlive()&&!p.isSpectator()&&!p.isCreative();}
    static boolean applicable(Mob m){return m.isAlive()&&!m.isRemoved()&&!m.isNoAi()&&m.getType().is(Undead.INFECTED);}
    private static double rank(Mob mob,ServerPlayer p,EliteRules.Mutant role){
        double cost=mob.distanceToSqr(p);
        if(role==EliteRules.Mutant.BLISTER && Afflictions.infected(p))cost+=2500;
        else if(Afflictions.marked(p))cost*=.125;
        return cost;
    }
    static ServerPlayer find(ServerLevel level,Mob mob,double night,EliteRules.Mutant role){
        ArrayList<ServerPlayer> candidates=new ArrayList<>(4);
        for(ServerPlayer p:level.players()){
            if(!eligible(p)||mob.distanceToSqr(p)>45*45)continue;
            int i=0;double cost=rank(mob,p,role);
            while(i<candidates.size()&&rank(mob,candidates.get(i),role)<=cost)i++;
            if(i<3){candidates.add(i,p);if(candidates.size()>3)candidates.remove(3);}
        }
        for(ServerPlayer p:candidates)if(canSee(mob,p,night,true))return p;
        return null;
    }
    private static boolean cover(BlockState state){return state.is(COVER)||state.is(BlockTags.LEAVES);}
    static boolean canSee(Mob mob,ServerPlayer p,double night,boolean cone){
        double distance=mob.distanceToSqr(p);
        if(distance>45*45)return false;
        Vec3 from=mob.getEyePosition(),to=p.getEyePosition(),delta=to.subtract(from);
        if(cone&&distance>2.5*2.5&&delta.lengthSqr()>0.01&&Vec3.directionFromRotation(mob.getXRot(),mob.getYHeadRot()).dot(delta.normalize())<0.12)return false;
        if(!loaded(mob.level(),from,to))return false;
        Level l=mob.level();
        boolean hidden=cover(l.getBlockState(p.blockPosition()))||cover(l.getBlockState(BlockPos.containing(to)));
        if(!hidden){
            double length=delta.length();
            if(length>0.01)for(int i=1;i<=6&&i*.5<length;i++){
                if(cover(l.getBlockState(BlockPos.containing(to.subtract(delta.scale(i*.5/length)))))){hidden=true;break;}
            }
        }
        double dx=p.getX()-p.xo,dz=p.getZ()-p.zo;
        boolean still=dx*dx+dz*dz<0.0025&&!p.isSprinting();
        double range=NightThreatMath.detectionRange(night,p.isCrouching(),p.isSprinting(),p.hasEffect(MobEffects.INVISIBILITY),hidden,still);
        return distance<=range*range&&mob.getSensing().hasLineOfSight(p);
    }
    static boolean loaded(Level l,Vec3 from,Vec3 to){
        int minX=Math.floorDiv((int)Math.floor(Math.min(from.x,to.x)),16),maxX=Math.floorDiv((int)Math.floor(Math.max(from.x,to.x)),16);
        int minZ=Math.floorDiv((int)Math.floor(Math.min(from.z,to.z)),16),maxZ=Math.floorDiv((int)Math.floor(Math.max(from.z,to.z)),16);
        for(int x=minX;x<=maxX;x++)for(int z=minZ;z<=maxZ;z++)if(!l.hasChunk(x,z))return false;
        return true;
    }
}
