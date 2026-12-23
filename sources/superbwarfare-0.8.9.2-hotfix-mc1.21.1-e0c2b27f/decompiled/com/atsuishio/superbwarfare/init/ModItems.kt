package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.data.gun.Ammo
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity
import com.atsuishio.superbwarfare.item.CustomDamageProperty
import com.atsuishio.superbwarfare.item.DispenserLaunchable
import com.atsuishio.superbwarfare.item.HandGrenade
import com.atsuishio.superbwarfare.item.LungeMine
import com.atsuishio.superbwarfare.item.RgoGrenade
import com.atsuishio.superbwarfare.item.ammo.AmmoBoxItem
import com.atsuishio.superbwarfare.item.ammo.AmmoSupplierItem
import com.atsuishio.superbwarfare.item.ammo.CreativeAmmoBoxItem
import com.atsuishio.superbwarfare.item.ammo.HandgunAmmoBoxItem
import com.atsuishio.superbwarfare.item.ammo.RifleAmmoBoxItem
import com.atsuishio.superbwarfare.item.ammo.ShotgunAmmoBoxItem
import com.atsuishio.superbwarfare.item.ammo.SniperAmmoBoxItem
import com.atsuishio.superbwarfare.item.armor.GeHelmetM35Item
import com.atsuishio.superbwarfare.item.armor.HandsomeGogglesItem
import com.atsuishio.superbwarfare.item.armor.RuChest6b43Item
import com.atsuishio.superbwarfare.item.armor.RuHelmet6b47Item
import com.atsuishio.superbwarfare.item.armor.UsChestIotvItem
import com.atsuishio.superbwarfare.item.armor.UsHelmetPasgtItem
import com.atsuishio.superbwarfare.item.blockitem.BlueprintResearchTableBlockItem
import com.atsuishio.superbwarfare.item.blockitem.ChargingStationBlockItem
import com.atsuishio.superbwarfare.item.blockitem.CreativeChargingStationBlockItem
import com.atsuishio.superbwarfare.item.blockitem.VehicleAssemblingTableBlockItem
import com.atsuishio.superbwarfare.item.container.ContainerBlockItem
import com.atsuishio.superbwarfare.item.container.LuckyContainerBlockItem
import com.atsuishio.superbwarfare.item.container.SmallContainerBlockItem
import com.atsuishio.superbwarfare.item.curio.DogTagItem
import com.atsuishio.superbwarfare.item.curio.IffItem
import com.atsuishio.superbwarfare.item.curio.ParachuteItem
import com.atsuishio.superbwarfare.item.curio.TacticalTerminalItem
import com.atsuishio.superbwarfare.item.curio.ThermalImagingGogglesItem
import com.atsuishio.superbwarfare.item.food.CrustItem
import com.atsuishio.superbwarfare.item.gun.EmptyGunItem
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.item.gun.handgun.Glock17Item
import com.atsuishio.superbwarfare.item.gun.handgun.Glock18Item
import com.atsuishio.superbwarfare.item.gun.handgun.M1911Item
import com.atsuishio.superbwarfare.item.gun.handgun.Mp443Item
import com.atsuishio.superbwarfare.item.gun.handgun.TracheliumItem
import com.atsuishio.superbwarfare.item.gun.launcher.IglaItem
import com.atsuishio.superbwarfare.item.gun.launcher.JavelinItem
import com.atsuishio.superbwarfare.item.gun.launcher.M79Item
import com.atsuishio.superbwarfare.item.gun.launcher.RpgItem
import com.atsuishio.superbwarfare.item.gun.launcher.SecondaryCataclysmItem
import com.atsuishio.superbwarfare.item.gun.launcher.SuperStarShooterItem
import com.atsuishio.superbwarfare.item.gun.machinegun.DevotionItem
import com.atsuishio.superbwarfare.item.gun.machinegun.M2HBItem
import com.atsuishio.superbwarfare.item.gun.machinegun.M60Item
import com.atsuishio.superbwarfare.item.gun.machinegun.MinigunItem
import com.atsuishio.superbwarfare.item.gun.machinegun.RpkItem
import com.atsuishio.superbwarfare.item.gun.rifle.AK12Item
import com.atsuishio.superbwarfare.item.gun.rifle.AK47Item
import com.atsuishio.superbwarfare.item.gun.rifle.Hk416Item
import com.atsuishio.superbwarfare.item.gun.rifle.InsidiousItem
import com.atsuishio.superbwarfare.item.gun.rifle.M4Item
import com.atsuishio.superbwarfare.item.gun.rifle.MarlinItem
import com.atsuishio.superbwarfare.item.gun.rifle.Mk14Item
import com.atsuishio.superbwarfare.item.gun.rifle.Qbz191Item
import com.atsuishio.superbwarfare.item.gun.rifle.Qbz95Item
import com.atsuishio.superbwarfare.item.gun.rifle.SksItem
import com.atsuishio.superbwarfare.item.gun.shotgun.Aa12Item
import com.atsuishio.superbwarfare.item.gun.shotgun.HomemadeShotgunItem
import com.atsuishio.superbwarfare.item.gun.shotgun.M870Item
import com.atsuishio.superbwarfare.item.gun.smg.Mp5Item
import com.atsuishio.superbwarfare.item.gun.smg.VectorItem
import com.atsuishio.superbwarfare.item.gun.sniper.AwmItem
import com.atsuishio.superbwarfare.item.gun.sniper.HuntingRifleItem
import com.atsuishio.superbwarfare.item.gun.sniper.K98Item
import com.atsuishio.superbwarfare.item.gun.sniper.M98bItem
import com.atsuishio.superbwarfare.item.gun.sniper.MosinNagantItem
import com.atsuishio.superbwarfare.item.gun.sniper.Ntw20Item
import com.atsuishio.superbwarfare.item.gun.sniper.Ql1031Item
import com.atsuishio.superbwarfare.item.gun.sniper.SentinelItem
import com.atsuishio.superbwarfare.item.gun.sniper.SvdItem
import com.atsuishio.superbwarfare.item.gun.special.BocekItem
import com.atsuishio.superbwarfare.item.gun.special.RepairToolItem
import com.atsuishio.superbwarfare.item.gun.special.TaserItem
import com.atsuishio.superbwarfare.item.gun.vehicle.VehicleGunItem
import com.atsuishio.superbwarfare.item.material.BatteryItem
import com.atsuishio.superbwarfare.item.material.BlueprintItem
import com.atsuishio.superbwarfare.item.material.MaterialPackItem
import com.atsuishio.superbwarfare.item.material.ShortcutPackItem
import com.atsuishio.superbwarfare.item.material.VehicleResetKitItem
import com.atsuishio.superbwarfare.item.misc.ArmorPlateItem
import com.atsuishio.superbwarfare.item.misc.ArtilleryIndicatorItem
import com.atsuishio.superbwarfare.item.misc.CatapultShuttleItem
import com.atsuishio.superbwarfare.item.misc.CreativeVehicleKeyItem
import com.atsuishio.superbwarfare.item.misc.DPSGeneratorDeployerItem
import com.atsuishio.superbwarfare.item.misc.DefuserItem
import com.atsuishio.superbwarfare.item.misc.DetonatorItem
import com.atsuishio.superbwarfare.item.misc.DroneItem
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem
import com.atsuishio.superbwarfare.item.misc.MedicalKitItem
import com.atsuishio.superbwarfare.item.misc.MonitorItem
import com.atsuishio.superbwarfare.item.misc.MortarDeployerItem
import com.atsuishio.superbwarfare.item.misc.PerkItem
import com.atsuishio.superbwarfare.item.misc.SkinSprayItem
import com.atsuishio.superbwarfare.item.misc.TargetDeployerItem
import com.atsuishio.superbwarfare.item.misc.TowBarItem
import com.atsuishio.superbwarfare.item.misc.TowlineItem
import com.atsuishio.superbwarfare.item.misc.TranscriptItem
import com.atsuishio.superbwarfare.item.misc.VehicleDamageAnalyzerItem
import com.atsuishio.superbwarfare.item.misc.VehicleKeyItem
import com.atsuishio.superbwarfare.item.projectile.Blu43MineItem
import com.atsuishio.superbwarfare.item.projectile.C4BombItem
import com.atsuishio.superbwarfare.item.projectile.ClaymoreMineItem
import com.atsuishio.superbwarfare.item.projectile.EDDItem
import com.atsuishio.superbwarfare.item.projectile.M18SmokeGrenadeItem
import com.atsuishio.superbwarfare.item.projectile.MediumRocketItem
import com.atsuishio.superbwarfare.item.projectile.MortarShellItem
import com.atsuishio.superbwarfare.item.projectile.PotionMortarShellItem
import com.atsuishio.superbwarfare.item.projectile.Ptkm1rItem
import com.atsuishio.superbwarfare.item.projectile.RpgRocketStandardItem
import com.atsuishio.superbwarfare.item.projectile.RpgRocketTBGItem
import com.atsuishio.superbwarfare.item.projectile.SmokeMortarShellItem
import com.atsuishio.superbwarfare.item.projectile.Tm62Item
import com.atsuishio.superbwarfare.item.weapon.BeastItem
import com.atsuishio.superbwarfare.item.weapon.CrowbarItem
import com.atsuishio.superbwarfare.item.weapon.ElectricBatonItem
import com.atsuishio.superbwarfare.item.weapon.HammerItem
import com.atsuishio.superbwarfare.item.weapon.MilitaryShovelItem
import com.atsuishio.superbwarfare.item.weapon.NetheriteHammerItem
import com.atsuishio.superbwarfare.item.weapon.SteelPipeItem
import com.atsuishio.superbwarfare.item.weapon.TBatonItem
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.tiers.ModItemTier
import java.util.ArrayList
import java.util.LinkedHashMap
import java.util.function.Supplier
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.AxeItem
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.HoeItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.PickaxeItem
import net.minecraft.world.item.ProjectileItem
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.ShovelItem
import net.minecraft.world.item.SwordItem
import net.minecraft.world.item.Tier
import net.minecraft.world.item.Tiers
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.DispenserBlock
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.common.DeferredSpawnEggItem
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import org.jetbrains.annotations.NotNull
import org.jetbrains.annotations.Nullable

