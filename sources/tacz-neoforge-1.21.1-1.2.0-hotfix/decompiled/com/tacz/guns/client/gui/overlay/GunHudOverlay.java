package com.tacz.guns.client.gui.overlay;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.gun.FireMode;
import com.tacz.guns.client.gameplay.ClientAmmoCount;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.client.resource.index.ClientGunIndex;
import com.tacz.guns.client.resource.pojo.display.gun.AmmoCountStyle;
import com.tacz.guns.config.client.RenderConfig;
import com.tacz.guns.resource.pojo.data.gun.Bolt;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import com.tacz.guns.util.AttachmentDataUtils;
import com.tacz.guns.util.time.GunTime;
import java.text.DecimalFormat;
import net.minecraft.SharedConstants;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw.Layer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

public class GunHudOverlay implements Layer {
   private static final ResourceLocation SEMI = ResourceLocation.fromNamespaceAndPath("tacz", "textures/hud/fire_mode_semi.png");
   private static final ResourceLocation AUTO = ResourceLocation.fromNamespaceAndPath("tacz", "textures/hud/fire_mode_auto.png");
   private static final ResourceLocation BURST = ResourceLocation.fromNamespaceAndPath("tacz", "textures/hud/fire_mode_burst.png");
   private static final ResourceLocation HEATBAR = ResourceLocation.fromNamespaceAndPath("tacz", "textures/hud/heat_bar.png");
   private static final ResourceLocation HEATBASE = ResourceLocation.fromNamespaceAndPath("tacz", "textures/hud/heat_base.png");
   private static final DecimalFormat CURRENT_AMMO_FORMAT = new DecimalFormat("000");
   private static final DecimalFormat CURRENT_AMMO_FORMAT_PERCENT = new DecimalFormat("000%");
   private static final DecimalFormat INVENTORY_AMMO_FORMAT = new DecimalFormat("0000");
   private static long checkAmmoTimestamp = -1L;
   private static int cacheMaxAmmoCount = 0;
   private static int cacheInventoryAmmoCount = 0;
   private static final int MAX_AMMO_COUNT = 9999;

