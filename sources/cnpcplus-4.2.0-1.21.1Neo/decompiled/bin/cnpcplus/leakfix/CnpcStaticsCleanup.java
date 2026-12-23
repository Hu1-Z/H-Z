package bin.cnpcplus.leakfix;

import bin.cnpcplus.mixin.leakfix.MarkDataAccessor;
import bin.cnpcplus.mixin.leakfix.PlayerDataAdapter;
import java.util.Map;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import noppes.npcs.api.wrapper.WorldWrapper;
import noppes.npcs.api.wrapper.WrapperNpcAPI;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.entity.data.DataScenes;

@EventBusSubscriber(modid = "cnpcplus")
public final class CnpcStaticsCleanup {
   private CnpcStaticsCleanup() {
   }

   @SubscribeEvent
   public static void onServerStopped(ServerStoppedEvent event) {
      EntityNPCInterface.ChatEventPlayer = null;
      EntityNPCInterface.CommandPlayer = null;
      EntityNPCInterface.GenericPlayer = null;
      WrapperNpcAPI.clearCache();
      if (WorldWrapper.tempData != null) {
         WorldWrapper.tempData.clear();
      }

      if (DataScenes.ScenesToRun != null) {
         DataScenes.ScenesToRun.clear();
      }

      if (DataScenes.StartedScenes != null) {
         DataScenes.StartedScenes.clear();
      }

      Map<?, ?> playerData = PlayerDataAdapter.cnpcplus$dataMap();
      if (playerData != null) {
         playerData.clear();
      }

      Map<?, ?> markData = MarkDataAccessor.cnpcplus$dataMap();
      if (markData != null) {
         markData.clear();
      }
   }
}