@SourceDebugExtension(["SMAP\nModItems.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ModItems.kt\ncom/atsuishio/superbwarfare/init/ModItems\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,555:1\n1869#2,2:556\n1869#2,2:558\n1869#2,2:560\n*S KotlinDebug\n*F\n+ 1 ModItems.kt\ncom/atsuishio/superbwarfare/init/ModItems\n*L\n512#1:556,2\n513#1:558,2\n514#1:560,2\n*E\n"])
public object ModItems {
   public final val LEGENDARY: Rarity by LazyKt.lazy({ 
      ModRarities.LEGENDARY
   })
      public final get() {
         return LEGENDARY$delegate.getValue() as Rarity
      }


   public final val SUPERB: Rarity by LazyKt.lazy({ 
      ModRarities.SUPERB
   })
      public final get() {
         return SUPERB$delegate.getValue() as Rarity
      }


   public final val VIRTUAL: Rarity by LazyKt.lazy({ 
      ModRarities.VIRTUAL
   })
      public final get() {
         return VIRTUAL$delegate.getValue() as Rarity
      }


   @JvmField
   @NotNull
   public final val GUNS: DeferredRegister<Item>

   @JvmField
   @NotNull
   public final val REPAIR_TOOL: DeferredHolder<Item, RepairToolItem> = INSTANCE.registerGun("repair_tool", { 
      RepairToolItem()
   })

   @JvmField
   @NotNull
   public final val TASER: DeferredHolder<Item, TaserItem> = INSTANCE.registerGun("taser", { 
      TaserItem()
   })

   @JvmField
   @NotNull
   public final val GLOCK_17: DeferredHolder<Item, Glock17Item> = INSTANCE.registerGun("glock_17", { 
      Glock17Item()
   })

   @JvmField
   @NotNull
   public final val GLOCK_18: DeferredHolder<Item, Glock18Item> = INSTANCE.registerGun("glock_18", { 
      Glock18Item()
   })

   @JvmField
   @NotNull
   public final val MP_443: DeferredHolder<Item, Mp443Item> = INSTANCE.registerGun("mp_443", { 
      Mp443Item()
   })

   @JvmField
   @NotNull
   public final val M_1911: DeferredHolder<Item, M1911Item> = INSTANCE.registerGun("m_1911", { 
      M1911Item()
   })

   @JvmField
   @NotNull
   public final val HOMEMADE_SHOTGUN: DeferredHolder<Item, HomemadeShotgunItem> = INSTANCE.registerGun("homemade_shotgun", { 
      HomemadeShotgunItem()
   })

   @JvmField
   @NotNull
   public final val TRACHELIUM: DeferredHolder<Item, TracheliumItem> = INSTANCE.registerGun("trachelium", { 
      TracheliumItem()
   })

   @JvmField
   @NotNull
   public final val MP_5: DeferredHolder<Item, Mp5Item> = INSTANCE.registerGun("mp_5", { 
      Mp5Item()
   })

   @JvmField
   @NotNull
   public final val VECTOR: DeferredHolder<Item, VectorItem> = INSTANCE.registerGun("vector", { 
      VectorItem()
   })

   @JvmField
   @NotNull
   public final val AK_47: DeferredHolder<Item, AK47Item> = INSTANCE.registerGun("ak_47", { 
      AK47Item()
   })

   @JvmField
   @NotNull
   public final val AK_12: DeferredHolder<Item, AK12Item> = INSTANCE.registerGun("ak_12", { 
      AK12Item()
   })

   @JvmField
   @NotNull
   public final val SKS: DeferredHolder<Item, SksItem> = INSTANCE.registerGun("sks", { 
      SksItem()
   })

   @JvmField
   @NotNull
   public final val M_4: DeferredHolder<Item, M4Item> = INSTANCE.registerGun("m_4", { 
      M4Item()
   })

   @JvmField
   @NotNull
   public final val HK_416: DeferredHolder<Item, Hk416Item> = INSTANCE.registerGun("hk_416", { 
      Hk416Item()
   })

   @JvmField
   @NotNull
   public final val QBZ_95: DeferredHolder<Item, Qbz95Item> = INSTANCE.registerGun("qbz_95", { 
      Qbz95Item()
   })

   @JvmField
   @NotNull
   public final val QBZ_191: DeferredHolder<Item, Qbz191Item> = INSTANCE.registerGun("qbz_191", { 
      Qbz191Item()
   })

   @JvmField
   @NotNull
   public final val INSIDIOUS: DeferredHolder<Item, InsidiousItem> = INSTANCE.registerGun("insidious", { 
      InsidiousItem()
   })

   @JvmField
   @NotNull
   public final val MK_14: DeferredHolder<Item, Mk14Item> = INSTANCE.registerGun("mk_14", { 
      Mk14Item()
   })

   @JvmField
   @NotNull
   public final val QL_1031: DeferredHolder<Item, Ql1031Item> = INSTANCE.registerGun("ql_1031", { 
      Ql1031Item()
   })

   @JvmField
   @NotNull
   public final val MARLIN: DeferredHolder<Item, MarlinItem> = INSTANCE.registerGun("marlin", { 
      MarlinItem()
   })

   @JvmField
   @NotNull
   public final val K_98: DeferredHolder<Item, K98Item> = INSTANCE.registerGun("k_98", { 
      K98Item()
   })

   @JvmField
   @NotNull
   public final val MOSIN_NAGANT: DeferredHolder<Item, MosinNagantItem> = INSTANCE.registerGun("mosin_nagant", { 
      MosinNagantItem()
   })

   @JvmField
   @NotNull
   public final val SVD: DeferredHolder<Item, SvdItem> = INSTANCE.registerGun("svd", { 
      SvdItem()
   })

   @JvmField
   @NotNull
   public final val AWM: DeferredHolder<Item, AwmItem> = INSTANCE.registerGun("awm", { 
      AwmItem()
   })

   @JvmField
   @NotNull
   public final val M_98B: DeferredHolder<Item, M98bItem> = INSTANCE.registerGun("m_98b", { 
      M98bItem()
   })

   @JvmField
   @NotNull
   public final val SENTINEL: DeferredHolder<Item, SentinelItem> = INSTANCE.registerGun("sentinel", { 
      SentinelItem()
   })

   @JvmField
   @NotNull
   public final val HUNTING_RIFLE: DeferredHolder<Item, HuntingRifleItem> = INSTANCE.registerGun("hunting_rifle", { 
      HuntingRifleItem()
   })

   @JvmField
   @NotNull
   public final val NTW_20: DeferredHolder<Item, Ntw20Item> = INSTANCE.registerGun("ntw_20", { 
      Ntw20Item()
   })

   @JvmField
   @NotNull
   public final val M_870: DeferredHolder<Item, M870Item> = INSTANCE.registerGun("m_870", { 
      M870Item()
   })

   @JvmField
   @NotNull
   public final val AA_12: DeferredHolder<Item, Aa12Item> = INSTANCE.registerGun("aa_12", { 
      Aa12Item()
   })

   @JvmField
   @NotNull
   public final val DEVOTION: DeferredHolder<Item, DevotionItem> = INSTANCE.registerGun("devotion", { 
      DevotionItem()
   })

   @JvmField
   @NotNull
   public final val RPK: DeferredHolder<Item, RpkItem> = INSTANCE.registerGun("rpk", { 
      RpkItem()
   })

   @JvmField
   @NotNull
   public final val M_60: DeferredHolder<Item, M60Item> = INSTANCE.registerGun("m_60", { 
      M60Item()
   })

   @JvmField
   @NotNull
   public final val M_2_HB: DeferredHolder<Item, M2HBItem> = INSTANCE.registerGun("m_2_hb", { 
      M2HBItem()
   })

   @JvmField
   @NotNull
   public final val MINIGUN: DeferredHolder<Item, MinigunItem> = INSTANCE.registerGun("minigun", { 
      MinigunItem()
   })

   @JvmField
   @NotNull
   public final val M_79: DeferredHolder<Item, M79Item> = INSTANCE.registerGun("m_79", { 
      M79Item()
   })

   @JvmField
   @NotNull
   public final val SECONDARY_CATACLYSM: DeferredHolder<Item, SecondaryCataclysmItem> = INSTANCE.registerGun("secondary_cataclysm", { 
      SecondaryCataclysmItem()
   })

   @JvmField
   @NotNull
   public final val RPG: DeferredHolder<Item, RpgItem> = INSTANCE.registerGun("rpg", { 
      RpgItem()
   })

   @JvmField
   @NotNull
   public final val JAVELIN: DeferredHolder<Item, JavelinItem> = INSTANCE.registerGun("javelin", { 
      JavelinItem()
   })

   @JvmField
   @NotNull
   public final val IGLA_9K38: DeferredHolder<Item, IglaItem> = INSTANCE.registerGun("igla_9k38", { 
      IglaItem()
   })

   @JvmField
   @NotNull
   public final val BOCEK: DeferredHolder<Item, BocekItem> = INSTANCE.registerGun("bocek", { 
      BocekItem()
   })

   @JvmField
   @NotNull
   public final val SUPER_STAR_SHOOTER: DeferredHolder<Item, SuperStarShooterItem> = INSTANCE.registerGun("super_star_shooter", { 
      SuperStarShooterItem()
   })

   @JvmField
   @NotNull
   public final val VEHICLE_GUN: DeferredHolder<Item, VehicleGunItem> = INSTANCE.registerGun("vehicle_gun", { 
      VehicleGunItem()
   })

   @JvmField
   @NotNull
   public final val EMPTY_GUN: DeferredHolder<Item, EmptyGunItem> = INSTANCE.registerGun("empty_gun", { 
      EmptyGunItem()
   })

   @JvmField
   @NotNull
   public final val AMMO: DeferredRegister<Item>

