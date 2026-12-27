package dev.fieldmed;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Owner-only hundredths. The client cannot send stamina, equipment or costs. */
@EventBusSubscriber(modid="fieldmed",bus=EventBusSubscriber.Bus.MOD)
public final class StaminaSync {
    record Update(int amount,int load,boolean locked) implements CustomPacketPayload {
        static final Type<Update> TYPE=new Type<>(FieldMedicine.id("stamina"));
        static final StreamCodec<RegistryFriendlyByteBuf,Update> CODEC=new StreamCodec<>(){
            public Update decode(RegistryFriendlyByteBuf b){return new Update(b.readUnsignedShort(),b.readUnsignedShort(),b.readBoolean());}
            public void encode(RegistryFriendlyByteBuf b,Update u){b.writeShort(u.amount);b.writeShort(u.load);b.writeBoolean(u.locked);}
        };
        public Type<Update> type(){return TYPE;}
    }
    @SubscribeEvent public static void register(RegisterPayloadHandlersEvent event){
        event.registrar("2.0").playToClient(Update.TYPE,Update.CODEC,(u,ctx)->ctx.enqueueWork(()->{
            var data=ctx.player().getPersistentData();
            data.putInt("hzStamina",u.amount);
            data.putInt("hzLoad",u.load);
            data.putBoolean("hzExhausted",u.locked);
            if(u.locked)ctx.player().setSprinting(false);
        }));
    }
    public static float fraction(Player p){
        var data=p.getPersistentData();
        return data.contains("hzStamina")?data.getInt("hzStamina")/10000f:1f;
    }
    public static double load(Player p){return p.getPersistentData().getInt("hzLoad")/100.0;}
}
