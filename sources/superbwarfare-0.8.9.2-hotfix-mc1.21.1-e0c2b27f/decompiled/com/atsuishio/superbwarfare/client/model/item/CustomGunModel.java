package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.item.gun.GunGeoItem;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.resource.ModelResource;
import com.atsuishio.superbwarfare.resource.gun.DefaultGunResource;
import com.atsuishio.superbwarfare.resource.gun.GunResource;
import java.util.function.DoubleSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.loading.math.MathParser;
import software.bernie.geckolib.model.GeoModel;

public abstract class CustomGunModel<T extends GunGeoItem & GeoAnimatable> extends GeoModel<T> {
   public ItemStack gunItemStack;

   public ResourceLocation getAnimationResource(T animatable) {
      return this.getModel(animatable).animation;
   }

   public ResourceLocation getModelResource(T animatable) {
      return this.getModel(animatable).model;
   }

   public ResourceLocation getTextureResource(T animatable) {
      return this.getModel(animatable).texture;
   }

   public ResourceLocation getLODModelResource(T animatable) {
      return this.getModel(animatable).getLODModel(Integer.MAX_VALUE);
   }

   public ResourceLocation getLODTextureResource(T animatable) {
      return this.getModel(animatable).getLODTexture(Integer.MAX_VALUE);
   }

   protected ModelResource getModel(T animatable) {
      return this.gunItemStack != null && this.gunItemStack.getItem() instanceof GunGeoItem
         ? GunResource.from(this.gunItemStack).compute().getModel()
         : this.getResource(animatable).getModel();
   }

   protected DefaultGunResource getResource(T animatable) {
      return GunResource.getDefault(animatable);
   }

   public void applyMolangQueries(AnimationState<T> animationState, double animTime) {
      Minecraft mc = Minecraft.getInstance();
      set("query.life_time", () -> animTime / 20.0);
      if (mc.level != null) {
         set("query.actor_count", mc.level::getEntityCount);
         set("query.time_of_day", () -> (float)mc.level.getDayTime() / 24000.0F);
         set("query.moon_phase", mc.level::getMoonPhase);
      }

      LocalPlayer player = mc.player;
      if (player == null) {
         this.resetQueryValue();
      } else {
         ItemStack stack = player.getMainHandItem();
         if (!(stack.getItem() instanceof GunItem)) {
            this.resetQueryValue();
         } else {
            ItemStack item = (ItemStack)animationState.getData(DataTickets.ITEMSTACK);
            if (item == null || GeoItem.getId(item) != GeoItem.getId(stack)) {
               this.resetQueryValue();
            } else if (animationState.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
               this.resetQueryValue();
            } else {
               GunData data = GunData.from(stack);
               set("query.sbw_is_empty", () -> data.isEmpty.get() ? 1.0 : 0.0);
               set("query.sbw_system_time", System::currentTimeMillis);
            }
         }
      }
   }

   private static void set(String key, DoubleSupplier value) {
      MathParser.setVariable(key, value);
   }

   private void resetQueryValue() {
      set("query.sbw_is_empty", () -> 0.0);
      set("query.sbw_system_time", () -> 0.0);
   }

   public boolean shouldCancelRender(ItemStack stack, AnimationState<T> animationState) {
      if (!(stack.getItem() instanceof GunItem)) {
         return true;
      }

      ItemStack item = (ItemStack)animationState.getData(DataTickets.ITEMSTACK);
      return item != null && GeoItem.getId(item) == GeoItem.getId(stack)
         ? animationState.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
         : true;
   }
}
