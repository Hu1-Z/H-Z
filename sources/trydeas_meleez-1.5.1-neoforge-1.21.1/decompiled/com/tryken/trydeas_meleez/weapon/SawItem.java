package com.tryken.trydeas_meleez.weapon;

import com.tryken.trydeas_meleez.geckolib.ModGeckolibAxeItem;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;

public class SawItem extends ModGeckolibAxeItem {
   public static final double MAX_ARMOR_TO_BLEED = 10.0;
   public static final int BLEED_DURATION_TICKS = 60;
   public static final int BLEED_AMPLIFIER = 0;

   public SawItem(Tier pTier, float attackDamage, float attackSpeed, Properties pProperties) {
      super(
         pTier,
         attackDamage,
         attackSpeed,
         pProperties,
         "trydeas_meleez:geo/saw.geo.json",
         "trydeas_meleez:textures/item/saw.png",
         "trydeas_meleez:animations/saw.animation.json"
      );
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      return super.hurtEnemy(stack, target, attacker);
   }

   @Override
   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController(this, "saw_idle_controller", 0, state -> {
         state.setAndContinue(RawAnimation.begin().thenLoop("animation.saw.idle"));
         return null;
      }));
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
      tooltipComponents.add(Component.translatable("tooltip.trydeas_meleez.saw.line1").withStyle(ChatFormatting.GRAY));
      super.appendHoverText(stack, context, tooltipComponents, isAdvanced);
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return super.getAnimatableInstanceCache();
   }
}
