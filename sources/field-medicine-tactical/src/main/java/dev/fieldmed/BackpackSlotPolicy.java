package dev.fieldmed;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.event.CurioCanEquipEvent;
import top.theillusivec4.curios.api.event.CurioChangeEvent;

/** Apply slot validation on both sides, including the native Curios menu and quick equip. */
@EventBusSubscriber(modid="fieldmed",bus=EventBusSubscriber.Bus.MOD)
public final class BackpackSlotPolicy {
    private BackpackSlotPolicy(){}
    static boolean allows(boolean backpack,String slot){return !backpack||"backpack".equals(slot);}
    @SubscribeEvent public static void setup(FMLCommonSetupEvent e){
        if(ModList.get().isLoaded("curios")&&ModList.get().isLoaded("fracturepoint"))
            e.enqueueWork(Bridge::register);
    }
    private static final class Bridge {
        static boolean backpack(ItemStack stack){
            var def=com.raiiiden.fracturepoint.pack.Gear.of(stack);
            return def!=null&&def.category().name().equals("BACKPACK");
        }
        static void register(){
            NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,Bridge::canEquip);
            NeoForge.EVENT_BUS.addListener(Bridge::changed);
        }
        static void canEquip(CurioCanEquipEvent e){
            var context=e.getSlotContext();
            if(context.entity() instanceof Player&&!allows(backpack(e.getStack()),context.identifier()))
                e.setEquipResult(TriState.FALSE);
        }
        static void changed(CurioChangeEvent e){
            if(e.getEntity() instanceof ServerPlayer p)Stamina.invalidate(p);
        }
    }
}
