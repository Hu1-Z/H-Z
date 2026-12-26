package dev.hz.undead;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** All mutations use the exact same SavedData and validation as /hzundead region. */
final class RegionNetwork {
    enum Action {REFRESH,POS1,POS2,CREATE,DELETE,PRESET,DENSITY,SIEGE,POPULATION}
    record Request(String dimension,int action,String id,int value) implements CustomPacketPayload {
        static final Type<Request> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("hzundead","region_action"));
        static final StreamCodec<RegistryFriendlyByteBuf,Request> CODEC=new StreamCodec<>(){
            @Override public Request decode(RegistryFriendlyByteBuf b){return new Request(b.readUtf(128),b.readVarInt(),b.readUtf(48),b.readInt());}
            @Override public void encode(RegistryFriendlyByteBuf b,Request p){b.writeUtf(p.dimension,128);b.writeVarInt(p.action);b.writeUtf(p.id,48);b.writeInt(p.value);}
        };
        @Override public Type<Request> type(){return TYPE;}
    }
    record Snapshot(CompoundTag data) implements CustomPacketPayload {
        static final Type<Snapshot> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("hzundead","region_snapshot"));
        static final StreamCodec<RegistryFriendlyByteBuf,Snapshot> CODEC=new StreamCodec<>(){
            @Override public Snapshot decode(RegistryFriendlyByteBuf b){var n=b.readNbt();return new Snapshot(n==null?new CompoundTag():n);}
            @Override public void encode(RegistryFriendlyByteBuf b,Snapshot p){b.writeNbt(p.data);}
        };
        @Override public Type<Snapshot> type(){return TYPE;}
    }
    private static final Map<ServerPlayer,Integer> LAST_REQUEST=new WeakHashMap<>();
    // Installed only during client setup, avoiding common-side references to any client-only classes.
    static Consumer<CompoundTag> clientReceiver=tag->{};
    static void register(RegisterPayloadHandlersEvent e){
        var registrar=e.registrar("1");
        registrar.playToServer(Request.TYPE,Request.CODEC,RegionNetwork::server);
        registrar.playToClient(Snapshot.TYPE,Snapshot.CODEC,RegionNetwork::client);
    }
    private static void client(Snapshot p,IPayloadContext ctx){ctx.enqueueWork(()->clientReceiver.accept(p.data));}
    private static void server(Request r,IPayloadContext ctx){
        ctx.enqueueWork(()->{if(ctx.player() instanceof ServerPlayer p)handle(p,r);});
    }
    private static boolean allowed(ServerPlayer p){
        return p.isAlive()&&p.hasPermissions(2)&&(p.getMainHandItem().is(UndeadItems.REGION_TOOL.get())||p.getOffhandItem().is(UndeadItems.REGION_TOOL.get()));
    }
    static void open(ServerPlayer p){if(allowed(p))send(p,true,"",false);}
    private static void handle(ServerPlayer p,Request r){
        if(!allowed(p)||!p.level().dimension().location().toString().equals(r.dimension))return;
        if(r.action<0||r.action>=Action.values().length)return;
        Integer last=LAST_REQUEST.put(p,p.tickCount);
        if(last!=null&&last==p.tickCount)return; // at most one expensive operation per player/tick
        var region=RegionData.get(p.serverLevel());var selection=RegionCommands.selection(p);
        Action action=Action.values()[r.action];
        RegionEdit.Result result;
        if(action==Action.POS1||action==Action.POS2){
            RegionCommands.setPoint(p.getUUID(),p.level().dimension(),p.blockPosition(),action==Action.POS1);
            result=new RegionEdit.Result(true,"point_saved");
        }else result=RegionEdit.apply(region,selection,action,r.id,r.value);
        send(p,false,result.status(),action==Action.POPULATION,result.success());
    }
    private static void send(ServerPlayer p,boolean open,String status,boolean population){send(p,open,status,population,true);}
    private static void send(ServerPlayer p,boolean open,String status,boolean population,boolean success){
        var data=RegionData.get(p.serverLevel());var sel=RegionCommands.selection(p);
        CompoundTag tag=new CompoundTag();tag.putBoolean("open",open);tag.putBoolean("success",success);
        tag.putString("dimension",p.level().dimension().location().toString());
        tag.putString("status",status);
        BlockPos at=p.blockPosition();tag.putInt("x",at.getX());tag.putInt("z",at.getZ());
        if(sel.a()!=null){tag.putInt("aX",sel.a().getX());tag.putInt("aZ",sel.a().getZ());}
        if(sel.b()!=null){tag.putInt("bX",sel.b().getX());tag.putInt("bZ",sel.b().getZ());}
        var current=data.at(at);tag.putString("current",current==null?"":current.id());
        ListTag list=new ListTag();
        for(var region:data.all()){
            CompoundTag t=new CompoundTag();t.putString("id",region.id());t.putInt("preset",region.preset().ordinal());
            t.putInt("density",region.density());t.putBoolean("siege",data.siegeEnabled(region.id()));
            t.putInt("minX",region.minX());t.putInt("minZ",region.minZ());t.putInt("maxX",region.maxX());t.putInt("maxZ",region.maxZ());
            list.add(t);
        }
        tag.put("regions",list);
        if(population)tag.putString("population",PopulationData.get(p.serverLevel()).info(p.serverLevel(),at,p));
        PacketDistributor.sendToPlayer(p,new Snapshot(tag));
    }
}
