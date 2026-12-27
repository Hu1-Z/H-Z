package dev.fieldmed;

import java.lang.ref.WeakReference;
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
    // This state belongs to the current local player object, not shared entity NBT.
    // Respawn, dimension refresh and reconnect cannot carry a previous player's sprint lock.
    private static WeakReference<Player> owner=new WeakReference<>(null);
    private static Update view;
    @SubscribeEvent public static void register(RegisterPayloadHandlersEvent event){
        event.registrar("2.0.1").playToClient(Update.TYPE,Update.CODEC,(u,ctx)->ctx.enqueueWork(()->{
            Player p=ctx.player();
            owner=new WeakReference<>(p);
            view=new Update(Math.clamp(u.amount,0,10000),Math.clamp(u.load,0,7500),u.locked);
            if(view.locked)p.setSprinting(false);
        }));
    }
    private static Update snapshot(Player p){return p.level().isClientSide&&owner.get()==p?view:null;}
    public static boolean ready(Player p){return snapshot(p)!=null;}
    public static float fraction(Player p){Update s=snapshot(p);return s==null?1f:s.amount/10000f;}
    public static double load(Player p){Update s=snapshot(p);return s==null?0:s.load/100.0;}
    public static boolean blocked(Player p){Update s=snapshot(p);return s!=null&&s.locked;}
}
