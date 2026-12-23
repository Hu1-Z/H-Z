package noppes.npcs.client.controllers;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.resources.PlayerSkin;
import noppes.npcs.client.SkinUtil;
import noppes.npcs.controllers.data.PlayerSkinData;

public class ClientSkinController {
   private static final Map<String, PlayerSkinData> skinInfo = new HashMap<>();

   public static void addSkinForPlayer(String playerName, PlayerSkinData skinData) {
      SkinUtil.createPlayerSkin(skinData);
      skinInfo.put(playerName, skinData);
   }

   public static PlayerSkin getSkinForPlayer(String playerName, PlayerSkin other) {
      PlayerSkinData skin = skinInfo.get(playerName);
      return skin == null ? null : new PlayerSkin(skin.getResLoc(), null, other.capeTexture(), other.elytraTexture(), other.model(), true);
   }
}
