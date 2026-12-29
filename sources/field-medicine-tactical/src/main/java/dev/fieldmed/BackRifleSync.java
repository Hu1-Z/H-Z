package dev.fieldmed;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Visual equipment only. Vanilla does not synchronize remote players' unselected hotbars. */
@EventBusSubscriber(modid="fieldmed")
public final class BackRifleSync {
    private static final Map<ServerPlayer,State> LAST=new WeakHashMap<>();
    public static Consumer<State> receiver=state->{};
    private BackRifleSync(){}
    public record State(String player,boolean managed,ItemStack first,ItemStack second) implements CustomPacketPayload {
        public static final Type<State> TYPE=new Type<>(FieldMedicine.id("back_rifles"));
        public static final StreamCodec<RegistryFriendlyByteBuf,State> CODEC=StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,State::player,ByteBufCodecs.BOOL,State::managed,
            ItemStack.OPTIONAL_STREAM_CODEC,State::first,ItemStack.OPTIONAL_STREAM_CODEC,State::second,State::new);
        @Override public Type<State> type(){return TYPE;}
        boolean same(State other){
            return other!=null&&managed==other.managed&&ItemStack.matches(first,other.first)&&ItemStack.matches(second,other.second);
        }
    }
    static State snapshot(ServerPlayer p){
        boolean managed=Kit.active(p)&&!p.isSpectator();
        boolean show=BackRiflePolicy.show(p.getInventory().selected,managed,p.isAlive());
        ItemStack a=show?p.getInventory().getItem(0):ItemStack.EMPTY;
        ItemStack b=show?p.getInventory().getItem(1):ItemStack.EMPTY;
        return new State(p.getUUID().toString(),managed,Pockets.gun(a)?a.copy():ItemStack.EMPTY,Pockets.gun(b)?b.copy():ItemStack.EMPTY);
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p)||p.connection==null||!p.connection.isAcceptingMessages()||p.tickCount%5!=0)return;
        State state=snapshot(p);
        if(!state.same(LAST.get(p))||p.tickCount%100==0){
            LAST.put(p,state);
            PacketDistributor.sendToPlayersTrackingEntity(p,state);
        }
    }
    @SubscribeEvent public static void tracking(PlayerEvent.StartTracking event){
        if(event.getEntity() instanceof ServerPlayer observer&&event.getTarget() instanceof ServerPlayer target)
            PacketDistributor.sendToPlayer(observer,snapshot(target));
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){
        if(event.getEntity() instanceof ServerPlayer p)LAST.remove(p);
    }
    @EventBusSubscriber(modid="fieldmed",bus=EventBusSubscriber.Bus.MOD)
    public static final class Registration{
        @SubscribeEvent public static void register(RegisterPayloadHandlersEvent event){
            event.registrar("11-tactical").playToClient(State.TYPE,State.CODEC,(state,context)->receiver.accept(state));
        }
    }
}