   @JvmField
   @NotNull
   public final val HANDGUN_AMMO: DeferredHolder<Item, AmmoSupplierItem> = INSTANCE.registerAmmo("handgun_ammo", { 
      AmmoSupplierItem(Ammo.HANDGUN, 1, Properties())
   })

   @JvmField
   @NotNull
   public final val RIFLE_AMMO: DeferredHolder<Item, AmmoSupplierItem> = INSTANCE.registerAmmo("rifle_ammo", { 
      AmmoSupplierItem(Ammo.RIFLE, 1, Properties())
   })

   @JvmField
   @NotNull
   public final val SNIPER_AMMO: DeferredHolder<Item, AmmoSupplierItem> = INSTANCE.registerAmmo("sniper_ammo", { 
      AmmoSupplierItem(Ammo.SNIPER, 1, Properties())
   })

   @JvmField
   @NotNull
   public final val SHOTGUN_AMMO: DeferredHolder<Item, AmmoSupplierItem> = INSTANCE.registerAmmo("shotgun_ammo", { 
      AmmoSupplierItem(Ammo.SHOTGUN, 1, Properties())
   })

   @JvmField
   @NotNull
   public final val HEAVY_AMMO: DeferredHolder<Item, AmmoSupplierItem> = INSTANCE.registerAmmo("heavy_ammo", { 
      AmmoSupplierItem(Ammo.HEAVY, 1, Properties())
   })

   @JvmField
   @NotNull
   public final val HANDGUN_AMMO_BOX: DeferredHolder<Item, HandgunAmmoBoxItem> = INSTANCE.registerAmmo("handgun_ammo_box", { 
      HandgunAmmoBoxItem()
   })

   @JvmField
   @NotNull
   public final val RIFLE_AMMO_BOX: DeferredHolder<Item, RifleAmmoBoxItem> = INSTANCE.registerAmmo("rifle_ammo_box", { 
      RifleAmmoBoxItem()
   })

   @JvmField
   @NotNull
   public final val SNIPER_AMMO_BOX: DeferredHolder<Item, SniperAmmoBoxItem> = INSTANCE.registerAmmo("sniper_ammo_box", { 
      SniperAmmoBoxItem()
   })

   @JvmField
   @NotNull
   public final val SHOTGUN_AMMO_BOX: DeferredHolder<Item, ShotgunAmmoBoxItem> = INSTANCE.registerAmmo("shotgun_ammo_box", { 
      ShotgunAmmoBoxItem()
   })

   @JvmField
   @NotNull
   public final val CREATIVE_AMMO_BOX: DeferredHolder<Item, CreativeAmmoBoxItem> = INSTANCE.registerAmmo("creative_ammo_box", { 
      CreativeAmmoBoxItem()
   })

   @JvmField
   @NotNull
   public final val AMMO_BOX: DeferredHolder<Item, AmmoBoxItem> = INSTANCE.registerAmmo("ammo_box", { 
      AmmoBoxItem()
   })

   @JvmField
   @NotNull
   public final val TASER_ELECTRODE: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("taser_electrode")

   @JvmField
   @NotNull
   public final val GRENADE_40MM: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("grenade_40mm")

   @JvmField
   @NotNull
   public final val FLYING_FLARE_AMMO: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("flying_flare_ammo")

   @JvmField
   @NotNull
   public final val VEHICLE_SMOKE_AMMO: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("vehicle_smoke_ammo")

   @JvmField
   @NotNull
   public final val MORTAR_SHELL: DeferredHolder<Item, MortarShellItem> = INSTANCE.registerAmmo("mortar_shell", { 
      MortarShellItem()
   })

   @JvmField
   @NotNull
   public final val MORTAR_SHELL_WP: DeferredHolder<Item, MortarShellItem> = INSTANCE.registerAmmo("mortar_shell_wp", { 
      MortarShellItem()
   })

   @JvmField
   @NotNull
   public final val MORTAR_SHELL_SMOKE: DeferredHolder<Item, SmokeMortarShellItem> = INSTANCE.registerAmmo("mortar_shell_smoke", { 
      SmokeMortarShellItem()
   })

   @JvmField
   @NotNull
   public final val POTION_MORTAR_SHELL: DeferredHolder<Item, PotionMortarShellItem> = INSTANCE.registerAmmo("potion_mortar_shell", { 
      PotionMortarShellItem()
   })

   @JvmField
   @NotNull
   public final val RPG_ROCKET_STANDARD: DeferredHolder<Item, RpgRocketStandardItem> = INSTANCE.registerAmmo("rpg_rocket_standard", { 
      RpgRocketStandardItem()
   })

   @JvmField
   @NotNull
   public final val RPG_ROCKET_TBG: DeferredHolder<Item, RpgRocketTBGItem> = INSTANCE.registerAmmo("rpg_rocket_tbg", { 
      RpgRocketTBGItem()
   })

   @JvmField
   @NotNull
   public final val JAVELIN_MISSILE: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("javelin_missile", { 
      Item(Properties().stacksTo(4))
   })

   @JvmField
   @NotNull
   public final val LUNGE_MINE: DeferredHolder<Item, LungeMine> = INSTANCE.registerAmmo("lunge_mine", { 
      LungeMine()
   })

   @JvmField
   @NotNull
   public final val SMALL_SHELL_AP: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("small_shell_ap")

   @JvmField
   @NotNull
   public final val SMALL_SHELL_HE: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("small_shell_he")

   @JvmField
   @NotNull
   public final val SMALL_SHELL_GS: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("small_shell_gs")

   @JvmField
   @NotNull
   public final val SMALL_SHELL_AA: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("small_shell_aa")

   @JvmField
   @NotNull
   public final val MEDIUM_SHELL_AP: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("medium_shell_ap")

   @JvmField
   @NotNull
   public final val MEDIUM_SHELL_HE: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("medium_shell_he")

   @JvmField
   @NotNull
   public final val MEDIUM_SHELL_GS: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("medium_shell_gs")

   @JvmField
   @NotNull
   public final val MEDIUM_SHELL_AA: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("medium_shell_aa")

   @JvmField
   @NotNull
   public final val LARGE_SHELL_AP: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("large_shell_ap", { 
      Item(Properties().rarity(Rarity.RARE))
   })

   @JvmField
   @NotNull
   public final val LARGE_SHELL_HE: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("large_shell_he", { 
      Item(Properties().rarity(Rarity.RARE))
   })

   @JvmField
   @NotNull
   public final val LARGE_SHELL_CM: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("large_shell_cm", { 
      Item(Properties().rarity(Rarity.RARE))
   })

   @JvmField
   @NotNull
   public final val LARGE_SHELL_GS: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("large_shell_gs", { 
      Item(Properties().rarity(Rarity.RARE))
   })

   @JvmField
   @NotNull
   public final val LARGE_SHELL_WP: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("large_shell_wp", { 
      Item(Properties().rarity(Rarity.RARE))
   })

   @JvmField
   @NotNull
   public final val HAND_GRENADE: DeferredHolder<Item, HandGrenade> = INSTANCE.registerAmmo("hand_grenade", { 
      HandGrenade()
   })

   @JvmField
   @NotNull
   public final val RGO_GRENADE: DeferredHolder<Item, RgoGrenade> = INSTANCE.registerAmmo("rgo_grenade", { 
      RgoGrenade()
   })

   @JvmField
   @NotNull
   public final val M18_SMOKE_GRENADE: DeferredHolder<Item, M18SmokeGrenadeItem> = INSTANCE.registerAmmo("m18_smoke_grenade", { 
      M18SmokeGrenadeItem()
   })

   @JvmField
   @NotNull
   public final val CLAYMORE_MINE: DeferredHolder<Item, ClaymoreMineItem> = INSTANCE.registerAmmo("claymore_mine", { 
      ClaymoreMineItem()
   })

   @JvmField
   @NotNull
   public final val TM_62: DeferredHolder<Item, Tm62Item> = INSTANCE.registerAmmo("tm_62", { 
      Tm62Item()
   })

   @JvmField
   @NotNull
   public final val PTKM_1R: DeferredHolder<Item, Ptkm1rItem> = INSTANCE.registerAmmo("ptkm_1r", { 
      Ptkm1rItem()
   })

   @JvmField
   @NotNull
   public final val C4_BOMB: DeferredHolder<Item, C4BombItem> = INSTANCE.registerAmmo("c4_bomb", { 
      C4BombItem()
   })

   @JvmField
   @NotNull
   public final val BLU_43_MINE: DeferredHolder<Item, Blu43MineItem> = INSTANCE.registerAmmo("blu_43_mine", { 
      Blu43MineItem()
   })

   @JvmField
   @NotNull
   public final val EDD: DeferredHolder<Item, EDDItem> = INSTANCE.registerAmmo("edd", { 
      EDDItem()
   })

   @JvmField
   @NotNull
   public final val SMALL_ROCKET: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("small_rocket", { 
      Item(Properties().stacksTo(16))
   })

   @JvmField
   @NotNull
   public final val MEDIUM_ROCKET_AP: DeferredHolder<Item, MediumRocketItem> = INSTANCE.registerAmmo("medium_rocket_ap", { 
      MediumRocketItem(500.0F, 6.0F, 100.0F, 0.0F, 0, MediumRocketEntity.Type.AP, 0)
   })

   @JvmField
   @NotNull
   public final val MEDIUM_ROCKET_HE: DeferredHolder<Item, MediumRocketItem> = INSTANCE.registerAmmo("medium_rocket_he", { 
      MediumRocketItem(200.0F, 12.0F, 200.0F, 0.2F, 40, MediumRocketEntity.Type.HE, 0)
   })

   @JvmField
   @NotNull
   public final val MEDIUM_ROCKET_CM: DeferredHolder<Item, MediumRocketItem> = INSTANCE.registerAmmo("medium_rocket_cm", { 
      MediumRocketItem(300.0F, 12.0F, 300.0F, 0.0F, 0, MediumRocketEntity.Type.CM, 20)
   })

