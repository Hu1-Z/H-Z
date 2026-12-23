package me.xjqsh.lrtactical.item;

import com.tacz.guns.api.item.IAnimationItem;
import java.util.List;
import java.util.function.Consumer;
import javax.annotation.ParametersAreNonnullByDefault;
import me.xjqsh.lrtactical.api.collision.ConeFilter;
import me.xjqsh.lrtactical.api.item.IMeleeWeapon;
import me.xjqsh.lrtactical.api.melee.MeleeAction;
import me.xjqsh.lrtactical.capability.CombatProperties;
import me.xjqsh.lrtactical.capability.CustomItemCoolDowns;
import me.xjqsh.lrtactical.client.renderer.item.FlashShieldItemRenderer;
import me.xjqsh.lrtactical.compat.sable.SableIntegration;
import me.xjqsh.lrtactical.config.ServerConfig;
import me.xjqsh.lrtactical.init.ModEffects;
import me.xjqsh.lrtactical.item.throwable.flash.StunThrowableData;
import me.xjqsh.lrtactical.util.SightTraceUtil;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

public class FlashShieldItem extends Item implements IMeleeWeapon, IAnimationItem {
   public static StunThrowableData.StunData data = new StunThrowableData.StunData();

   public FlashShieldItem() {
      super(
         new Properties()
            .stacksTo(1)
            .durability(350)
            .attributes(
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.MOVEMENT_SPEED,
                     new AttributeModifier(ResourceLocation.fromNamespaceAndPath("lrtactical", "shield_speed"), -0.25, Operation.ADD_MULTIPLIED_BASE),
                     EquipmentSlotGroup.MAINHAND
                  )
                  .build()
            )
      );
   }

   public int getMaxDamage(ItemStack stack) {
      return (Integer)ServerConfig.FLASH_SHIELD_MAX_DURABILITY.get();
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(new IClientItemExtensions() {
         private final FlashShieldItemRenderer renderer = new FlashShieldItemRenderer();

         public FlashShieldItemRenderer getCustomRenderer() {
            return this.renderer;
         }

         public ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) {
            return hand == InteractionHand.OFF_HAND ? ArmPose.EMPTY : ArmPose.CROSSBOW_HOLD;
         }
      });
   }

   @Override
   public int getDrawTime(ItemStack stack) {
      return 10;
   }

   @Override
   public void attack(Player attacker, ItemStack stack, MeleeAction action, List<Entity> targets, int cnt) {
      float base = (float)attacker.getAttributeValue(Attributes.ATTACK_DAMAGE);

      for (Entity livingentity : targets) {
         boolean flag = !(livingentity instanceof ArmorStand armorStand && armorStand.isMarker());
         boolean inRange = livingentity.distanceToSqr(attacker) <= 6.25;
         if (livingentity != attacker && flag && inRange) {
            this.performAttack(attacker, livingentity, stack, base, 1.2F);
         }
      }
   }

   @Override
   public List<Entity> collectTargets(Player attacker, ItemStack stack, MeleeAction action, Vec3 origin, Vec3 direction) {
      ConeFilter filter = new ConeFilter(2.5, 105.0);
      return filter.filterTargets(attacker, origin, direction);
   }

   @Override
   public boolean canSprintingAttack() {
      return false;
   }

   @Override
   public int getAttackDelay(Player attacker, ItemStack stack, MeleeAction action, int cnt) {
      return 5;
   }

   @Override
   public boolean canAttack(Player attacker, ItemStack stack, MeleeAction action) {
      boolean isDisabled = CustomItemCoolDowns.get(attacker).map(cap -> cap.isOnCooldown(ResourceLocation.parse("shield_disabled"))).orElse(false);
      return action == MeleeAction.LEFT && !isDisabled;
   }

   @Override
   public boolean shouldBlockUse() {
      return false;
   }

   @Override
   public int getMaxUsingTick(ItemStack stack) {
      return 10;
   }

   @ParametersAreNonnullByDefault
   public int getUseDuration(ItemStack pStack, LivingEntity entity) {
      return 10;
   }

   @ParametersAreNonnullByDefault
   @NotNull
   public InteractionResultHolder<ItemStack> use(Level pLevel, Player player, InteractionHand pUsedHand) {
      if (pUsedHand == InteractionHand.OFF_HAND) {
         return InteractionResultHolder.fail(player.getItemInHand(pUsedHand));
      } else {
         boolean coolDown = CombatProperties.get(player).map(cap -> cap.getCoolDownTick() > 0).orElse(false);
         boolean isDisabled = CustomItemCoolDowns.get(player).map(cap -> cap.isOnCooldown(ResourceLocation.parse("shield_disabled"))).orElse(false);
         if (!coolDown && !isDisabled) {
            ItemStack stack = player.getItemInHand(pUsedHand);
            player.startUsingItem(pUsedHand);
            return InteractionResultHolder.sidedSuccess(stack, pLevel.isClientSide());
         } else {
            return InteractionResultHolder.fail(player.getItemInHand(pUsedHand));
         }
      }
   }

   @ParametersAreNonnullByDefault
   public void onUseTick(Level pLevel, LivingEntity pLivingEntity, ItemStack pStack, int pRemainingUseDuration) {
   }

   public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity entity) {
      if (entity.getTicksUsingItem() >= this.getMaxUsingTick(stack) && !world.isClientSide()) {
         if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(stack.getItem(), (Integer)ServerConfig.FLASH_SHIELD_COOLDOWN.get());
            player.addEffect(new MobEffectInstance(ModEffects.BLIND, 45, 0, false, false));
            player.addEffect(new MobEffectInstance(ModEffects.DEAFENED, 60, 0, false, false));
         }

         AABB aabb = entity.getBoundingBox().inflate(12.0);

         for (Entity target : world.getEntities(entity, aabb, EntitySelector.NO_SPECTATORS)) {
            if (target instanceof LivingEntity living) {
               calculateAndApplyEffect(entity, living, data);
            }
         }
      }

      return stack;
   }

   public static void calculateAndApplyEffect(Entity starter, LivingEntity target, StunThrowableData.StunData data) {
      Vec3 p = SableIntegration.worldPosition(starter.level(), starter.position()).add(0.0, 1.0, 0.0);
      Vec3 eyes = SableIntegration.worldPosition(target.level(), target.getEyePosition(1.0F));
      Vec3 d1 = p.subtract(eyes);
      Vec3 d2 = eyes.subtract(p);
      double distanceMax = data.getRadius();
      double distance = d1.length();
      if (!(distance > distanceMax)) {
         double a1 = Math.toDegrees(Math.acos(target.getViewVector(1.0F).dot(d1.normalize())));
         double a2 = Math.toDegrees(Math.acos(starter.getViewVector(1.0F).dot(d2.normalize())));
         double angleMax = data.getBlind().getMaxAngle();
         if (a1 > 0.0 && a1 < angleMax && a2 > 0.0 && a2 <= 90.0 && !SightTraceUtil.isFlashOccluded(starter, target.level(), eyes, p)) {
            int durationBlinded = data.calcBlindDuration(distance, a1);
            if (durationBlinded > 0) {
               target.addEffect(new MobEffectInstance(ModEffects.BLIND, durationBlinded, 0, false, false, true));
            }
         }

         int durationDeafened = data.calcDeafenedDuration(distance);
         if (durationDeafened > 0) {
            target.addEffect(new MobEffectInstance(ModEffects.DEAFENED, durationDeafened, 0, false, false, true));
         }
      }
   }

   public boolean useOnRelease(@NotNull ItemStack pStack) {
      return false;
   }

   @Override
   public boolean isSame(ItemStack stack1, ItemStack stack2) {
      return ItemStack.isSameItem(stack1, stack2);
   }
}
