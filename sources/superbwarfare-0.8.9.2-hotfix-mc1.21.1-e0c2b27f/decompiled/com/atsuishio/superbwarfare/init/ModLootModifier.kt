package com.atsuishio.superbwarfare.init

import com.mojang.datafixers.kinds.App
import com.mojang.datafixers.kinds.Applicative
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import javax.annotation.ParametersAreNonnullByDefault
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.lifecycle.FMLConstructModEvent
import net.neoforged.neoforge.common.loot.IGlobalLootModifier
import net.neoforged.neoforge.common.loot.LootModifier
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import net.neoforged.neoforge.registries.NeoForgeRegistries
import org.jetbrains.annotations.NotNull
import thedarkcolour.kotlinforforge.neoforge.KotlinModLoadingContext

@EventBusSubscriber(modid = "superbwarfare")
@SourceDebugExtension(["SMAP\nModLootModifier.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ModLootModifier.kt\ncom/atsuishio/superbwarfare/init/ModLootModifier\n+ 2 Forge.kt\nthedarkcolour/kotlinforforge/neoforge/forge/ForgeKt\n*L\n1#1,81:1\n24#2:82\n*S KotlinDebug\n*F\n+ 1 ModLootModifier.kt\ncom/atsuishio/superbwarfare/init/ModLootModifier\n*L\n37#1:82\n*E\n"])
public object ModLootModifier {
   @JvmStatic
   public final val LOOT_MODIFIERS: DeferredRegister<MapCodec<out IGlobalLootModifier>>

   @JvmField
   @NotNull
   public final val LOOT_MODIFIER: DeferredHolder<
      MapCodec<out IGlobalLootModifier>,
      MapCodec<com.atsuishio.superbwarfare.init.ModLootModifier.TargetModLootTableModifier>
   >

   @SubscribeEvent
   public fun register(event: FMLConstructModEvent) {
      event.enqueueWork({ 
         LOOT_MODIFIERS.register(KotlinModLoadingContext.Companion.get().getKEventBus())
      })
   }

   @JvmStatic
   fun {
      val var10000: DeferredRegister = DeferredRegister.create(NeoForgeRegistries.GLOBAL_LOOT_MODIFIER_SERIALIZERS, "superbwarfare")
      LOOT_MODIFIERS = var10000
      val var0: DeferredHolder = LOOT_MODIFIERS.register("superbwarfare_loot_modifier", { 
         ModLootModifier.TargetModLootTableModifier.Companion.CODEC
      })
      LOOT_MODIFIER = var0
   }

   public class TargetModLootTableModifier(vararg conditions: Any, lootTable: ResourceKey<LootTable>) : LootModifier(conditions) {
      private final val lootTable: ResourceKey<LootTable>

      init {
         this.lootTable = lootTable
      }

      @ParametersAreNonnullByDefault
      protected open fun doApply(generatedLoot: ObjectArrayList<ItemStack>, context: LootContext): ObjectArrayList<ItemStack> {
         if (context.getLevel().getGameRules().getBoolean(ModGameRules.INSTANCE.MOD_RULE_DO_GENERATE_LOOTS)) {
            context.getResolver().get(Registries.LOOT_TABLE, this.lootTable).ifPresent({ p0: Any ->
               `$tmp0`(p0)
            })
         }

         return generatedLoot
      }

      public open fun codec(): MapCodec<out IGlobalLootModifier> {
         val var10000: Any = ModLootModifier.LOOT_MODIFIER.get()
         return var10000 as MapCodec<out IGlobalLootModifier>
      }

      public fun table(): ResourceKey<LootTable> {
         return this.lootTable
      }

      @JvmStatic
      fun {
         val var10000: MapCodec = RecordCodecBuilder.mapCodec({ instance: Instance ->
            instance.group(LootModifier.LOOT_CONDITIONS_CODEC.fieldOf("conditions").forGetter({ it: ModLootModifier.TargetModLootTableModifier ->
               it.conditions
            }) as App, ResourceKey.codec(Registries.LOOT_TABLE).fieldOf("table").forGetter({ it: ModLootModifier.TargetModLootTableModifier ->
               it.table()
            }) as App).apply(instance as Applicative, { conditions: Array<LootItemCondition>, lootTable: ResourceKey ->
               ModLootModifier.TargetModLootTableModifier(conditions, lootTable)
            })
         })
         CODEC = var10000
      }

      public companion object {
         @JvmStatic
         public final val CODEC: MapCodec<com.atsuishio.superbwarfare.init.ModLootModifier.TargetModLootTableModifier>
      }
   }
}
