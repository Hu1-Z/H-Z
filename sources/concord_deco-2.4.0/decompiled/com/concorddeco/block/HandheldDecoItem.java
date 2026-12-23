package com.concorddeco.block;

import com.concorddeco.client.handheld.HandheldItemRenderer;
import com.concorddeco.client.handheld.HandheldPose;
import com.concorddeco.init.DecoBlock;
import java.util.function.Consumer;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class HandheldDecoItem extends DecoBlockItem {
   private final HandheldDecoItem.Kind kind;

   public HandheldDecoItem(Block block, Properties properties, DecoBlock definition, HandheldDecoItem.Kind kind) {
      super(
         block,
         kind == HandheldDecoItem.Kind.SIGN
            ? properties.attributes(
               ItemAttributeModifiers.builder()
                  .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, kind.damage, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                  .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, kind.speed, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                  .build()
            )
            : properties,
         definition
      );
      this.kind = kind;
   }

   public HandheldDecoItem.Kind kind() {
      return this.kind;
   }

   public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
      return this.kind == HandheldDecoItem.Kind.FLAG;
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      target.level()
         .playSound(
            null, target.getX(), target.getY(), target.getZ(), SoundEvents.WOOD_HIT, SoundSource.PLAYERS, 0.8F, 0.9F + target.getRandom().nextFloat() * 0.2F
         );
      return true;
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      player.startUsingItem(hand);
      level.playSound(null, player.getX(), player.getY(), player.getZ(), this.kind.showSound, SoundSource.PLAYERS, 0.7F, 1.0F);
      return InteractionResultHolder.consume(stack);
   }

   public int getUseDuration(ItemStack stack, LivingEntity user) {
      return 72000;
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.NONE;
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(new IClientItemExtensions() {
         private BlockEntityWithoutLevelRenderer renderer;

         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (this.renderer == null) {
               this.renderer = new HandheldItemRenderer(HandheldDecoItem.this.kind);
            }

            return this.renderer;
         }

         public ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
            return HandheldPose.armPose(HandheldDecoItem.this.kind);
         }
      });
   }

   public enum Kind {
      SIGN(4.0, -3.0, SoundEvents.WOOD_PLACE),
      FLAG(0.0, 0.0, (SoundEvent)SoundEvents.ARMOR_EQUIP_LEATHER.value());

      private final double damage;
      private final double speed;
      private final SoundEvent showSound;

      Kind(double damage, double speed, SoundEvent showSound) {
         this.damage = damage;
         this.speed = speed;
         this.showSound = showSound;
      }
   }
}
