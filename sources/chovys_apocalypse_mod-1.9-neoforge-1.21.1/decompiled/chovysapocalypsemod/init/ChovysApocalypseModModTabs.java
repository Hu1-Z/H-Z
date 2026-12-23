package chovysapocalypsemod.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(bus = Bus.MOD)
public class ChovysApocalypseModModTabs {
   public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "chovys_apocalypse_mod");
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = REGISTRY.register(
      "tab",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("item_group.chovys_apocalypse_mod.tab"))
         .icon(() -> new ItemStack((ItemLike)ChovysApocalypseModModItems.GASMASKITEMTAB.get()))
         .displayItems((parameters, tabData) -> {
            tabData.accept((ItemLike)ChovysApocalypseModModItems.FIREAXE.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.ALUMINIUMBAT.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.BASEBALLBAT_2.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.BASEBALLBAT.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.KATANA.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.MILITARYKNIFE.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.MACHETE.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.WRENCH.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.POLICABATON.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.SLEDGEHAMMER.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.CROWBAR.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.PITCHFORK.get());
            tabData.accept(((Block)ChovysApocalypseModModBlocks.FOODCRATE.get()).asItem());
            tabData.accept(((Block)ChovysApocalypseModModBlocks.WEAPONCRATE.get()).asItem());
            tabData.accept(((Block)ChovysApocalypseModModBlocks.OLDBRICKS.get()).asItem());
            tabData.accept(((Block)ChovysApocalypseModModBlocks.DRAWER.get()).asItem());
            tabData.accept(((Block)ChovysApocalypseModModBlocks.CARGOBOX.get()).asItem());
            tabData.accept(((Block)ChovysApocalypseModModBlocks.BARRICADE.get()).asItem());
            tabData.accept(((Block)ChovysApocalypseModModBlocks.TRAFFICBARRICADE.get()).asItem());
            tabData.accept(((Block)ChovysApocalypseModModBlocks.WIRE.get()).asItem());
            tabData.accept(((Block)ChovysApocalypseModModBlocks.CONE.get()).asItem());
            tabData.accept(((Block)ChovysApocalypseModModBlocks.WOODBOARDS.get()).asItem());
            tabData.accept(((Block)ChovysApocalypseModModBlocks.NEWSPAPER.get()).asItem());
            tabData.accept(((Block)ChovysApocalypseModModBlocks.TOILETPAPER.get()).asItem());
            tabData.accept(((Block)ChovysApocalypseModModBlocks.METALWALL.get()).asItem());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.CANNEDBEEF.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.CANNEDMUTTON.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.CANNEDSALMON.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.CANNEDPATATO.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.CANNEDTUNA.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.MRE.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.EPMTYCAN.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.SODA.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.DONUT.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.CROISSAN.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.BANANA.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.CHEESE.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.PEPPER.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.CORN.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.ONION.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.TOMATO.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.LETTUCE.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.PROTEINBAR.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.CHOCOLATE.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.MILKBOTTLE.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.NECROSHROOM.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.LOCKPICK.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.BANDAGE.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.ANTIBIOTICS.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.BROKENWATCH.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.CLOTH.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.TAPE.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.FLOUR.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.IRONSTICK.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.TAPE_1.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.RIOTSHIELD.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.POLICEVEST_CHESTPLATE.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.RAWANCHOVY.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.COOKEDANCHOVY.get());
            tabData.accept((ItemLike)ChovysApocalypseModModItems.EXPLOSIVEARROW.get());
         })
         .build()
   );

   @SubscribeEvent
   public static void buildTabContentsVanilla(BuildCreativeModeTabContentsEvent tabData) {
      if (tabData.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
         tabData.accept((ItemLike)ChovysApocalypseModModItems.ANCHOVY_SPAWN_EGG.get());
      }
   }
}
