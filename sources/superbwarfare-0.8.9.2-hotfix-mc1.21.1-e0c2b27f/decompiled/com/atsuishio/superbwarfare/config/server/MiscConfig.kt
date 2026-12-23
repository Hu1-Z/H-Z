package com.atsuishio.superbwarfare.config.server

import kotlin.jvm.internal.SourceDebugExtension
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue
import net.neoforged.neoforge.common.ModConfigSpec.Builder
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue
import net.neoforged.neoforge.common.ModConfigSpec.IntValue
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nMiscConfig.kt\nKotlin\n*S Kotlin\n*F\n+ 1 MiscConfig.kt\ncom/atsuishio/superbwarfare/config/server/MiscConfig\n+ 2 ServerConfig.kt\ncom/atsuishio/superbwarfare/config/ServerConfigKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,170:1\n8#2:171\n8#2:172\n8#2:173\n8#2:174\n8#2:175\n8#2:176\n8#2:177\n8#2:178\n8#2:179\n8#2:180\n8#2:181\n8#2:182\n8#2:183\n8#2:184\n8#2:185\n8#2:186\n8#2:187\n8#2:188\n8#2:189\n8#2:190\n8#2:191\n8#2:193\n8#2:194\n1#3:192\n*S KotlinDebug\n*F\n+ 1 MiscConfig.kt\ncom/atsuishio/superbwarfare/config/server/MiscConfig\n*L\n7#1:171\n16#1:172\n23#1:173\n30#1:174\n37#1:175\n44#1:176\n51#1:177\n58#1:178\n65#1:179\n72#1:180\n79#1:181\n86#1:182\n93#1:183\n100#1:184\n107#1:185\n114#1:186\n121#1:187\n130#1:188\n137#1:189\n144#1:190\n151#1:191\n158#1:193\n165#1:194\n*E\n"])
public object MiscConfig {
   @JvmField
   @NotNull
   public final val SEND_KILL_FEEDBACK: BooleanValue

   @JvmField
   @NotNull
   public final val FORCE_DAMAGE_MODE: BooleanValue

   @JvmField
   @NotNull
   public final val DROP_AMMO_BOX: BooleanValue

   @JvmField
   @NotNull
   public final val DEFAULT_ARMOR_LEVEL: IntValue

   @JvmField
   @NotNull
   public final val MILITARY_ARMOR_LEVEL: IntValue

   @JvmField
   @NotNull
   public final val HEAVY_MILITARY_ARMOR_LEVEL: IntValue

   @JvmField
   @NotNull
   public final val ARMOR_POINT_PER_LEVEL: IntValue

   @JvmField
   @NotNull
   public final val CHARGING_STATION_MAX_ENERGY: IntValue

   @JvmField
   @NotNull
   public final val CHARGING_STATION_GENERATE_SPEED: IntValue

   @JvmField
   @NotNull
   public final val CHARGING_STATION_TRANSFER_SPEED: IntValue

   @JvmField
   @NotNull
   public final val CHARGING_STATION_CHARGE_RADIUS: IntValue

   @JvmField
   @NotNull
   public final val CHARGING_STATION_DEFAULT_FUEL_TIME: IntValue

   @JvmField
   @NotNull
   public final val ARTILLERY_INDICATOR_LIST_SIZE: IntValue

   @JvmField
   @NotNull
   public final val MINE_HITBOX_INVISIBLE: BooleanValue

   @JvmField
   @NotNull
   public final val BLUEPRINT_RESEARCH_TABLE_MAX_FUEL: IntValue

   @JvmField
   @NotNull
   public final val STEEL_COIL_AWAKE_PERCENTAGE: DoubleValue

   @JvmField
   @NotNull
   public final val THROW_MEDICAL_KIT: BooleanValue

   @JvmField
   @NotNull
   public final val MEDICAL_KIT_HEAL_AMOUNT: IntValue

