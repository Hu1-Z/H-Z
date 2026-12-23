package com.raiiiden.fracturepoint.item;

import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.client.render.GearClientExtensions;
import com.raiiiden.fracturepoint.gear.ShieldGuard;
import com.raiiiden.fracturepoint.init.FPItems;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class FsbShieldItem extends Item {
   public static final ResourceLocation MODEL = FracturePoint.id("geo/item/shield/fsb_shield.geo.json");
   public static final ResourceLocation TEXTURE = FracturePoint.id("textures/item/shield/fsb_shield.png");
   public static final ResourceLocation GLOW = FracturePoint.id("textures/item/shield/fsb_shield_glow.png");
   private static final String LIGHT_ON = "fp_shield_light";
   public static final float BASH_DAMAGE = 3.0F;
   public static final float BASH_KNOCKBACK = 1.1F;
   public static final int BASH_COOLDOWN = 24;

   public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
      return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
   }

   public FsbShieldItem() {
      super(new Properties().durability(500));
   }

   public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
      return repair.is((Item)FPItems.WOVEN_KEVLAR.get());
   }

   public static ItemStack carried(LivingEntity entity) {
      ItemStack stack = entity.getOffhandItem();
      return stack.getItem() instanceof FsbShieldItem ? stack : ItemStack.EMPTY;
   }

   public static float side(LivingEntity entity) {
      return entity.getMainArm() == HumanoidArm.RIGHT ? 1.0F : -1.0F;
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (hand != InteractionHand.MAIN_HAND) {
         return this.offHandUse(level, player, stack);
      }

      ItemStack other = player.getOffhandItem();
      player.setItemInHand(InteractionHand.OFF_HAND, stack);
      level.playSound(null, player.getX(), player.getY(), player.getZ(), (SoundEvent)SoundEvents.ARMOR_EQUIP_GENERIC.value(), SoundSource.PLAYERS, 1.0F, 0.8F);
      return InteractionResultHolder.sidedSuccess(other, level.isClientSide());
   }

   public static boolean isGun(ItemStack stack) {
      ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
      return "tacz".equals(id.getNamespace()) && id.getPath().contains("gun");
   }

   public static boolean braced(LivingEntity entity) {
      return entity.isUsingItem() && entity.getUseItem().getItem() instanceof FsbShieldItem;
   }

   private InteractionResultHolder<ItemStack> offHandUse(Level level, Player player, ItemStack stack) {
      if (isGun(player.getMainHandItem())) {
         return InteractionResultHolder.pass(stack);
      } else if (player.isSprinting()) {
         this.bash(level, player, stack);
         return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
      } else {
         player.startUsingItem(InteractionHand.OFF_HAND);
         return InteractionResultHolder.consume(stack);
      }
   }

   private void bash(Level level, Player player, ItemStack stack) {
      player.getCooldowns().addCooldown(this, 24);
      player.setSprinting(false);
      Vec3 forward = ShieldGuard.forward(player);
      if (level.isClientSide()) {
         player.setDeltaMovement(player.getDeltaMovement().add(forward.scale(0.35)));
      } else {
         AABB reach = player.getBoundingBox().move(forward.scale(1.1)).inflate(0.5, 0.1, 0.5);
         boolean hit = false;

         for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, reach, e -> e != player && e.isAlive() && !player.isAlliedTo(e))) {
            target.hurt(player.damageSources().playerAttack(player), 3.0F);
            target.knockback(1.1F, -forward.x, -forward.z);
            hit = true;
         }

         level.playSound(
            null,
            player.getX(),
            player.getEyeY(),
            player.getZ(),
            hit ? SoundEvents.PLAYER_ATTACK_KNOCKBACK : SoundEvents.PLAYER_ATTACK_NODAMAGE,
            SoundSource.PLAYERS,
            1.0F,
            0.7F
         );
         if (hit) {
            level.playSound(null, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.7F, 0.6F);
            stack.hurtAndBreak(1, player, EquipmentSlot.OFFHAND);
         }
      }
   }

   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return 72000;
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.NONE;
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      for (String key : new String[]{"carry", "brace", "bash", "rest"}) {
         tooltip.add(Component.translatable("tooltip.fracturepoint.fsb_shield." + key).withStyle(ChatFormatting.GRAY));
      }
   }

   public static boolean lightOn(ItemStack stack) {
      CompoundTag tag = StackData.tag(stack);
      return tag != null && tag.getBoolean("fp_shield_light");
   }

   public static void setLightOn(ItemStack stack, boolean on) {
      if (on) {
         StackData.edit(stack, tag -> tag.putBoolean("fp_shield_light", true));
      } else if (StackData.tag(stack) != null) {
         StackData.edit(stack, tag -> tag.remove("fp_shield_light"));
      }
   }

   public static boolean toggleLight(ItemStack stack) {
      if (!(stack.getItem() instanceof FsbShieldItem)) {
         return false;
      }

      setLightOn(stack, !lightOn(stack));
      return true;
   }

   public static void toggleLight(ServerPlayer player) {
      ItemStack shield = carried(player);
      if (toggleLight(shield)) {
         player.level()
            .playSound(null, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.25F, lightOn(shield) ? 1.8F : 1.5F);
      }
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(GearClientExtensions.shield());
   }
}
