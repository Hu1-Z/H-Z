package com.atsuishio.superbwarfare.item.misc

import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.NBTTool
import javax.annotation.ParametersAreNonnullByDefault
import net.minecraft.ChatFormatting
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.UseAnim
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level

public open class ArmorPlateItem : Item(Properties()) {
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      if (NBTTool.getTag(stack).getBoolean("Infinite")) {
         val var10001: MutableComponent = Component.translatable("des.superbwarfare.armor_plate.infinite").withStyle(ChatFormatting.GRAY)
         tooltipComponents.add(var10001)
      }
   }

   public open fun use(worldIn: Level, playerIn: Player, handIn: InteractionHand): InteractionResultHolder<ItemStack> {
      val stack: ItemStack = playerIn.getItemInHand(handIn)
      val armor: ItemStack = playerIn.getItemBySlot(EquipmentSlot.CHEST)
      if (armor == ItemStack.EMPTY) {
         val var8: InteractionResultHolder = InteractionResultHolder.fail(stack)
         return var8
      } else {
         val armorLevel: Int = if (armor.is(ModTags.Items.MILITARY_ARMOR))
            MiscConfig.MILITARY_ARMOR_LEVEL.get() as Int
            else
            (
               if (armor.is(ModTags.Items.MILITARY_ARMOR_HEAVY))
                  MiscConfig.HEAVY_MILITARY_ARMOR_LEVEL.get() as Int
                  else
                  MiscConfig.DEFAULT_ARMOR_LEVEL.get() as Int
            )
            val var10000: Double = MinecraftUtil.getOrCreateTag(armor).getDouble("ArmorPlate")
         val var10001: Int = armorLevel
         val var10002: Any = MiscConfig.ARMOR_POINT_PER_LEVEL.get()
         if (var10000 < var10001 * (var10002 as java.lang.Number).intValue()) {
            playerIn.startUsingItem(handIn)
         }

         val var7: InteractionResultHolder = InteractionResultHolder.fail(stack)
         return var7
      }
   }

   public open fun getUseAnimation(stack: ItemStack): UseAnim {
      return UseAnim.BOW
   }

   @ParametersAreNonnullByDefault
   public open fun finishUsingItem(pStack: ItemStack, pLevel: Level, pLivingEntity: LivingEntity): ItemStack {
      if (!pLevel.isClientSide) {
         val armor: ItemStack = pLivingEntity.getItemBySlot(EquipmentSlot.CHEST)
         var armorLevel: Int = MiscConfig.DEFAULT_ARMOR_LEVEL.get() as Int
         if (armor.is(ModTags.Items.MILITARY_ARMOR)) {
            armorLevel = MiscConfig.MILITARY_ARMOR_LEVEL.get() as Int
         } else if (armor.is(ModTags.Items.MILITARY_ARMOR_HEAVY)) {
            armorLevel = MiscConfig.HEAVY_MILITARY_ARMOR_LEVEL.get() as Int
         }

         val tag: CompoundTag = NBTTool.getTag(armor)
         var var10002: Double = tag.getDouble("ArmorPlate")
         val var10003: Any = MiscConfig.ARMOR_POINT_PER_LEVEL.get()
         var10002 = var10002 + (var10003 as java.lang.Number).doubleValue()
         val var10004: Int = armorLevel
         val var10005: Any = MiscConfig.ARMOR_POINT_PER_LEVEL.get()
         tag.putDouble("ArmorPlate", Mth.clamp(var10002, 0.0, (double)(var10004 * (var10005 as java.lang.Number).intValue())))
         NBTTool.saveTag(armor, tag)
         if (pLivingEntity is ServerPlayer) {
            pLivingEntity.level()
               .playSound(null, (pLivingEntity as ServerPlayer).getOnPos(), SoundEvents.ARMOR_EQUIP_IRON.value() as SoundEvent, SoundSource.PLAYERS, 0.5F, 1.0F)
            }

         if (pLivingEntity is Player && !(pLivingEntity as Player).isCreative() && !NBTTool.getTag(pStack).getBoolean("Infinite")) {
            pStack.shrink(1)
         }
      }

      val var10000: ItemStack = super.finishUsingItem(pStack, pLevel, pLivingEntity)
      return var10000
   }

   public open fun getUseDuration(stack: ItemStack, entity: LivingEntity): Int {
      return 20
   }

   public companion object {
      public fun getInfiniteInstance(): ItemStack {
         val stack: ItemStack = ItemStack(ModItems.ARMOR_PLATE.get() as ItemLike)
         val tag: CompoundTag = NBTTool.getTag(stack)
         tag.putBoolean("Infinite", true)
         NBTTool.saveTag(stack, tag)
         return stack
      }
   }
}
