package dev.hz.blood;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Separate bounded, server-to-client-only visual channel. No changes to the bleed state packet. */
final class TrailNetwork {
    static Consumer<Batch> client=unused->{};
    record Batch(ResourceLocation dimension,long issued,List<TrailStore.Mark> marks) implements CustomPacketPayload {
        static final Type<Batch> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("hzbloodcompat","ground_trail"));
        static final StreamCodec<RegistryFriendlyByteBuf,Batch> CODEC=new StreamCodec<>(){
            @Override public Batch decode(RegistryFriendlyByteBuf b){
                var dim=b.readResourceLocation();long now=b.readLong();int n=b.readVarInt();
                if(n<0||n>TrailStore.MAX_BATCH||now<0||now>Long.MAX_VALUE-TrailStore.LIFETIME)
                    throw new IllegalArgumentException("Invalid blood ground trail batch");
                var list=new ArrayList<TrailStore.Mark>(n);
                for(int i=0;i<n;i++){
                    long id=b.readLong();double x=b.readDouble(),y=b.readDouble(),z=b.readDouble();
                    float ux=b.readFloat(),uz=b.readFloat(),length=b.readFloat(),width=b.readFloat();
                    int level=b.readUnsignedByte(),ttl=b.readVarInt();
                    var m=new TrailStore.Mark(id,x,y,z,ux,uz,length,width,level,now+ttl);
                    if(ttl<=0||ttl>TrailStore.LIFETIME||!m.valid())throw new IllegalArgumentException("Invalid blood trail mark");
                    list.add(m);
                }
                return new Batch(dim,now,List.copyOf(list));
            }
            @Override public void encode(RegistryFriendlyByteBuf b,Batch packet){
                b.writeResourceLocation(packet.dimension);b.writeLong(packet.issued);b.writeVarInt(packet.marks.size());
                for(var m:packet.marks){
                    b.writeLong(m.id());b.writeDouble(m.x());b.writeDouble(m.y());b.writeDouble(m.z());
                    b.writeFloat(m.ux());b.writeFloat(m.uz());b.writeFloat(m.length());b.writeFloat(m.width());
                    b.writeByte(m.severity());b.writeVarInt((int)(m.expires()-packet.issued));
                }
            }
        };
        @Override public Type<Batch> type(){return TYPE;}
    }
    static void register(RegisterPayloadHandlersEvent event){
        event.registrar("1").playToClient(Batch.TYPE,Batch.CODEC,(p,ctx)->ctx.enqueueWork(()->client.accept(p)));
    }
    private TrailNetwork(){}
}
