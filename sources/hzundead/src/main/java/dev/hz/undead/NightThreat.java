package dev.hz.undead;

import java.lang.reflect.Method;
import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Lightweight server-side perception for already-loaded, population-tracked infected.
 * General sound/scent sensing remains with Zombie Awareness; this handles sight,
 * short-lived investigation memory, group alerts and firearm projectile noise only.
 */
final class NightThreat {
    private static final String MX="hzundead_memory_x",MY="hzundead_memory_y",MZ="hzundead_memory_z";
    private static final String MT="hzundead_memory_tick",MU="hzundead_memory_until";
    private static final String NEXT="hzundead_next_search",ATTEMPTS="hzundead_search_attempts";
    private static final String SX="hzundead_search_x",SY="hzundead_search_y",SZ="hzundead_search_z";
    private static final String BROADCAST="hzundead_next_group_alert";
    private static final int MAX_ALERTED=96;
    private NightThreat(){}

    static void tick(ServerLevel level,Mob mob,long now){
        if(!mob.isAlive()||mob.isNoAi()||!mob.getType().is(Undead.INFECTED))return;
        double night=NightThreatMath.nightFactor(level.getDayTime());
        var data=mob.getPersistentData();
        var current=mob.getTarget();
        if(current instanceof ServerPlayer target){
            if(!eligible(target)){
                mob.setTarget(null);
            }else{
                if(canSee(mob,target,night)){
                    remember(mob,target.position(),now,NightThreatMath.memoryTicks(night),target);
                    if(now>=data.getLong(BROADCAST)){
                        data.putLong(BROADCAST,now+60);
                        alertGroup(level,mob,target,now,night);
                    }
                    return;
                }
                if(data.getLong(MT)==0L)remember(mob,target.position(),now,NightThreatMath.memoryTicks(night),target);
                if(now-data.getLong(MT)<=80L)return;
                mob.setTarget(null);
            }
        }else if(current!=null){
            return;
        }

        ServerPlayer visible=findVisiblePlayer(level,mob,night);
        if(visible!=null){
            mob.setTarget(visible);
            remember(mob,visible.position(),now,NightThreatMath.memoryTicks(night),visible);
            if(now>=data.getLong(BROADCAST)){
                data.putLong(BROADCAST,now+60);
                alertGroup(level,mob,visible,now,night);
            }
            return;
        }
        investigate(mob,now,night);
    }

    private static boolean eligible(ServerPlayer player){
        return player.isAlive()&&!player.isSpectator()&&!player.isCreative();
    }

    private static ServerPlayer findVisiblePlayer(ServerLevel level,Mob mob,double night){
        ServerPlayer best=null;
        double bestDistance=Double.MAX_VALUE;
        for(ServerPlayer player:level.players()){
            if(!eligible(player))continue;
            double distance=mob.distanceToSqr(player);
            if(distance>=bestDistance)continue;
            if(canSee(mob,player,night)){best=player;bestDistance=distance;}
        }
        return best;
    }

    private static boolean canSee(Mob mob,ServerPlayer player,double night){
        double range=NightThreatMath.detectionRange(night,player.isCrouching(),player.isSprinting(),player.hasEffect(MobEffects.INVISIBILITY));
        if(mob.distanceToSqr(player)>range*range)return false;
        Vec3 from=mob.getEyePosition(),to=player.getEyePosition(),delta=to.subtract(from);
        if(delta.lengthSqr()<0.01)return true;
        if(mob.getLookAngle().dot(delta.normalize())<0.12)return false;
        if(!rayChunksLoaded(mob.level(),from,to))return false;
        return mob.getSensing().hasLineOfSight(player);
    }

    private static boolean rayChunksLoaded(net.minecraft.world.level.Level level,Vec3 from,Vec3 to){
        int minX=Math.floorDiv((int)Math.floor(Math.min(from.x,to.x)),16);
        int maxX=Math.floorDiv((int)Math.floor(Math.max(from.x,to.x)),16);
        int minZ=Math.floorDiv((int)Math.floor(Math.min(from.z,to.z)),16);
        int maxZ=Math.floorDiv((int)Math.floor(Math.max(from.z,to.z)),16);
        for(int x=minX;x<=maxX;x++)for(int z=minZ;z<=maxZ;z++)if(!level.hasChunk(x,z))return false;
        return true;
    }

    private static void remember(Mob mob,Vec3 pos,long now,int duration,ServerPlayer target){
        var data=mob.getPersistentData();
        data.putDouble(MX,pos.x);data.putDouble(MY,pos.y);data.putDouble(MZ,pos.z);
        data.putLong(MT,now);data.putLong(MU,now+duration);data.putInt(ATTEMPTS,0);
        data.putLong(NEXT,now);
        if(target!=null)data.putUUID("hzundead_memory_player",target.getUUID());
        else data.remove("hzundead_memory_player");
    }

