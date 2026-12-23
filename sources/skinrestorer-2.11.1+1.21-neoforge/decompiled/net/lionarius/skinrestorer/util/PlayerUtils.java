package net.lionarius.skinrestorer.util;

import com.google.common.collect.Iterables;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.yggdrasil.response.MinecraftProfilePropertiesResponse;
import it.unimi.dsi.fastutil.Pair;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import net.lionarius.skinrestorer.mixin.ChunkMapAccessor;
import net.lionarius.skinrestorer.mixin.TrackedEntityAccessorInvoker;
import net.lionarius.skinrestorer.skin.SkinTarget;
import net.lionarius.skinrestorer.skin.SkinVariant;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;

public final class PlayerUtils {
   public static final String TEXTURES_KEY = "textures";

   private PlayerUtils() {
   }

   public static Component createTargetListComponent(MinecraftServer server, Collection<SkinTarget> targets) {
      MutableComponent component = Component.empty();
      int index = 0;

      for (SkinTarget target : targets) {
         component.append(target.displayName(server));
         if (++index < targets.size()) {
            component.append(", ");
         }
      }

      return component;
   }

   public static boolean isFakePlayer(ServerPlayer player) {
      return player.getClass() != ServerPlayer.class;
   }

   public static void refreshPlayer(ServerPlayer player) {
      ServerLevel serverLevel = player.serverLevel();
      PlayerList playerList = serverLevel.getServer().getPlayerList();
      ChunkMap chunkMap = serverLevel.getChunkSource().chunkMap;
      playerList.broadcastAll(new ClientboundPlayerInfoRemovePacket(List.of(player.getUUID())));
      playerList.broadcastAll(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(Collections.singleton(player)));
      TrackedEntityAccessorInvoker trackedEntity = (TrackedEntityAccessorInvoker)((ChunkMapAccessor)chunkMap).getEntityMap().get(player.getId());
      if (trackedEntity != null) {
         for (ServerPlayerConnection observerConnection : Set.copyOf(trackedEntity.getSeenBy())) {
            ServerPlayer observer = observerConnection.getPlayer();
            trackedEntity.invokeRemovePlayer(observer);
            TrackedEntityAccessorInvoker trackedObserverEntity = (TrackedEntityAccessorInvoker)((ChunkMapAccessor)chunkMap)
               .getEntityMap()
               .get(observer.getId());
            if (trackedObserverEntity != null) {
               trackedObserverEntity.invokeRemovePlayer(player);
               trackedObserverEntity.invokeUpdatePlayer(player);
            }

            trackedEntity.invokeUpdatePlayer(observer);
         }
      }

      if (!player.isDeadOrDying()) {
         player.connection
            .send(
               new ClientboundBundlePacket(
                  List.of(
                     new ClientboundRespawnPacket(player.createCommonSpawnInfo(serverLevel), (byte)3),
                     new ClientboundGameEventPacket(ClientboundGameEventPacket.LEVEL_CHUNKS_LOAD_START, 0.0F)
                  )
               )
            );
         player.connection.teleport(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
         player.connection.send(new ClientboundSetEntityMotionPacket(player));
         Entity vehicle = player.getVehicle();
         if (vehicle != null) {
            player.connection.send(new ClientboundSetPassengersPacket(vehicle));
         }

         if (!player.getPassengers().isEmpty()) {
            player.connection.send(new ClientboundSetPassengersPacket(player));
         }

         player.onUpdateAbilities();
         player.giveExperiencePoints(0);
         playerList.sendPlayerPermissionLevel(player);
         playerList.sendLevelInfo(player, serverLevel);
         playerList.sendAllPlayerInfo(player);
         playerList.sendActivePlayerEffects(player);
      }
   }

   private static void sendActivePlayerEffects(ServerPlayer player) {
      for (MobEffectInstance effect : player.getActiveEffects()) {
         player.connection.send(new ClientboundUpdateMobEffectPacket(player.getId(), effect, false));
      }
   }

   public static GameProfile cloneGameProfile(GameProfile profile) {
      GameProfile newProfile = new GameProfile(profile.getId(), profile.getName());
      newProfile.getProperties().putAll(profile.getProperties());
      return newProfile;
   }

   public static Property getPlayerSkin(GameProfile profile) {
      return (Property)Iterables.getFirst(profile.getProperties().get("textures"), null);
   }

   public static Pair<String, SkinVariant> getSkinUrl(Property skin) {
      JsonObject textureJson = JsonUtils.skinPropertyToJson(skin);
      if (textureJson != null && textureJson.has("textures")) {
         JsonObject textures = textureJson.getAsJsonObject("textures");
         if (!textures.has("SKIN")) {
            return null;
         }

         JsonObject skinTexture = textures.getAsJsonObject("SKIN");
         if (!skinTexture.has("url")) {
            return null;
         }

         String url = skinTexture.get("url").getAsString();
         SkinVariant variant = SkinVariant.CLASSIC;
         if (skinTexture.has("metadata")) {
            JsonObject metadata = skinTexture.getAsJsonObject("metadata");
            if (metadata.has("model")) {
               String model = metadata.get("model").getAsString();
               variant = model.equals("slim") ? SkinVariant.SLIM : SkinVariant.CLASSIC;
            }
         }

         return Pair.of(url, variant);
      } else {
         return null;
      }
   }

   public static void applyRestoredSkin(GameProfile profile, Property skin) {
      profile.getProperties().removeAll("textures");
      if (skin != null) {
         profile.getProperties().put("textures", skin);
      }
   }

   public static boolean areSkinPropertiesEquals(Property x, Property y) {
      if (x == y) {
         return true;
      }

      if (x == null || y == null) {
         return false;
      }

      if (x.equals(y)) {
         return true;
      }

      JsonObject xJson = JsonUtils.skinPropertyToJson(x);
      JsonObject yJson = JsonUtils.skinPropertyToJson(y);
      return xJson != null && yJson != null ? xJson.equals(yJson) : false;
   }

   public static GameProfile toProfile(MinecraftProfilePropertiesResponse response) {
      GameProfile profile = new GameProfile(response.id(), response.name());
      profile.getProperties().putAll(response.properties());
      return profile;
   }
}
