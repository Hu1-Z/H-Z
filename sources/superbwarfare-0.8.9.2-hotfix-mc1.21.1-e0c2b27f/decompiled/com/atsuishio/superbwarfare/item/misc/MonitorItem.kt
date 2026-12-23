package com.atsuishio.superbwarfare.item.misc

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.network.message.receive.ResetCameraTypeMessage
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.NBTTool
import java.util.ArrayList
import javax.annotation.ParametersAreNonnullByDefault
import net.minecraft.ChatFormatting
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlotGroup
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.item.component.ItemAttributeModifiers
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

public open class MonitorItem : Item(Properties().stacksTo(1)) {
   private fun resetDroneData(drone: DroneEntity?) {
      if (drone != null) {
         drone.getPersistentData().putBoolean("left", false)
         drone.getPersistentData().putBoolean("right", false)
         drone.getPersistentData().putBoolean("forward", false)
         drone.getPersistentData().putBoolean("backward", false)
         drone.getPersistentData().putBoolean("up", false)
         drone.getPersistentData().putBoolean("down", false)
      }
   }

   @ParametersAreNonnullByDefault
   public open fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack?> {
      val stack: ItemStack = player.getMainHandItem()
      val tag: CompoundTag = NBTTool.getTag(stack)
      if (!tag.getBoolean("Linked")) {
         val var9: InteractionResultHolder = super.use(level, player, hand)
         return var9
      } else {
         if (tag.getBoolean("Using")) {
            tag.putBoolean("Using", false)
            if (level.isClientSide) {
               val drone: CameraType = ClientEventHandler.lastCameraType
               if (ClientEventHandler.lastCameraType != null) {
                  Minecraft.getInstance().options.setCameraType(drone)
               }
            }
         } else {
            tag.putBoolean("Using", true)
            if (level.isClientSide) {
               ClientEventHandler.lastCameraType = Minecraft.getInstance().options.getCameraType()
               Minecraft.getInstance().options.setCameraType(CameraType.THIRD_PERSON_BACK)
            }
         }

         NBTTool.saveTag(stack, tag)
         val var10000: Level = player.level()
         val var10001: java.lang.String = tag.getString("LinkedDrone")
         this.resetDroneData(EntityFindUtil.findDrone(var10000, var10001))
         val var8: InteractionResultHolder = super.use(level, player, hand)
         return var8
      }
   }

   public open fun getDefaultAttributeModifiers(stack: ItemStack): ItemAttributeModifiers {
      val list: ArrayList = ArrayList(super.getDefaultAttributeModifiers(stack).modifiers())
      list.addAll(
         CollectionsKt.listOf(
            arrayOf(
               Entry(Attributes.ATTACK_DAMAGE, AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 2.0, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND),
               Entry(Attributes.ATTACK_SPEED, AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.4, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            )
         )
      )
      return ItemAttributeModifiers(list, true)
   }

   @OnlyIn(Dist.CLIENT)
   @ParametersAreNonnullByDefault
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component?>, tooltipFlag: TooltipFlag) {
      val tag: CompoundTag = NBTTool.getTag(stack)
      if (tag.contains("LinkedDrone") && !(tag.getString("LinkedDrone") == "none")) {
         val player: Player = Minecraft.getInstance().player as Player
         if (player != null) {
            if (tag.contains("PosX") && tag.contains("PosY") && tag.contains("PosZ")) {
               val droneVec: Vec3 = Vec3(tag.getDouble("PosX"), tag.getDouble("PosY"), tag.getDouble("PosZ"))
               tooltipComponents.add(
                  Component.translatable("des.superbwarfare.monitor", arrayOf(FormatTool.format1D(player.position().distanceTo(droneVec), "m")))
                     .withStyle(ChatFormatting.GRAY)
               )
               tooltipComponents.add(
                  Component.literal(
                     "X: ${FormatTool.format1D$default(droneVec.x, null, 2, null)} Y: ${FormatTool.format1D$default(droneVec.y, null, 2, null)} Z: ${FormatTool.format1D$default(
                        droneVec.z, null, 2, null
                     )}"
                  )
               )
            }
         }
      }
   }

   public open fun shouldCauseReequipAnimation(oldStack: ItemStack, newStack: ItemStack, slotChanged: Boolean): Boolean {
      return false
   }

   @ParametersAreNonnullByDefault
   public open fun inventoryTick(stack: ItemStack, world: Level, entity: Entity, slot: Int, selected: Boolean) {
      super.inventoryTick(stack, world, entity, slot, selected)
      val tag: CompoundTag = NBTTool.getTag(stack)
      val var10000: Level = entity.level()
      val var10001: java.lang.String = tag.getString("LinkedDrone")
      val drone: DroneEntity = EntityFindUtil.findDrone(var10000, var10001)
      val lastCameraType: CameraType = ClientEventHandler.lastCameraType
      if (!selected) {
         if (tag.getBoolean("Using")) {
            tag.putBoolean("Using", false)
            NBTTool.saveTag(stack, tag)
            if (entity.level().isClientSide && lastCameraType != null) {
               mc.options.setCameraType(lastCameraType)
            }
         }

         this.resetDroneData(drone)
      } else if (drone == null && tag.getBoolean("Using")) {
         tag.putBoolean("Using", false)
         NBTTool.saveTag(stack, tag)
         if (entity.level().isClientSide && lastCameraType != null) {
            mc.options.setCameraType(lastCameraType)
         }
      }
   }

   public companion object {
      public const val LINKED: String = "Linked"
      public const val LINKED_DRONE: String = "LinkedDrone"
      public const val USING: String = "Using"

      public fun link(tag: CompoundTag, id: String) {
         tag.putBoolean("Linked", true)
         tag.putString("LinkedDrone", id)
      }

      public fun disLink(tag: CompoundTag, player: Player?) {
         tag.putBoolean("Linked", false)
         tag.putString("LinkedDrone", "none")
         if (player is ServerPlayer) {
            MinecraftUtil.sendPacket(player, ResetCameraTypeMessage.INSTANCE)
         }
      }

      public fun getDronePos(stack: ItemStack, vec3: Vec3) {
         val tag: CompoundTag = NBTTool.getTag(stack)
         tag.putDouble("PosX", vec3.x)
         tag.putDouble("PosY", vec3.y)
         tag.putDouble("PosZ", vec3.z)
         NBTTool.saveTag(stack, tag)
      }
   }
}
