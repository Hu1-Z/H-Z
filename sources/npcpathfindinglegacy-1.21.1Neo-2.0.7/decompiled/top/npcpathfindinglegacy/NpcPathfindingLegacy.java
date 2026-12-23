package top.npcpathfindinglegacy;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.config.ModConfigEvent.Loading;
import net.neoforged.fml.event.config.ModConfigEvent.Reloading;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import top.npcpathfindinglegacy.pathfinding.AsyncPathService;
import top.npcpathfindinglegacy.tactics.TacticalPositions;
import top.npcpathfindinglegacy.tactics.flow.FlowFieldService;
import top.npcpathfindinglegacy.tactics.group.SquadService;
import top.npcpathfindinglegacy.traffic.TrafficController;

@Mod("npcpathfindinglegacy")
public final class NpcPathfindingLegacy {
   public static final String MOD_ID = "npcpathfindinglegacy";
   public static final String NAME = "NPC Pathfinding Legacy";
   public static final String VERSION = "2.0.7";
   public static final Logger LOG = LogUtils.getLogger();

   public NpcPathfindingLegacy(IEventBus modEventBus, ModContainer modContainer) {
      NeoForge.EVENT_BUS.register(AsyncPathService.class);
      NeoForge.EVENT_BUS.register(FlowFieldService.class);
      NeoForge.EVENT_BUS.register(SquadService.class);
      NeoForge.EVENT_BUS.register(TacticalPositions.class);
      NeoForge.EVENT_BUS.register(TrafficController.class);
      modContainer.registerConfig(Type.COMMON, NpcPathfindingConfig.SPEC);
      modEventBus.addListener(this::commonSetup);
      modEventBus.addListener(this::onConfigLoad);
      modEventBus.addListener(this::onConfigReload);
   }

   private void commonSetup(FMLCommonSetupEvent event) {
      NpcPathfindingConfig.refresh();
      LOG.info(
         "[NPC Pathfinding Legacy] Loaded {}. Enhanced mode defaults to off; max {} A* searches/tick and {} nodes/search.",
         new Object[]{"2.0.7", NpcPathfindingConfig.maxEnhancedSearchesPerTick, NpcPathfindingConfig.maxSearchNodes}
      );
   }

   private void onConfigLoad(Loading event) {
      if (event.getConfig().getSpec() == NpcPathfindingConfig.SPEC) {
         NpcPathfindingConfig.refresh();
      }
   }

   private void onConfigReload(Reloading event) {
      if (event.getConfig().getSpec() == NpcPathfindingConfig.SPEC) {
         NpcPathfindingConfig.refresh();
      }
   }
}