   public void render(GuiGraphics graphics, DeltaTracker delta) {
      int width = graphics.guiWidth();
      int height = graphics.guiHeight();
      if ((Boolean)RenderConfig.GUN_HUD_ENABLE.get()) {
         Minecraft mc = Minecraft.getInstance();
         LocalPlayer player = mc.player;
         if (player instanceof IClientPlayerGunOperator && !player.isSpectator()) {
            ItemStack stack = player.getMainHandItem();
            if (stack.getItem() instanceof IGun iGun) {
               ResourceLocation gunId = iGun.getGunId(stack);
               GunData gunData = TimelessAPI.getClientGunIndex(gunId).map(ClientGunIndex::getGunData).orElse(null);
               GunDisplayInstance display = TimelessAPI.getGunDisplay(stack).orElse(null);
               if (gunData != null && display != null) {
                  boolean useInventoryAmmo = iGun.useInventoryAmmo(stack);
                  boolean useDummyAmmo = iGun.useDummyAmmo(stack);
                  boolean overheatLocked = gunData.hasHeatData() && iGun.isOverheatLocked(stack);
                  int ammoCount = useInventoryAmmo
                     ? cacheInventoryAmmoCount + (iGun.hasBulletInBarrel(stack) && gunData.getBolt() != Bolt.OPEN_BOLT ? 1 : 0)
                     : iGun.getCurrentAmmoCount(stack) + (iGun.hasBulletInBarrel(stack) && gunData.getBolt() != Bolt.OPEN_BOLT ? 1 : 0);
                  ammoCount = Math.min(ammoCount, 9999);
                  int ammoCountColor;
                  if ((!(ammoCount < cacheMaxAmmoCount * 0.25) || ammoCount >= 10) && !overheatLocked) {
                     ammoCountColor = useInventoryAmmo && useDummyAmmo ? 5636095 : (useInventoryAmmo ? 16777045 : 16777215);
                  } else {
                     ammoCountColor = 16733525;
                  }

                  int inventoryAmmoCountColor;
                  if (!useInventoryAmmo && useDummyAmmo) {
                     inventoryAmmoCountColor = 5636095;
                  } else {
                     inventoryAmmoCountColor = 11184810;
                  }

                  String currentAmmoCountText;
                  if (display.getAmmoCountStyle() == AmmoCountStyle.PERCENT) {
                     currentAmmoCountText = CURRENT_AMMO_FORMAT_PERCENT.format(ammoCount / (cacheMaxAmmoCount == 0 ? 1.0F : cacheMaxAmmoCount));
                  } else {
                     currentAmmoCountText = CURRENT_AMMO_FORMAT.format(ammoCount);
                  }

                  String inventoryAmmoCountText = useInventoryAmmo ? "" : INVENTORY_AMMO_FORMAT.format(cacheInventoryAmmoCount);
                  if (!useInventoryAmmo && gunData.getReloadData().isInfinite()) {
                     inventoryAmmoCountText = "∞";
                  }

                  handleCacheCount(player, stack, gunData, iGun);
                  graphics.fill(width - 75, height - 43, width - 74, height - 25, -1);
                  PoseStack poseStack = graphics.pose();
                  Font font = mc.font;
                  poseStack.pushPose();
                  poseStack.scale(1.5F, 1.5F, 1.0F);
                  graphics.drawString(font, currentAmmoCountText, (width - 70) / 1.5F, (height - 43) / 1.5F, ammoCountColor, false);
                  poseStack.popPose();
                  poseStack.pushPose();
                  poseStack.scale(0.8F, 0.8F, 1.0F);
                  graphics.drawString(
                     font,
                     inventoryAmmoCountText,
                     (width - 68 + mc.font.width(currentAmmoCountText) * 1.5F) / 0.8F,
                     (height - 43) / 0.8F,
                     inventoryAmmoCountColor,
                     false
                  );
                  poseStack.popPose();
                  String minecraftVersion = SharedConstants.getCurrentVersion().getName();
                  String modVersion = ModList.get().getModFileById("tacz").versionString();
                  String debugInfo = String.format("%s-%s", minecraftVersion, modVersion);
                  poseStack.pushPose();
                  poseStack.scale(0.5F, 0.5F, 1.0F);
                  graphics.drawString(font, debugInfo, (int)((width - 70) / 0.5F), (int)((height - 29.0F) / 0.5F), -5592406);
                  poseStack.popPose();
                  RenderSystem.enableDepthTest();
                  RenderSystem.setShader(GameRenderer::getPositionTexShader);
                  RenderSystem.enableBlend();
                  RenderSystem.defaultBlendFunc();
                  ResourceLocation hudTexture = display.getHUDTexture();
                  ResourceLocation hudEmptyTexture = display.getHudEmptyTexture();
                  if (ammoCount <= 0 || overheatLocked) {
                     if (hudEmptyTexture == null) {
                        RenderSystem.setShaderColor(1.0F, 0.3F, 0.3F, 1.0F);
                     } else {
                        hudTexture = hudEmptyTexture;
                     }
                  }

                  graphics.blit(hudTexture, width - 117, height - 44, 0.0F, 0.0F, 39, 13, 39, 13);
                  FireMode fireMode = IGun.getMainHandFireMode(player);

                  ResourceLocation fireModeTexture = switch (fireMode) {
                     case AUTO -> AUTO;
                     case BURST -> BURST;
                     default -> SEMI;
                  };
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                  graphics.blit(fireModeTexture, (int)(width - 68.5 + mc.font.width(currentAmmoCountText) * 1.5), height - 38, 0.0F, 0.0F, 10, 10, 10, 10);
               }
            }
         }
      }
   }

   private static void handleCacheCount(LocalPlayer player, ItemStack stack, GunData gunData, IGun iGun) {
      if (checkAmmoTimestamp < 0L || GunTime.hasElapsed(checkAmmoTimestamp, 50L)) {
         checkAmmoTimestamp = GunTime.nowMillis();
         cacheMaxAmmoCount = AttachmentDataUtils.getAmmoCountWithAttachment(stack, gunData);
         cacheInventoryAmmoCount = ClientAmmoCount.getCached(player, stack, iGun);
      }
   }

   public static void resetTimestamp() {
      checkAmmoTimestamp = -1L;
      cacheMaxAmmoCount = 0;
      cacheInventoryAmmoCount = 0;
   }
}