   @JvmField
   @NotNull
   public final val MEDIUM_ANTI_AIR_MISSILE: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("medium_anti_air_missile", { 
      Item(Properties().stacksTo(4))
   })

   @JvmField
   @NotNull
   public final val MEDIUM_ANTI_GROUND_MISSILE: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("medium_anti_ground_missile", { 
      Item(Properties().stacksTo(4))
   })

   @JvmField
   @NotNull
   public final val LARGE_ANTI_AIR_MISSILE: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("large_anti_air_missile", { 
      Item(Properties().stacksTo(2))
   })

   @JvmField
   @NotNull
   public final val LARGE_ANTI_GROUND_MISSILE: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("large_anti_ground_missile", { 
      Item(Properties().stacksTo(2))
   })

   @JvmField
   @NotNull
   public final val EXTRA_LARGE_ANTI_GROUND_MISSILE: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("extra_large_anti_ground_missile", { 
      Item(Properties().stacksTo(1))
   })

   @JvmField
   @NotNull
   public final val SWARM_DRONE: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("swarm_drone", { 
      Item(Properties().stacksTo(14))
   })

   @JvmField
   @NotNull
   public final val SMALL_AERIAL_BOMB: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("small_aerial_bomb", { 
      Item(Properties().stacksTo(4))
   })

   @JvmField
   @NotNull
   public final val MEDIUM_AERIAL_BOMB: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("medium_aerial_bomb", { 
      Item(Properties().stacksTo(2))
   })

   @JvmField
   @NotNull
   public final val LARGE_AERIAL_BOMB: DeferredHolder<Item, Item> = INSTANCE.registerAmmo("large_aerial_bomb", { 
      Item(Properties().stacksTo(1))
   })

   @JvmField
   @NotNull
   public final val ITEMS: DeferredRegister<Item>

   @JvmField
   @NotNull
   public final val SENPAI_SPAWN_EGG: DeferredHolder<Item, DeferredSpawnEggItem> = INSTANCE.registerItem("senpai_spawn_egg", { 
      DeferredSpawnEggItem({ 
         ModEntities.SENPAI.value() as EntityType
      }, -11584987, -14014413, Properties())
   })

   @JvmField
   @NotNull
   public final val STEEL_COIL_SPAWN_EGG: DeferredHolder<Item, DeferredSpawnEggItem> = INSTANCE.registerItem("steel_coil_spawn_egg", { 
      DeferredSpawnEggItem(ModEntities.STEEL_COIL as Supplier, 0, 12632256, Properties())
   })

   @JvmField
   @NotNull
   public final val ANCIENT_CPU: DeferredHolder<Item, Item> = INSTANCE.registerItem("ancient_cpu", { 
      Item(Properties().rarity(Rarity.RARE))
   })

   @JvmField
   @NotNull
   public final val PROPELLER: DeferredHolder<Item, Item> = INSTANCE.registerItem("propeller")

   @JvmField
   @NotNull
   public final val LARGE_PROPELLER: DeferredHolder<Item, Item> = INSTANCE.registerItem("large_propeller")

   @JvmField
   @NotNull
   public final val MOTOR: DeferredHolder<Item, Item> = INSTANCE.registerItem("motor")

   @JvmField
   @NotNull
   public final val LARGE_MOTOR: DeferredHolder<Item, Item> = INSTANCE.registerItem("large_motor")

   @JvmField
   @NotNull
   public final val WHEEL: DeferredHolder<Item, Item> = INSTANCE.registerItem("wheel")

   @JvmField
   @NotNull
   public final val TRACK: DeferredHolder<Item, Item> = INSTANCE.registerItem("track")

   @JvmField
   @NotNull
   public final val DRONE: DeferredHolder<Item, DroneItem> = INSTANCE.registerItem("drone", { 
      DroneItem()
   })

   @JvmField
   @NotNull
   public final val MONITOR: DeferredHolder<Item, MonitorItem> = INSTANCE.registerItem("monitor", { 
      MonitorItem()
   })

   @JvmField
   @NotNull
   public final val ARTILLERY_INDICATOR: DeferredHolder<Item, ArtilleryIndicatorItem> = INSTANCE.registerItem("artillery_indicator", { 
      ArtilleryIndicatorItem()
   })

   @JvmField
   @NotNull
   public final val DETONATOR: DeferredHolder<Item, DetonatorItem> = INSTANCE.registerItem("detonator", { 
      DetonatorItem()
   })

   @JvmField
   @NotNull
   public final val TARGET_DEPLOYER: DeferredHolder<Item, TargetDeployerItem> = INSTANCE.registerItem("target_deployer", { 
      TargetDeployerItem()
   })

   @JvmField
   @NotNull
   public final val DPS_GENERATOR_DEPLOYER: DeferredHolder<Item, DPSGeneratorDeployerItem> = INSTANCE.registerItem("dps_generator_deployer", { 
      DPSGeneratorDeployerItem()
   })

   @JvmField
   @NotNull
   public final val KNIFE: DeferredHolder<Item, SwordItem> = INSTANCE.registerItem("knife", { 
      SwordItem(ModItemTier.STEEL, CustomDamageProperty(1600).attributes(SwordItem.createAttributes(ModItemTier.STEEL, 4, -1.8F)))
   })

   @JvmField
   @NotNull
   public final val HAMMER: DeferredHolder<Item, HammerItem> = INSTANCE.registerItem("hammer", { 
      val var10002: Tier = Tiers.IRON as Tier
      val var10005: Properties = Properties().durability(400)
      HammerItem(var10002, 11, -3.2F, var10005)
   })

   @JvmField
   @NotNull
   public final val GOLDEN_HAMMER: DeferredHolder<Item, HammerItem> = INSTANCE.registerItem("golden_hammer", { 
      val var10002: Tier = Tiers.GOLD as Tier
      val var10005: Properties = Properties().durability(150)
      HammerItem(var10002, 11, -3.2F, var10005)
   })

   @JvmField
   @NotNull
   public final val STEEL_HAMMER: DeferredHolder<Item, HammerItem> = INSTANCE.registerItem("steel_hammer", { 
      val var10002: Tier = ModItemTier.STEEL
      val var10005: Properties = Properties().durability(600)
      HammerItem(var10002, 9, -3.2F, var10005)
   })

   @JvmField
   @NotNull
   public final val DIAMOND_HAMMER: DeferredHolder<Item, HammerItem> = INSTANCE.registerItem("diamond_hammer", { 
      val var10002: Tier = Tiers.DIAMOND as Tier
      val var10005: Properties = Properties().durability(1500)
      HammerItem(var10002, 12, -3.2F, var10005)
   })

   @JvmField
   @NotNull
   public final val CEMENTED_CARBIDE_HAMMER: DeferredHolder<Item, HammerItem> = INSTANCE.registerItem("cemented_carbide_hammer", { 
      val var10002: Tier = ModItemTier.CEMENTED_CARBIDE
      val var10005: Properties = Properties().durability(2000)
      HammerItem(var10002, 8, -3.2F, var10005)
   })

   @JvmField
   @NotNull
   public final val NETHERITE_HAMMER: DeferredHolder<Item, NetheriteHammerItem> = INSTANCE.registerItem("netherite_hammer", { 
      NetheriteHammerItem()
   })

   @JvmField
   @NotNull
   public final val CEMENTED_CARBIDE_SWORD: DeferredHolder<Item, SwordItem> = INSTANCE.registerItem("cemented_carbide_sword", { 
      SwordItem(ModItemTier.CEMENTED_CARBIDE, Properties().attributes(SwordItem.createAttributes(ModItemTier.CEMENTED_CARBIDE, -2, -2.4F)))
   })

   @JvmField
   @NotNull
   public final val CEMENTED_CARBIDE_PICKAXE: DeferredHolder<Item, PickaxeItem> = INSTANCE.registerItem("cemented_carbide_pickaxe", { 
      PickaxeItem(ModItemTier.CEMENTED_CARBIDE, Properties().attributes(SwordItem.createAttributes(ModItemTier.CEMENTED_CARBIDE, -4, -2.8F)))
   })

   @JvmField
   @NotNull
   public final val CEMENTED_CARBIDE_AXE: DeferredHolder<Item, AxeItem> = INSTANCE.registerItem("cemented_carbide_axe", { 
      AxeItem(ModItemTier.CEMENTED_CARBIDE, Properties().attributes(SwordItem.createAttributes(ModItemTier.CEMENTED_CARBIDE, 0.0F, -3.0F)))
   })

   @JvmField
   @NotNull
   public final val CEMENTED_CARBIDE_SHOVEL: DeferredHolder<Item, ShovelItem> = INSTANCE.registerItem("cemented_carbide_shovel", { 
      ShovelItem(ModItemTier.CEMENTED_CARBIDE, Properties().attributes(SwordItem.createAttributes(ModItemTier.CEMENTED_CARBIDE, -3.5F, -3.0F)))
   })

   @JvmField
   @NotNull
   public final val CEMENTED_CARBIDE_HOE: DeferredHolder<Item, HoeItem> = INSTANCE.registerItem("cemented_carbide_hoe", { 
      HoeItem(ModItemTier.CEMENTED_CARBIDE, Properties().attributes(SwordItem.createAttributes(ModItemTier.CEMENTED_CARBIDE, -8, 0.0F)))
   })

   @JvmField
   @NotNull
   public final val T_BATON: DeferredHolder<Item, TBatonItem> = INSTANCE.registerItem("t_baton", { 
      TBatonItem()
   })

   @JvmField
   @NotNull
   public final val ELECTRIC_BATON: DeferredHolder<Item, ElectricBatonItem> = INSTANCE.registerItem("electric_baton", { 
      ElectricBatonItem()
   })

   @JvmField
   @NotNull
   public final val STEEL_PIPE: DeferredHolder<Item, SteelPipeItem> = INSTANCE.registerItem("steel_pipe", { 
      SteelPipeItem()
   })

   @JvmField
   @NotNull
   public final val CROWBAR: DeferredHolder<Item, CrowbarItem> = INSTANCE.registerItem("crowbar", { 
      CrowbarItem()
   })