    private static void alertGroup(ServerLevel level,Mob source,ServerPlayer player,long now,double night){
        int radius=NightThreatMath.alertRadius(night);
        alertAt(level,player.position(),radius,Math.max(12,radius/2),player,now,NightThreatMath.memoryTicks(night),source);
    }

    private static void alertAt(ServerLevel level,Vec3 origin,int radius,int vertical,ServerPlayer source,long now,int memory,Mob originMob){
        AABB area=new AABB(origin.x-radius,origin.y-vertical,origin.z-radius,origin.x+radius,origin.y+vertical,origin.z+radius);
        List<Mob> nearby=level.getEntitiesOfClass(Mob.class,area,m->m.isAlive()&&m.getType().is(Undead.INFECTED));
        double night=NightThreatMath.nightFactor(level.getDayTime());
        int count=0;
        for(Mob mob:nearby){
            if(count++>=MAX_ALERTED)break;
            remember(mob,origin,now,memory,source);
            mob.getPersistentData().putLong(BROADCAST,now+60);
            if(source!=null&&mob!=originMob&&mob.getTarget()==null&&canSee(mob,source,night))mob.setTarget(source);
        }
    }

    private static void investigate(Mob mob,long now,double night){
        var data=mob.getPersistentData();
        long until=data.getLong(MU);
        if(until<=now||!data.contains(MX)||!data.contains(MY)||!data.contains(MZ)){
            clearMemory(mob);return;
        }
        if(now<data.getLong(NEXT))return;
        double x=data.getDouble(MX),y=data.getDouble(MY),z=data.getDouble(MZ);
        double goalX=data.contains(SX)?data.getDouble(SX):x;
        double goalY=data.contains(SY)?data.getDouble(SY):y;
        double goalZ=data.contains(SZ)?data.getDouble(SZ):z;
        double dx=mob.getX()-goalX,dy=mob.getY()-goalY,dz=mob.getZ()-goalZ;
        double distanceSqr=dx*dx+dy*dy+dz*dz;
        if(distanceSqr>4.0){
            mob.getNavigation().moveTo(goalX,goalY,goalZ,NightThreatMath.searchSpeed(night));
        }else{
            int attempts=data.getInt(ATTEMPTS);
            if(attempts>=4){clearMemory(mob);return;}
            double searchX=x+mob.getRandom().nextInt(17)-8;
            double searchZ=z+mob.getRandom().nextInt(17)-8;
            data.putDouble(SX,searchX);data.putDouble(SY,y);data.putDouble(SZ,searchZ);
            mob.getNavigation().moveTo(searchX,y,searchZ,NightThreatMath.searchSpeed(night));
            data.putInt(ATTEMPTS,attempts+1);
        }
        data.putLong(NEXT,now+30);
    }

    private static void clearMemory(Mob mob){
        var data=mob.getPersistentData();
        data.remove(MX);data.remove(MY);data.remove(MZ);data.remove(MT);data.remove(MU);
        data.remove(NEXT);data.remove(ATTEMPTS);data.remove(SX);data.remove(SY);data.remove(SZ);data.remove("hzundead_memory_player");
        if(mob.getTarget()==null)mob.getNavigation().stop();
    }

    static void onEntityAdded(ServerLevel level,Entity entity,long now,Map<UUID,Long> playerCooldown,Map<Long,Long> areaCooldown){
        String name=entity.getClass().getName().toLowerCase(Locale.ROOT);
        boolean tacz=name.contains("com.tacz.guns.entity.entitykineticbullet");
        boolean superb=name.contains("superbwarfare")&&(name.contains("bullet")||name.contains("projectile")||name.contains("rocket")||name.contains("grenade")||name.contains("missile"));
        if(!tacz&&!superb)return;
        ServerPlayer shooter=shooter(entity);
        if(shooter!=null){
            long next=playerCooldown.getOrDefault(shooter.getUUID(),0L);
            if(now<next)return;
            playerCooldown.put(shooter.getUUID(),now+4);
        }else{
            long key=PopulationData.grid(Math.floorDiv((int)Math.floor(entity.getX()),16),Math.floorDiv((int)Math.floor(entity.getZ()),16));
            long next=areaCooldown.getOrDefault(key,0L);
            if(now<next)return;
            areaCooldown.put(key,now+4);
        }
        boolean heavy=superb&&(name.contains("rocket")||name.contains("grenade")||name.contains("missile"));
        alertAt(level,entity.position(),heavy?112:80,heavy?40:28,eligible(shooter)?shooter:null,now,heavy?300:240,null);
    }

    private static ServerPlayer shooter(Entity entity){
        if(entity instanceof Projectile projectile&&projectile.getOwner() instanceof ServerPlayer player)return player;
        for(String methodName:List.of("getOwner","getShooter")){
            try{
                Method method=entity.getClass().getMethod(methodName);
                Object result=method.invoke(entity);
                if(result instanceof ServerPlayer player)return player;
            }catch(ReflectiveOperationException ignored){}
        }
        return null;
    }
}
