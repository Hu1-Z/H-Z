package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.perk.AmmoPerk
import com.atsuishio.superbwarfare.perk.EmptyPerk
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.ammo.APBullet
import com.atsuishio.superbwarfare.perk.ammo.BeastBullet
import com.atsuishio.superbwarfare.perk.ammo.BladeBullet
import com.atsuishio.superbwarfare.perk.ammo.CupidArrow
import com.atsuishio.superbwarfare.perk.ammo.HEBullet
import com.atsuishio.superbwarfare.perk.ammo.IncendiaryBullet
import com.atsuishio.superbwarfare.perk.ammo.JHPBullet
import com.atsuishio.superbwarfare.perk.ammo.LongerWire
import com.atsuishio.superbwarfare.perk.ammo.MicroMissile
import com.atsuishio.superbwarfare.perk.ammo.PhasePenetratingBullet
import com.atsuishio.superbwarfare.perk.ammo.PhosphorusFlameBullet
import com.atsuishio.superbwarfare.perk.ammo.RiotBullet
import com.atsuishio.superbwarfare.perk.ammo.SilverBullet
import com.atsuishio.superbwarfare.perk.damage.BattleOfWits
import com.atsuishio.superbwarfare.perk.damage.BrainStorm
import com.atsuishio.superbwarfare.perk.damage.Desperado
import com.atsuishio.superbwarfare.perk.damage.FairMeans
import com.atsuishio.superbwarfare.perk.damage.Firefly
import com.atsuishio.superbwarfare.perk.damage.GutshotStraight
import com.atsuishio.superbwarfare.perk.damage.HeadSeeker
import com.atsuishio.superbwarfare.perk.damage.HighImpactReserves
import com.atsuishio.superbwarfare.perk.damage.KillClip
import com.atsuishio.superbwarfare.perk.damage.KillingTally
import com.atsuishio.superbwarfare.perk.damage.MagnificentHowl
import com.atsuishio.superbwarfare.perk.damage.MonsterHunter
import com.atsuishio.superbwarfare.perk.damage.OneTwoPunch
import com.atsuishio.superbwarfare.perk.damage.VoltOverload
import com.atsuishio.superbwarfare.perk.damage.VorpalWeapon
import com.atsuishio.superbwarfare.perk.functional.BackpackLinkedMagazine
import com.atsuishio.superbwarfare.perk.functional.CastNoShadows
import com.atsuishio.superbwarfare.perk.functional.FieldDoctor
import com.atsuishio.superbwarfare.perk.functional.FourthTimesCharm
import com.atsuishio.superbwarfare.perk.functional.HealClip
import com.atsuishio.superbwarfare.perk.functional.PowerfulAttraction
import com.atsuishio.superbwarfare.perk.functional.PowerfulCooler
import com.atsuishio.superbwarfare.perk.functional.Regeneration
import com.atsuishio.superbwarfare.perk.functional.Subsistence
import com.atsuishio.superbwarfare.perk.functional.TurboCharger
import com.atsuishio.superbwarfare.perk.js.PerkDescriptor
import com.google.gson.JsonParser
import com.mojang.serialization.DynamicOps
import com.mojang.serialization.JsonOps
import java.io.BufferedReader
import java.io.Closeable
import java.nio.file.Files
import java.nio.file.Path
import java.util.LinkedHashMap
import java.util.LinkedHashSet
import java.util.stream.Stream
import kotlin.jdk7.AutoCloseableKt
import net.minecraft.core.Holder
import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.effect.MobEffects
import net.neoforged.bus.api.IEventBus
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.ModList
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import net.neoforged.neoforge.registries.NewRegistryEvent
import net.neoforged.neoforge.registries.RegistryBuilder
import org.jetbrains.annotations.NotNull

@EventBusSubscriber
public object ModPerks {
   @JvmField
   @NotNull
   public final val LOCATION: ResourceLocation = Mod.Companion.loc("perk")

   @JvmField
   @NotNull
   public final val PERK_KEY: ResourceKey<Registry<Perk>>

   @JvmField
   @NotNull
   public final val PERK_REGISTRY: Registry<Perk>

   @JvmField
   @NotNull
   public final val AMMO_PERKS: DeferredRegister<Perk>

   private final val registeredIds: MutableSet<String> = LinkedHashSet() as java.util.Set
   private final val autoRegistryObjects: MutableMap<String, DeferredHolder<Perk, Perk>> = LinkedHashMap() as java.util.Map