   @JvmField
   @NotNull
   public final val MILITARY_SHOVEL: DeferredHolder<Item, MilitaryShovelItem> = INSTANCE.registerItem("military_shovel", { 
      MilitaryShovelItem()
   })

   @JvmField
   @NotNull
   public final val DEFUSER: DeferredHolder<Item, DefuserItem> = INSTANCE.registerItem("defuser", { 
      DefuserItem()
   })

   @JvmField
   @NotNull
   public final val ARMOR_PLATE: DeferredHolder<Item, ArmorPlateItem> = INSTANCE.registerItem("armor_plate", { 
      ArmorPlateItem()
   })

   @JvmField
   @NotNull
   public final val RU_HELMET_6B47: DeferredHolder<Item, RuHelmet6b47Item> = INSTANCE.registerItem("ru_helmet_6b47", { 
      RuHelmet6b47Item()
   })

   @JvmField
   @NotNull
   public final val RU_CHEST_6B43: DeferredHolder<Item, RuChest6b43Item> = INSTANCE.registerItem("ru_chest_6b43", { 
      RuChest6b43Item()
   })

   @JvmField
   @NotNull
   public final val US_HELMET_PASGT: DeferredHolder<Item, UsHelmetPasgtItem> = INSTANCE.registerItem("us_helmet_pasgt", { 
      UsHelmetPasgtItem()
   })

   @JvmField
   @NotNull
   public final val US_CHEST_IOTV: DeferredHolder<Item, UsChestIotvItem> = INSTANCE.registerItem("us_chest_iotv", { 
      UsChestIotvItem()
   })

   @JvmField
   @NotNull
   public final val GE_HELMET_M_35: DeferredHolder<Item, GeHelmetM35Item> = INSTANCE.registerItem("ge_helmet_m_35", { 
      GeHelmetM35Item()
   })

   @JvmField
   @NotNull
   public final val PARACHUTE: DeferredHolder<Item, ParachuteItem> = INSTANCE.registerItem("parachute", { 
      ParachuteItem()
   })

   @JvmField
   @NotNull
   public final val THERMAL_IMAGING_GOGGLES: DeferredHolder<Item, ThermalImagingGogglesItem> = INSTANCE.registerItem("thermal_imaging_goggles", { 
      ThermalImagingGogglesItem()
   })

   @JvmField
   @NotNull
   public final val HANDSOME_GOGGLES: DeferredHolder<Item, HandsomeGogglesItem> = INSTANCE.registerItem("handsome_goggles", { 
      HandsomeGogglesItem()
   })

   @JvmField
   @NotNull
   public final val TACTICAL_TERMINAL: DeferredHolder<Item, TacticalTerminalItem> = INSTANCE.registerItem("tactical_terminal", { 
      TacticalTerminalItem()
   })

   @JvmField
   @NotNull
   public final val CRUST: DeferredHolder<Item, CrustItem> = INSTANCE.registerItem("crust", { 
      CrustItem()
   })

   @JvmField
   @NotNull
   public final val MORTAR_DEPLOYER: DeferredHolder<Item, MortarDeployerItem> = INSTANCE.registerItem("mortar_deployer", { 
      MortarDeployerItem()
   })

   @JvmField
   @NotNull
   public final val MORTAR_BARREL: DeferredHolder<Item, Item> = INSTANCE.registerItem("mortar_barrel")

   @JvmField
   @NotNull
   public final val MORTAR_BASE_PLATE: DeferredHolder<Item, Item> = INSTANCE.registerItem("mortar_base_plate")

   @JvmField
   @NotNull
   public final val MORTAR_BIPOD: DeferredHolder<Item, Item> = INSTANCE.registerItem("mortar_bipod")

   @JvmField
   @NotNull
   public final val SEEKER: DeferredHolder<Item, Item> = INSTANCE.registerItem("seeker")

   @JvmField
   @NotNull
   public final val MISSILE_ENGINE: DeferredHolder<Item, Item> = INSTANCE.registerItem("missile_engine")

   @JvmField
   @NotNull
   public final val FUSEE: DeferredHolder<Item, Item> = INSTANCE.registerItem("fusee")

   @JvmField
   @NotNull
   public final val PRIMER: DeferredHolder<Item, Item> = INSTANCE.registerItem("primer")

   @JvmField
   @NotNull
   public final val AP_HEAD: DeferredHolder<Item, Item> = INSTANCE.registerItem("ap_head")

   @JvmField
   @NotNull
   public final val HE_HEAD: DeferredHolder<Item, Item> = INSTANCE.registerItem("he_head")

   @JvmField
   @NotNull
   public final val CM_HEAD: DeferredHolder<Item, Item> = INSTANCE.registerItem("cm_head")

   @JvmField
   @NotNull
   public final val GS_HEAD: DeferredHolder<Item, Item> = INSTANCE.registerItem("gs_head")

   @JvmField
   @NotNull
   public final val WP_HEAD: DeferredHolder<Item, Item> = INSTANCE.registerItem("wp_head")

   @JvmField
   @NotNull
   public final val CANNON_CORE: DeferredHolder<Item, Item> = INSTANCE.registerItem("cannon_core")

   @JvmField
   @NotNull
   public final val COPPER_PLATE: DeferredHolder<Item, Item> = INSTANCE.registerItem("copper_plate")

   @JvmField
   @NotNull
   public final val STEEL_PLATE: DeferredHolder<Item, Item> = INSTANCE.registerItem("steel_plate")

   @JvmField
   @NotNull
   public final val ENGINEERING_PLASTIC: DeferredHolder<Item, Item> = INSTANCE.registerItem("engineering_plastic")

   @JvmField
   @NotNull
   public final val STEEL_INGOT: DeferredHolder<Item, Item> = INSTANCE.registerItem("steel_ingot")

   @JvmField
   @NotNull
   public final val LEAD_INGOT: DeferredHolder<Item, Item> = INSTANCE.registerItem("lead_ingot")

   @JvmField
   @NotNull
   public final val SILVER_INGOT: DeferredHolder<Item, Item> = INSTANCE.registerItem("silver_ingot")

   @JvmField
   @NotNull
   public final val TUNGSTEN_INGOT: DeferredHolder<Item, Item> = INSTANCE.registerItem("tungsten_ingot")

   @JvmField
   @NotNull
   public final val CEMENTED_CARBIDE_INGOT: DeferredHolder<Item, Item> = INSTANCE.registerItem("cemented_carbide_ingot")

   @JvmField
   @NotNull
   public final val HIGH_ENERGY_EXPLOSIVES: DeferredHolder<Item, Item> = INSTANCE.registerItem("high_energy_explosives")

   @JvmField
   @NotNull
   public final val GRAIN: DeferredHolder<Item, Item> = INSTANCE.registerItem("grain")

   @JvmField
   @NotNull
   public final val IRON_POWDER: DeferredHolder<Item, Item> = INSTANCE.registerItem("iron_powder")

   @JvmField
   @NotNull
   public final val TUNGSTEN_POWDER: DeferredHolder<Item, Item> = INSTANCE.registerItem("tungsten_powder")

   @JvmField
   @NotNull
   public final val COAL_POWDER: DeferredHolder<Item, Item> = INSTANCE.registerItem("coal_powder")

   @JvmField
   @NotNull
   public final val COAL_IRON_POWDER: DeferredHolder<Item, Item> = INSTANCE.registerItem("coal_iron_powder")

   @JvmField
   @NotNull
   public final val RAW_CEMENTED_CARBIDE_POWDER: DeferredHolder<Item, Item> = INSTANCE.registerItem("raw_cemented_carbide_powder")

   @JvmField
   @NotNull
   public final val GALENA: DeferredHolder<Item, Item> = INSTANCE.registerItem("galena")

   @JvmField
   @NotNull
   public final val SCHEELITE: DeferredHolder<Item, Item> = INSTANCE.registerItem("scheelite")

   @JvmField
   @NotNull
   public final val RAW_SILVER: DeferredHolder<Item, Item> = INSTANCE.registerItem("raw_silver")

   @JvmField
   @NotNull
   public final val SLIME_COVERED_LEATHER: DeferredHolder<Item, Item> = INSTANCE.registerItem("slime_covered_leather")

   @JvmField
   @NotNull
   public final val DOG_TAG: DeferredHolder<Item, DogTagItem> = INSTANCE.registerItem("dog_tag", { 
      DogTagItem()
   })

   @JvmField
   @NotNull
   public final val IFF: DeferredHolder<Item, IffItem> = INSTANCE.registerItem("iff", { 
      IffItem()
   })

   @JvmField
   @NotNull
   public final val CELL: DeferredHolder<Item, BatteryItem> = INSTANCE.registerItem("cell", { 
      BatteryItem(24000, Properties())
   })

   @JvmField
   @NotNull
   public final val BATTERY: DeferredHolder<Item, BatteryItem> = INSTANCE.registerItem("battery", { 
      BatteryItem(100000, Properties())
   })

   @JvmField
   @NotNull
   public final val SMALL_BATTERY_PACK: DeferredHolder<Item, BatteryItem> = INSTANCE.registerItem("small_battery_pack", { 
      BatteryItem(500000, Properties())
   })

   @JvmField
   @NotNull
   public final val MEDIUM_BATTERY_PACK: DeferredHolder<Item, BatteryItem> = INSTANCE.registerItem("medium_battery_pack", { 
      BatteryItem(5000000, Properties())
   })

   @JvmField
   @NotNull
   public final val LARGE_BATTERY_PACK: DeferredHolder<Item, BatteryItem> = INSTANCE.registerItem("large_battery_pack", { 
      BatteryItem(20000000, Properties())
   })

   @JvmField
   @NotNull
   public final val LASER_UNIT: DeferredHolder<Item, Item> = INSTANCE.registerItem("laser_unit")

   @JvmField
   @NotNull
   public final val BEAST: DeferredHolder<Item, BeastItem> = INSTANCE.registerItem("beast", { 
      BeastItem()
   })

