package bin.cnpcplus;

import bin.cnpcplus.smelting.SmeltingClientData;
import bin.cnpcplus.smelting.SmeltingMenus;
import bin.cnpcplus.smelting.client.SmeltingScreen;
import java.util.List;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.level.ItemLike;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import noppes.npcs.CustomTabs;
import top.cnpcplus.anvil.AnvilMenus;
import top.cnpcplus.anvil.client.GuiNpcAnvilRecipes;
import top.cnpcplus.drop.DropMenus;
import top.cnpcplus.drop.client.GuiDropRecipes;
import top.cnpcplus.questtrigger.ModRegistry;
import top.cnpcplus.questtrigger.client.QuestTriggerOverlay;
import top.cnpcplus.shader.client.ClientShaders;
import top.cnpcplus.smithing.SmithingMenus;
import top.cnpcplus.smithing.client.GuiNpcSmithingRecipes;
import top.cnpcplus.station.StationMenu;
import top.cnpcplus.station.StationRecipes;
import top.cnpcplus.station.StationScreen;
import top.cnpcplus.wand.client.WandHitboxOverlay;
import top.cnpcplus.wand.client.WandPathOverlay;

@Mod(value = "cnpcplus", dist = Dist.CLIENT)
@EventBusSubscriber(modid = "cnpcplus", value = Dist.CLIENT)
public class CnpcPlusClient {
   @SubscribeEvent
   public static void questTriggerTab(BuildCreativeModeTabContentsEvent event) {
      if (event.getTab() == CustomTabs.CNPCS.get()) {
         event.accept((ItemLike)ModRegistry.QUEST_TRIGGER_ITEM.get());
      }
   }

   public CnpcPlusClient(ModContainer container) {
      container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
      NeoForge.EVENT_BUS.register(ClientShaders.class);
      NeoForge.EVENT_BUS.addListener(WandHitboxOverlay::render);
      NeoForge.EVENT_BUS.addListener(WandPathOverlay::render);
      NeoForge.EVENT_BUS.addListener(QuestTriggerOverlay::onRenderLevelStage);
      NeoForge.EVENT_BUS.addListener(CnpcPlusClient::clearRecipeLists);
   }

   private static void clearRecipeLists(LoggingOut event) {
      SmeltingClientData.set(List.of(), -1);
      StationRecipes.CLIENT.clear();
   }

   @SubscribeEvent
   public static void registerScreens(RegisterMenuScreensEvent event) {
      event.register(SmeltingMenus.TYPE, SmeltingScreen::new);
      event.register(AnvilMenus.TYPE, GuiNpcAnvilRecipes::new);
      event.register(SmithingMenus.TYPE, GuiNpcSmithingRecipes::new);
      event.register(DropMenus.TYPE, GuiDropRecipes::new);
      event.register(StationMenu.TYPE, StationScreen::new);
   }

   @SubscribeEvent
   public static void reloadShaders(RegisterClientReloadListenersEvent event) {
      event.registerReloadListener((ResourceManagerReloadListener)resources -> ClientShaders.reloadAll());
   }
}
