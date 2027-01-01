package dev.hz.undead;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

final class UndeadItems {
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems("hzundead");
    static final Supplier<Item> STALKER=ITEMS.register("night_stalker_spawn_egg",()->new HordeEgg(0));
    static final Supplier<Item> INFECTED=ITEMS.register("infected_spawn_egg",()->new HordeEgg(6));
    static final List<Supplier<Item>> HORDES=List.of(horde(1),horde(2),horde(3),horde(4),horde(5));
    private static Supplier<Item> horde(int n){return ITEMS.register("horde_"+n+"_spawn_egg",()->new HordeEgg(n));}
    static final Supplier<Item> BUILD_TOOL=ITEMS.register("build_tool",BuildTool::new);
    static final Supplier<Item> REGION_TOOL=ITEMS.register("region_tool",RegionTool::new);
    static final Supplier<Item> LOCKPICK=ITEMS.register("lockpick",()->new Item(new Item.Properties().durability(8)));
    static final Supplier<Item> DECODER=ITEMS.register("decoder",()->new Item(new Item.Properties().durability(16)));
    static final Supplier<Item> CHARGE=ITEMS.register("c4_charge",()->new RaidChargeItem(RaidEquipmentRules.Charge.C4));
    static final Supplier<Item> HEAVY_CHARGE=ITEMS.register("heavy_charge",()->new RaidChargeItem(RaidEquipmentRules.Charge.HEAVY));
    static final Supplier<Item> HOME_BAG=ITEMS.register("home_sleeping_bag",()->new RaidBagItem(RaidEquipmentRules.Bag.HOME));
    static final Supplier<Item> RAIDER_BAG=ITEMS.register("raider_sleeping_bag",()->new RaidBagItem(RaidEquipmentRules.Bag.RAIDER));
    static final Supplier<Item> CAN_GRENADE=ITEMS.register("can_grenade",RaidGrenade.GrenadeItem::new);
    static void register(IEventBus bus){
        ITEMS.register(bus);
        bus.addListener((BuildCreativeModeTabContentsEvent e)->{
            if(e.getTabKey().equals(CreativeModeTabs.SPAWN_EGGS)){e.accept(STALKER.get());e.accept(INFECTED.get());for(var egg:HORDES)e.accept(egg.get());}
            if(e.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)){e.accept(REGION_TOOL.get());e.accept(BUILD_TOOL.get());e.accept(LOCKPICK.get());e.accept(DECODER.get());e.accept(CHARGE.get());e.accept(HEAVY_CHARGE.get());e.accept(CAN_GRENADE.get());}
            if(e.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS)){e.accept(HOME_BAG.get());e.accept(RAIDER_BAG.get());}
        });
    }
}