   @JvmField
   @NotNull
   public final val TRANSCRIPT: DeferredHolder<Item, TranscriptItem> = INSTANCE.registerItem("transcript", { 
      TranscriptItem()
   })

   @JvmField
   @NotNull
   public final val FIRING_PARAMETERS: DeferredHolder<Item, FiringParametersItem> = INSTANCE.registerItem("firing_parameters", { 
      FiringParametersItem()
   })

   @JvmField
   @NotNull
   public final val MEDICAL_KIT: DeferredHolder<Item, MedicalKitItem> = INSTANCE.registerItem("medical_kit", { 
      MedicalKitItem()
   })

   @JvmField
   @NotNull
   public final val VEHICLE_DAMAGE_ANALYZER: DeferredHolder<Item, VehicleDamageAnalyzerItem> = INSTANCE.registerItem("vehicle_damage_analyzer", { 
      VehicleDamageAnalyzerItem()
   })

   @JvmField
   @NotNull
   public final val VEHICLE_RESET_KIT: DeferredHolder<Item, VehicleResetKitItem> = INSTANCE.registerItem("vehicle_reset_kit", { 
      VehicleResetKitItem()
   })

   @JvmField
   @NotNull
   public final val SKIN_SPRAY: DeferredHolder<Item, SkinSprayItem> = INSTANCE.registerItem("skin_spray", { 
      SkinSprayItem()
   })

   @JvmField
   @NotNull
   public final val VEHICLE_KEY: DeferredHolder<Item, VehicleKeyItem> = INSTANCE.registerItem("vehicle_key", { 
      VehicleKeyItem()
   })

   @JvmField
   @NotNull
   public final val CREATIVE_VEHICLE_KEY: DeferredHolder<Item, CreativeVehicleKeyItem> = INSTANCE.registerItem("creative_vehicle_key", { 
      CreativeVehicleKeyItem()
   })

   @JvmField
   @NotNull
   public final val TOWLINE: DeferredHolder<Item, TowlineItem> = INSTANCE.registerItem("towline", { 
      TowlineItem()
   })

   @JvmField
   @NotNull
   public final val TOW_BAR: DeferredHolder<Item, TowBarItem> = INSTANCE.registerItem("tow_bar", { 
      TowBarItem()
   })

   @JvmField
   @NotNull
   public final val CATAPULT_SHUTTLE: DeferredHolder<Item, CatapultShuttleItem> = INSTANCE.registerItem("catapult_shuttle", { 
      CatapultShuttleItem()
   })

   @JvmField
   @NotNull
   public final val TUNGSTEN_ROD: DeferredHolder<Item, Item> = INSTANCE.registerItem("tungsten_rod")

   @JvmField
   @NotNull
   public final val IRON_MATERIALS: com.atsuishio.superbwarfare.init.ModItems.Materials = INSTANCE.registerMaterials("iron")

   @JvmField
   @NotNull
   public final val STEEL_MATERIALS: com.atsuishio.superbwarfare.init.ModItems.Materials = INSTANCE.registerMaterials("steel")

   @JvmField
   @NotNull
   public final val CEMENTED_CARBIDE_MATERIALS: com.atsuishio.superbwarfare.init.ModItems.Materials = INSTANCE.registerMaterials("cemented_carbide")

   @JvmField
   @NotNull
   public final val NETHERITE_MATERIALS: com.atsuishio.superbwarfare.init.ModItems.Materials = INSTANCE.registerMaterials("netherite")

   @JvmField
   @NotNull
   public final val CRYSTAL_MATERIALS: com.atsuishio.superbwarfare.init.ModItems.Materials = INSTANCE.registerMaterials("crystal")

   @JvmField
   @NotNull
   public final val COMMON_MATERIAL_PACK: DeferredHolder<Item, MaterialPackItem> = INSTANCE.registerItem("common_material_pack", { 
      MaterialPackItem(Rarity.COMMON)
   })

   @JvmField
   @NotNull
   public final val RARE_MATERIAL_PACK: DeferredHolder<Item, MaterialPackItem> = INSTANCE.registerItem("rare_material_pack", { 
      MaterialPackItem(Rarity.RARE)
   })

   @JvmField
   @NotNull
   public final val EPIC_MATERIAL_PACK: DeferredHolder<Item, MaterialPackItem> = INSTANCE.registerItem("epic_material_pack", { 
      MaterialPackItem(Rarity.EPIC)
   })

   @JvmField
   @NotNull
   public final val LEGENDARY_MATERIAL_PACK: DeferredHolder<Item, MaterialPackItem> = INSTANCE.registerItem("legendary_material_pack", { 
      MaterialPackItem(INSTANCE.LEGENDARY)
   })

   @JvmField
   @NotNull
   public final val SUPERB_MATERIAL_PACK: DeferredHolder<Item, MaterialPackItem> = INSTANCE.registerItem("superb_material_pack", { 
      MaterialPackItem(INSTANCE.SUPERB)
   })

   @JvmField
   @NotNull
   public final val VIRTUAL_MATERIAL_PACK: DeferredHolder<Item, MaterialPackItem> = INSTANCE.registerItem("virtual_material_pack", { 
      MaterialPackItem(INSTANCE.VIRTUAL)
   })

   @JvmField
   @NotNull
   public final val LIGHT_ARMAMENT_MODULE: DeferredHolder<Item, Item> = INSTANCE.registerItem("light_armament_module", { 
      Item(Properties().rarity(Rarity.RARE))
   })

   @JvmField
   @NotNull
   public final val MEDIUM_ARMAMENT_MODULE: DeferredHolder<Item, Item> = INSTANCE.registerItem("medium_armament_module", { 
      Item(Properties().rarity(Rarity.EPIC))
   })

   @JvmField
   @NotNull
   public final val HEAVY_ARMAMENT_MODULE: DeferredHolder<Item, Item> = INSTANCE.registerItem("heavy_armament_module", { 
      Item(Properties().rarity(INSTANCE.LEGENDARY))
   })

   @JvmField
   @NotNull
   public final val DATA_CHIP_SUBSTRATE: DeferredHolder<Item, Item> = INSTANCE.registerItem("data_chip_substrate")

   @JvmField
   @NotNull
   public final val COMMON_BLUEPRINT_DATA_CHIP: DeferredHolder<Item, Item> = INSTANCE.registerItem("common_blueprint_data_chip")

   @JvmField
   @NotNull
   public final val RARE_BLUEPRINT_DATA_CHIP: DeferredHolder<Item, Item> = INSTANCE.registerItem("rare_blueprint_data_chip", { 
      Item(Properties().rarity(Rarity.RARE))
   })

   @JvmField
   @NotNull
   public final val EPIC_BLUEPRINT_DATA_CHIP: DeferredHolder<Item, Item> = INSTANCE.registerItem("epic_blueprint_data_chip", { 
      Item(Properties().rarity(Rarity.EPIC))
   })

   @JvmField
   @NotNull
   public final val LEGENDARY_BLUEPRINT_DATA_CHIP: DeferredHolder<Item, Item> = INSTANCE.registerItem("legendary_blueprint_data_chip", { 
      Item(Properties().rarity(INSTANCE.LEGENDARY))
   })

   @JvmField
   @NotNull
   public final val SUPERB_BLUEPRINT_DATA_CHIP: DeferredHolder<Item, Item> = INSTANCE.registerItem("superb_blueprint_data_chip", { 
      Item(Properties().rarity(INSTANCE.SUPERB))
   })

   @JvmField
   @NotNull
   public final val VIRTUAL_BLUEPRINT_DATA_CHIP: DeferredHolder<Item, Item> = INSTANCE.registerItem("virtual_blueprint_data_chip", { 
      Item(Properties().rarity(INSTANCE.VIRTUAL))
   })

   @JvmField
   @NotNull
   public final val AMMO_PERK_DATA_CHIP: DeferredHolder<Item, Item> = INSTANCE.registerItem("ammo_perk_data_chip")

   @JvmField
   @NotNull
   public final val FUNCTIONAL_PERK_DATA_CHIP: DeferredHolder<Item, Item> = INSTANCE.registerItem("functional_perk_data_chip")

   @JvmField
   @NotNull
   public final val DAMAGE_PERK_DATA_CHIP: DeferredHolder<Item, Item> = INSTANCE.registerItem("damage_perk_data_chip")

   @JvmField
   @NotNull
   public final val DIRECTIONAL_RESEARCH_MODULE: DeferredHolder<Item, Item> = INSTANCE.registerItem("directional_research_module", { 
      Item(Properties().rarity(Rarity.EPIC))
   })

   @JvmField
   @NotNull
   public final val ENLARGEMENT_RESEARCH_MODULE: DeferredHolder<Item, Item> = INSTANCE.registerItem("enlargement_research_module", { 
      Item(Properties().rarity(Rarity.EPIC))
   })

   @JvmField
   @NotNull
   public final val EFFECTIVE_RESEARCH_MODULE: DeferredHolder<Item, Item> = INSTANCE.registerItem("effective_research_module", { 
      Item(Properties().rarity(Rarity.RARE))
   })

   @JvmField
   @NotNull
   public final val BOOST_RESEARCH_MODULE: DeferredHolder<Item, Item> = INSTANCE.registerItem("boost_research_module", { 
      Item(Properties().rarity(Rarity.RARE))
   })

   @JvmField
   @NotNull
   public final val TRACHELIUM_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("trachelium_blueprint", INSTANCE.VIRTUAL)

   @JvmField
   @NotNull
   public final val GLOCK_17_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("glock_17_blueprint", Rarity.COMMON)

   @JvmField
   @NotNull
   public final val MP_443_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("mp_443_blueprint", Rarity.COMMON)

   @JvmField
   @NotNull
   public final val GLOCK_18_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("glock_18_blueprint", Rarity.RARE)

   @JvmField
   @NotNull
   public final val HUNTING_RIFLE_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("hunting_rifle_blueprint", Rarity.RARE)

   @JvmField
   @NotNull
   public final val M_79_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("m_79_blueprint", Rarity.RARE)

