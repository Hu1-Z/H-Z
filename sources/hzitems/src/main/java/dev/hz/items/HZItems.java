package dev.hz.items;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod("hzitems")
public final class HZItems {
    public static final String ID="hzitems";
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(ID);
    public HZItems(IEventBus modBus){
        for(var entry:ItemCatalog.ENTRIES)ITEMS.register(entry.id(),()->new Item(new Item.Properties()));
        ITEMS.register(modBus);
        HZCreativeTab.register(modBus);
    }
}
