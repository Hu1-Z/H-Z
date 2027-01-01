package dev.hz.blood;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class BleedSync {
    private BleedSync(){}
    // All server state is touched on the server thread. Client state is only updated on the client thread.
    private static final Map<UUID,Integer> SENT=new HashMap<>();
    private static final Map<UUID,Integer> CLIENT=new HashMap<>();

    record State(UUID id,int level) implements CustomPacketPayload {
        static final Type<State> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("hzbloodcompat","bleeding"));
        static final StreamCodec<RegistryFriendlyByteBuf,State> CODEC=new StreamCodec<>(){
            @Override public State decode(RegistryFriendlyByteBuf b){return new State(b.readUUID(),BleedPolicy.clamp(b.readUnsignedByte()));}
            @Override public void encode(RegistryFriendlyByteBuf b,State value){b.writeUUID(value.id);b.writeByte(BleedPolicy.clamp(value.level));}
        };
        @Override public Type<State> type(){return TYPE;}
    }

    static void register(RegisterPayloadHandlersEvent event){
        event.registrar("1").playToClient(State.TYPE,State.CODEC,(p,ctx)->
            ctx.enqueueWork(()->{if(p.level==0)CLIENT.remove(p.id);else CLIENT.put(p.id,p.level);}));
    }
    public static boolean permitsSpray(LivingEntity entity){
        return !(entity instanceof Player) || (entity.isAlive() && !entity.isSpectator()
                && !((Player)entity).isCreative() && BleedPolicy.allows(true,CLIENT.getOrDefault(entity.getUUID(),0)));
    }
    private static int update(ServerPlayer p,boolean force){
        int value=FieldBleed.level(p);
        Integer last=SENT.put(p.getUUID(),value);
        if(force || last==null || last!=value)
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,new State(p.getUUID(),value));
        return value;
    }
    static void tick(PlayerTickEvent.Post e){
        if(e.getEntity() instanceof ServerPlayer p)TrailServer.tick(p,update(p,p.tickCount%40==0));
    }
    static void afterDamage(LivingDamageEvent.Post e){
        if(e.getEntity() instanceof ServerPlayer p)update(p,false);
    }
    static void tracking(PlayerEvent.StartTracking e){
        if(e.getEntity() instanceof ServerPlayer observer && e.getTarget() instanceof ServerPlayer p)
            PacketDistributor.sendToPlayer(observer,new State(p.getUUID(),FieldBleed.level(p)));
    }
    static void logout(PlayerEvent.PlayerLoggedOutEvent e){SENT.remove(e.getEntity().getUUID());TrailServer.forget(e.getEntity().getUUID());}
    static void login(PlayerEvent.PlayerLoggedInEvent e){
        if(e.getEntity() instanceof ServerPlayer p)update(p,true);
    }
    static void respawn(PlayerEvent.PlayerRespawnEvent e){
        TrailServer.forget(e.getEntity().getUUID());
        if(e.getEntity() instanceof ServerPlayer p)update(p,true);
    }
    static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){
        TrailServer.forget(e.getEntity().getUUID());
        if(e.getEntity() instanceof ServerPlayer p)update(p,true);
    }
    static void leave(EntityLeaveLevelEvent e){
        if(e.getLevel().isClientSide() && e.getEntity() instanceof Player p)CLIENT.remove(p.getUUID());
    }
    static void unload(LevelEvent.Unload e){if(e.getLevel().isClientSide())CLIENT.clear();else if(e.getLevel() instanceof net.minecraft.server.level.ServerLevel level)TrailServer.unload(level);}
    static void stop(ServerStoppedEvent e){SENT.clear();TrailServer.stop();}
}
