package net.lionarius.skinrestorer.compat.skinshuffle;

import com.mojang.authlib.properties.Property;
import java.util.Collections;
import net.lionarius.skinrestorer.SkinRestorer;
import net.lionarius.skinrestorer.platform.Services;
import net.lionarius.skinrestorer.skin.SkinService;
import net.lionarius.skinrestorer.skin.SkinTarget;
import net.lionarius.skinrestorer.skin.SkinValue;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class SkinShuffleCompatibility {
   public static final String MOD_ID = "skinshuffle";
   private static final boolean SHOULD_APPLY = !Services.PLATFORM.isModLoaded("skinshuffle");

   private SkinShuffleCompatibility() {
   }

   public static boolean shouldApply() {
      return SHOULD_APPLY;
   }

   public static ResourceLocation resourceLocation(String name) {
      return ResourceLocation.fromNamespaceAndPath("skinshuffle", name);
   }

   public static void onPlayerJoin(ServerPlayer player) {
      Services.COMPATIBILITY.skinShuffle_sendHandshake(player);
   }

   public static void handleSkinRefresh(MinecraftServer server, ServerPlayer player, SkinShuffleSkinRefreshPayload payload) {
      Property property = payload.textureProperty();
      if (property.name().equals("textures")) {
         if (property.hasSignature()) {
            server.execute(
               () -> {
                  SkinService.applySkin(
                     server, Collections.singleton(SkinTarget.of(player)), new SkinValue("skinshuffle", null, null, property), !server.usesAuthentication()
                  );
                  if (server.usesAuthentication() && SkinRestorer.getSkinStorage().hasSavedSkin(player.getUUID())) {
                     SkinRestorer.getSkinStorage().deleteSkin(player.getUUID());
                  }
               }
            );
         }
      }
   }
}
