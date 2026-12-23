package com.atsuishio.superbwarfare.datagen

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.advancement.criteria.OttoSprintTrigger
import com.atsuishio.superbwarfare.advancement.criteria.RPGMeleeExplosionTrigger
import com.atsuishio.superbwarfare.advancement.criteria.VehicleHurtTrigger
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModPerks
import com.atsuishio.superbwarfare.init.ModTags
import java.util.ArrayList
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage
import java.util.function.UnaryOperator
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.advancements.critereon.TagPredicate
import net.minecraft.advancements.critereon.DamagePredicate.Builder
import net.minecraft.advancements.critereon.MinMaxBounds.Doubles
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.data.CachedOutput
import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput
import net.minecraft.world.level.ItemLike
import net.neoforged.neoforge.common.data.ExistingFileHelper
import net.neoforged.neoforge.registries.DeferredHolder

@SourceDebugExtension(["SMAP\nModAdvancementProvider.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ModAdvancementProvider.kt\ncom/atsuishio/superbwarfare/datagen/ModAdvancementProvider\n+ 2 ArraysJVM.kt\nkotlin/collections/ArraysKt__ArraysJVMKt\n*L\n1#1,239:1\n37#2,2:240\n*S KotlinDebug\n*F\n+ 1 ModAdvancementProvider.kt\ncom/atsuishio/superbwarfare/datagen/ModAdvancementProvider\n*L\n233#1:240,2\n*E\n"])
public class ModAdvancementProvider(packOutput: PackOutput, registries: CompletableFuture<Provider>, existingFileHelper: ExistingFileHelper) : DataProvider {
   private final val packOutput: PackOutput
   private final val registries: CompletableFuture<Provider>
   private final val existingFileHelper: ExistingFileHelper
   public final val advancements: MutableList<ModAdvancement>

   init {
      this.packOutput = packOutput
      this.registries = registries
      this.existingFileHelper = existingFileHelper
      this.advancements = ArrayList<>()
   }

