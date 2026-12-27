package dev.hz.undead;

import net.minecraft.network.RegistryFriendlyByteBuf;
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
    static void register(RegisterPayloadHandlersEvent e){
        e.registrar("1").playToServer(Struggle.TYPE,Struggle.CODEC,
                (packet,ctx)->ctx.enqueueWork(()->{if(ctx.player() instanceof ServerPlayer p)CrowdCombat.struggle(p);}));
    }
}
