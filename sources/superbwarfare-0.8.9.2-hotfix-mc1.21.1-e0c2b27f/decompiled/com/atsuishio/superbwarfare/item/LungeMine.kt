package com.atsuishio.superbwarfare.item

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.renderer.item.LungeMineRenderer
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModEnumExtensions
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import java.util.ArrayList
import net.minecraft.client.model.HumanoidModel.ArmPose
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.EquipmentSlotGroup
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.component.ItemAttributeModifiers
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent
import software.bernie.geckolib.animatable.GeoAnimatable
import software.bernie.geckolib.animatable.GeoItem
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache
import software.bernie.geckolib.animation.AnimationController
import software.bernie.geckolib.animation.AnimationState
import software.bernie.geckolib.animation.PlayState
import software.bernie.geckolib.animation.RawAnimation
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar

public open class LungeMine : Item(Properties().stacksTo(4)), GeoItem {
   private final val cache: AnimatableInstanceCache

   public fun getTransformType(type: ItemDisplayContext?) {
      transformType = type
   }

   private fun idlePredicate(event: AnimationState<LungeMine?>): PlayState? {
      val var10000: LocalPlayer = localPlayer
      if (var10000 == null) {
         return PlayState.STOP
      } else if (ClientEventHandler.lungeSprint > 0) {
         return event.setAndContinue(RawAnimation.begin().thenPlay("animation.lunge_mine.sprint"))
      } else if (ClientEventHandler.lungeDraw > 0) {
         return event.setAndContinue(RawAnimation.begin().thenPlay("animation.lunge_mine.draw"))
      } else if (ClientEventHandler.lungeAttack > 0) {
         return event.setAndContinue(RawAnimation.begin().thenPlay("animation.lunge_mine.fire"))
      } else {
         return if (var10000.isSprinting() && var10000.onGround() && ClientEventHandler.lungeDraw == 0)
            event.setAndContinue(RawAnimation.begin().thenLoop("animation.lunge_mine.run"))
            else
            event.setAndContinue(RawAnimation.begin().thenLoop("animation.lunge_mine.idle"))
         }
   }

   public open fun registerControllers(data: ControllerRegistrar) {
      data.add(AnimationController(this as GeoAnimatable, "idleController", 2, { it: AnimationState ->
         `this$0`.idlePredicate(it)
      }))
   }

   public open fun getAnimatableInstanceCache(): AnimatableInstanceCache? {
      return this.cache
   }

   public open fun onEntitySwing(stack: ItemStack, entity: LivingEntity, hand: InteractionHand): Boolean {
      return false
   }

   public open fun shouldCauseReequipAnimation(oldStack: ItemStack, newStack: ItemStack, slotChanged: Boolean): Boolean {
      return false
   }

   public open fun use(worldIn: Level, playerIn: Player, handIn: InteractionHand): InteractionResultHolder<ItemStack?> {
      val stack: ItemStack = playerIn.getItemInHand(handIn)
      if (playerIn is ServerPlayer) {
         playerIn.level()
            .playSound(null, (playerIn as ServerPlayer).getOnPos(), ModSounds.LUNGE_MINE_GROWL.get() as SoundEvent, SoundSource.PLAYERS, 2.0F, 1.0F)
         }

      if (!playerIn.level().isClientSide()) {
         val var10001: MobEffectInstance = MobEffectInstance
         val var10003: Holder = MobEffects.MOVEMENT_SPEED
         val var5: Int
         if (playerIn.hasEffect(MobEffects.MOVEMENT_SPEED)) {
            val var10005: MobEffectInstance = playerIn.getEffect(MobEffects.MOVEMENT_SPEED)
            var5 = var10005.getAmplifier()
         } else {
            var5 = 0
         }

         var10001./* $VF: Unable to resugar constructor */<init>(var10003, 100, var5 + 2)
         playerIn.addEffect(var10001)
      } else {
         ClientEventHandler.lungeSprint = 180
      }

      playerIn.getCooldowns().addCooldown(stack.getItem(), 300)
      val var10000: InteractionResultHolder = InteractionResultHolder.consume(stack)
      return var10000
   }

   public open fun canAttackBlock(state: BlockState, level: Level, pos: BlockPos, player: Player): Boolean {
      return false
   }

   public open fun getDefaultAttributeModifiers(stack: ItemStack): ItemAttributeModifiers {
      val list: ArrayList = ArrayList(super.getDefaultAttributeModifiers(stack).modifiers())
      list.add(Entry(Attributes.ENTITY_INTERACTION_RANGE, AttributeModifier(Mod.ATTRIBUTE_MODIFIER, 1.5, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND))
      return ItemAttributeModifiers(list, true)
   }

   @EventBusSubscriber(modid = "superbwarfare")
   public companion object {
      public final var transformType: ItemDisplayContext?
         internal set

      @SubscribeEvent
      private fun registerItemExtensions(event: RegisterClientExtensionsEvent) {
         event.registerItem(object : IClientItemExtensions {
            private final val renderer: BlockEntityWithoutLevelRenderer = LungeMineRenderer() as BlockEntityWithoutLevelRenderer

            public open fun getCustomRenderer(): BlockEntityWithoutLevelRenderer {
               return this.renderer
            }

            public open fun getArmPose(entityLiving: LivingEntity, hand: InteractionHand, itemStack: ItemStack): ArmPose {
               return if (!itemStack.isEmpty() && entityLiving.getUsedItemHand() === hand) ModEnumExtensions.Client.INSTANCE.lungeMinePose else ArmPose.EMPTY
            }
         }, arrayOf(ModItems.LUNGE_MINE))
      }
   }
}