   @JvmField
   @NotNull
   public final val MEDICAL_KIT_HEAL_PERCENTAGE: DoubleValue

   @JvmField
   @NotNull
   public final val MEDICAL_KIT_ENTITY_HEAL_AMOUNT: IntValue

   @JvmField
   @NotNull
   public final val MEDICAL_KIT_ENTITY_HEAL_PERCENTAGE: DoubleValue

   @JvmField
   @NotNull
   public final val HIDE_COMBAT_HUD: BooleanValue

   @JvmField
   @NotNull
   public final val SMOKE_HIDE_TARGET: BooleanValue

   @JvmStatic
   fun {
      var `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`: Builder = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.push("misc")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("Set true to enable kill feedback sending")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("是否在服务端启用击杀提示播报")
      var var10000: BooleanValue = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.define("send_kill_feedback", true)
      SEND_KILL_FEEDBACK = (var10000 as ConfigValue) as BooleanValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("Set true to enable force damage")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("是否开启强制伤害模式")
      var10000 = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.define("force_damage_mode", false)
      FORCE_DAMAGE_MODE = (var10000 as ConfigValue) as BooleanValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("Whether to drop an ammo box after the player dies")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("玩家在死亡时，是否掉落弹药")
      var10000 = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.define("drop_ammo_box", false)
      DROP_AMMO_BOX = (var10000 as ConfigValue) as BooleanValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("The default maximum armor level for normal armors")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("普通护甲能加的防弹插板数量")
      val var76: IntValue = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.defineInRange("default_armor_level", 1, 0, 10000000)
      DEFAULT_ARMOR_LEVEL = (var76 as ConfigValue) as IntValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("The maximum armor level for armors with superbwarfare:military_armor tag")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("军事护甲能加的防弹插板数量")
      val var77: IntValue = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.defineInRange("military_armor_level", 2, 0, 10000000)
      MILITARY_ARMOR_LEVEL = (var77 as ConfigValue) as IntValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment(
         "The maximum armor level for armors with superbwarfare:military_armor_heavy tag(will override superbwarfare:military_armor tag!)"
      )
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("重型护甲能加的防弹插板数量")
      val var78: IntValue = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.defineInRange("heavy_military_armor_level", 3, 0, 10000000)
      HEAVY_MILITARY_ARMOR_LEVEL = (var78 as ConfigValue) as IntValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("The points per level for armor plate")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("防弹插板提供的伤害吸收量")
      val var79: IntValue = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.defineInRange("armor_point_per_level", 15, 0, 10000000)
      ARMOR_POINT_PER_LEVEL = (var79 as ConfigValue) as IntValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("Max energy storage of charging station")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("充电站的最大存储能量")
      val var80: IntValue = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.defineInRange("charging_station_max_energy", 4000000, 1, Integer.MAX_VALUE)
      CHARGING_STATION_MAX_ENERGY = (var80 as ConfigValue) as IntValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("How much FE energy can charging station generate per tick")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("充电站每游戏刻的发电数量")
      val var81: IntValue = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.defineInRange("charging_station_generate_speed", 128, 1, Integer.MAX_VALUE)
      CHARGING_STATION_GENERATE_SPEED = (var81 as ConfigValue) as IntValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("How much FE energy can charging station transfer per tick")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("充电站每游戏刻的最大传输能量数值")
      val var82: IntValue = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.defineInRange("charging_station_transfer_speed", 100000, 1, Integer.MAX_VALUE)
      CHARGING_STATION_TRANSFER_SPEED = (var82 as ConfigValue) as IntValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("The charging radius of the charging station")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("充电站的最大传输能量范围")
      val var83: IntValue = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.defineInRange("charging_station_charge_radius", 8, 0, 128)
      CHARGING_STATION_CHARGE_RADIUS = (var83 as ConfigValue) as IntValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("The default fuel time of the charging station")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("充电站的默认燃料燃烧时长")
      val var84: IntValue = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.defineInRange("charging_station_default_fuel_time", 1600, 1, Integer.MAX_VALUE)
      CHARGING_STATION_DEFAULT_FUEL_TIME = (var84 as ConfigValue) as IntValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("The max size of artillery indicator binding list")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("火炮指示器的最大绑定数量")
      val var85: IntValue = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.defineInRange("artillery_indicator_list_size", 32, 1, Integer.MAX_VALUE)
      ARTILLERY_INDICATOR_LIST_SIZE = (var85 as ConfigValue) as IntValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("Set true to make mine hitbox invisible")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("是否隐藏地雷的碰撞箱")
      var10000 = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.define("mine_hitbox_invisible", false)
      MINE_HITBOX_INVISIBLE = (var10000 as ConfigValue) as BooleanValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("The max fuel count of blueprint research table")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("蓝图研究台的最大燃料值")
      val var87: IntValue = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.defineInRange("blueprint_research_table_max_fuel", 8, 1, 128)
      BLUEPRINT_RESEARCH_TABLE_MAX_FUEL = (var87 as ConfigValue) as IntValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("The minimum health percentage for activating steel coils")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("激怒钢卷所需的最小生命值比例")
      val var88: DoubleValue = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.defineInRange("steel_coil_awake_percentage", 0.99, 0.0, 1.0)
      STEEL_COIL_AWAKE_PERCENTAGE = (var88 as ConfigValue) as DoubleValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.push("medical kit")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("Set true to enable player throwing medical kits")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("是否允许玩家投掷医疗包")
      var10000 = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.define("throw_medical_kit", true)
      THROW_MEDICAL_KIT = (var10000 as ConfigValue) as BooleanValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("The healing value of using medical kits")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("使用医疗包的固定治疗数值")
      val var90: IntValue = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.defineInRange("medical_kit_heal_amount", 5, 0, Integer.MAX_VALUE)
      MEDICAL_KIT_HEAL_AMOUNT = (var90 as ConfigValue) as IntValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("The percentage of the player's health restored using the medical kit")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("使用医疗包治疗的玩家生命值比例")
      val var91: DoubleValue = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.defineInRange("medical_kit_heal_percentage", 0.25, 0.0, 1.0)
      MEDICAL_KIT_HEAL_PERCENTAGE = (var91 as ConfigValue) as DoubleValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("The healing value of picking up medical kit entity")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("拾取医疗包实体的固定治疗数值")
      val var92: IntValue = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.defineInRange("medical_kit_entity_heal_amount", 5, 0, Integer.MAX_VALUE)
      MEDICAL_KIT_ENTITY_HEAL_AMOUNT = (var92 as ConfigValue) as IntValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("The percentage of the player's health restored picking up medical kit entity")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("拾取医疗包实体治疗的玩家生命值比例")
      val var3: DoubleValue = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.defineInRange("medical_kit_entity_heal_percentage", 0.25, 0.0, 1.0)
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.pop()
      MEDICAL_KIT_ENTITY_HEAL_PERCENTAGE = (var3 as ConfigValue) as DoubleValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("Set true to hide all combat HUD elements (crosshair, hit markers, kill indicators, lock-on frames)")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("是否隐藏所有战斗HUD元素（准星、命中标记、击杀指示器、锁定框）")
      var10000 = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.define("hide_combat_hud", false)
      HIDE_COMBAT_HUD = (var10000 as ConfigValue) as BooleanValue
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424` = SERVER_CONFIG_BUILDER
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("Set true to allow smoke to prevent entities from being set as target")
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.comment("是否允许烟雾弹消除生物仇恨")
      val itx: BooleanValue = `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.define("smoke_hide_target", false)
      `$this$SMOKE_HIDE_TARGET_u24lambda_u2424`.pop()
      SMOKE_HIDE_TARGET = (itx as ConfigValue) as BooleanValue
   }
}
