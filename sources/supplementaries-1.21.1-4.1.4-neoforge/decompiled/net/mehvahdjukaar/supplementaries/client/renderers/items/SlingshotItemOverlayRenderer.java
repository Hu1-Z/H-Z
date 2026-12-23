package net.mehvahdjukaar.supplementaries.client.renderers.items;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.UUID;
import net.mehvahdjukaar.supplementaries.client.renderers.CapturedMobCache;
import net.mehvahdjukaar.supplementaries.client.renderers.tiles.CageBlockTileRenderer;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModEnchantments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.AABB;

public class SlingshotItemOverlayRenderer extends ProjectileWeaponOverlayRenderer {
   private UUID lastUUID = null;

   @Override
   public boolean render(GuiGraphics graphics, Font font, ItemStack stack, int x, int y) {
      boolean overlay = ClientConfigs.Items.SLINGSHOT_OVERLAY.get();
      boolean outline = ClientConfigs.Items.SLINGSHOT_OUTLINE.get();
      if (!overlay && !outline) {
         return false;
      }

      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null && (player.getMainHandItem() == stack || player.getOffhandItem() == stack)) {
         if (overlay && !this.renderParrot(player, graphics, font, stack, x, y)) {
            ItemStack ammo = this.getAmmoForPreview(stack, Minecraft.getInstance().level, player);
            renderAmmo(graphics, x, y, ammo);
         }

         if (outline && EnchantmentHelper.has(stack, ModEnchantments.PROJECTILE_NO_GRAVITY.get())) {
            SlingshotRendererHelper.grabNewLookPos(player);
         }
      }

      return true;
   }

   private boolean renderParrot(Player player, GuiGraphics graphics, Font font, ItemStack stack, int x, int y) {
      CompoundTag firstParrot = player.getShoulderEntityLeft();
      if (firstParrot.isEmpty()) {
         firstParrot = player.getShoulderEntityRight();
      }

      if (firstParrot.isEmpty()) {
         return false;
      }

      if (!firstParrot.contains("UUID")) {
         return false;
      }

      UUID id = firstParrot.getUUID("UUID");
      Entity e = CapturedMobCache.getOrCreateCachedMob(player.level(), id, firstParrot);
      if (e == null) {
         return false;
      }

      e.setPos(0.0, 0.0, 0.0);
      e.setYRot(0.0F);
      e.setYBodyRot(0.0F);
      e.setYHeadRot(0.0F);
      e.setXRot(0.0F);
      PoseStack poseStack = graphics.pose();
      poseStack.pushPose();
      float xOff = 17.0F;
      float yOff = 10.0F;
      float a = 0.0F;
      AABB bb = e.getBoundingBox();
      float scale = (float)(0.7F * Math.max(bb.getXsize(), bb.getYsize()));
      poseStack.translate(-4.0 + (xOff + x) * (1.0F - a), 4.4 + (yOff + y) * (1.0F - a), 16.0F + 200.0F * (1.0F - a));
      poseStack.scale(scale, -scale, scale);
      RenderSystem.applyModelViewMatrix();
      BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
      poseStack.mulPose(Axis.XP.rotationDegrees(30.0F));
      EntityRenderDispatcher entityRenderer = Minecraft.getInstance().getEntityRenderDispatcher();
      CageBlockTileRenderer.renderMobStatic(e, 16.0F, entityRenderer, graphics.pose(), 1.0F, bufferSource, 15728880, 45.0F);
      poseStack.popPose();
      RenderSystem.applyModelViewMatrix();
      return true;
   }
}
