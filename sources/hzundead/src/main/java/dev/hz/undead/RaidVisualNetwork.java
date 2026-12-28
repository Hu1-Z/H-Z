package dev.hz.undead;

import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Server-to-client only, purely decorative. Never controls raid progress. */
final class RaidVisualNetwork {
    static final byte STOP=-1, COMPLETE=-2;
    record Pose(int actor,BlockPos lock,byte tool,int elapsed,int duration,Direction face,Vec3 offset) implements CustomPacketPayload {
        static final Type<Pose> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("hzundead","raid_pose"));
        static final StreamCodec<RegistryFriendlyByteBuf,Pose> CODEC=new StreamCodec<>(){
            public Pose decode(RegistryFriendlyByteBuf b){return new Pose(b.readVarInt(),b.readBlockPos(),b.readByte(),
                b.readVarInt(),b.readVarInt(),Direction.from3DDataValue(b.readByte()),new Vec3(b.readFloat(),b.readFloat(),b.readFloat()));}
            public void encode(RegistryFriendlyByteBuf b,Pose p){b.writeVarInt(p.actor);b.writeBlockPos(p.lock);b.writeByte(p.tool);
                b.writeVarInt(p.elapsed);b.writeVarInt(p.duration);b.writeByte(p.face.get3DDataValue());
                b.writeFloat((float)p.offset.x);b.writeFloat((float)p.offset.y);b.writeFloat((float)p.offset.z);}
        };
        public Type<Pose> type(){return TYPE;}
    }
    static Consumer<Pose> client=pose->{};
    static byte code(RaidRules.Tool tool){return switch(tool){case PICKS->0;case DECODER->1;case CHARGE->2;};}
    static void send(ServerPlayer p,BlockPos lock,byte tool,int age,int duration,Direction face,Vec3 offset){
        if(!p.isRemoved()&&p.connection!=null)PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,
            new Pose(p.getId(),lock,tool,age,duration,face,offset));
    }
    static void register(RegisterPayloadHandlersEvent event){
        event.registrar("1").playToClient(Pose.TYPE,Pose.CODEC,(p,ctx)->ctx.enqueueWork(()->client.accept(p)));
    }
}