   public final lateinit var AP_BULLET: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var JHP_BULLET: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var HE_BULLET: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var SILVER_BULLET: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var POISONOUS_BULLET: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var BEAST_BULLET: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var LONGER_WIRE: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var INCENDIARY_BULLET: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var MICRO_MISSILE: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var CUPID_ARROW: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var RIOT_BULLET: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var PHASE_PENETRATING_BULLET: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var BLADE_BULLET: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var PHOSPHORUS_FLAME_BULLET: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var AQUA_BULLET: DeferredHolder<Perk, Perk>
      internal set

   @JvmField
   @NotNull
   public final val FUNC_PERKS: DeferredRegister<Perk>

   public final lateinit var HEAL_CLIP: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var FOURTH_TIMES_CHARM: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var SUBSISTENCE: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var FIELD_DOCTOR: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var REGENERATION: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var TURBO_CHARGER: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var POWERFUL_ATTRACTION: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var INTELLIGENT_CHIP: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var BACKPACK_LINKED_MAGAZINE: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var POWERFUL_COOLER: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var CAST_NO_SHADOWS: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var EAGER_EDGE: DeferredHolder<Perk, Perk>
      internal set

   @JvmField
   @NotNull
   public final val DAMAGE_PERKS: DeferredRegister<Perk>

   public final lateinit var KILL_CLIP: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var GUTSHOT_STRAIGHT: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var KILLING_TALLY: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var HEAD_SEEKER: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var MONSTER_HUNTER: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var VOLT_OVERLOAD: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var DESPERADO: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var VORPAL_WEAPON: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var MAGNIFICENT_HOWL: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var FIREFLY: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var FAIR_MEANS: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var HIGH_IMPACT_RESERVES: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var ONE_TWO_PUNCH: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var BRAIN_STORM: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var BATTLE_OF_WITS: DeferredHolder<Perk, Perk>
      internal set

   public final lateinit var TARGET_LOCK: DeferredHolder<Perk, Perk>
      internal set

   @SubscribeEvent
   public fun registry(event: NewRegistryEvent) {
      event.register(PERK_REGISTRY)
   }

   private fun registerAmmoPerk(id: String, perk: () -> Perk): DeferredHolder<Perk, Perk> {
      registeredIds.add(id)
      val var10000: DeferredHolder = AMMO_PERKS.register(id, { 
         `$tmp0`() as Perk
      })
      return var10000
   }

   private fun registerFuncPerk(id: String, perk: () -> Perk): DeferredHolder<Perk, Perk> {
      registeredIds.add(id)
      val var10000: DeferredHolder = FUNC_PERKS.register(id, { 
         `$tmp0`() as Perk
      })
      return var10000
   }

   private fun registerDamagePerk(id: String, perk: () -> Perk): DeferredHolder<Perk, Perk> {
      registeredIds.add(id)
      val var10000: DeferredHolder = DAMAGE_PERKS.register(id, { 
         `$tmp0`() as Perk
      })
      return var10000
   }

   public fun register(bus: IEventBus) {
      this.autoRegisterFromJsons()
      this.registerHardcoded()
      AMMO_PERKS.register(bus)
      FUNC_PERKS.register(bus)
      DAMAGE_PERKS.register(bus)
   }

   private fun autoRegisterFromJsons() {
      try {
         val var13: AutoCloseable = Files.list(ModList.get().getModFileById("superbwarfare").getFile().findResource(arrayOf("data/superbwarfare/sbw/perks")))
         var var4: java.lang.Throwable = null

         try {
            (var13 as Stream).filter({ p0: Any ->
               `$tmp0`(p0)
            }).forEach({ p0: Any ->
               `$tmp0`(p0)
            })
         } catch (var10: java.lang.Throwable) {
            var4 = var10
            throw var10
         } finally {
            AutoCloseableKt.closeFinally(var13, var4)
         }
      } catch (var12: Exception) {
         Mod.LOGGER.warn("Failed to auto-discover perk JSONs: {}", var12.toString())
      }
   }

   private fun parsePerkJson(path: Path): PerkDescriptor? {
      var var2: PerkDescriptor
      try {
         val var13: Closeable = Files.newBufferedReader(path)
         var e: java.lang.Throwable = null

         var var14: PerkDescriptor
         try {
            var14 = PerkDescriptor.Companion.CODEC
               .parse(JsonOps.INSTANCE as DynamicOps, JsonParser.parseReader(var13 as BufferedReader))
               .resultOrPartial({ error: java.lang.String ->
                  Mod.LOGGER.error("Failed to parse perk JSON '{}': {}", `$path`.getFileName(), error)
               })
               .orElse(null) as PerkDescriptor
         } catch (var10: java.lang.Throwable) {
            e = var10
            throw var10
         } finally {
            CloseableKt.closeFinally(var13, e)
         }

         var2 = var14
      } catch (var12: Exception) {
         Mod.LOGGER.error("Failed to load perk JSON: {}", path, var12)
         var2 = null
      }

      return var2
   }

