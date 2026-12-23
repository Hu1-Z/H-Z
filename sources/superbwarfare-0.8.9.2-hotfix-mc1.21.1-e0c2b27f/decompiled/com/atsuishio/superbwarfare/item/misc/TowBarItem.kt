package com.atsuishio.superbwarfare.item.misc

import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.entity.misc.CatapultShuttleEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleMotionUtils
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
import net.minecraft.world.phys.Vec3
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.entity.PartEntity
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract

public open class TowBarItem : Item(Properties().stacksTo(1)), IVehicleInteract {
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltip: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val tag: CompoundTag = tag
      val var7: java.lang.CharSequence = if (tag != null) tag.getString("TowTarget") else null
      if (var7 != null && !StringsKt.isBlank(var7)) {
         val var10001: MutableComponent = Component.translatable("des.superbwarfare.tow_bar.target_selected").withStyle(ChatFormatting.GOLD)
         tooltip.add(var10001)
      } else {
         val var8: MutableComponent = Component.translatable("des.superbwarfare.tow_bar.hint").withStyle(ChatFormatting.GRAY)
         tooltip.add(var8)
      }
   }

   public override fun onInteractVehicle(vehicle: VehicleEntity, stack: ItemStack, player: Player, hand: InteractionHand): InteractionResult? {
      if (player.level().isClientSide) {
         return InteractionResult.SUCCESS
      } else {
         val existingTarget: java.lang.String = MinecraftUtil.getOrCreateTag(stack).getString("TowTarget")
         if (player.isShiftKeyDown()) {
            if (!StringsKt.isBlank(vehicle.towedByUUID)) {
               val var10000: Level = vehicle.level()
               val tower: Entity = EntityFindUtil.findEntity(var10000, vehicle.towedByUUID)
               if (tower is CatapultShuttleEntity) {
                  (tower as CatapultShuttleEntity).clearTowingInfo()
               } else {
                  vehicle.clearTowingInfo()
               }

               player.displayClientMessage(Component.translatable("tips.superbwarfare.tow_bar.unlinked").withStyle(ChatFormatting.YELLOW) as Component, true)
               player.playSound(SoundEvents.CHAIN_BREAK, 1.0F, 1.0F)
            }

            if (!StringsKt.isBlank(existingTarget)) {
               this.clearTowTargetTag$superbwarfare(stack)
               player.displayClientMessage(
                  Component.translatable("tips.superbwarfare.tow_bar.selection_cleared").withStyle(ChatFormatting.GRAY) as Component, true
               )
            }

            return InteractionResult.SUCCESS
         } else if (StringsKt.isBlank(existingTarget)) {
            player.displayClientMessage(
               Component.translatable("tips.superbwarfare.tow_bar.select_shuttle_first").withStyle(ChatFormatting.GRAY) as Component, true
            )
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
         if (player.isShiftKeyDown()) {
            val towedByShuttle: java.lang.String = interactionTarget.getPersistentData().getString("TowedByShuttle")
            if (!StringsKt.isBlank(towedByShuttle)) {
               val var10000: Level = interactionTarget.level()
               val var9: Entity = EntityFindUtil.findEntity(var10000, towedByShuttle)
               val shuttle: CatapultShuttleEntity = var9 as? CatapultShuttleEntity
               if ((var9 as? CatapultShuttleEntity) != null) {
                  shuttle.clearTowingInfo()
               }

               interactionTarget.getPersistentData().remove("TowedByShuttle")
               player.displayClientMessage(Component.translatable("tips.superbwarfare.tow_bar.unlinked").withStyle(ChatFormatting.YELLOW) as Component, true)
               player.playSound(SoundEvents.CHAIN_BREAK, 1.0F, 1.0F)
               return InteractionResult.SUCCESS
            } else {
               if (!StringsKt.isBlank(existingTarget)) {
                  this.clearTowTargetTag$superbwarfare(stack)
                  player.displayClientMessage(
                     Component.translatable("tips.superbwarfare.tow_bar.selection_cleared").withStyle(ChatFormatting.GRAY) as Component, true
                  )
               }

               return InteractionResult.SUCCESS
            }
         } else if (StringsKt.isBlank(existingTarget)) {
            player.displayClientMessage(
               Component.translatable("tips.superbwarfare.tow_bar.select_shuttle_first").withStyle(ChatFormatting.GRAY) as Component, true
            )
            return InteractionResult.SUCCESS
         } else {
            return if (interactionTarget !is Player || !(interactionTarget as Player).isCreative() && !(interactionTarget as Player).isSpectator())
               this.linkTowTarget(stack, player, interactionTarget as Entity, existingTarget)
               else
               InteractionResult.PASS
            }
      }
   }

   public fun linkTowTarget(stack: ItemStack, player: Player, targetEntity: Entity, existingTarget: String): InteractionResult {
      val var10000: Level = targetEntity.level()
      val shuttleWorldPos: Entity = EntityFindUtil.findEntity(var10000, existingTarget)
      val shuttle: CatapultShuttleEntity = shuttleWorldPos as? CatapultShuttleEntity
      if ((shuttleWorldPos as? CatapultShuttleEntity) == null) {
         this.clearTowTargetTag$superbwarfare(stack)
         player.displayClientMessage(Component.translatable("tips.superbwarfare.tow_bar.target_lost").withStyle(ChatFormatting.RED) as Component, true)
         return InteractionResult.FAIL
      } else if (shuttle === targetEntity) {
         this.clearTowTargetTag$superbwarfare(stack)
         player.displayClientMessage(Component.translatable("tips.superbwarfare.tow_bar.same_entity").withStyle(ChatFormatting.RED) as Component, true)
         return InteractionResult.FAIL
      } else if (!StringsKt.isBlank(shuttle.towingUUID)) {
         player.displayClientMessage(Component.translatable("tips.superbwarfare.tow_bar.already_linked").withStyle(ChatFormatting.RED) as Component, true)
         this.clearTowTargetTag$superbwarfare(stack)
         return InteractionResult.FAIL
      } else {
         if (targetEntity is VehicleEntity) {
            if (!StringsKt.isBlank((targetEntity as VehicleEntity).towedByUUID)) {
               player.displayClientMessage(Component.translatable("tips.superbwarfare.tow_bar.already_linked").withStyle(ChatFormatting.RED) as Component, true)
               this.clearTowTargetTag$superbwarfare(stack)
               return InteractionResult.FAIL
            }
         } else {
            val var17: java.lang.String = targetEntity.getPersistentData().getString("TowedByShuttle")
            if (!StringsKt.isBlank(var17)) {
               player.displayClientMessage(Component.translatable("tips.superbwarfare.tow_bar.already_linked").withStyle(ChatFormatting.RED) as Component, true)
               this.clearTowTargetTag$superbwarfare(stack)
               return InteractionResult.FAIL
            }
         }

         val var18: Vec3 = shuttle.position()
         if (var18.vectorTo(targetEntity.position()).dot(shuttle.getLookAngle()) > 0.0) {
            player.displayClientMessage(Component.translatable("tips.superbwarfare.tow_bar.target_in_front").withStyle(ChatFormatting.RED) as Component, true)
            this.clearTowTargetTag$superbwarfare(stack)
            return InteractionResult.FAIL
         } else {
            val dist: Double = targetEntity.position().distanceTo(var18)
            val maxDist: Double = (VehicleConfig.TOW_BAR_EXTRA_LENGTH.get() as java.lang.Number).intValue()
               + 1.5
               + VehicleMotionUtils.calculateLongestSide(targetEntity)
               if (dist > maxDist) {
               val var19: Array<Any> = arrayOfNulls(2)
               val var20: Array<Any> = arrayOf(dist)
               val var10004: java.lang.String = java.lang.String.format("%.1f", Arrays.copyOf(var20, var20.length))
               var19[0] = var10004
               var19[1] = (int)maxDist
               player.displayClientMessage(Component.translatable("tips.superbwarfare.tow_bar.too_far", var19).withStyle(ChatFormatting.RED) as Component, true)
               this.clearTowTargetTag$superbwarfare(stack)
               return InteractionResult.FAIL
            } else {
               var var10001: java.lang.String = targetEntity.getStringUUID()
               shuttle.towingUUID = var10001
               if (targetEntity is VehicleEntity) {
                  val var21: VehicleEntity = targetEntity as VehicleEntity
                  var10001 = shuttle.getStringUUID()
                  var21.towedByUUID = var10001
               } else {
                  targetEntity.getPersistentData().putString("TowedByShuttle", shuttle.getStringUUID())
               }

               this.clearTowTargetTag$superbwarfare(stack)
               player.displayClientMessage(
                  Component.translatable("tips.superbwarfare.tow_bar.linked", arrayOf(shuttle.getDisplayName(), targetEntity.getDisplayName()))
                     .withStyle(ChatFormatting.GREEN) as Component,
                  true
               )
               player.playSound(SoundEvents.CHAIN_PLACE, 1.0F, 1.0F)
               return InteractionResult.SUCCESS
            }
         }
      }
   }

   internal fun clearTowTargetTag(stack: ItemStack) {
      val var10000: CompoundTag = tag
      if (var10000 != null) {
         var10000.remove("TowTarget")
         NBTTool.saveTag(stack, var10000)
         if (var10000.isEmpty()) {
            tag = stack
         }
      }
   }

   @EventBusSubscriber
   public companion object {
      private const val TAG_TOW_TARGET: String = "TowTarget"

      @SubscribeEvent
      public fun onTowBarEntityInteract(event: EntityInteract) {
         val player: Player = event.getEntity()
         val stack: ItemStack = event.getItemStack()
         val originalTarget: Entity = event.getTarget()
         val target: Entity = if (originalTarget is PartEntity) (originalTarget as PartEntity).getParent() else originalTarget
         if (!player.level().isClientSide) {
            val existingTarget: Item = stack.getItem()
            val var10000: TowBarItem = existingTarget as? TowBarItem
            if ((existingTarget as? TowBarItem) != null) {
               if (target is CatapultShuttleEntity && player.isShiftKeyDown()) {
                  if (!StringsKt.isBlank((target as CatapultShuttleEntity).towingUUID)) {
                     (target as CatapultShuttleEntity).clearTowingInfo()
                     player.displayClientMessage(
                        Component.translatable("tips.superbwarfare.tow_bar.unlinked").withStyle(ChatFormatting.YELLOW) as Component, true
                     )
                     player.playSound(SoundEvents.CHAIN_BREAK, 1.0F, 1.0F)
                     event.setCanceled(true)
                  }

                  val var12: CompoundTag = tag
                  if (var12 != null) {
                     val var21: java.lang.String = var12.getString("TowTarget")
                     if (!StringsKt.isBlank(var21)) {
                        var10000.clearTowTargetTag$superbwarfare(stack)
                        player.displayClientMessage(
                           Component.translatable("tips.superbwarfare.tow_bar.selection_cleared").withStyle(ChatFormatting.GRAY) as Component, true
                        )
                     }
                  }
               } else if (target is CatapultShuttleEntity) {
                  val var11: CompoundTag = MinecraftUtil.getOrCreateTag(stack)
                  val var16: java.lang.String = var11.getString("TowTarget")
                  if (StringsKt.isBlank(var16)) {
                     var11.putString("TowTarget", (target as CatapultShuttleEntity).getStringUUID())
                     tag = stack
                     player.displayClientMessage(
                        Component.translatable("tips.superbwarfare.tow_bar.select_shuttle", arrayOf((target as CatapultShuttleEntity).getDisplayName()))
                           .withStyle(ChatFormatting.GREEN) as Component,
                        true
                     )
                     player.playSound(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1.0F, 1.0F)
                     event.setCanceled(true)
                  }
               } else if (target !is VehicleEntity) {
                  if (target is LivingEntity) {
                     event.setCanceled(true)
                     val var22: InteractionResult
                     if (player.level().isClientSide) {
                        var22 = InteractionResult.CONSUME
                     } else {
                        val var10004: LivingEntity = target as LivingEntity
                        val var10005: InteractionHand = event.getHand()
                        var22 = var10000.interactLivingEntity(stack, player, var10004, var10005)
                     }

                     event.setCancellationResult(var22)
                  } else if (target !is Display && target !is HangingEntity && target !is AreaEffectCloud && target !is LightningBolt) {
                     val var18: EntityType = target.getType()
                     val var10001: Any = VehicleConfig.TOW_BLACK_LIST.get()
                     if (!VehicleConfig.inConfigList(var18, var10001 as MutableList<java.lang.String>)) {
                        if (player.isShiftKeyDown()) {
                           val var10: java.lang.String = target.getPersistentData().getString("TowedByShuttle")
                           if (!StringsKt.isBlank(var10)) {
                              val var20: Level = target.level()
                              val var9: Entity = EntityFindUtil.findEntity(var20, var10)
                              val var15: CatapultShuttleEntity = var9 as? CatapultShuttleEntity
                              if ((var9 as? CatapultShuttleEntity) != null) {
                                 var15.clearTowingInfo()
                              }

                              target.getPersistentData().remove("TowedByShuttle")
                              event.setCanceled(true)
                              player.displayClientMessage(
                                 Component.translatable("tips.superbwarfare.tow_bar.unlinked").withStyle(ChatFormatting.YELLOW) as Component, true
                              )
                              player.playSound(SoundEvents.CHAIN_BREAK, 1.0F, 1.0F)
                           } else {
                              val var14: CompoundTag = tag
                              if (var14 != null) {
                                 val var19: java.lang.String = var14.getString("TowTarget")
                                 if (!StringsKt.isBlank(var19)) {
                                    var10000.clearTowTargetTag$superbwarfare(stack)
                                    player.displayClientMessage(
                                       Component.translatable("tips.superbwarfare.tow_bar.selection_cleared").withStyle(ChatFormatting.GRAY) as Component, true
                                    )
                                 }
                              }
                           }
                        } else {
                           val var13: java.lang.String = MinecraftUtil.getOrCreateTag(stack).getString("TowTarget")
                           if (StringsKt.isBlank(var13)) {
                              event.setCanceled(true)
                              player.displayClientMessage(
                                 Component.translatable("tips.superbwarfare.tow_bar.select_shuttle_first").withStyle(ChatFormatting.GRAY) as Component, true
                              )
                           } else {
                              var10000.linkTowTarget(stack, player, target, var13)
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