   @JvmField
   @NotNull
   public final val RPG_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("rpg_blueprint", Rarity.RARE)

   @JvmField
   @NotNull
   public final val BOCEK_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("bocek_blueprint", Rarity.EPIC)

   @JvmField
   @NotNull
   public final val M_4_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("m_4_blueprint", Rarity.RARE)

   @JvmField
   @NotNull
   public final val AA_12_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("aa_12_blueprint", INSTANCE.LEGENDARY)

   @JvmField
   @NotNull
   public final val HK_416_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("hk_416_blueprint", Rarity.RARE)

   @JvmField
   @NotNull
   public final val RPK_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("rpk_blueprint", Rarity.EPIC)

   @JvmField
   @NotNull
   public final val SKS_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("sks_blueprint", Rarity.RARE)

   @JvmField
   @NotNull
   public final val NTW_20_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("ntw_20_blueprint", INSTANCE.LEGENDARY)

   @JvmField
   @NotNull
   public final val MP_5_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("mp_5_blueprint", Rarity.RARE)

   @JvmField
   @NotNull
   public final val VECTOR_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("vector_blueprint", Rarity.EPIC)

   @JvmField
   @NotNull
   public final val MINIGUN_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("minigun_blueprint", INSTANCE.LEGENDARY)

   @JvmField
   @NotNull
   public final val MK_14_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("mk_14_blueprint", Rarity.EPIC)

   @JvmField
   @NotNull
   public final val SENTINEL_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("sentinel_blueprint", Rarity.EPIC)

   @JvmField
   @NotNull
   public final val M_60_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("m_60_blueprint", Rarity.EPIC)

   @JvmField
   @NotNull
   public final val SVD_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("svd_blueprint", Rarity.EPIC)

   @JvmField
   @NotNull
   public final val MARLIN_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("marlin_blueprint", Rarity.COMMON)

   @JvmField
   @NotNull
   public final val M_870_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("m_870_blueprint", Rarity.RARE)

   @JvmField
   @NotNull
   public final val AWM_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("awm_blueprint", Rarity.EPIC)

   @JvmField
   @NotNull
   public final val M_98B_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("m_98b_blueprint", Rarity.EPIC)

   @JvmField
   @NotNull
   public final val AK_47_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("ak_47_blueprint", Rarity.RARE)

   @JvmField
   @NotNull
   public final val AK_12_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("ak_12_blueprint", Rarity.RARE)

   @JvmField
   @NotNull
   public final val DEVOTION_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("devotion_blueprint", Rarity.EPIC)

   @JvmField
   @NotNull
   public final val TASER_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("taser_blueprint", Rarity.COMMON)

   @JvmField
   @NotNull
   public final val M_1911_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("m_1911_blueprint", Rarity.COMMON)

   @JvmField
   @NotNull
   public final val QBZ_95_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("qbz_95_blueprint", Rarity.RARE)

   @JvmField
   @NotNull
   public final val QBZ_191_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("qbz_191_blueprint", Rarity.EPIC)

   @JvmField
   @NotNull
   public final val K_98_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("k_98_blueprint", Rarity.RARE)

   @JvmField
   @NotNull
   public final val MOSIN_NAGANT_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("mosin_nagant_blueprint", Rarity.RARE)

   @JvmField
   @NotNull
   public final val IGLA_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("igla_9k38_blueprint", Rarity.EPIC)

   @JvmField
   @NotNull
   public final val JAVELIN_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("javelin_blueprint", INSTANCE.LEGENDARY)

   @JvmField
   @NotNull
   public final val M_2_HB_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("m_2_hb_blueprint", Rarity.RARE)

   @JvmField
   @NotNull
   public final val SECONDARY_CATACLYSM_BLUEPRINT: DeferredHolder<Item, BlueprintItem> =
      INSTANCE.registerBlueprint("secondary_cataclysm_blueprint", INSTANCE.VIRTUAL)

   @JvmField
   @NotNull
   public final val INSIDIOUS_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("insidious_blueprint", Rarity.EPIC)

   @JvmField
   @NotNull
   public final val QL_1031_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("ql_1031_blueprint", INSTANCE.VIRTUAL)

   @JvmField
   @NotNull
   public final val SUPER_STAR_SHOOTER_BLUEPRINT: DeferredHolder<Item, BlueprintItem> =
      INSTANCE.registerBlueprint("super_star_shooter_blueprint", INSTANCE.SUPERB)

   @JvmField
   @NotNull
   public final val MK_42_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("mk_42_blueprint", INSTANCE.LEGENDARY)

   @JvmField
   @NotNull
   public final val MLE_1934_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("mle_1934_blueprint", INSTANCE.LEGENDARY)

   @JvmField
   @NotNull
   public final val BL_132_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("bl_132_blueprint", INSTANCE.LEGENDARY)

   @JvmField
   @NotNull
   public final val HPJ_11_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("hpj_11_blueprint", INSTANCE.LEGENDARY)

   @JvmField
   @NotNull
   public final val ANNIHILATOR_BLUEPRINT: DeferredHolder<Item, BlueprintItem> = INSTANCE.registerBlueprint("annihilator_blueprint", INSTANCE.LEGENDARY)

   @JvmField
   @NotNull
   public final val BLOCKS: DeferredRegister<Item>

