package com.atsuishio.superbwarfare.datagen

import com.atsuishio.superbwarfare.Mod
import java.util.Optional
import java.util.function.Consumer
import java.util.function.UnaryOperator
import kotlin.enums.EnumEntries
import net.minecraft.advancements.AdvancementHolder
import net.minecraft.advancements.AdvancementRequirements
import net.minecraft.advancements.AdvancementType
import net.minecraft.advancements.Criterion
import net.minecraft.advancements.DisplayInfo
import net.minecraft.advancements.critereon.ItemUsedOnLocationTrigger.TriggerInstance
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.block.Block

public class ModAdvancement(id: String, b: UnaryOperator<com.atsuishio.superbwarfare.datagen.ModAdvancement.Builder>) {
   private final val id: String
   private final val builder: net.minecraft.advancements.Advancement.Builder
   private final var parent: ModAdvancement?

   public final var result: AdvancementHolder?
      internal set

   init {
      this.id = id
      val var10001: net.minecraft.advancements.Advancement.Builder = net.minecraft.advancements.Advancement.Builder.advancement()
      this.builder = var10001
      val builtInBuilder: ModAdvancement.Builder = ModAdvancement.Builder()
      b.apply(builtInBuilder)
      var var10000: Optional = Optional.empty()
      var bg: Optional = var10000
      if (this.id == "root") {
         var10000 = Optional.of(MAIN_BACKGROUND)
         bg = var10000
      }

      val var6: net.minecraft.advancements.Advancement.Builder = this.builder
      val var10003: ItemStack = builtInBuilder.icon
      var6.display(
         DisplayInfo(
            var10003,
            this.titleComponent(),
            Component.translatable(this.description()) as Component,
            bg,
            builtInBuilder.type.frame,
            builtInBuilder.type.toast,
            builtInBuilder.type.announce,
            builtInBuilder.type.hide
         )
      )
   }

   private fun title(): String {
      return "superbwarfare.advancement.main.${this.id}"
   }

   private fun titleComponent(): Component {
      val var10000: MutableComponent = Component.translatable(this.title())
      return var10000 as Component
   }

   private fun description(): String {
      return "${this.title()}.des"
   }

   public fun save(t: Consumer<AdvancementHolder>) {
      if (this.parent != null) {
         val var10000: net.minecraft.advancements.Advancement.Builder = this.builder
         val var10001: ModAdvancement = this.parent
         val var3: AdvancementHolder = var10001.result
         var10000.parent(var3)
      }

      val holder: AdvancementHolder = this.builder.build(Mod.Companion.loc("main/${this.id}"))
      t.accept(holder)
      this.result = holder
   }

