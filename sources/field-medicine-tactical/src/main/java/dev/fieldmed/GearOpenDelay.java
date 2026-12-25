package dev.fieldmed;

import com.raiiiden.fracturepoint.gear.GearMenus;
import com.raiiiden.fracturepoint.gear.GearStorage;
import com.raiiiden.fracturepoint.pack.Gear;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Server-authoritative seven-second delay; never store copies or reopen stale gear. */
@EventBusSubscriber(modid="fieldmed")
public final class GearOpenDelay {
    private static final int TICKS=140;
    private static final Map<UUID,Pending> QUEUE=new HashMap<>();
    private static final ThreadLocal<Boolean> OPENING=ThreadLocal.withInitial(()->false);
    private record Pending(ItemStack stack,Vec3 origin,net.minecraft.world.level.Level level,int until,float health){}
    private GearOpenDelay(){}
    public static boolean defer(ServerPlayer player,ItemStack stack){
        if(OPENING.get()||player.isCreative())return false;
        var definition=Gear.of(stack);
        if(definition==null||!definition.category().name().equals("BACKPACK"))return false;
        if(!player.isAlive()||player.isSpectator()||player.containerMenu!=player.inventoryMenu||GearStorage.of(stack).isEmpty())return true;
        if(!owns(player,stack))return true;
        QUEUE.putIfAbsent(player.getUUID(),new Pending(stack,player.position(),player.level(),player.tickCount+TICKS,player.getHealth()));
        player.displayClientMessage(Component.literal("Открытие рюкзака… 7 сек."),true);
        return true;
    }
    private static boolean owns(ServerPlayer player,ItemStack stack){
        return GearMenus.worn(player).stream().anyMatch(s->s==stack)
            ||player.getInventory().items.stream().anyMatch(s->s==stack)
            ||player.getOffhandItem()==stack;
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer player))return;
        Pending p=QUEUE.get(player.getUUID());
        if(p==null)return;
        if(!player.isAlive()||player.isSpectator()||player.level()!=p.level||player.containerMenu!=player.inventoryMenu
            ||player.position().distanceToSqr(p.origin)>0.64||player.getHealth()<p.health||player.hurtTime>0
            ||p.stack.isEmpty()||!owns(player,p.stack)){
            QUEUE.remove(player.getUUID());
            player.displayClientMessage(Component.literal("Открытие рюкзака отменено"),true);
            return;
        }
        int remaining=p.until-player.tickCount;
        if(remaining>0){
            if(remaining%20==0)player.displayClientMessage(Component.literal("Открытие рюкзака… "+remaining/20+" сек."),true);
            return;
        }
        QUEUE.remove(player.getUUID());OPENING.set(true);
        try{GearMenus.open(player,p.stack);}
        finally{OPENING.remove();}
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){QUEUE.remove(event.getEntity().getUUID());}
}