   private fun registerHardcoded() {
      var var10001: DeferredHolder = autoRegistryObjects.get("ap_bullet")
      if (var10001 == null) {
         var10001 = this.registerAmmoPerk("ap_bullet", { 
            APBullet.INSTANCE as Perk
         })
      }

      this.AP_BULLET = var10001
      var10001 = autoRegistryObjects.get("jhp_bullet")
      if (var10001 == null) {
         var10001 = this.registerAmmoPerk("jhp_bullet", { 
            JHPBullet.INSTANCE as Perk
         })
      }

      this.JHP_BULLET = var10001
      var10001 = autoRegistryObjects.get("he_bullet")
      if (var10001 == null) {
         var10001 = this.registerAmmoPerk("he_bullet", { 
            HEBullet.INSTANCE as Perk
         })
      }

      this.HE_BULLET = var10001
      var10001 = autoRegistryObjects.get("silver_bullet")
      if (var10001 == null) {
         var10001 = this.registerAmmoPerk("silver_bullet", { 
            SilverBullet.INSTANCE as Perk
         })
      }

      this.SILVER_BULLET = var10001
      var10001 = autoRegistryObjects.get("poisonous_bullet")
      if (var10001 == null) {
         var10001 = this.registerAmmoPerk(
            "poisonous_bullet",
            { 
               val var10002: AmmoPerk.Builder = AmmoPerk.Builder("poisonous_bullet", Perk.Type.AMMO)
                  .bypassArmorRate(0.0)
                  .damageRate(1.0)
                  .speedRate(1.0)
                  .rgb(48, 131, 6)
                  val var10003: Holder = MobEffects.POISON
               AmmoPerk(var10002.mobEffect(var10003)) as Perk
            }
         )
      }

      this.POISONOUS_BULLET = var10001
      var10001 = autoRegistryObjects.get("beast_bullet")
      if (var10001 == null) {
         var10001 = this.registerAmmoPerk("beast_bullet", { 
            BeastBullet.INSTANCE as Perk
         })
      }

      this.BEAST_BULLET = var10001
      var10001 = autoRegistryObjects.get("longer_wire")
      if (var10001 == null) {
         var10001 = this.registerAmmoPerk("longer_wire", { 
            LongerWire.INSTANCE as Perk
         })
      }

      this.LONGER_WIRE = var10001
      var10001 = autoRegistryObjects.get("incendiary_bullet")
      if (var10001 == null) {
         var10001 = this.registerAmmoPerk("incendiary_bullet", { 
            IncendiaryBullet.INSTANCE as Perk
         })
      }

      this.INCENDIARY_BULLET = var10001
      var10001 = autoRegistryObjects.get("micro_missile")
      if (var10001 == null) {
         var10001 = this.registerAmmoPerk("micro_missile", { 
            MicroMissile.INSTANCE as Perk
         })
      }

      this.MICRO_MISSILE = var10001
      var10001 = autoRegistryObjects.get("cupid_arrow")
      if (var10001 == null) {
         var10001 = this.registerAmmoPerk("cupid_arrow", { 
            CupidArrow.INSTANCE as Perk
         })
      }

      this.CUPID_ARROW = var10001
      var10001 = autoRegistryObjects.get("riot_bullet")
      if (var10001 == null) {
         var10001 = this.registerAmmoPerk("riot_bullet", { 
            RiotBullet.INSTANCE as Perk
         })
      }

      this.RIOT_BULLET = var10001
      var10001 = autoRegistryObjects.get("phase_penetrating_bullet")
      if (var10001 == null) {
         var10001 = this.registerAmmoPerk("phase_penetrating_bullet", { 
            PhasePenetratingBullet.INSTANCE as Perk
         })
      }

      this.PHASE_PENETRATING_BULLET = var10001
      var10001 = autoRegistryObjects.get("blade_bullet")
      if (var10001 == null) {
         var10001 = this.registerAmmoPerk("blade_bullet", { 
            BladeBullet.INSTANCE as Perk
         })
      }

      this.BLADE_BULLET = var10001
      var10001 = autoRegistryObjects.get("phosphorus_flame_bullet")
      if (var10001 == null) {
         var10001 = this.registerAmmoPerk("phosphorus_flame_bullet", { 
            PhosphorusFlameBullet.INSTANCE as Perk
         })
      }

      this.PHOSPHORUS_FLAME_BULLET = var10001
      var10001 = autoRegistryObjects.get("aqua_bullet")
      if (var10001 == null) {
         var10001 = this.registerAmmoPerk("aqua_bullet", { 
            EmptyPerk("aqua_bullet", Perk.Type.AMMO) as Perk
         })
      }

      this.AQUA_BULLET = var10001
      var10001 = autoRegistryObjects.get("heal_clip")
      if (var10001 == null) {
         var10001 = this.registerFuncPerk("heal_clip", { 
            HealClip.INSTANCE as Perk
         })
      }

      this.HEAL_CLIP = var10001
      var10001 = autoRegistryObjects.get("fourth_times_charm")
      if (var10001 == null) {
         var10001 = this.registerFuncPerk("fourth_times_charm", { 
            FourthTimesCharm.INSTANCE as Perk
         })
      }

      this.FOURTH_TIMES_CHARM = var10001
      var10001 = autoRegistryObjects.get("subsistence")
      if (var10001 == null) {
         var10001 = this.registerFuncPerk("subsistence", { 
            Subsistence.INSTANCE as Perk
         })
      }

      this.SUBSISTENCE = var10001
      var10001 = autoRegistryObjects.get("field_doctor")
      if (var10001 == null) {
         var10001 = this.registerFuncPerk("field_doctor", { 
            FieldDoctor.INSTANCE as Perk
         })
      }

      this.FIELD_DOCTOR = var10001
      var10001 = autoRegistryObjects.get("regeneration")
      if (var10001 == null) {
         var10001 = this.registerFuncPerk("regeneration", { 
            Regeneration.INSTANCE as Perk
         })
      }

      this.REGENERATION = var10001
      var10001 = autoRegistryObjects.get("turbo_charger")
      if (var10001 == null) {
         var10001 = this.registerFuncPerk("turbo_charger", { 
            TurboCharger.INSTANCE as Perk
         })
      }

      this.TURBO_CHARGER = var10001
      var10001 = autoRegistryObjects.get("powerful_attraction")
      if (var10001 == null) {
         var10001 = this.registerFuncPerk("powerful_attraction", { 
            PowerfulAttraction.INSTANCE as Perk
         })
      }

      this.POWERFUL_ATTRACTION = var10001
      var10001 = autoRegistryObjects.get("intelligent_chip")
      if (var10001 == null) {
         var10001 = this.registerFuncPerk("intelligent_chip", { 
            Perk("intelligent_chip", Perk.Type.FUNCTIONAL)
         })
      }

      this.INTELLIGENT_CHIP = var10001
      var10001 = autoRegistryObjects.get("backpack_linked_magazine")
      if (var10001 == null) {
         var10001 = this.registerFuncPerk("backpack_linked_magazine", { 
            BackpackLinkedMagazine.INSTANCE as Perk
         })
      }

      this.BACKPACK_LINKED_MAGAZINE = var10001
      var10001 = autoRegistryObjects.get("powerful_cooler")
      if (var10001 == null) {
         var10001 = this.registerFuncPerk("powerful_cooler", { 
            PowerfulCooler.INSTANCE as Perk
         })
      }

      this.POWERFUL_COOLER = var10001
      var10001 = autoRegistryObjects.get("cast_no_shadows")
      if (var10001 == null) {
         var10001 = this.registerFuncPerk("cast_no_shadows", { 
            CastNoShadows.INSTANCE as Perk
         })
      }

      this.CAST_NO_SHADOWS = var10001
      var10001 = autoRegistryObjects.get("eager_edge")
      if (var10001 == null) {
         var10001 = this.registerFuncPerk("eager_edge", { 
            EmptyPerk("eager_edge", Perk.Type.FUNCTIONAL) as Perk
         })
      }

      this.EAGER_EDGE = var10001
      var10001 = autoRegistryObjects.get("kill_clip")
      if (var10001 == null) {
         var10001 = this.registerDamagePerk("kill_clip", { 
            KillClip.INSTANCE as Perk
         })
      }

      this.KILL_CLIP = var10001
      var10001 = autoRegistryObjects.get("gutshot_straight")
      if (var10001 == null) {
         var10001 = this.registerDamagePerk("gutshot_straight", { 
            GutshotStraight.INSTANCE as Perk
         })
      }

      this.GUTSHOT_STRAIGHT = var10001
      var10001 = autoRegistryObjects.get("killing_tally")
      if (var10001 == null) {
         var10001 = this.registerDamagePerk("killing_tally", { 
            KillingTally.INSTANCE as Perk
         })
      }

      this.KILLING_TALLY = var10001
      var10001 = autoRegistryObjects.get("head_seeker")
      if (var10001 == null) {
         var10001 = this.registerDamagePerk("head_seeker", { 
            HeadSeeker.INSTANCE as Perk
         })
      }

      this.HEAD_SEEKER = var10001
      var10001 = autoRegistryObjects.get("monster_hunter")
      if (var10001 == null) {
         var10001 = this.registerDamagePerk("monster_hunter", { 
            MonsterHunter.INSTANCE as Perk
         })
      }

      this.MONSTER_HUNTER = var10001
      var10001 = autoRegistryObjects.get("volt_overload")
      if (var10001 == null) {
         var10001 = this.registerDamagePerk("volt_overload", { 
            VoltOverload.INSTANCE as Perk
         })
      }

      this.VOLT_OVERLOAD = var10001
      var10001 = autoRegistryObjects.get("desperado")
      if (var10001 == null) {
         var10001 = this.registerDamagePerk("desperado", { 
            Desperado.INSTANCE as Perk
         })
      }

      this.DESPERADO = var10001
      var10001 = autoRegistryObjects.get("vorpal_weapon")
      if (var10001 == null) {
         var10001 = this.registerDamagePerk("vorpal_weapon", { 
            VorpalWeapon.INSTANCE as Perk
         })
      }

      this.VORPAL_WEAPON = var10001
      var10001 = autoRegistryObjects.get("magnificent_howl")
      if (var10001 == null) {
         var10001 = this.registerDamagePerk("magnificent_howl", { 
            MagnificentHowl.INSTANCE as Perk
         })
      }

      this.MAGNIFICENT_HOWL = var10001
      var10001 = autoRegistryObjects.get("firefly")
      if (var10001 == null) {
         var10001 = this.registerDamagePerk("firefly", { 
            Firefly.INSTANCE as Perk
         })
      }

      this.FIREFLY = var10001
      var10001 = autoRegistryObjects.get("fair_means")
      if (var10001 == null) {
         var10001 = this.registerDamagePerk("fair_means", { 
            FairMeans.INSTANCE as Perk
         })
      }

      this.FAIR_MEANS = var10001
      var10001 = autoRegistryObjects.get("high_impact_reserves")
      if (var10001 == null) {
         var10001 = this.registerDamagePerk("high_impact_reserves", { 
            HighImpactReserves.INSTANCE as Perk
         })
      }

      this.HIGH_IMPACT_RESERVES = var10001
      var10001 = autoRegistryObjects.get("one_two_punch")
      if (var10001 == null) {
         var10001 = this.registerDamagePerk("one_two_punch", { 
            OneTwoPunch.INSTANCE as Perk
         })
      }

      this.ONE_TWO_PUNCH = var10001
      var10001 = autoRegistryObjects.get("brain_storm")
      if (var10001 == null) {
         var10001 = this.registerDamagePerk("brain_storm", { 
            BrainStorm.INSTANCE as Perk
         })
      }

      this.BRAIN_STORM = var10001
      var10001 = autoRegistryObjects.get("battle_of_wits")
      if (var10001 == null) {
         var10001 = this.registerDamagePerk("battle_of_wits", { 
            BattleOfWits.INSTANCE as Perk
         })
      }

      this.BATTLE_OF_WITS = var10001
      var10001 = autoRegistryObjects.get("target_lock")
      if (var10001 == null) {
         var10001 = this.registerDamagePerk("target_lock", { 
            EmptyPerk("target_lock", Perk.Type.DAMAGE) as Perk
         })
      }

      this.TARGET_LOCK = var10001
   }

   @JvmStatic
   fun {
      val var10000: ResourceKey = ResourceKey.createRegistryKey(LOCATION)
      PERK_KEY = var10000
      val var0: Registry = RegistryBuilder(ResourceKey.createRegistryKey(LOCATION)).sync(true).defaultKey(Mod.Companion.loc("ap_bullet")).create()
      PERK_REGISTRY = var0
      val var1: DeferredRegister = DeferredRegister.create(LOCATION, "superbwarfare")
      AMMO_PERKS = var1
      val var2: DeferredRegister = DeferredRegister.create(LOCATION, "superbwarfare")
      FUNC_PERKS = var2
      val var3: DeferredRegister = DeferredRegister.create(LOCATION, "superbwarfare")
      DAMAGE_PERKS = var3
   }
}
