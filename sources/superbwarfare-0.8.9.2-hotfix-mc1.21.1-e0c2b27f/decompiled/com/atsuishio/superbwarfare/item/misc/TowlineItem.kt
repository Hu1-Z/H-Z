package com.atsuishio.superbwarfare.item.misc

import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.entity.misc.CatapultShuttleEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.item.IVehicleInteract
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.NBTTool
import java.util.Arrays
import net.minecraft.ChatFormatting
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.AreaEffectCloud
import net.minecraft.world.entity.Display
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LightningBolt
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.decoration.HangingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.level.Level
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.entity.PartEntity
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract

public open class TowlineItem : Item(Properties().stacksTo(1)), IVehicleInteract {
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val tag: CompoundTag = tag
      val var7: java.lang.CharSequence = if (tag != null) tag.getString("TowTarget") else null
      if (var7 != null && !StringsKt.isBlank(var7)) {
         val var10001: MutableComponent = Component.translatable("des.superbwarfare.towline.target_selected").withStyle(ChatFormatting.GOLD)
         tooltipComponents.add(var10001)
      } else {
         val var8: MutableComponent = Component.translatable("des.superbwarfare.towline.hint").withStyle(ChatFormatting.GRAY)
         tooltipComponents.add(var8)
      }
   }

   public override fun onInteractVehicle(vehicle: VehicleEntity, stack: ItemStack, player: Player, hand: InteractionHand): InteractionResult? {
      if (player.level().isClientSide) {
         return InteractionResult.SUCCESS
      } else {
         val tag: CompoundTag = MinecraftUtil.getOrCreateTag(stack)
         val existingTarget: java.lang.String = tag.getString("TowTarget")
         if (player.isShiftKeyDown()) {
            if (!StringsKt.isBlank(vehicle.towedByUUID) || !StringsKt.isBlank(vehicle.towingUUID)) {
               vehicle.clearTowingInfo()
               player.displayClientMessage(Component.translatable("tips.superbwarfare.towline.unlinked").withStyle(ChatFormatting.YELLOW) as Component, true)
               player.playSound(SoundEvents.CHAIN_BREAK, 1.0F, 1.0F)
            }

            if (!StringsKt.isBlank(existingTarget)) {
               this.clearTowTargetTag(stack)
               player.displayClientMessage(
                  Component.translatable("tips.superbwarfare.towline.selection_cleared").withStyle(ChatFormatting.GRAY) as Component, true
               )
            }

            return InteractionResult.SUCCESS
         } else if (StringsKt.isBlank(existingTarget)) {
            tag.putString("TowTarget", vehicle.getStringUUID())
            NBTTool.saveTag(stack, tag)
            player.displayClientMessage(
               Component.translatable("tips.superbwarfare.towline.select_towing", arrayOf(vehicle.getDisplayName())).withStyle(ChatFormatting.GREEN) as Component,
               true
            )
            player.playSound(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1.0F, 1.0F)
            return InteractionResult.SUCCESS
         } else {
            return this.linkTowTarget(stack, player, vehicle, existingTarget)
         }
      }
   }

   public open fun interactLivingEntity(stack: ItemStack, player: Player, interactionTarget: LivingEntity, hand: InteractionHand): InteractionResult {
      if (player.level().isClientSide) {
         return InteractionResult.SUCCESS
      } else {
         val existingTarget: java.lang.String = MinecraftUtil.getOrCreateTag(stack).getString("TowTarget")
         if (StringsKt.isBlank(existingTarget)) {
            return InteractionResult.PASS
         } else if (interactionTarget !is Player || !(interactionTarget as Player).isCreative() && !(interactionTarget as Player).isSpectator()) {
            if (player.isShiftKeyDown()) {
               val towedByUUID: java.lang.String = interactionTarget.getPersistentData().getString("TowedByUUID")
               if (!StringsKt.isBlank(towedByUUID)) {
                  val var10000: Level = interactionTarget.level()
                  val var9: Entity = EntityFindUtil.findEntity(var10000, towedByUUID)
                  val towingVehicle: VehicleEntity = var9 as? VehicleEntity
                  if ((var9 as? VehicleEntity) != null) {
                     towingVehicle.clearTowingInfo()
                  }

                  interactionTarget.getPersistentData().remove("TowedByUUID")
                  player.displayClientMessage(Component.translatable("tips.superbwarfare.towline.unlinked").withStyle(ChatFormatting.YELLOW) as Component, true)
                  player.playSound(SoundEvents.CHAIN_BREAK, 1.0F, 1.0F)
                  return InteractionResult.SUCCESS
               } else {
                  if (!StringsKt.isBlank(existingTarget)) {
                     this.clearTowTargetTag(stack)
                     player.displayClientMessage(
                        Component.translatable("tips.superbwarfare.towline.selection_cleared").withStyle(ChatFormatting.GRAY) as Component, true
                     )
                  }

                  return InteractionResult.SUCCESS
               }
            } else {
               return this.linkTowTarget(stack, player, interactionTarget as Entity, existingTarget)
            }
         } else {
            return InteractionResult.PASS
         }
      }
   }

   public fun linkTowTarget(stack: ItemStack, player: Player, targetEntity: Entity, existingTarget: String): InteractionResult {
      val var10000: Level = targetEntity.level()
      val dist: Entity = EntityFindUtil.findEntity(var10000, existingTarget)
      val firstVehicle: VehicleEntity = dist as? VehicleEntity
      if ((dist as? VehicleEntity) == null) {
         this.clearTowTargetTag(stack)
         player.displayClientMessage(Component.translatable("tips.superbwarfare.towline.target_lost").withStyle(ChatFormatting.RED) as Component, true)
         return InteractionResult.FAIL
      } else if (firstVehicle === targetEntity) {
         this.clearTowTargetTag(stack)
         player.displayClientMessage(Component.translatable("tips.superbwarfare.towline.same_entity").withStyle(ChatFormatting.RED) as Component, true)
         return InteractionResult.FAIL
      } else if (!StringsKt.isBlank(firstVehicle.towedByUUID)) {
         player.displayClientMessage(Component.translatable("tips.superbwarfare.towline.already_linked").withStyle(ChatFormatting.RED) as Component, true)
         this.clearTowTargetTag(stack)
         return InteractionResult.FAIL
      } else if (targetEntity is VehicleEntity && !StringsKt.isBlank((targetEntity as VehicleEntity).towedByUUID)) {
         player.displayClientMessage(Component.translatable("tips.superbwarfare.towline.already_linked").withStyle(ChatFormatting.RED) as Component, true)
         this.clearTowTargetTag(stack)
         return InteractionResult.FAIL
      } else {
         val var13: Float = targetEntity.distanceTo(firstVehicle)
         val maxDist: Double = (VehicleConfig.TOW_MAX_DISTANCE.get() as java.lang.Number).intValue()
         if (var13 > maxDist) {
            val var14: Array<Any> = arrayOfNulls(2)
            val var15: Array<Any> = arrayOf(var13)
            val var10004: java.lang.String = java.lang.String.format("%.1f", Arrays.copyOf(var15, var15.length))
            var14[0] = var10004
            var14[1] = (int)maxDist
            player.displayClientMessage(Component.translatable("tips.superbwarfare.towline.too_far", var14).withStyle(ChatFormatting.RED) as Component, true)
            this.clearTowTargetTag(stack)
            return InteractionResult.FAIL
         } else {
            val currentList: java.util.List = firstVehicle.towingUUIDs
            var var10001: java.lang.String = targetEntity.getStringUUID()
            currentList.add(var10001)
            firstVehicle.towingUUIDs = currentList
            if (targetEntity is VehicleEntity) {
               val var16: VehicleEntity = targetEntity as VehicleEntity
               var10001 = firstVehicle.getStringUUID()
               var16.towedByUUID = var10001
            } else {
               targetEntity.getPersistentData().putString("TowedByUUID", firstVehicle.getStringUUID())
            }

            this.clearTowTargetTag(stack)
            player.displayClientMessage(
               Component.translatable("tips.superbwarfare.towline.linked", arrayOf(firstVehicle.getDisplayName(), targetEntity.getDisplayName()))
                  .withStyle(ChatFormatting.GREEN) as Component,
               true
            )
            player.playSound(SoundEvents.CHAIN_PLACE, 1.0F, 1.0F)
            return InteractionResult.SUCCESS
         }
      }
   }

   private fun clearTowTargetTag(stack: ItemStack) {
      val var10000: CompoundTag = tag
      if (var10000 != null) {
         var10000.remove("TowTarget")
         if (var10000.isEmpty()) {
            tag = stack
         }
      }
   }

   @EventBusSubscriber
   public companion object {
      public const val TAG_TOW_TARGET: String = "TowTarget"
      public const val TOWED_BY_TAG_KEY: String = "TowedByUUID"

      @SubscribeEvent
      public fun onEntityInteract(event: EntityInteract) {
         val player: Player = event.getEntity()
         val stack: ItemStack = event.getItemStack()
         val originalTarget: Entity = event.getTarget()
         val target: Entity = if (originalTarget is PartEntity) (originalTarget as PartEntity).getParent() else originalTarget
         val existingTarget: Item = stack.getItem()
         val var10000: TowlineItem = existingTarget as? TowlineItem
         if ((existingTarget as? TowlineItem) != null) {
            if (target !is VehicleEntity) {
               if (target is LivingEntity) {
                  event.setCanceled(true)
                  val var15: InteractionResult
                  if (player.level().isClientSide) {
                     var15 = InteractionResult.CONSUME
                  } else {
                     val var10004: LivingEntity = target as LivingEntity
                     val var10005: InteractionHand = event.getHand()
                     var15 = var10000.interactLivingEntity(stack, player, var10004, var10005)
                  }

                  event.setCancellationResult(var15)
               } else if (!player.level().isClientSide) {
                  if (target !is Display
                     && target !is HangingEntity
                     && target !is AreaEffectCloud
                     && target !is LightningBolt
                     && target !is CatapultShuttleEntity) {
                     val var13: EntityType = target.getType()
                     val var10001: Any = VehicleConfig.TOW_BLACK_LIST.get()
                     if (!VehicleConfig.inConfigList(var13, var10001 as MutableList<java.lang.String>)) {
                        if (player.isShiftKeyDown()) {
                           val var10: java.lang.String = target.getPersistentData().getString("TowedByUUID")
                           if (!StringsKt.isBlank(var10)) {
                              val var14: Level = target.level()
                              val var9: Entity = EntityFindUtil.findEntity(var14, var10)
                              val var12: VehicleEntity = var9 as? VehicleEntity
                              if ((var9 as? VehicleEntity) != null) {
                                 var12.clearTowingInfo()
                              }

                              target.getPersistentData().remove("TowedByUUID")
                              event.setCanceled(true)
                              player.displayClientMessage(
                                 Component.translatable("tips.superbwarfare.towline.unlinked").withStyle(ChatFormatting.YELLOW) as Component, true
                              )
                              player.playSound(SoundEvents.CHAIN_BREAK, 1.0F, 1.0F)
                           }
                        } else {
                           val var11: java.lang.String = MinecraftUtil.getOrCreateTag(stack).getString("TowTarget")
                           if (!StringsKt.isBlank(var11)) {
                              var10000.linkTowTarget(stack, player, target, var11)
                              event.setCanceled(true)
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
