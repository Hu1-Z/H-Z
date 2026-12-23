package com.tryken.trydeas_meleez.weapon;

import com.tryken.trydeas_meleez.entity.TomahawkProjectileEntity;
import com.tryken.trydeas_meleez.geckolib.ModGeckolibAxeItem;
import com.tryken.trydeas_meleez.util.WeaponRarityHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;

public class TomahawkItem extends ModGeckolibAxeItem {
   public TomahawkItem(Tier tier, float attackDamageModifier, float attackSpeedModifier, Properties properties) {
      super(
         tier,
         attackDamageModifier,
         attackSpeedModifier,
         properties,
         "trydeas_meleez:geo/tomahawk.geo.json",
         "trydeas_meleez:textures/item/tomahawk.png",
         "trydeas_meleez:animations/tomahawk.animation.json"
      );
   }

   @Override
   public Component getName(ItemStack stack) {
      return WeaponRarityHelper.formatName(stack, super.getName(stack));
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.SPEAR;
   }

   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return 72000;
   }

   private int getRiptideLevel(Level level, ItemStack stack) {
      try {
         Reference<Enchantment> holder = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.RIPTIDE);
         return EnchantmentHelper.getItemEnchantmentLevel(holder, stack);
      } catch (Exception ignored) {
         return 0;
      }
   }

   public InteractionResult useOn(UseOnContext context) {
      Player player = context.getPlayer();
      return player != null && player.isShiftKeyDown() ? InteractionResult.PASS : super.useOn(context);
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (stack.getDamageValue() >= stack.getMaxDamage() - 1) {
         return InteractionResultHolder.fail(stack);
      }

      if (this.getRiptideLevel(level, stack) > 0 && !player.isInWaterOrRain()) {
         return InteractionResultHolder.fail(stack);
      }

      player.startUsingItem(hand);
      return InteractionResultHolder.consume(stack);
   }

   public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
      if (entity instanceof Player player) {
         int duration = this.getUseDuration(stack, entity) - timeLeft;
         if (duration >= 10) {
            int riptide = this.getRiptideLevel(level, stack);
            if (riptide > 0 && !player.isInWaterOrRain()) {
               return;
            }

            if (!level.isClientSide) {
               stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(entity.getUsedItemHand()));
               if (riptide == 0) {
                  TomahawkProjectileEntity projectile = new TomahawkProjectileEntity(level, player, stack);
                  projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.5F, 1.0F);
                  if (player.getAbilities().instabuild) {
                     projectile.pickup = Pickup.CREATIVE_ONLY;
                  }

                  level.addFreshEntity(projectile);
                  level.playSound(null, projectile, (SoundEvent)SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
                  if (!player.getAbilities().instabuild) {
                     stack.shrink(1);
                  }
               }
            }

            player.awardStat(Stats.ITEM_USED.get(this));
            if (riptide > 0) {
               float yRot = player.getYRot();
               float xRot = player.getXRot();
               float f = -Mth.sin(yRot * (float) (Math.PI / 180.0)) * Mth.cos(xRot * (float) (Math.PI / 180.0));
               float f1 = -Mth.sin(xRot * (float) (Math.PI / 180.0));
               float f2 = Mth.cos(yRot * (float) (Math.PI / 180.0)) * Mth.cos(xRot * (float) (Math.PI / 180.0));
               float f3 = Mth.sqrt(f * f + f1 * f1 + f2 * f2);
               float f4 = 3.0F * ((1.0F + riptide) / 4.0F);
               f *= f4 / f3;
               f1 *= f4 / f3;
               f2 *= f4 / f3;
               player.push(f, f1, f2);
               player.startAutoSpinAttack(20, 8.0F, stack);
               if (player.onGround()) {
                  player.move(MoverType.SELF, new Vec3(0.0, 1.1999999, 0.0));
               }

               SoundEvent soundEvent;
               if (riptide >= 3) {
                  soundEvent = (SoundEvent)SoundEvents.TRIDENT_RIPTIDE_3.value();
               } else if (riptide == 2) {
                  soundEvent = (SoundEvent)SoundEvents.TRIDENT_RIPTIDE_2.value();
               } else {
                  soundEvent = (SoundEvent)SoundEvents.TRIDENT_RIPTIDE_1.value();
               }

               level.playSound(null, player, soundEvent, SoundSource.PLAYERS, 1.0F, 1.0F);
            }
         }
      }
   }

   public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
      return !enchantment.is(Enchantments.LOYALTY)
            && !enchantment.is(Enchantments.IMPALING)
            && !enchantment.is(Enchantments.CHANNELING)
            && !enchantment.is(Enchantments.RIPTIDE)
         ? super.supportsEnchantment(stack, enchantment)
         : true;
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
      tooltipComponents.add(Component.translatable("tooltip.trydeas_meleez.throwable_axe").withStyle(ChatFormatting.GRAY));
      super.appendHoverText(stack, context, tooltipComponents, isAdvanced);
   }

   @Override
   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController(this, "controller", 0, event -> event.setAndContinue(RawAnimation.begin().thenLoop("animation.tomahawk.idle"))));
   }
}