   public fun generate() {
      val mainRoot: ModAdvancement = this.advancement("root", { it: ModAdvancement.Builder ->
         val var10001: Any = ModItems.TASER.get()
         it.icon(var10001 as ItemLike).type(ModAdvancement.Type.SILENT).awardedForFree().rewardLootTable(Mod.Companion.loc("grant_manual"))
      })
      val bestFriend: ModAdvancement = this.advancement("best_friend", { it: ModAdvancement.Builder ->
         val var10001: Any = ModItems.CLAYMORE_MINE.get()
         it.icon(var10001 as ItemLike).whenIconCollected().type(ModAdvancement.Type.SECRET).parent(`$mainRoot`)
      })
      val banzai: ModAdvancement = this.advancement("banzai", { it: ModAdvancement.Builder ->
         val var10001: Any = ModItems.LUNGE_MINE.get()
         it.icon(var10001 as ItemLike).whenIconCollected().parent(`$mainRoot`)
      })
      val hammer: ModAdvancement = this.advancement("hammer", { it: ModAdvancement.Builder ->
         val var10001: Any = ModItems.HAMMER.get()
         it.icon(var10001 as ItemLike).whenItemCollected(ModTags.Items.HAMMER).parent(`$mainRoot`)
      })
      val physicsExcalibur: ModAdvancement = this.advancement("physics_excalibur", { it: ModAdvancement.Builder ->
         val var10001: Any = ModItems.CROWBAR.get()
         it.icon(var10001 as ItemLike).whenIconCollected().parent(`$mainRoot`)
      })
      val vehicleAssembling: ModAdvancement = this.advancement("vehicle_assembling", { it: ModAdvancement.Builder ->
         val var10001: Any = ModItems.VEHICLE_ASSEMBLING_TABLE.get()
         it.icon(var10001 as ItemLike).whenIconCollected().parent(`$physicsExcalibur`)
      })
      val cleanEnergy: ModAdvancement = this.advancement("clean_energy", { it: ModAdvancement.Builder ->
         val var10001: Any = ModItems.CHARGING_STATION.get()
         it.icon(var10001 as ItemLike).whenIconCollected().parent(`$physicsExcalibur`)
      })
      val superContainer: ModAdvancement = this.advancement("super_container", { it: ModAdvancement.Builder ->
         val var10001: Any = ModItems.CONTAINER.get()
         it.icon(var10001 as ItemLike).whenIconCollected().parent(`$vehicleAssembling`)
      })
      val blueprint: ModAdvancement = this.advancement("blueprint", { it: ModAdvancement.Builder ->
         val var10001: Any = ModItems.AK_47_BLUEPRINT.get()
         it.icon(var10001 as ItemLike).whenItemCollected(ModTags.Items.BLUEPRINT).parent(`$mainRoot`)
      })
      val virtualBlueprint: ModAdvancement = this.advancement("virtual_blueprint", { it: ModAdvancement.Builder ->
         val var10001: Any = ModItems.TRACHELIUM_BLUEPRINT.get()
         it.icon(var10001 as ItemLike).whenItemCollected(ModTags.Items.VIRTUAL_BLUEPRINT).parent(`$superbBlueprint`)
      })
      val cannonBlueprint: ModAdvancement = this.advancement("cannon_blueprint", { it: ModAdvancement.Builder ->
         val var10001: Any = ModItems.MK_42_BLUEPRINT.get()
         it.icon(var10001 as ItemLike).whenItemCollected(ModTags.Items.CANNON_BLUEPRINT).parent(`$blueprint`)
      })
      val blueprintResearching: ModAdvancement = this.advancement("blueprint_researching", { it: ModAdvancement.Builder ->
         val var10001: Any = ModItems.BLUEPRINT_RESEARCH_TABLE.get()
         it.icon(var10001 as ItemLike).whenIconCollected().parent(`$blueprint`)
      })
      val enclave: ModAdvancement = this.advancement("enclave", { it: ModAdvancement.Builder ->
         val var10001: Any = ModItems.REFORGING_TABLE.get()
         it.icon(var10001 as ItemLike).whenIconCollected().type(ModAdvancement.Type.GOAL).parent(`$ancientTechnology`)
      })
      val handsomeFrame: ModAdvancement = this.advancement("handsome_frame", { it: ModAdvancement.Builder ->
         val var10001: DeferredHolder = ModItems.INTELLIGENT_CHIP
         val var2: Any = var10001.get()
         it.icon(var2 as ItemLike).whenIconCollected().type(ModAdvancement.Type.GOAL).parent(`$enclave`)
      })
      val powerfulCooler: ModAdvancement = this.advancement("powerful_cooler", { it: ModAdvancement.Builder ->
         var var10001: Any = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.POWERFUL_COOLER)
         var10001 = (var10001 as DeferredHolder).get()
         it.icon(var10001 as ItemLike).whenIconCollected().parent(`$enclave`)
      })
      val boomstickMelee: ModAdvancement = this.advancement(
         "boomstick_melee",
         { it: ModAdvancement.Builder ->
            val var10001: Any = ModItems.RPG_ROCKET_TBG.get()
            it.icon(var10001 as ItemLike)
               .externalTrigger(RPGMeleeExplosionTrigger.TriggerInstance.Companion.get())
               .type(ModAdvancement.Type.SECRET_CHALLENGE)
               .parent(`$mainRoot`)
            }
      )
      val rushRushRun: ModAdvancement = this.advancement(
         "rush_rush_run",
         { it: ModAdvancement.Builder ->
            val var10001: Any = ModItems.ELECTRIC_BATON.get()
            it.icon(var10001 as ItemLike)
               .externalTrigger(OttoSprintTrigger.TriggerInstance.Companion.get())
               .type(ModAdvancement.Type.SECRET_CHALLENGE)
               .parent(`$mainRoot`)
            }
      )
      val criticalHit: ModAdvancement = this.advancement(
         "critical_hit",
         { it: ModAdvancement.Builder ->
            val var10001: Any = ModItems.NTW_20.get()
            val var10000: ModAdvancement.Builder = it.icon(var10001 as ItemLike)
            val var2: VehicleHurtTrigger.TriggerInstance.Companion = VehicleHurtTrigger.TriggerInstance.Companion
            val var10002: Builder = Builder.damageInstance()
               .type(
                  net.minecraft.advancements.critereon.DamageSourcePredicate.Builder.damageType().tag(TagPredicate.is(ModTags.DamageTypes.SBW_GUN_FIRE_DAMAGE))
               )
               .dealtDamage(Doubles.atLeast(514.0))
               var10000.externalTrigger(var2.vehicleHurt(var10002)).type(ModAdvancement.Type.SECRET_CHALLENGE).parent(`$deleteYourGun`)
         }
      )
      val eatCrust: ModAdvancement = this.advancement("eat_crust", { it: ModAdvancement.Builder ->
         val var10001: Any = ModItems.CRUST.get()
         it.icon(var10001 as ItemLike).whenIconConsumed().parent(`$mainRoot`)
      })
   }

   private fun advancement(id: String, b: UnaryOperator<com.atsuishio.superbwarfare.datagen.ModAdvancement.Builder>): ModAdvancement {
      val advancement: ModAdvancement = ModAdvancement(id, b)
      this.advancements.add(advancement)
      return advancement
   }

   public open fun run(output: CachedOutput): CompletableFuture<*> {
      this.generate()
      val var10000: CompletableFuture = this.registries.thenCompose({ p0: Any ->
         `$tmp0`(p0) as CompletionStage
      })
      return var10000
   }

   public open fun getName(): String {
      return "Superb Warfare Advancements"
   }
}