   @JvmField
   @NotNull
   public final val GALENA_ORE: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.GALENA_ORE)

   @JvmField
   @NotNull
   public final val DEEPSLATE_GALENA_ORE: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.DEEPSLATE_GALENA_ORE)

   @JvmField
   @NotNull
   public final val SCHEELITE_ORE: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.SCHEELITE_ORE)

   @JvmField
   @NotNull
   public final val DEEPSLATE_SCHEELITE_ORE: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.DEEPSLATE_SCHEELITE_ORE)

   @JvmField
   @NotNull
   public final val SILVER_ORE: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.SILVER_ORE)

   @JvmField
   @NotNull
   public final val DEEPSLATE_SILVER_ORE: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.DEEPSLATE_SILVER_ORE)

   @JvmField
   @NotNull
   public final val RAW_GALENA_BLOCK: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.RAW_GALENA_BLOCK)

   @JvmField
   @NotNull
   public final val RAW_SCHEELITE_BLOCK: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.RAW_SCHEELITE_BLOCK)

   @JvmField
   @NotNull
   public final val RAW_SILVER_BLOCK: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.RAW_SILVER_BLOCK)

   @JvmField
   @NotNull
   public final val JUMP_PAD: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.JUMP_PAD)

   @JvmField
   @NotNull
   public final val SANDBAG: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.SANDBAG)

   @JvmField
   @NotNull
   public final val BARBED_WIRE: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.BARBED_WIRE)

   @JvmField
   @NotNull
   public final val DRAGON_TEETH: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.DRAGON_TEETH)

   @JvmField
   @NotNull
   public final val REFORGING_TABLE: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.REFORGING_TABLE)

   @JvmField
   @NotNull
   public final val CHARGING_STATION: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock("charging_station", { 
      ChargingStationBlockItem() as BlockItem
   })

   @JvmField
   @NotNull
   public final val CREATIVE_CHARGING_STATION: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock("creative_charging_station", { 
      CreativeChargingStationBlockItem() as BlockItem
   })

   @JvmField
   @NotNull
   public final val LEAD_BLOCK: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.LEAD_BLOCK)

   @JvmField
   @NotNull
   public final val STEEL_BLOCK: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.STEEL_BLOCK)

   @JvmField
   @NotNull
   public final val TUNGSTEN_BLOCK: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.TUNGSTEN_BLOCK)

   @JvmField
   @NotNull
   public final val SILVER_BLOCK: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.SILVER_BLOCK)

   @JvmField
   @NotNull
   public final val CEMENTED_CARBIDE_BLOCK: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.CEMENTED_CARBIDE_BLOCK)

   @JvmField
   @NotNull
   public final val FUMO_25: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.FUMO_25)

   @JvmField
   @NotNull
   public final val VEHICLE_DEPLOYER: DeferredHolder<Item, BlockItem>

   @JvmField
   @NotNull
   public final val AIRCRAFT_CATAPULT: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.AIRCRAFT_CATAPULT)

   @JvmField
   @NotNull
   public final val CATAPULT_CONTROLLER: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.CATAPULT_CONTROLLER)

   @JvmField
   @NotNull
   public final val SUPERB_ITEM_INTERFACE: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.SUPERB_ITEM_INTERFACE)

   @JvmField
   @NotNull
   public final val CREATIVE_SUPERB_ITEM_INTERFACE: DeferredHolder<Item, BlockItem>

   @JvmField
   @NotNull
   public final val VEHICLE_ASSEMBLING_TABLE: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock("vehicle_assembling_table", { 
      VehicleAssemblingTableBlockItem() as BlockItem
   })

   @JvmField
   @NotNull
   public final val BLUEPRINT_RESEARCH_TABLE: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock("blueprint_research_table", { 
      BlueprintResearchTableBlockItem() as BlockItem
   })

   @JvmField
   @NotNull
   public final val BIOGAS_GENERATOR: DeferredHolder<Item, BlockItem> = INSTANCE.registerBlock(ModBlocks.BIOGAS_GENERATOR)

   @JvmField
   @NotNull
   public final val VEHICLES: DeferredRegister<Item>

   @JvmField
   @NotNull
   public final val CONTAINER: DeferredHolder<Item, ContainerBlockItem> = INSTANCE.registerVehicle("container", { 
      ContainerBlockItem()
   })

   @JvmField
   @NotNull
   public final val SMALL_CONTAINER: DeferredHolder<Item, SmallContainerBlockItem> = INSTANCE.registerVehicle("small_container", { 
      SmallContainerBlockItem()
   })

   @JvmField
   @NotNull
   public final val LUCKY_CONTAINER: DeferredHolder<Item, LuckyContainerBlockItem> = INSTANCE.registerVehicle("lucky_container", { 
      LuckyContainerBlockItem()
   })

   @JvmField
   @NotNull
   public final val PERK_ITEMS: MutableMap<DeferredHolder<Perk, out Perk>, DeferredHolder<Item, out PerkItem>> = LinkedHashMap() as java.util.Map

   @JvmField
   @NotNull
   public final val PERKS: DeferredRegister<Item>

   @JvmField
   @Nullable
   public final var AP_BULLET: DeferredHolder<Item, out PerkItem>?
      private set

   @JvmField
   @Nullable
   public final var INTELLIGENT_CHIP: DeferredHolder<Item, out PerkItem>?
      private set

   @JvmField
   @NotNull
   public final val SHORTCUT_PACK: DeferredHolder<Item, ShortcutPackItem> = INSTANCE.registerPerkItem("shortcut_pack", { 
      ShortcutPackItem()
   })

   @JvmField
   @NotNull
   public final val EMPTY_PERK: DeferredHolder<Item, Item> = INSTANCE.registerPerkItem("empty_perk", { 
      Item(Properties())
   })

   private fun <T : GunItem> registerGun(id: String, gun: () -> T): DeferredHolder<Item, T> {
      val var10000: DeferredHolder = GUNS.register(id, { 
         `$tmp0`() as GunItem
      })
      return var10000
   }

   private fun registerAmmo(id: String): DeferredHolder<Item, Item> {
      return this.registerAmmo(id, { 
         Item(Properties())
      })
   }

   private fun <T : Item> registerAmmo(id: String, ammo: () -> T): DeferredHolder<Item, T> {
      val var10000: DeferredHolder = AMMO.register(id, { 
         `$tmp0`() as Item
      })
      return var10000
   }

   private fun registerItem(id: String): DeferredHolder<Item, Item> {
      return this.registerItem(id, { 
         Item(Properties())
      })
   }

   private fun <T : Item> registerItem(id: String, item: () -> T): DeferredHolder<Item, T> {
      val var10000: DeferredHolder = ITEMS.register(id, { 
         `$tmp0`() as Item
      })
      return var10000
   }

   private fun registerBlueprint(id: String, rarity: Rarity): DeferredHolder<Item, BlueprintItem> {
      return this.registerItem(id, { 
         BlueprintItem(`$rarity`)
      })
   }

   private fun <T : Block> registerBlock(block: DeferredHolder<Block, T>): DeferredHolder<Item, BlockItem> {
      val var10001: java.lang.String = block.getId().getPath()
      return this.registerBlock(var10001, { 
         BlockItem(`$block`.get() as Block, Properties())
      })
   }

   private fun registerBlock(id: String, block: () -> BlockItem): DeferredHolder<Item, BlockItem> {
      val var10000: DeferredHolder = BLOCKS.register(id, { 
         `$tmp0`() as BlockItem
      })
      return var10000
   }

   private fun registerVehicle(id: String): DeferredHolder<Item, Item> {
      return this.registerVehicle(id, { 
         Item(Properties())
      })
   }

   private fun <T : Item> registerVehicle(id: String, item: () -> T): DeferredHolder<Item, T> {
      val var10000: DeferredHolder = VEHICLES.register(id, { 
         `$tmp0`() as Item
      })
      return var10000
   }

   private fun registerMaterials(name: String): com.atsuishio.superbwarfare.init.ModItems.Materials {
      return ModItems.Materials(
         name, this.registerItem("$name_barrel"), this.registerItem("$name_action"), this.registerItem("$name_spring"), this.registerItem("$name_trigger")
      )
   }

   private fun <T : Item> registerPerkItem(id: String, item: () -> T): DeferredHolder<Item, T> {
      val var10000: DeferredHolder = PERKS.register(id, { 
         `$tmp0`() as Item
      })
      return var10000
   }

   private fun registerPerkItems() {
      var var10000: java.util.Collection = ModPerks.AMMO_PERKS.getEntries()

      for (`element$iv` in var10000) {
         val it: DeferredHolder = `element$iv` as DeferredHolder
         val var19: ModItems = INSTANCE
         var19.registerSinglePerkItem(it)
      }

      var10000 = ModPerks.FUNC_PERKS.getEntries()

      for (var13 in var10000) {
         val var15: DeferredHolder = var13 as DeferredHolder
         val var21: ModItems = INSTANCE
         var21.registerSinglePerkItem(var15)
      }

      var10000 = ModPerks.DAMAGE_PERKS.getEntries()

      for (var14 in var10000) {
         val var16: DeferredHolder = var14 as DeferredHolder
         val var23: ModItems = INSTANCE
         var23.registerSinglePerkItem(var16)
      }

      AP_BULLET = PERK_ITEMS.get(ModPerks.INSTANCE.AP_BULLET)
      INTELLIGENT_CHIP = PERK_ITEMS.get(ModPerks.INSTANCE.INTELLIGENT_CHIP)
   }

   private fun registerSinglePerkItem(perk: DeferredHolder<Perk, out Perk>) {
      val var2: java.util.Map = PERK_ITEMS
      val var10001: java.lang.String = perk.getId().getPath()
      var2.put(perk, this.registerPerkItem(var10001, { 
         PerkItem({ 
            `$perk`.get() as Perk
         })
      }))
   }

   public fun registerDispenserBehavior() {
      val list: java.util.List = ArrayList()
      var var10001: java.util.Collection = AMMO.getEntries()
      list.addAll(var10001)
      var10001 = ITEMS.getEntries()
      list.addAll(var10001)

      for (i in list) {
         val item: Item = i.get() as Item
         if (item is ProjectileItem) {
            DispenserBlock.registerProjectileBehavior(item as ItemLike)
         }

         if (item is DispenserLaunchable) {
            DispenserBlock.registerBehavior(item as ItemLike, (item as DispenserLaunchable).getLaunchBehavior())
         }
      }
   }

   public fun register(bus: IEventBus) {
      ITEMS.register(bus)
      GUNS.register(bus)
      AMMO.register(bus)
      BLOCKS.register(bus)
      VEHICLES.register(bus)
      this.registerPerkItems()
      PERKS.register(bus)
   }

   @JvmStatic
   fun {
      var var10000: DeferredRegister = DeferredRegister.create(BuiltInRegistries.ITEM as Registry, "superbwarfare")
      GUNS = var10000
      var10000 = DeferredRegister.create(BuiltInRegistries.ITEM as Registry, "superbwarfare")
      AMMO = var10000
      var10000 = DeferredRegister.create(Registries.ITEM, "superbwarfare")
      ITEMS = var10000
      var10000 = DeferredRegister.create(BuiltInRegistries.ITEM as Registry, "superbwarfare")
      BLOCKS = var10000
      val var3: ModItems = INSTANCE
      var var10001: java.lang.String = ModBlocks.VEHICLE_DEPLOYER.getId().getPath()
      VEHICLE_DEPLOYER = var3.registerBlock(var10001, { 
         BlockItem(ModBlocks.VEHICLE_DEPLOYER.get() as Block, Properties().stacksTo(1).rarity(Rarity.EPIC))
      })
      val var4: ModItems = INSTANCE
      var10001 = ModBlocks.CREATIVE_SUPERB_ITEM_INTERFACE.getId().getPath()
      CREATIVE_SUPERB_ITEM_INTERFACE = var4.registerBlock(var10001, { 
         BlockItem(ModBlocks.CREATIVE_SUPERB_ITEM_INTERFACE.get() as Block, Properties().rarity(Rarity.EPIC))
      })
      var10000 = DeferredRegister.create(BuiltInRegistries.ITEM as Registry, "superbwarfare")
      VEHICLES = var10000
      var10000 = DeferredRegister.create(BuiltInRegistries.ITEM as Registry, "superbwarfare")
      PERKS = var10000
   }

   @JvmRecord
   public data class Materials(name: String,
         barrel: DeferredHolder<Item, Item>,
         action: DeferredHolder<Item, Item>,
         spring: DeferredHolder<Item, Item>,
         trigger: DeferredHolder<Item, Item>
      )
      : Record {
      public final val name: String
      public final val barrel: DeferredHolder<Item, Item>
      public final val action: DeferredHolder<Item, Item>
      public final val spring: DeferredHolder<Item, Item>
      public final val trigger: DeferredHolder<Item, Item>

      init {
         this.name = name
         this.barrel = barrel
         this.action = action
         this.spring = spring
         this.trigger = trigger
      }

      public operator fun component1(): String {
         return this.name
      }

      public operator fun component2(): DeferredHolder<Item, Item> {
         return this.barrel
      }

      public operator fun component3(): DeferredHolder<Item, Item> {
         return this.action
      }

      public operator fun component4(): DeferredHolder<Item, Item> {
         return this.spring
      }

      public operator fun component5(): DeferredHolder<Item, Item> {
         return this.trigger
      }

      public fun copy(
         name: String = this.name,
         barrel: DeferredHolder<Item, Item> = this.barrel,
         action: DeferredHolder<Item, Item> = this.action,
         spring: DeferredHolder<Item, Item> = this.spring,
         trigger: DeferredHolder<Item, Item> = this.trigger
      ): com.atsuishio.superbwarfare.init.ModItems.Materials {
         return ModItems.Materials(name, barrel, action, spring, trigger)
      }

      public override fun toString(): String {
         return "Materials(name=${this.name}, barrel=${this.barrel}, action=${this.action}, spring=${this.spring}, trigger=${this.trigger})"
      }

      public override fun hashCode(): Int {
         return (((this.name.hashCode() * 31 + this.barrel.hashCode()) * 31 + this.action.hashCode()) * 31 + this.spring.hashCode()) * 31
            + this.trigger.hashCode()
         }

      public override operator fun equals(other: Any?): Boolean {
         label46@
         if (this === other) {
            return true
         } else {
            return other is ModItems.Materials
               && this.name == (other as ModItems.Materials).name
               && this.barrel == (other as ModItems.Materials).barrel
               && this.action == (other as ModItems.Materials).action
               && this.spring == (other as ModItems.Materials).spring
               && this.trigger == (other as ModItems.Materials).trigger
            }
      }
   }
}
