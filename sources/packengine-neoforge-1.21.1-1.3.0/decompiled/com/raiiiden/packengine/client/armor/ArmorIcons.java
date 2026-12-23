package com.raiiiden.packengine.client.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
import com.raiiiden.packengine.api.PackEngineArmorClientApi;
import com.raiiiden.packengine.client.renderer.PackEngineItemRenderer;
import com.raiiiden.packengine.common.armor.PackEngineArmorItem;
import com.raiiiden.packengine.common.item.PackEngineItem;
import com.raiiiden.packengine.pack.definition.ArmorDefinition;
import com.raiiiden.packengine.pack.definition.BakedIcon;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public final class ArmorIcons {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final float MARGIN = 1.06F;
   private static final ArmorIcons.Fit NOTHING = new ArmorIcons.Fit(0.0F, 0.0F, -1.0F);
   private static final Map<Item, ArmorIcons.Fit> FITS = new IdentityHashMap<>();

   private ArmorIcons() {
   }

   public static boolean isSupported(Item item) {
      if (item instanceof PackEngineArmorItem armor) {
         return armor.definition().icon() == null;
      } else {
         return !(item instanceof PackEngineItem packItem) ? false : packItem.getDefinition().icon() == null && packItem.getDefinition().bakedIcon() != null;
      }
   }

   public static void applyView(PoseStack poseStack, Item item) {
      BakedIcon view = view(item);
      float yaw = view.yaw();
      poseStack.mulPose(Axis.XP.rotationDegrees(view.pitch()));
      if (item instanceof PackEngineArmorItem armor) {
         for (ArmorRenderHook hook : PackEngineArmorClientApi.renderHooks()) {
            yaw += hook.iconYaw(armor.definition());
         }

         poseStack.mulPose(Axis.YP.rotationDegrees(180.0F + yaw));
         poseStack.scale(-1.0F, -1.0F, 1.0F);
         poseStack.translate(0.0F, -1.5F, 0.0F);
      } else {
         poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
      }
   }

   private static BakedIcon view(Item item) {
      BakedIcon view = null;
      if (item instanceof PackEngineArmorItem armor) {
         view = armor.definition().bakedIcon();
      } else if (item instanceof PackEngineItem packItem) {
         view = packItem.getDefinition().bakedIcon();
      }

      return view != null ? view : BakedIcon.DEFAULT;
   }

   @Nullable
   public static ArmorIcons.Fit fit(Item item) {
      ArmorIcons.Fit cached = FITS.get(item);
      if (cached != null) {
         return cached.half() > 0.0F ? cached : null;
      }

      if (!(item instanceof PackEngineArmorItem) && !isSupported(item)) {
         return null;
      }

      ArmorIcons.Fit fit = measure(item);
      FITS.put(item, fit == null ? NOTHING : fit);
      return fit;
   }

   @Nullable
   private static ArmorIcons.Fit measure(Item item) {
      IconBounds bounds = new IconBounds();
      PoseStack poseStack = new PoseStack();
      applyView(poseStack, item);

      try {
         draw(item, poseStack, bounds);
      } catch (Exception e) {
         LOGGER.error("PackEngine: could not measure armor model for {}", item, e);
         return null;
      }

      if (bounds.isEmpty()) {
         return null;
      }

      float half = Math.max(bounds.maxX - bounds.minX, bounds.maxY - bounds.minY) * 0.5F * 1.06F;
      return !(half > 1.0E-4F) ? null : new ArmorIcons.Fit((bounds.minX + bounds.maxX) * 0.5F, (bounds.minY + bounds.maxY) * 0.5F, half);
   }

   public static void draw(Item item, PoseStack poseStack, MultiBufferSource buffers) {
      if (item instanceof PackEngineArmorItem armor) {
         ArmorDefinition definition = armor.definition();
         PackEngineArmorRenderer.render(new ItemStack(item), null, definition.renderAs(), null, poseStack, buffers, 15728880, true);
      } else if (item instanceof PackEngineItem packItem) {
         PackEngineItemRenderer.of(packItem).renderIcon(poseStack, buffers);
      }
   }

   public static void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
      Item item = stack.getItem();
      ArmorIcons.Fit fit = fit(item);
      if (fit != null) {
         poseStack.pushPose();
         poseStack.translate(0.5F, 0.5F, 0.5F);
         float scale = 0.5F / fit.half();
         poseStack.scale(scale, scale, scale);
         poseStack.translate(-fit.centerX(), -fit.centerY(), 0.0F);
         applyView(poseStack, item);
         draw(item, poseStack, buffers);
         poseStack.popPose();
      }
   }

   public static void clear() {
      FITS.clear();
   }

   public record Fit(float centerX, float centerY, float half) {
   }
}
