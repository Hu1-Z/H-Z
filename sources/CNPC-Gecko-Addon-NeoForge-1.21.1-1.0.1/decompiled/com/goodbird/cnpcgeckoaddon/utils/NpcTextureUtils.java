package com.goodbird.cnpcgeckoaddon.utils;

import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import noppes.npcs.client.renderer.RenderNPCInterface;
import noppes.npcs.entity.EntityCustomNpc;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.shared.client.util.ImageDownloadAlt;
import noppes.npcs.shared.client.util.ResourceDownloader;

public class NpcTextureUtils {
   public static ResourceLocation getNpcTexture(EntityNPCInterface npc) {
      if (npc.textureLocation == null) {
         if (npc.display.skinType == 0) {
            npc.textureLocation = ResourceLocation.tryParse(npc.display.getSkinTexture());
         } else {
            if (RenderNPCInterface.LastTextureTick < 5) {
               return DefaultPlayerSkin.getDefaultTexture();
            }

            if (npc.display.skinType == 1 && npc.display.playerProfile != null) {
               Minecraft minecraft = Minecraft.getInstance();
               PlayerSkin skin = minecraft.getSkinManager().getInsecureSkin(npc.display.playerProfile);
               npc.textureLocation = skin.texture();
            } else if (npc.display.skinType == 2 && !npc.display.getSkinUrl().isEmpty()) {
               try {
                  boolean fixSkin = npc instanceof EntityCustomNpc && ((EntityCustomNpc)npc).modelData.getEntity(npc) == null;
                  File file = ResourceDownloader.getUrlFile(npc.display.getSkinUrl(), fixSkin);
                  npc.textureLocation = ResourceDownloader.getUrlResourceLocation(npc.display.getSkinUrl(), fixSkin);
                  loadSkin(file, npc.textureLocation, npc.display.getSkinUrl(), fixSkin);
               } catch (Exception ex) {
                  ex.printStackTrace();
               }
            }
         }
      }

      return npc.textureLocation == null ? DefaultPlayerSkin.getDefaultTexture() : npc.textureLocation;
   }

   private static void loadSkin(File file, ResourceLocation resource, String par1Str, boolean fix64) {
      TextureManager texturemanager = Minecraft.getInstance().getTextureManager();
      AbstractTexture object = texturemanager.getTexture(resource);
      if (object == null) {
         AbstractTexture var6 = new ImageDownloadAlt(file, par1Str, resource, DefaultPlayerSkin.getDefaultTexture(), fix64, () -> {});
         texturemanager.register(resource, var6);
      }
   }
}
