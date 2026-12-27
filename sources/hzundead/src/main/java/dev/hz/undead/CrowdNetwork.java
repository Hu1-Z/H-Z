package dev.hz.undead;

import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** The key packet contains no target or client-provided strength. All rules are server-side. */
final class CrowdNetwork {
    record Struggle() implements CustomPacketPayload {
        static final Type<Struggle> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("hzundead","crowd_struggle"));
        static final StreamCodec<RegistryFriendlyByteBuf,Struggle> CODEC=new StreamCodec<>(){
            @Override public Struggle decode(RegistryFriendlyByteBuf b){return new Struggle();}
            @Override public void encode(RegistryFriendlyByteBuf b,Struggle value){}
        };
        @Override public Type<Struggle> type(){return TYPE;}
    }
    // Only the server creates pairing snapshots. No client can choose a target or begin a hold.
    record PoseLink(int holder,int victim,byte code,int age) implements CustomPacketPayload {
        static final Type<PoseLink> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("hzundead","crowd_pose_link"));
        static final StreamCodec<RegistryFriendlyByteBuf,PoseLink> CODEC=new StreamCodec<>(){
            @Override public PoseLink decode(RegistryFriendlyByteBuf b){return new PoseLink(b.readVarInt(),b.readVarInt(),b.readByte(),b.readVarInt());}
            @Override public void encode(RegistryFriendlyByteBuf b,PoseLink p){b.writeVarInt(p.holder);b.writeVarInt(p.victim);b.writeByte(p.code);b.writeVarInt(p.age);}
        };
        @Override public Type<PoseLink> type(){return TYPE;}
    }
    static Consumer<PoseLink> clientPose=packet->{};
    static void link(Mob holder,ServerPlayer victim,byte code,long age){
        if(!victim.isRemoved()&&holder.level()==victim.level())
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(victim,new PoseLink(holder.getId(),victim.getId(),code,(int)Math.clamp(age,0L,80L)));
    }
    static void register(RegisterPayloadHandlersEvent e){
        var registrar=e.registrar("1");
        registrar.playToServer(Struggle.TYPE,Struggle.CODEC,
                (packet,ctx)->ctx.enqueueWork(()->{if(ctx.player() instanceof ServerPlayer p)CrowdCombat.struggle(p);}));
        registrar.playToClient(PoseLink.TYPE,PoseLink.CODEC,(packet,ctx)->ctx.enqueueWork(()->clientPose.accept(packet)));
    }
}
