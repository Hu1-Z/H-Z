package dev.hz.undead;

import java.util.*;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Bed delay is authoritative on the server. Client merely displays remaining time. */
public final class RaidRespawn{
    public record Status(int ticks,boolean restricted,boolean hasBed) implements CustomPacketPayload{
        static final Type<Status> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("hzundead","raid_respawn_status"));
        static final StreamCodec<RegistryFriendlyByteBuf,Status> CODEC=new StreamCodec<>(){
            public Status decode(RegistryFriendlyByteBuf b){return new Status(b.readVarInt(),b.readBoolean(),b.readBoolean());}
            public void encode(RegistryFriendlyByteBuf b,Status p){b.writeVarInt(p.ticks);b.writeBoolean(p.restricted);b.writeBoolean(p.hasBed);}
        };
        public Type<Status> type(){return TYPE;}
    }
    public record WorldChoice() implements CustomPacketPayload{
        static final Type<WorldChoice> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("hzundead","raid_respawn_world"));
        static final StreamCodec<RegistryFriendlyByteBuf,WorldChoice> CODEC=new StreamCodec<>(){
            public WorldChoice decode(RegistryFriendlyByteBuf b){return new WorldChoice();}
            public void encode(RegistryFriendlyByteBuf b,WorldChoice p){}
        };
        public Type<WorldChoice> type(){return TYPE;}
    }
    public static Consumer<Status> client=p->{};
    private static final Set<UUID> WORLD=new HashSet<>();
    private static HearthData data(ServerPlayer p){return HearthData.get(p.serverLevel().getServer().overworld());}
    private static long now(ServerPlayer p){return p.serverLevel().getServer().overworld().getGameTime();}
    static void register(RegisterPayloadHandlersEvent event){
        event.registrar("1").playToClient(Status.TYPE,Status.CODEC,(p,ctx)->ctx.enqueueWork(()->client.accept(p)))
            .playToServer(WorldChoice.TYPE,WorldChoice.CODEC,(p,ctx)->ctx.enqueueWork(()->{
                if(ctx.player() instanceof ServerPlayer player&&!player.isAlive()&&data(player).respawnUntil(player.getUUID())>0){
                    WORLD.add(player.getUUID());
                    player.connection.handleClientCommand(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
                    WORLD.remove(player.getUUID());
                }
            }));
    }
    static void events(){
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,RaidRespawn::death);
        NeoForge.EVENT_BUS.addListener(RaidRespawn::login);
        NeoForge.EVENT_BUS.addListener(RaidRespawn::respawn);
    }
    private static void send(ServerPlayer p){
        long until=data(p).respawnUntil(p.getUUID());int remaining=(int)Math.clamp(until-now(p),0,RaidRules.RESPAWN);
        if(p.connection!=null)PacketDistributor.sendToPlayer(p,new Status(remaining,until>0,p.getRespawnPosition()!=null));
    }
    private static void death(LivingDeathEvent e){
        if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||p.isCreative()||p.isSpectator())return;
        if(data(p).participating(p.getUUID(),now(p)))data(p).lockRespawn(p.getUUID(),now(p));
        else data(p).clearRespawn(p.getUUID());
        send(p);
    }
    private static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p)send(p);}
    private static void respawn(PlayerEvent.PlayerRespawnEvent e){
        if(e.getEntity() instanceof ServerPlayer p){data(p).clearRespawn(p.getUUID());send(p);}
    }
    static void tick(ServerLevel l,long now){
        if(now%20!=0)return;
        for(ServerPlayer p:l.getServer().getPlayerList().getPlayers())if(!p.isAlive()&&data(p).respawnUntil(p.getUUID())>0)send(p);
    }
    public static boolean blocked(ServerPlayer p){
        return p.getRespawnPosition()!=null&&data(p).respawnUntil(p.getUUID())>now(p)&&!WORLD.contains(p.getUUID());
    }
    public static boolean worldChoice(ServerPlayer p){return WORLD.contains(p.getUUID());}
    public static void remind(ServerPlayer p){send(p);Hearths.tell(p,"Возрождение на кровати пока недоступно.");}
    public record Bed(ResourceKey<Level> dimension,BlockPos position,float angle,boolean forced){
        public static Bed capture(ServerPlayer p){return new Bed(p.getRespawnDimension(),p.getRespawnPosition(),p.getRespawnAngle(),p.isRespawnForced());}
        public void restore(ServerPlayer p){if(position!=null)p.setRespawnPosition(dimension,position,angle,forced,false);}
    }
    public static void chooseWorld(){PacketDistributor.sendToServer(new WorldChoice());}
}
