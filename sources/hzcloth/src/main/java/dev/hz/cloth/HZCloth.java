package dev.hz.cloth;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@Mod(HZCloth.ID)
public final class HZCloth {
    public static final String ID="hzcloth";
    private static final String PREFIX="hzcloth_";
    public HZCloth(IEventBus bus) {
        bus.addListener(this::creative);
        NeoForge.EVENT_BUS.addListener(this::tooltip);
    }
    public static String key(ItemStack stack) {
        if(stack.isEmpty())return "";
        var id=BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id!=null&&id.getNamespace().equals("packengine")&&id.getPath().startsWith(PREFIX)
            ?id.getPath().substring(PREFIX.length()):"";
    }
    private void creative(BuildCreativeModeTabContentsEvent event) {
        if(!event.getTabKey().location().equals(ResourceLocation.fromNamespaceAndPath("hz","all")))return;
        for(var item:BuiltInRegistries.ITEM) {
            var stack=item.getDefaultInstance();
            if(!key(stack).isEmpty())event.accept(stack);
        }
    }
    private void tooltip(ItemTooltipEvent event) {
        String key=key(event.getItemStack());
        int cap=Catalog.capacity(key);
        if(cap>0)event.getToolTip().add(Component.translatable(key.endsWith("backpack")?"item.hzcloth.backpack":"item.hzcloth.pockets",cap));
    }
}
