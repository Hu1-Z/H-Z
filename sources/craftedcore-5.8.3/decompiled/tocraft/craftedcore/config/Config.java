package tocraft.craftedcore.config;

import java.nio.file.Path;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;
import tocraft.craftedcore.CraftedCore;
import tocraft.craftedcore.network.ModernNetworking;
import tocraft.craftedcore.platform.PlatformData;

public interface Config {
   @Nullable
   String getName();

   @Nullable
   default Path getPath() {
      return this.getName() != null ? ConfigLoader.getConfigPath(this.getName()) : null;
   }

   default void save() {
      ConfigLoader.writeConfigFile(this);
   }

   default void sendToPlayer(ServerPlayer target) {
      ModernNetworking.sendToPlayer(target, ConfigLoader.CONFIG_SYNC, ConfigLoader.getConfigSyncTag(this));
   }

   default void sendToAllPlayers(ServerLevel serverLevel) {
      for (ServerPlayer target : serverLevel.players()) {
         this.sendToPlayer(target);
      }
   }

   @OnlyIn(Dist.CLIENT)
   @Nullable
   default Screen constructConfigScreen(Screen parent) {
      if (!PlatformData.isModLoaded("cloth-config") && !PlatformData.isModLoaded("cloth_config")) {
         CraftedCore.LOGGER.warn("Cloth config not found!");
         return null;
      } else {
         return ClothConfigApi.constructConfigScreen(this, parent);
      }
   }
}
