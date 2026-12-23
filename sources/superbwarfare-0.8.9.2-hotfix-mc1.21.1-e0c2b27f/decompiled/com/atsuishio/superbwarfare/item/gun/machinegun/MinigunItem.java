package com.atsuishio.superbwarfare.item.gun.machinegun;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.renderer.gun.MinigunItemRenderer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.init.ModEnumExtensions;
import com.atsuishio.superbwarfare.init.ModRarities;
import com.atsuishio.superbwarfare.item.gun.GunGeoItem;
import java.util.function.Supplier;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class MinigunItem extends GunGeoItem {
   public MinigunItem() {
      super(new Properties().rarity(ModRarities.LEGENDARY));
   }

   @Override
   public int getCustomRPM(GunData data) {
      return data.data().getInt("CustomRPM");
   }

   @Override
   public Supplier<? extends GeoItemRenderer<? extends Item>> getRenderer() {
      return MinigunItemRenderer::new;
   }

   @Override
   public void registerControllers(ControllerRegistrar data) {
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack stack) {
      return !stack.isEmpty() && entityLiving.getUsedItemHand() == hand ? ModEnumExtensions.Client.getMinigunPose() : ArmPose.EMPTY;
   }

   @NotNull
   @Override
   public ResourceLocation getGunIcon(@NotNull GunData data) {
      return Mod.loc("textures/gun_icon/minigun_icon.png");
   }
}
