package dev.hz.blood;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** Server-owned ground marks, shared with nearby observers, including later arrivals. */
final class TrailServer {
    private static final Map<ServerLevel,World> WORLDS=new IdentityHashMap<>();
    private record Seen(double x,double y,double z,long time){}
    private static final class World {
        final TrailStore store=new TrailStore();
        final Map<UUID,TrailPath.Sampler> samplers=new HashMap<>();
        final Map<UUID,Seen> seen=new HashMap<>();
        long lastPrune=Long.MIN_VALUE;
    }
    static void tick(ServerPlayer p,int severity){
        var level=p.serverLevel();var w=WORLDS.computeIfAbsent(level,k->new World());long now=level.getGameTime();
        if(w.lastPrune!=now){w.lastPrune=now;w.store.expire(now);}
        UUID id=p.getUUID();
        if(severity>0&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&p.onGround()&&!p.isPassenger()&&!p.isInWaterOrBubble()){
            var sampler=w.samplers.computeIfAbsent(id,k->new TrailPath.Sampler(k.getMostSignificantBits()^k.getLeastSignificantBits()^now));
            var pt=new TrailPath.Point(p.getX(),p.getY(),p.getZ());
            var prev=sampler.previous();
            boolean continuous=prev!=null&&TrailSurface.connected(level,prev,pt);
            var strokes=sampler.step(pt,severity,true,continuous);
            var deposited=new ArrayList<TrailStore.Mark>(strokes.size());
            for(var s:strokes){
                var mark=TrailSurface.fit(level,s,w.store.nextId(),now+TrailStore.LIFETIME);
                if(mark!=null){w.store.add(mark);deposited.add(mark);}
            }
            if(!deposited.isEmpty())PacketDistributor.sendToPlayersNear(level,null,p.getX(),p.getY(),p.getZ(),64,
                    new TrailNetwork.Batch(level.dimension().location(),now,List.copyOf(deposited)));
        }else w.samplers.remove(id);
        var last=w.seen.get(id);
        if(last==null||(now-last.time>=20&&p.distanceToSqr(last.x,last.y,last.z)>=144)){
            w.seen.put(id,new Seen(p.getX(),p.getY(),p.getZ(),now));
            var marks=w.store.snapshot(p.getX(),p.getY(),p.getZ(),56,now);
            if(!marks.isEmpty())PacketDistributor.sendToPlayer(p,new TrailNetwork.Batch(level.dimension().location(),now,marks));
        }
    }
    static void forget(UUID id){for(var w:WORLDS.values()){w.samplers.remove(id);w.seen.remove(id);}}
    static void unload(ServerLevel level){WORLDS.remove(level);}
    static void stop(){WORLDS.clear();}
    private TrailServer(){}
}