   public inner class Builder {
      public final var type: com.atsuishio.superbwarfare.datagen.ModAdvancement.Type = ModAdvancement.Type.DEFAULT
         internal set

      private final var keyIndex: Int

      public final var icon: ItemStack?
         internal set

      public fun type(type: com.atsuishio.superbwarfare.datagen.ModAdvancement.Type): com.atsuishio.superbwarfare.datagen.ModAdvancement.Builder {
         this.type = type
         return this
      }

      public fun parent(other: ModAdvancement): com.atsuishio.superbwarfare.datagen.ModAdvancement.Builder {
         ModAdvancement.this.parent = other
         return this
      }

      public fun icon(item: ItemLike): com.atsuishio.superbwarfare.datagen.ModAdvancement.Builder {
         return this.icon(ItemStack(item))
      }

      public fun icon(stack: ItemStack): com.atsuishio.superbwarfare.datagen.ModAdvancement.Builder {
         this.icon = stack
         return this
      }

      public fun whenBlockPlaced(block: Block): com.atsuishio.superbwarfare.datagen.ModAdvancement.Builder {
         val var10001: Criterion = TriggerInstance.placedBlock(block)
         return this.externalTrigger(var10001)
      }

      public fun whenIconCollected(): com.atsuishio.superbwarfare.datagen.ModAdvancement.Builder {
         val var1: Array<ItemLike> = arrayOfNulls(1)
         val var10003: ItemStack = this.icon
         var1[0] = var10003.getItem()
         val var10001: Criterion = net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance.hasItems(var1)
         return this.externalTrigger(var10001)
      }

      public fun whenItemCollected(itemProvider: ItemLike): com.atsuishio.superbwarfare.datagen.ModAdvancement.Builder {
         val var10001: Criterion = net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance.hasItems(arrayOf(itemProvider))
         return this.externalTrigger(var10001)
      }

      public fun whenItemCollected(tag: TagKey<Item>): com.atsuishio.superbwarfare.datagen.ModAdvancement.Builder {
         val var10001: Criterion = net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance.hasItems(
            arrayOf(net.minecraft.advancements.critereon.ItemPredicate.Builder.item().of(tag).build())
         )
         return this.externalTrigger(var10001)
      }

      public fun whenItemConsumed(itemProvider: ItemLike): com.atsuishio.superbwarfare.datagen.ModAdvancement.Builder {
         val var10001: Criterion = net.minecraft.advancements.critereon.ConsumeItemTrigger.TriggerInstance.usedItem(itemProvider)
         return this.externalTrigger(var10001)
      }

      public fun whenIconConsumed(): com.atsuishio.superbwarfare.datagen.ModAdvancement.Builder {
         val var10001: ItemStack = this.icon
         val var1: Criterion = net.minecraft.advancements.critereon.ConsumeItemTrigger.TriggerInstance.usedItem(var10001.getItem() as ItemLike)
         return this.externalTrigger(var1)
      }

      public fun awardedForFree(): com.atsuishio.superbwarfare.datagen.ModAdvancement.Builder {
         val var10001: Criterion = net.minecraft.advancements.critereon.PlayerTrigger.TriggerInstance.tick()
         return this.externalTrigger(var10001)
      }

      public fun whenEffectChanged(predicate: net.minecraft.advancements.critereon.MobEffectsPredicate.Builder): com.atsuishio.superbwarfare.datagen.ModAdvancement.Builder {
         val var10001: Criterion = net.minecraft.advancements.critereon.EffectsChangedTrigger.TriggerInstance.hasEffects(predicate)
         return this.externalTrigger(var10001)
      }

      public fun externalTrigger(trigger: Criterion<*>): com.atsuishio.superbwarfare.datagen.ModAdvancement.Builder {
         ModAdvancement.this.builder.addCriterion(java.lang.String.valueOf(this.keyIndex), trigger)
         val var2: Int = this.keyIndex++
         return this
      }

      public fun requirement(requirements: AdvancementRequirements): com.atsuishio.superbwarfare.datagen.ModAdvancement.Builder {
         ModAdvancement.this.builder.requirements(requirements)
         return this
      }

      public fun rewardExp(exp: Int): com.atsuishio.superbwarfare.datagen.ModAdvancement.Builder {
         ModAdvancement.this.builder.rewards(net.minecraft.advancements.AdvancementRewards.Builder.experience(exp).build())
         return this
      }

      public fun rewardLootTable(location: ResourceLocation): com.atsuishio.superbwarfare.datagen.ModAdvancement.Builder {
         ModAdvancement.this.builder
            .rewards(net.minecraft.advancements.AdvancementRewards.Builder.loot(ResourceKey.create(Registries.LOOT_TABLE, location)).build())
            return this
      }
   }

   public companion object {
      public final val MAIN_BACKGROUND: ResourceLocation
      public final val LEGENDARY_BACKGROUND: ResourceLocation
   }

   public enum class Type(frame: AdvancementType, toast: Boolean, announce: Boolean, hide: Boolean) {
      DEFAULT(AdvancementType.TASK, true, true, false),
      DEFAULT_NO_ANNOUNCE(AdvancementType.TASK, true, false, false),
      DEFAULT_CHALLENGE(AdvancementType.CHALLENGE, true, true, false),
      SILENT(AdvancementType.TASK, false, false, false),
      GOAL(AdvancementType.GOAL, true, true, false),
      SECRET(AdvancementType.TASK, true, true, true),
      SECRET_CHALLENGE(AdvancementType.CHALLENGE, true, true, true);

      public final val frame: AdvancementType
      public final val toast: Boolean
      public final val announce: Boolean
      public final val hide: Boolean

      init {
         this.frame = frame
         this.toast = toast
         this.announce = announce
         this.hide = hide
      }

      @JvmStatic
      fun getEntries(): EnumEntries<ModAdvancement.Type> {
         $ENTRIES
      }
   }
}
