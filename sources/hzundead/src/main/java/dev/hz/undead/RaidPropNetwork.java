package dev.hz.undead;

import java.util.*;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Bounded, vicinity-filtered visual state. No client input to raid equipment. */
final class RaidPropNetwork {
    record Prop(int model,BlockPos pos,Direction face,Vec3 offset,int age){}
    record Props(List<Prop> values) implements CustomPacketPayload {
        static final Type<Props> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("hzundead","raid_props"));
        static final StreamCodec<RegistryFriendlyByteBuf,Props> CODEC=new StreamCodec<>(){
            public Props decode(RegistryFriendlyByteBuf b){
                int n=b.readVarInt();if(n<0||n>128)throw new IllegalArgumentException("Invalid raid object count");
                List<Prop> values=new ArrayList<>(n);
                for(int i=0;i<n;i++)values.add(new Prop(b.readUnsignedByte(),b.readBlockPos(),Direction.from3DDataValue(b.readUnsignedByte()),
                    new Vec3(b.readFloat(),b.readFloat(),b.readFloat()),b.readVarInt()));
                return new Props(List.copyOf(values));
            }
            public void encode(RegistryFriendlyByteBuf b,Props p){
                b.writeVarInt(p.values.size());
                for(Prop v:p.values){b.writeByte(v.model);b.writeBlockPos(v.pos);b.writeByte(v.face.get3DDataValue());
                    b.writeFloat((float)v.offset.x);b.writeFloat((float)v.offset.y);b.writeFloat((float)v.offset.z);b.writeVarInt(v.age);}
            }
        };
        public Type<Props> type(){return TYPE;}
    }
    record Burst(Vec3 center,float size) implements CustomPacketPayload{
        static final Type<Burst> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("hzundead","raid_burst"));
        static final StreamCodec<RegistryFriendlyByteBuf,Burst> CODEC=new StreamCodec<>(){
            public Burst decode(RegistryFriendlyByteBuf b){return new Burst(new Vec3(b.readDouble(),b.readDouble(),b.readDouble()),b.readFloat());}
            public void encode(RegistryFriendlyByteBuf b,Burst p){b.writeDouble(p.center.x);b.writeDouble(p.center.y);b.writeDouble(p.center.z);b.writeFloat(p.size);}
        };
        public Type<Burst> type(){return TYPE;}
    }
    static Consumer<Props> client=p->{};
    static Consumer<Burst> effects=p->{};
    static void register(RegisterPayloadHandlersEvent event){
        event.registrar("1").playToClient(Props.TYPE,Props.CODEC,(p,ctx)->ctx.enqueueWork(()->client.accept(p)))
            .playToClient(Burst.TYPE,Burst.CODEC,(p,ctx)->ctx.enqueueWork(()->effects.accept(p)));
    }
    static void sync(ServerLevel l,Collection<RaidCharges.Planted> planted,long now){
        for(ServerPlayer p:l.players()){
            List<Prop> visible=new ArrayList<>();
            for(RaidCharges.Planted q:planted){
                if(visible.size()>=128)break;
                if(p.distanceToSqr(Vec3.atCenterOf(q.pos()))>64*64||!l.hasChunkAt(q.pos()))continue;
                int age=(int)Math.clamp(q.type().fuseTicks-(q.due()-now),0L,q.type().fuseTicks-1L);
                visible.add(new Prop(q.type()==RaidEquipmentRules.Charge.C4?2:4,q.pos(),q.face(),q.offset(),age));
            }
            RaidCharges.pendingVisuals(p,visible,now);
            for(RaidBags.Bag b:RaidBags.get(l).visible()){
                if(visible.size()>=128)break;
                if(p.distanceToSqr(b.center())>64*64||!l.hasChunkAt(b.head())||!l.hasChunkAt(b.foot()))continue;
                visible.add(new Prop(b.type()==RaidEquipmentRules.Bag.HOME?6:7,b.head(),b.facing(),b.center().subtract(Vec3.atLowerCornerOf(b.head())),0));
            }
            PacketDistributor.sendToPlayer(p,new Props(List.copyOf(visible)));
        }
    }
    static void burst(ServerLevel l,Vec3 pos,float size){
        for(ServerPlayer p:l.players())if(p.distanceToSqr(pos)<=128*128)PacketDistributor.sendToPlayer(p,new Burst(pos,size));
    }
}
