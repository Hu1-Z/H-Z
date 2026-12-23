package com.atsuishio.superbwarfare.item.ammo

import com.atsuishio.superbwarfare.capability.player.PlayerVariable
import com.atsuishio.superbwarfare.data.gun.Ammo
import com.atsuishio.superbwarfare.init.ModAttachments
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.SoundTool
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.SlotAccess
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.ClickAction
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.level.Level

@SourceDebugExtension(["SMAP\nAmmoBoxItem.kt\nKotlin\n*S Kotlin\n*F\n+ 1 AmmoBoxItem.kt\ncom/atsuishio/superbwarfare/item/ammo/AmmoBoxItem\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,226:1\n1740#2,3:227\n*S KotlinDebug\n*F\n+ 1 AmmoBoxItem.kt\ncom/atsuishio/superbwarfare/item/ammo/AmmoBoxItem\n*L\n112#1:227,3\n*E\n"])
public open class AmmoBoxItem : Item(Properties().stacksTo(1)) {
   public open fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
      val stack: ItemStack = player.getItemInHand(hand)
      if (hand === InteractionHand.OFF_HAND) {
         val var22: InteractionResultHolder = InteractionResultHolder.fail(stack)
         return var22
      } else {
         player.getCooldowns().addCooldown(this, 10)
         val info: AmmoBoxItem.AmmoBoxData = ammoBoxData
         val cap: PlayerVariable = (player.getData(ModAttachments.PLAYER_VARIABLE) as PlayerVariable).watch()
         if (!level.isClientSide()) {
            for (`element$iv` in info.selectedTypes) {
               if (player.isCrouching() && !info.isDrop) {
                  val var19: Int = RangesKt.coerceAtLeast(Math.min(`element$iv`.get(cap), `element$iv`.getAmmoBoxLimit() - `element$iv`.get(stack)), 0)
                  `element$iv`.add(stack, var19)
                  `element$iv`.add(cap, -var19)
               } else {
                  val var12: Int = RangesKt.coerceAtLeast(Math.min(`element$iv`.get(stack), `element$iv`.getLimit() - `element$iv`.get(cap)), 0)
                  `element$iv`.add(cap, var12)
                  `element$iv`.add(stack, -var12)
               }
            }

            player.setData(ModAttachments.PLAYER_VARIABLE, cap)
            cap.sync(player as Entity)
            level.playSound(null, player.blockPosition(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 1.0F, 1.0F)
            if (info.isDrop) {
               val var13: java.lang.Iterable = AmmoBoxItem.EntriesMappings.entries$0 as java.lang.Iterable
               var var10000: Boolean
               if (AmmoBoxItem.EntriesMappings.entries$0 as java.lang.Iterable is java.util.Collection
                  && ((AmmoBoxItem.EntriesMappings.entries$0 as java.lang.Iterable) as java.util.Collection).isEmpty()) {
                  var10000 = true
               } else {
                  run label75@{
                     for (var16 in var13) {
                        if ((var16 as Ammo).get(stack) > 0) {
                           var10000 = false
                           return@label75
                        }
                     }

                     var10000 = true
                  }
               }

               if (var10000) {
                  stack.shrink(1)
               }
            }
         }

         val var21: InteractionResultHolder = InteractionResultHolder.consume(stack)
         return var21
      }
   }

