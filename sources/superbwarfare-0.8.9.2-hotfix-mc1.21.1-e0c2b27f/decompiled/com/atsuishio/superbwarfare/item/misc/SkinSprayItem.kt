package com.atsuishio.superbwarfare.item.misc

import com.atsuishio.superbwarfare.client.renderer.item.SkinSprayRenderer
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.item.IVehicleInteract
import com.atsuishio.superbwarfare.network.message.receive.OpenVehicleSkinScreenMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.client.model.geom.EntityModelSet
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Item.Properties
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent

public class SkinSprayItem : Item(Properties().stacksTo(1)), IVehicleInteract {
   public override fun onInteractVehicle(vehicle: VehicleEntity, stack: ItemStack, player: Player, hand: InteractionHand): InteractionResult {
      if (!player.level().isClientSide) {
         MinecraftUtil.sendPacket(player, OpenVehicleSkinScreenMessage(vehicle.getId()))
      }

      return InteractionResult.CONSUME
   }

   @EventBusSubscriber
   public companion object {
      @SubscribeEvent
      public fun registerSkinSprayRenderer(event: RegisterClientExtensionsEvent) {
         event.registerItem(object : IClientItemExtensions {
            private final var renderer: BlockEntityWithoutLevelRenderer?

            public open fun getCustomRenderer(): BlockEntityWithoutLevelRenderer {
               if (this.renderer == null) {
                  val var10003: BlockEntityRenderDispatcher = mc.getBlockEntityRenderDispatcher()
                  val var10004: EntityModelSet = mc.getEntityModels()
                  this.renderer = SkinSprayRenderer(var10003, var10004)
               }

               val var10000: BlockEntityWithoutLevelRenderer = this.renderer
               return var10000
            }
         }, arrayOf(ModItems.SKIN_SPRAY.get()))
      }
   }
}
