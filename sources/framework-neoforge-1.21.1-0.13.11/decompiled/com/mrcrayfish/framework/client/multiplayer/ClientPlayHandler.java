package com.mrcrayfish.framework.client.multiplayer;

import com.mrcrayfish.framework.Constants;
import com.mrcrayfish.framework.api.network.MessageContext;
import com.mrcrayfish.framework.config.FrameworkConfigManager;
import com.mrcrayfish.framework.entity.sync.DataEntry;
import com.mrcrayfish.framework.entity.sync.SyncedEntityData;
import com.mrcrayfish.framework.network.message.play.S2CSyncConfigData;
import com.mrcrayfish.framework.network.message.play.S2CUpdateEntityData;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public final class ClientPlayHandler {
   public static void handleSyncEntityData(S2CUpdateEntityData message) {
      Level level = Minecraft.getInstance().level;
      if (level != null) {
         Entity entity = level.getEntity(message.entityId());
         if (entity != null) {
            List<DataEntry<?, ?>> entries = message.entries();
            entries.forEach(entry -> SyncedEntityData.instance().updateClientEntry(entity, (DataEntry<?, ?>)entry));
         }
      }
   }

   public static void handleSyncConfigData(MessageContext context, S2CSyncConfigData message) {
      if (!Minecraft.getInstance().isLocalServer()) {
         Constants.LOG.debug("Received framework config sync from server");
         if (!FrameworkConfigManager.getInstance().processSyncData(message)) {
            context.disconnect(Component.translatable("framework.multiplayer.disconnect.process_config"));
         }
      }
   }
}