   public open fun onEntitySwing(stack: ItemStack, entity: LivingEntity, hand: InteractionHand): Boolean {
      if (entity.isCrouching() && entity is ServerPlayer) {
         ammoBoxData = stack
         val var10000: ServerPlayer = entity as ServerPlayer
         val var10001: Any = ModSounds.FIRE_RATE.get()
         SoundTool.playLocalSound(var10000, var10001 as SoundEvent, SoundSource.PLAYERS, 1.0F, 1.0F)
         val type: Ammo = ammoBoxData.type
         if (type == null) {
            (entity as ServerPlayer)
               .displayClientMessage(Component.translatable("des.superbwarfare.ammo_box.type.all").withStyle(ChatFormatting.WHITE) as Component, true)
               return true
         }

         (entity as ServerPlayer)
            .displayClientMessage(Component.translatable("des.superbwarfare.ammo_box.type.${type.name}").withStyle(type.color) as Component, true)
         }

      return true
   }

   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val type: Ammo = ammoBoxData.type
      var var10001: MutableComponent = Component.translatable("des.superbwarfare.ammo_box").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)

      for (ammo in AmmoBoxItem.EntriesMappings.entries$0) {
         var10001 = Component.translatable("des.superbwarfare.ammo_box.${ammo.name}").withStyle(ammo.color)
         var var10002: MutableComponent = Component.empty().withStyle(ChatFormatting.RESET)
         var10001 = MinecraftUtil.plus(var10001, var10002 as Component)
         var10002 = Component.literal(
               "${FormatTool.format0D$default((double)ammo.get(stack), null, 2, null)}${if (type != null && type != ammo) " " else " ←-"}"
            )
            .withStyle(ChatFormatting.BOLD)
            tooltipComponents.add(MinecraftUtil.plus(var10001, var10002 as Component))
      }
   }

   public open fun overrideOtherStackedOnMe(stack: ItemStack, other: ItemStack, slot: Slot, action: ClickAction, player: Player, access: SlotAccess): Boolean {
      if (!ammoBoxData.isDrop && other.isEmpty() && action === ClickAction.SECONDARY) {
         ammoBoxData = stack
         player.playSound(ModSounds.FIRE_RATE.get() as SoundEvent)
         return true
      } else {
         return super.overrideOtherStackedOnMe(stack, other, slot, action, player, access)
      }
   }

   public open fun overrideStackedOnOther(stack: ItemStack, slot: Slot, action: ClickAction, player: Player): Boolean {
      val slotStack: ItemStack = slot.getItem()
      val slotItem: Item = slotStack.getItem()
      val info: AmmoBoxItem.AmmoBoxData = ammoBoxData
      val count: Int = Math.min(slotStack.getMaxStackSize(), slotStack.getCount())
      if (action === ClickAction.SECONDARY
         && (slotStack.isEmpty() || slotItem is AmmoSupplierItem && ((slotItem as AmmoSupplierItem).type === info.type || info.type == null))) {
         var var10000: Ammo = info.type
         if (var10000 == null) {
            var10000 = if ((slotItem as? AmmoSupplierItem) != null) (slotItem as? AmmoSupplierItem).type else null
            if (var10000 == null) {
               return false
            }
         }

         val var17: AmmoSupplierItem
         if (slotStack.isEmpty()) {
            var17 = var10000.getItem()
         } else {
            var17 = slotItem as AmmoSupplierItem
         }

         val newStack: ItemStack = if (slotStack.isEmpty()) var10000.getItemStack() else slotStack.copy()
         val countToStore: Int = Math.min(newStack.getMaxStackSize() - (if (slotStack.isEmpty()) 0 else count), info.selectedAmmoCount / var17.ammoToAdd)
         if (countToStore > 0) {
            slot.safeInsert(newStack.copyWithCount(countToStore))
            var10000.add(stack, -countToStore * var17.ammoToAdd)
            player.playSound(ModSounds.FIRE_RATE.get() as SoundEvent)
            return true
         }
      }

      if (!info.isDrop && action === ClickAction.PRIMARY && slotItem is AmmoSupplierItem) {
         val var15: Ammo = (slotItem as AmmoSupplierItem).type
         val var16: Int = RangesKt.coerceAtMost(info.restCount(var15) / (slotItem as AmmoSupplierItem).ammoToAdd, count)
         if (var16 < 0) {
            return true
         } else {
            var15.add(stack, var16 * (slotItem as AmmoSupplierItem).ammoToAdd)
            slot.safeTake(count, var16, player)
            player.playSound(ModSounds.BULLET_SUPPLY.get() as SoundEvent)
            return true
         }
      } else {
         return false
      }
   }

   @SourceDebugExtension(["SMAP\nAmmoBoxItem.kt\nKotlin\n*S Kotlin\n*F\n+ 1 AmmoBoxItem.kt\ncom/atsuishio/superbwarfare/item/ammo/AmmoBoxItem$AmmoBoxData\n+ 2 ArraysJVM.kt\nkotlin/collections/ArraysKt__ArraysJVMKt\n*L\n1#1,226:1\n37#2,2:227\n*S KotlinDebug\n*F\n+ 1 AmmoBoxItem.kt\ncom/atsuishio/superbwarfare/item/ammo/AmmoBoxItem$AmmoBoxData\n*L\n57#1:227,2\n*E\n"])
   public data class AmmoBoxData(selectedType: Ammo? = null, isDrop: Boolean = false, storedAmmo: Map<Ammo, Int> = MapsKt.emptyMap()) {
      public final val selectedType: Ammo?
      public final val isDrop: Boolean
      public final val storedAmmo: Map<Ammo, Int>
      public final val type: Ammo?

      init {
         this.selectedType = selectedType
         this.isDrop = isDrop
         this.storedAmmo = storedAmmo
         this.type = if (this.isDrop) null else this.selectedType
      }

      public final val selectedTypes: Array<Ammo>
         public final get() {
            return if (this.type == null)
               (AmmoBoxItem.AmmoBoxData.EntriesMappings.entries$0 as java.util.Collection).toArray(arrayOfNulls(0))
               else
               arrayOf(this.type)
            }


      public final val selectedAmmoCount: Int
         public final get() {
            val var10000: Int = this.storedAmmo.get(this.type)
            return var10000 ?: 0
         }


      public fun restCount(type: Ammo): Int {
         val var10000: Int = type.getAmmoBoxLimit()
         val var10001: Int = this.storedAmmo.get(type)
         return var10000 - (var10001 ?: 0)
      }

      public fun switchToNextType(): com.atsuishio.superbwarfare.item.ammo.AmmoBoxItem.AmmoBoxData {
         if (this.isDrop) {
            return this
         } else if (this.type == null) {
            return copy$default(this, AmmoBoxItem.AmmoBoxData.EntriesMappings.entries$0.get(0) as Ammo, false, null, 6, null)
         } else {
            return if (this.type.ordinal() == AmmoBoxItem.AmmoBoxData.EntriesMappings.entries$0.size() - 1)
               copy$default(this, null, false, null, 6, null)
               else
               copy$default(this, AmmoBoxItem.AmmoBoxData.EntriesMappings.entries$0.get(this.type.ordinal() + 1) as Ammo, false, null, 6, null)
            }
      }

      public fun asDrop(): com.atsuishio.superbwarfare.item.ammo.AmmoBoxItem.AmmoBoxData {
         return copy$default(this, null, true, null, 4, null)
      }

      public operator fun component1(): Ammo? {
         return this.selectedType
      }

      public operator fun component2(): Boolean {
         return this.isDrop
      }

      public operator fun component3(): Map<Ammo, Int> {
         return this.storedAmmo
      }

      public fun copy(selectedType: Ammo? = this.selectedType, isDrop: Boolean = this.isDrop, storedAmmo: Map<Ammo, Int> = this.storedAmmo): com.atsuishio.superbwarfare.item.ammo.AmmoBoxItem.AmmoBoxData {
         return AmmoBoxItem.AmmoBoxData(selectedType, isDrop, storedAmmo)
      }

      public override fun toString(): String {
         return "AmmoBoxData(selectedType=${this.selectedType}, isDrop=${this.isDrop}, storedAmmo=${this.storedAmmo})"
      }

      public override fun hashCode(): Int {
         return ((if (this.selectedType == null) 0 else this.selectedType.hashCode()) * 31 + java.lang.Boolean.hashCode(this.isDrop)) * 31
            + this.storedAmmo.hashCode()
         }

      public override operator fun equals(other: Any?): Boolean {
         label34@
         if (this === other) {
            return true
         } else {
            return other is AmmoBoxItem.AmmoBoxData
               && this.selectedType === (other as AmmoBoxItem.AmmoBoxData).selectedType
               && this.isDrop == (other as AmmoBoxItem.AmmoBoxData).isDrop
               && this.storedAmmo == (other as AmmoBoxItem.AmmoBoxData).storedAmmo
            }
      }

      fun AmmoBoxData() {
         this(null, false, null, 7, null)
      }
   }
}
