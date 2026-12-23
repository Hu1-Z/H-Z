package bin.cnpcplus;

import bin.cnpcplus.command.CmdPlayerData;
import bin.cnpcplus.config.CnpcPlusConfig;
import bin.cnpcplus.craftingview.network.CraftingViewNetwork;
import bin.cnpcplus.leakfix.MarkDataCleanup;
import bin.cnpcplus.playerdata.PlayerAutoSave;
import bin.cnpcplus.playerdata.PlayerDataLifecycle;
import bin.cnpcplus.playerdata.PlayerRespawnFix;
import bin.cnpcplus.playerdata.PlayerTrackingCleanup;
import bin.cnpcplus.recipe.RecipeGlobalBootstrap;
import bin.cnpcplus.smelting.SmeltingMenus;
import bin.cnpcplus.smelting.SmeltingRecipeBootstrap;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import top.cnpcplus.ai.PursuitLimit;
import top.cnpcplus.anvil.AnvilCraftHandler;
import top.cnpcplus.anvil.AnvilMenus;
import top.cnpcplus.anvil.AnvilRecipeRegistry;
import top.cnpcplus.config.NpcAiOptimizerConfig;
import top.cnpcplus.drop.DropCraftHandler;
import top.cnpcplus.drop.DropMenus;
import top.cnpcplus.drop.DropRecipeRegistry;
import top.cnpcplus.drop.fx.runtime.DropFxEngine;
import top.cnpcplus.drop.fx.runtime.ProjectileFxTracker;
import top.cnpcplus.quest.QuestDamageLedger;
import top.cnpcplus.quest.QuestProgression;
import top.cnpcplus.questtrigger.ModRegistry;
import top.cnpcplus.shader.ShaderController;
import top.cnpcplus.smithing.SmithingMenus;
import top.cnpcplus.smithing.SmithingRecipeBootstrap;
import top.cnpcplus.smithing.SmithingSerializers;
import top.cnpcplus.station.StationMenu;
import top.cnpcplus.villagertrade.TradeDataStore;

@Mod("cnpcplus")
public class CnpcPlus {
   public static final String MODID = "cnpcplus";
   public static final Logger LOGGER = LogUtils.getLogger();

   public CnpcPlus(IEventBus modEventBus, ModContainer modContainer) {
      modContainer.registerConfig(Type.COMMON, CnpcPlusConfig.SPEC);
      modContainer.registerConfig(Type.COMMON, NpcAiOptimizerConfig.SPEC, "cnpcplus-ai.toml");
      CraftingViewNetwork.register(modEventBus);
      ModRegistry.register(modEventBus);
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, PursuitLimit::filterTarget);
      modEventBus.addListener(SmeltingMenus::register);
      modEventBus.addListener(AnvilMenus::register);
      modEventBus.addListener(SmithingMenus::register);
      modEventBus.addListener(DropMenus::register);
      modEventBus.addListener(StationMenu::register);
      SmithingSerializers.register(modEventBus);
      NeoForge.EVENT_BUS.register(RecipeGlobalBootstrap.class);
      NeoForge.EVENT_BUS.register(ShaderController.class);
      NeoForge.EVENT_BUS.register(SmeltingRecipeBootstrap.class);
      NeoForge.EVENT_BUS.register(AnvilCraftHandler.class);
      NeoForge.EVENT_BUS.register(AnvilRecipeRegistry.class);
      NeoForge.EVENT_BUS.register(SmithingRecipeBootstrap.class);
      NeoForge.EVENT_BUS.register(DropRecipeRegistry.class);
      NeoForge.EVENT_BUS.register(DropCraftHandler.class);
      NeoForge.EVENT_BUS.register(DropFxEngine.class);
      NeoForge.EVENT_BUS.register(ProjectileFxTracker.class);
      NeoForge.EVENT_BUS.register(TradeDataStore.class);
      NeoForge.EVENT_BUS.register(ScoreboardFixListener.class);
      NeoForge.EVENT_BUS.register(QuestProgression.class);
      NeoForge.EVENT_BUS.register(QuestDamageLedger.class);
      NeoForge.EVENT_BUS.register(NoppesCommandBlockAccess.class);
      NeoForge.EVENT_BUS.register(PlayerDataLifecycle.class);
      NeoForge.EVENT_BUS.register(PlayerAutoSave.class);
      NeoForge.EVENT_BUS.register(PlayerRespawnFix.class);
      NeoForge.EVENT_BUS.register(CmdPlayerData.class);
      NeoForge.EVENT_BUS.register(MarkDataCleanup.class);
      NeoForge.EVENT_BUS.register(PlayerTrackingCleanup.class);
   }
}
