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

/** The death screen is a view of authoritative bag permissions and death-time cooldowns. */
public final class RaidRespawn{
    public record Status(boolean restricted,int homeTicks,int raiderTicks,int raiderUses) implements CustomPacketPayload{
        static final Type<Status> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("hzundead","raid_respawn_status"));
        static final StreamCodec<RegistryFriendlyByteBuf,Status> CODEC=new StreamCodec<>(){
            public Status decode(RegistryFriendlyByteBuf b){return new Status(b.readBoolean(),b.readVarInt(),b.readVarInt(),b.readVarInt());}
            public void encode(RegistryFriendlyByteBuf b,Status p){b.writeBoolean(p.restricted);b.writeVarInt(p.homeTicks);b.writeVarInt(p.raiderTicks);b.writeVarInt(p.raiderUses);}
        };
        public Type<Status> type(){return TYPE;}
    }
    public record WorldChoice(int choice) implements CustomPacketPayload{
        static final Type<WorldChoice> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("hzundead","raid_respawn_world"));
        static final StreamCodec<RegistryFriendlyByteBuf,WorldChoice> CODEC=new StreamCodec<>(){
            public WorldChoice decode(RegistryFriendlyByteBuf b){return new WorldChoice(b.readUnsignedByte());}
            public void encode(RegistryFriendlyByteBuf b,WorldChoice p){b.writeByte(p.choice);}
        };
        public Type<WorldChoice> type(){return TYPE;}
    }
    public static Consumer<Status> client=p->{};
    private static final Set<UUID> WORLD=new HashSet<>();
    private static final Map<UUID,RaidBags.Bag> CHOSEN=new HashMap<>();
    private static ServerLevel over(ServerPlayer p){return p.serverLevel().getServer().overworld();}
    private static HearthData data(ServerPlayer p){return HearthData.get(over(p));}
    private static long now(ServerPlayer p){return over(p).getGameTime();}
    static void register(RegisterPayloadHandlersEvent event){
        event.registrar("2").playToClient(Status.TYPE,Status.CODEC,(p,ctx)->ctx.enqueueWork(()->client.accept(p)))
            .playToServer(WorldChoice.TYPE,WorldChoice.CODEC,(p,ctx)->ctx.enqueueWork(()->{
                if(ctx.player() instanceof ServerPlayer player)choose(player,p.choice);
            }));
    }
    static void events(){
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,RaidRespawn::death);
        NeoForge.EVENT_BUS.addListener(RaidRespawn::login);
        NeoForge.EVENT_BUS.addListener(RaidRespawn::respawn);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e)->{WORLD.clear();CHOSEN.clear();});
    }
    private static int delay(ServerPlayer p,RaidBags.Bag b){
        if(b==null)return -1;
        if(b.type()==RaidEquipmentRules.Bag.HOME&&!RaidBags.get(over(p)).homeUnderRaid(over(p),b))return 0;
        return (int)Math.clamp(data(p).respawnUntil(p.getUUID())-now(p),0,RaidEquipmentRules.RESPAWN_DELAY);
    }
    private static void send(ServerPlayer p){
        RaidBags bags=RaidBags.get(over(p));
        RaidBags.Bag home=bags.choice(over(p),p.getUUID(),RaidEquipmentRules.Bag.HOME);
        RaidBags.Bag raider=bags.choice(over(p),p.getUUID(),RaidEquipmentRules.Bag.RAIDER);
        if(p.connection!=null)PacketDistributor.sendToPlayer(p,new Status(!p.isAlive()&&data(p).respawnUntil(p.getUUID())>0,
            delay(p,home),delay(p,raider),raider==null?0:RaidEquipmentRules.RAIDER_RESPAWNS-raider.uses()));
    }
    private static void choose(ServerPlayer p,int choice){
        if(p.isAlive()||choice<0||choice>2)return;
        if(choice!=0&&(p.isCreative()||p.isSpectator()||data(p).respawnUntil(p.getUUID())<=0))return;
        if(choice!=0){
            RaidBags bags=RaidBags.get(over(p));
            RaidBags.Bag b=bags.choice(over(p),p.getUUID(),choice==1?RaidEquipmentRules.Bag.HOME:RaidEquipmentRules.Bag.RAIDER);
            if(delay(p,b)!=0||!bags.validLoaded(over(p),b)){send(p);return;}
            if(spawnPos(over(p),b)==null){Hearths.tell(p,"У спальника нет свободного места для возрождения.");send(p);return;}
            CHOSEN.put(p.getUUID(),b);
        }
        try{
            WORLD.add(p.getUUID());
            p.connection.handleClientCommand(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
        } finally {WORLD.remove(p.getUUID());CHOSEN.remove(p.getUUID());}
    }
    private static BlockPos spawnPos(ServerLevel l,RaidBags.Bag b){
        for(BlockPos q:List.of(b.head().above(),b.foot().above(),b.head().relative(b.facing().getClockWise()),b.head().relative(b.facing().getCounterClockWise()))){
            if(!l.hasChunkAt(q)||!l.hasChunkAt(q.above())||l.isOutsideBuildHeight(q.above()))continue;
            if(l.getBlockState(q).isAir()&&l.getBlockState(q.above()).isAir()&&l.getWorldBorder().isWithinBounds(q))return q;
        }
        return null;
    }
    private static void death(LivingDeathEvent e){
        if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||p.isCreative()||p.isSpectator())return;
        data(p).lockRespawn(p.getUUID(),now(p));send(p);
    }
    private static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p)send(p);}
    private static void respawn(PlayerEvent.PlayerRespawnEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        RaidBags.Bag b=CHOSEN.get(p.getUUID());
        if(b!=null){
            ServerLevel l=over(p);RaidBags bags=RaidBags.get(l);
            BlockPos pos=spawnPos(l,b);
            if(pos!=null&&bags.validLoaded(l,b)){
                p.teleportTo(l,pos.getX()+.5,pos.getY(),pos.getZ()+.5,b.facing().toYRot(),0);
                bags.use(l,b);
            }
        }
        data(p).clearRespawn(p.getUUID());send(p);
    }
    static void tick(ServerLevel l,long now){
        if(now%20!=0)return;
        for(ServerPlayer p:l.getServer().getPlayerList().getPlayers())if(!p.isAlive()&&data(p).respawnUntil(p.getUUID())>0)send(p);
    }
    public static boolean blocked(ServerPlayer p){
        return data(p).respawnUntil(p.getUUID())>0&&!WORLD.contains(p.getUUID());
    }
    public static boolean worldChoice(ServerPlayer p){return WORLD.contains(p.getUUID());}
    public static void remind(ServerPlayer p){send(p);Hearths.tell(p,"Выберите доступный вариант возрождения.");}
    public record Bed(ResourceKey<Level> dimension,BlockPos position,float angle,boolean forced){
        public static Bed capture(ServerPlayer p){return new Bed(p.getRespawnDimension(),p.getRespawnPosition(),p.getRespawnAngle(),p.isRespawnForced());}
        public void restore(ServerPlayer p){if(position!=null)p.setRespawnPosition(dimension,position,angle,forced,false);}
    }
    public static void chooseWorld(){PacketDistributor.sendToServer(new WorldChoice(0));}
    public static void chooseHome(){PacketDistributor.sendToServer(new WorldChoice(1));}
    public static void chooseRaider(){PacketDistributor.sendToServer(new WorldChoice(2));}
}
