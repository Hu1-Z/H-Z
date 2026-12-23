package net.lionarius.skinrestorer.skin;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record SkinTarget(@NotNull UUID id, @Nullable String name) {
   public static SkinTarget of(UUID id) {
      return new SkinTarget(id, null);
   }

   public static SkinTarget of(GameProfile profile) {
      return new SkinTarget(profile.getId(), profile.getName());
   }

   public static SkinTarget of(ServerPlayer player) {
      return of(player.getGameProfile());
   }

   public static SkinTarget byOfflineName(MinecraftServer server, String name) {
      ServerPlayer player = server.getPlayerList().getPlayerByName(name);
      return player != null ? of(player) : new SkinTarget(UUIDUtil.createOfflinePlayerUUID(name), name);
   }

   public Component displayName(MinecraftServer server) {
      ServerPlayer player = server.getPlayerList().getPlayer(this.id);
      if (player != null) {
         Component displayName = player.getDisplayName();
         if (displayName != null) {
            return displayName;
         }
      }

      return (Component)(this.name != null
         ? Component.literal(this.name)
         : (Component)server.getProfileCache()
            .get(this.id)
            .map(profile -> Component.literal(profile.getName()))
            .orElseGet(() -> Component.literal(this.id.toString())));
   }

   @Override
   public boolean equals(Object obj) {
      return obj instanceof SkinTarget other && this.id.equals(other.id);
   }

   @Override
   public int hashCode() {
      return this.id.hashCode();
   }
}
