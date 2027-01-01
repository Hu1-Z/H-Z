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
    static boolean eligible(ServerPlayer p){return p!=null&&p.isAlive()&&!p.isSpectator()&&!p.isCreative()&&!Sanctuary.inside(p);}
    static boolean applicable(Mob m){return m.isAlive()&&!m.isRemoved()&&!m.isNoAi()&&m.getType().is(Undead.INFECTED);}
    private static double rank(Mob mob,ServerPlayer p,EliteRules.Mutant role){
        double cost=mob.distanceToSqr(p);
        if(role==EliteRules.Mutant.BLISTER && Afflictions.infected(p))cost+=2500;
        else if(Afflictions.marked(p))cost*=.125;
        return cost;
    }
    // A fleeing hunter may look back, but never acquires an attack target here.
    static ServerPlayer observer(ServerLevel level,NightStalker mob){
        double night=NightThreatMath.nightFactor(level.getDayTime());
        ServerPlayer nearest=null;
        double best=56*56;
        for(var player:level.players()){
            double d=mob.distanceToSqr(player);
            if(d<=best && eligible(player) && canSee(mob,player,night,false)){
                best=d;
                nearest=player;
            }
        }
        return nearest;
    }
    static ServerPlayer find(ServerLevel level,Mob mob,double night,EliteRules.Mutant role){
        int limit=mob instanceof NightStalker?HunterRules.STALKER_RANGE:role!=null||ZombieVariant.is(mob)?HunterRules.MUTANT_RANGE:45;
        int count=mob instanceof NightStalker?6:role!=null||ZombieVariant.is(mob)?4:3;
        ArrayList<ServerPlayer> candidates=new ArrayList<>(count+1);
        for(ServerPlayer p:level.players()){
            if(!eligible(p)||mob.distanceToSqr(p)>limit*limit)continue;
            int i=0;double cost=rank(mob,p,role);
            while(i<candidates.size()&&rank(mob,candidates.get(i),role)<=cost)i++;
            if(i<count){candidates.add(i,p);if(candidates.size()>count)candidates.remove(count);}
        }
        for(ServerPlayer p:candidates)if(canSee(mob,p,night,true))return p;
        return null;
    }
    private static boolean cover(BlockState state){return state.is(COVER)||state.is(BlockTags.LEAVES);}
    static boolean canSee(Mob mob,ServerPlayer p,double night,boolean cone){
        double distance=mob.distanceToSqr(p);
        boolean stalker=mob instanceof NightStalker;
        boolean enhanced=stalker || EliteCombat.role(mob)!=null || ZombieVariant.is(mob);
        int limit=stalker?HunterRules.STALKER_RANGE:enhanced?HunterRules.MUTANT_RANGE:45;
        if(distance>limit*limit)return false;
        Vec3 from=mob.getEyePosition(),to=p.getEyePosition(),delta=to.subtract(from);
        if(cone && delta.lengthSqr()>.01){
            double dot=Vec3.directionFromRotation(mob.getXRot(),mob.getYHeadRot()).dot(delta.normalize());
            if(enhanced ? !HunterRules.inView(stalker,distance,dot) : distance>6.25 && dot<.12)return false;
        }
        if(!loaded(mob.level(),from,to)||!Sanctuary.clear(mob.level(),from,to))return false;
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
        boolean invisible=p.hasEffect(MobEffects.INVISIBILITY);
        double range=enhanced?HunterRules.sight(stalker,night,p.isCrouching(),p.isSprinting(),invisible,hidden,still)
                :NightThreatMath.detectionRange(night,p.isCrouching(),p.isSprinting(),invisible,hidden,still);
        return distance<=range*range&&(mob.getSensing().hasLineOfSight(p)
                || distance<=18*18&&throughGlass(mob,from,to));
    }
    private static boolean throughGlass(Mob mob,Vec3 from,Vec3 to){
        var l=mob.level();
        Vec3 d=to.subtract(from).normalize();
        boolean glass=false;
        for(int i=0;i<5;i++){
            var hit=l.clip(new net.minecraft.world.level.ClipContext(from,to,
                    net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,mob));
            if(hit.getType()!=net.minecraft.world.phys.HitResult.Type.BLOCK)return glass;
            BlockPos p=hit.getBlockPos();
            var id=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(l.getBlockState(p).getBlock());
            if(!SiegeRules.glass(id.getNamespace(),id.getPath())||id.getPath().equals("tinted_glass"))return false;
            glass=true;Vec3 at=hit.getLocation();
            double x=Math.abs(d.x)<1e-9?Double.POSITIVE_INFINITY:((d.x>0?p.getX()+1:p.getX())-at.x)/d.x;
            double y=Math.abs(d.y)<1e-9?Double.POSITIVE_INFINITY:((d.y>0?p.getY()+1:p.getY())-at.y)/d.y;
            double z=Math.abs(d.z)<1e-9?Double.POSITIVE_INFINITY:((d.z>0?p.getZ()+1:p.getZ())-at.z)/d.z;
            from=at.add(d.scale(Math.max(0,Math.min(x,Math.min(y,z)))+.001));
            if(to.subtract(from).dot(d)<=0)return true;
        }return false;
    }
    static boolean loaded(Level l,Vec3 from,Vec3 to){
        int minX=Math.floorDiv((int)Math.floor(Math.min(from.x,to.x)),16),maxX=Math.floorDiv((int)Math.floor(Math.max(from.x,to.x)),16);
        int minZ=Math.floorDiv((int)Math.floor(Math.min(from.z,to.z)),16),maxZ=Math.floorDiv((int)Math.floor(Math.max(from.z,to.z)),16);
        for(int x=minX;x<=maxX;x++)for(int z=minZ;z<=maxZ;z++)if(!l.hasChunk(x,z))return false;
        return true;
    }
}
