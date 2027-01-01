package dev.fieldmed;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Optional shared tab: no linkage to classes belonging to another H-Z module. */
final class HZCreativeTab {
    private static final DeferredRegister<CreativeModeTab> TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,"hz");
    private HZCreativeTab(){}
    static void register(IEventBus bus){
        if(ModList.get().isLoaded("hzitems")||ModList.get().isLoaded("hzundead"))return;
        TABS.register("all",()->CreativeModeTab.builder()
            .title(Component.literal("H-Z"))
            .icon(HZCreativeTab::icon)
            .displayItems((parameters,output)->{
                // The registry is complete when creative contents are built. Never cache or
                // resolve missing mod IDs here; new modules are picked up automatically.
                for(Item item:BuiltInRegistries.ITEM){
                    if(!item.isEnabled(parameters.enabledFeatures()))continue;
                    var id=BuiltInRegistries.ITEM.getKey(item);
                    if(id!=null&&member(id.getNamespace()))output.accept(item);
                }
            }).build());
        TABS.register(bus);
    }
    static boolean member(String namespace){return namespace.equals("fieldmed")||namespace.startsWith("hz");}
    private static ItemStack icon(){
        Item preferred=BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("fieldmed","kit"));
        if(preferred!=Items.AIR)return preferred.getDefaultInstance();
        for(Item item:BuiltInRegistries.ITEM){
            var id=BuiltInRegistries.ITEM.getKey(item);
            if(id!=null&&member(id.getNamespace()))return item.getDefaultInstance();
        }
        return Items.BOOK.getDefaultInstance();
    }
}
