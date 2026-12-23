package com.atsuishio.superbwarfare.item.misc

import com.atsuishio.superbwarfare.client.TooltipTool
import com.atsuishio.superbwarfare.client.screens.ArtilleryIndicatorScreen
import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.entity.vehicle.MortarEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.ArtilleryEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.item.IVehicleInteract
import com.atsuishio.superbwarfare.item.ItemScreenProvider
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.NBTTool
import java.util.ArrayList
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.screens.Screen
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.UseAnim
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.level.Level
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

public open class ArtilleryIndicatorItem : Item(Properties().stacksTo(1).rarity(Rarity.UNCOMMON)), ItemScreenProvider, IVehicleInteract {
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      TooltipTool.addScreenProviderText(tooltipComponents)
      if (NBTTool.getTag(stack).contains("Type")) {
         val var10001: MutableComponent = Component.translatable(
               "des.superbwarfare.artillery_indicator.type", arrayOf(Component.translatable(NBTTool.getTag(stack).getString("Type")))
            )
            .withStyle(ChatFormatting.WHITE)
            tooltipComponents.add(var10001)
      }

      var var6: MutableComponent = Component.translatable("des.superbwarfare.artillery_indicator_1").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var6)
      var6 = Component.translatable("des.superbwarfare.artillery_indicator_2").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var6)
      var6 = Component.translatable("des.superbwarfare.artillery_indicator_3").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var6)
      var6 = Component.translatable("des.superbwarfare.artillery_indicator_4").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var6)
      var6 = Component.literal(" ").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var6)
      var6 = Component.translatable("des.superbwarfare.artillery_indicator_5").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var6)
   }

   public open fun getUseDuration(stack: ItemStack, entity: LivingEntity): Int {
      return 72000
   }

   public open fun getUseAnimation(stack: ItemStack): UseAnim {
      return UseAnim.SPYGLASS
   }

   public open fun use(pLevel: Level, pPlayer: Player, pHand: InteractionHand): InteractionResultHolder<ItemStack> {
      if (pHand === InteractionHand.OFF_HAND) {
         val var4: InteractionResultHolder = InteractionResultHolder.fail(pPlayer.getItemInHand(pHand))
         return var4
      } else {
         pPlayer.playSound(SoundEvents.SPYGLASS_USE, 1.0F, 1.0F)
         pPlayer.startUsingItem(pHand)
         val var10000: InteractionResultHolder = InteractionResultHolder.consume(pPlayer.getItemInHand(pHand))
         return var10000
      }
   }

   public open fun finishUsingItem(pStack: ItemStack, pLevel: Level, pLivingEntity: LivingEntity): ItemStack {
      pLivingEntity.playSound(SoundEvents.SPYGLASS_STOP_USING, 1.0F, 1.0F)
      return pStack
   }

   public open fun releaseUsing(pStack: ItemStack, pLevel: Level, pLivingEntity: LivingEntity, pTimeCharged: Int) {
      pLivingEntity.playSound(SoundEvents.SPYGLASS_STOP_USING, 1.0F, 1.0F)
   }

   public fun checkFull(stack: ItemStack): Boolean {
      return NBTTool.getTag(stack).getList("Cannons", 10).size() >= (MiscConfig.ARTILLERY_INDICATOR_LIST_SIZE.get() as java.lang.Number).intValue()
   }

   public fun addCannon(stack: ItemStack, entity: Entity): Boolean {
      val uuid: java.lang.String = entity.getStringUUID()
      val tag: CompoundTag = NBTTool.getTag(stack)
      val tags: ListTag = tag.getList("Cannons", 10)
      if (tags.isEmpty()) {
         tag.putString("Type", entity.getType().getDescriptionId())
      } else if (!(tag.getString("Type") == entity.getType().getDescriptionId())) {
         return false
      }

      val list: java.util.List = ArrayList()
      var uuidTag: Int = 0

      for (listTag in (tags as java.util.Collection).size()..uuidTag) {
         val var10001: CompoundTag = tags.getCompound(uuidTag)
         list.add(var10001)
      }

      for (var11 in list) {
         if (var11.getString("UUID") == uuid) {
            return false
         }
      }

      val var10: CompoundTag = CompoundTag()
      var10.putString("UUID", uuid)
      list.add(var10)
      val var12: ListTag = ListTag()
      var12.addAll(list)
      tag.put("Cannons", var12 as Tag)
      NBTTool.saveTag(stack, tag)
      return true
   }

   public fun removeCannon(stack: ItemStack, uuid: String?): Boolean {
      val tag: CompoundTag = NBTTool.getTag(stack)
      val tags: ListTag = tag.getList("Cannons", 10)
      val list: java.util.List = ArrayList()
      var flag: Boolean = false
      var listTag: Int = 0

      for (var8 in (tags as java.util.Collection).size()..listTag) {
         if (tags.getCompound(listTag).getString("UUID") == uuid) {
            flag = true
         } else {
            val var10001: CompoundTag = tags.getCompound(listTag)
            list.add(var10001)
         }
      }

      if (flag) {
         val var10: ListTag = ListTag()
         var10.addAll(list)
         tag.put("Cannons", var10 as Tag)
         if (var10.isEmpty()) {
            tag.remove("Type")
         }

         NBTTool.saveTag(stack, tag)
      }

      return flag
   }

   @OnlyIn(Dist.CLIENT)
   public override fun getItemScreen(stack: ItemStack, player: Player, hand: InteractionHand): Screen {
      return ArtilleryIndicatorScreen(stack, hand)
   }

   public fun setTarget(stack: ItemStack, player: Player) {
      val mainTag: CompoundTag = NBTTool.getTag(stack)
      val tags: ListTag = mainTag.getList("Cannons", 10)
      val list: java.util.List = ArrayList()
      var listTag: Int = 0

      for (var7 in (tags as java.util.Collection).size()..listTag) {
         val tag: CompoundTag = tags.getCompound(listTag)
         val var10000: Level = player.level()
         val entity: Entity = EntityFindUtil.findEntity(var10000, tag.getString("UUID"))
         if (entity is ArtilleryEntity) {
            list.add(tag)
            (entity as ArtilleryEntity).setTarget(stack, player as Entity, "Main")
         }
      }

      if (list.size() != tags.size()) {
         val var10: ListTag = ListTag()
         var10.addAll(list)
         mainTag.put("Cannons", var10 as Tag)
         if (var10.isEmpty()) {
            mainTag.remove("Type")
         }

         NBTTool.saveTag(stack, mainTag)
      }
   }

   public fun bind(stack: ItemStack, player: Player, entity: Entity): InteractionResult {
      if (this.checkFull(stack)) {
         player.displayClientMessage(Component.translatable("des.superbwarfare.artillery_indicator.full").withStyle(ChatFormatting.RED) as Component, true)
         return InteractionResult.FAIL
      } else if (this.addCannon(stack, entity)) {
         if (player is ServerPlayer) {
            player.level().playSound(null, (player as ServerPlayer).getOnPos(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 0.5F, 1.0F)
         }

         player.displayClientMessage(
            Component.translatable("des.superbwarfare.artillery_indicator.add", arrayOf(entity.getDisplayName())).withStyle(ChatFormatting.GREEN) as Component,
            true
         )
         return InteractionResult.SUCCESS
      } else if (this.removeCannon(stack, entity.getStringUUID())) {
         if (player is ServerPlayer) {
            player.level().playSound(null, (player as ServerPlayer).getOnPos(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 0.5F, 1.0F)
         }

         player.displayClientMessage(
            Component.translatable("des.superbwarfare.artillery_indicator.remove", arrayOf(entity.getDisplayName())).withStyle(ChatFormatting.RED) as Component,
            true
         )
         return InteractionResult.SUCCESS
      } else {
         player.displayClientMessage(
            Component.translatable("des.superbwarfare.artillery_indicator.fail", arrayOf(entity.getDisplayName())).withStyle(ChatFormatting.RED) as Component,
            true
         )
         return InteractionResult.FAIL
      }
   }

   public override fun onInteractVehicle(vehicle: VehicleEntity, stack: ItemStack, player: Player, hand: InteractionHand): InteractionResult? {
      if (vehicle !is ArtilleryEntity) {
         return null
      } else if (!(vehicle as ArtilleryEntity).canBind() && vehicle.isWreck) {
         return null
      } else if (player.getRootVehicle() == vehicle) {
         return InteractionResult.FAIL
      } else {
         return if (vehicle is MortarEntity && !(vehicle as MortarEntity).intelligent) null else this.bind(stack, player, vehicle)
      }
   }

   public companion object {
      public const val TAG_CANNON: String = "Cannons"
      public const val TAG_TYPE: String = "Type"
   }
}
