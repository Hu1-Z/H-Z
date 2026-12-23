package com.atsuishio.superbwarfare.config.server

import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.EntityType
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue
import net.neoforged.neoforge.common.ModConfigSpec.Builder
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue
import net.neoforged.neoforge.common.ModConfigSpec.IntValue
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nVehicleConfig.kt\nKotlin\n*S Kotlin\n*F\n+ 1 VehicleConfig.kt\ncom/atsuishio/superbwarfare/config/server/VehicleConfig\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 ServerConfig.kt\ncom/atsuishio/superbwarfare/config/ServerConfigKt\n+ 4 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,243:1\n1869#2,2:244\n1869#2:246\n1563#2:247\n1634#2,3:248\n1870#2:251\n8#3:252\n8#3:253\n8#3:254\n8#3:255\n8#3:256\n8#3:258\n8#3:259\n8#3:260\n8#3:261\n8#3:262\n8#3:263\n8#3:264\n8#3:265\n8#3:266\n8#3:267\n8#3:268\n8#3:269\n8#3:270\n8#3:271\n8#3:272\n8#3:273\n8#3:274\n8#3:275\n8#3:276\n1#4:257\n*S KotlinDebug\n*F\n+ 1 VehicleConfig.kt\ncom/atsuishio/superbwarfare/config/server/VehicleConfig\n*L\n215#1:244,2\n230#1:246\n231#1:247\n231#1:248,3\n230#1:251\n10#1:252\n20#1:253\n27#1:254\n34#1:255\n41#1:256\n49#1:258\n56#1:259\n63#1:260\n70#1:261\n77#1:262\n84#1:263\n91#1:264\n98#1:265\n105#1:266\n112#1:267\n119#1:268\n126#1:269\n135#1:270\n142#1:271\n149#1:272\n176#1:273\n183#1:274\n192#1:275\n199#1:276\n*E\n"])
public object VehicleConfig {
   @JvmField
   @NotNull
   public final val COLLISION_DESTROY_SOFT_BLOCKS: BooleanValue

   @JvmField
   @NotNull
   public final val COLLISION_DESTROY_NORMAL_BLOCKS: BooleanValue

   @JvmField
   @NotNull
   public final val COLLISION_DESTROY_HARD_BLOCKS: BooleanValue

   @JvmField
   @NotNull
   public final val COLLISION_DESTROY_BLOCKS_BEASTLY: BooleanValue

   @JvmField
   @NotNull
   public final val COLLISION_ENTITY_WHITELIST: ConfigValue<MutableList<out String>>

   @JvmField
   @NotNull
   public final val VEHICLE_ITEM_PICKUP: BooleanValue

   @JvmField
   @NotNull
   public final val VEHICLE_CHUNK_LOADING: BooleanValue

   @JvmField
   @NotNull
   public final val SAME_TEAM_ENTER_VEHICLE: BooleanValue

   @JvmField
   @NotNull
   public final val COLLECT_DROPS_BY_CRASHING: BooleanValue

   @JvmField
   @NotNull
   public final val VEHICLE_INFO_DISPLAY_DISTANCE: IntValue

   @JvmField
   @NotNull
   public final val SELF_EXPLOSION_DAMAGE: IntValue

   @JvmField
   @NotNull
   public final val SELF_EXPLOSION_COUNT: IntValue

   @JvmField
   @NotNull
   public final val AIR_CRASH_EXPLOSION_DAMAGE: IntValue

   @JvmField
   @NotNull
   public final val AIR_CRASH_EXPLOSION_COUNT: IntValue

   @JvmField
   @NotNull
   public final val TURRET_WRECKAGE_LOOT_RATE: DoubleValue

   @JvmField
   @NotNull
   public final val SCAN_WHITE_LIST: ConfigValue<MutableList<out String>>

   @JvmField
   @NotNull
   public final val TOW_MAX_DISTANCE: IntValue

   @JvmField
   @NotNull
   public final val TOW_PULL_DISTANCE: IntValue

   @JvmField
   @NotNull
   public final val TOW_BREAK_DISTANCE: IntValue

   @JvmField
   @NotNull
   public final val TOW_BLACK_LIST: ConfigValue<MutableList<out String>>

   @JvmField
   @NotNull
   public final val TOW_BAR_EXTRA_LENGTH: IntValue

   @JvmField
   @NotNull
   public final val REPAIR_COOLDOWN: IntValue

   @JvmField
   @NotNull
   public final val REPAIR_AMOUNT: DoubleValue

   @JvmField
   @NotNull
   public final val PASSENGER_Y_OFFSET: ConfigValue<MutableList<out String>>

   @JvmStatic
   public fun inConfigList(type: EntityType<*>, list: List<String>): Boolean {
      val var10000: ResourceLocation = BuiltInRegistries.ENTITY_TYPE.getKey(type)
      val path: ResourceLocation = var10000

      for (`element$iv` in list) {
         val it: java.lang.String = `element$iv` as java.lang.String
         if (StringsKt.contains$default(`element$iv` as java.lang.String, ":*", false, 2, null)) {
            val namespace: java.lang.String = StringsKt.split$default(it, arrayOf(":*"), false, 0, 6, null).get(0) as java.lang.String
            val var12: java.lang.String = path.toString()
            if (StringsKt.startsWith$default(var12, namespace, false, 2, null)) {
               return true
            }
         } else if (it == path.toString()) {
            return true
         }
      }

      return false
   }

   @JvmStatic
   public fun getPassengerYOffset(type: EntityType<*>): Double {
      val var10000: ResourceLocation = BuiltInRegistries.ENTITY_TYPE.getKey(type)
      val var21: java.lang.String = var10000.toString()
      val pathStr: java.lang.String = var21
      val var22: Any = PASSENGER_Y_OFFSET.get()

      for (`element$iv` in var22 as java.lang.Iterable) {
         val entry: java.lang.String = `element$iv` as java.lang.String
         val var20: java.lang.Iterable = StringsKt.split$default(entry, arrayOf(","), false, 0, 6, null)
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var20, 10))

         for (`item$iv$iv` in var20) {
            `destination$iv$iv`.add(StringsKt.trim(`item$iv$iv` as java.lang.String).toString())
         }

         val parts: java.util.List = `destination$iv$iv` as java.util.List
         if ((`destination$iv$iv` as java.util.List).size() >= 2 && (`destination$iv$iv` as java.util.List).get(0) == pathStr) {
            val var24: java.lang.Double = StringsKt.toDoubleOrNull(parts.get(1) as java.lang.String)
            return var24 ?: 0.0
         }
      }

      return 0.0
   }

   @JvmStatic
   public fun inScanList(type: EntityType<*>): Boolean {
      val var10001: Any = SCAN_WHITE_LIST.get()
      return inConfigList(type, var10001 as MutableList<java.lang.String>)
   }

   @JvmStatic
   fun {
      var `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`: Builder = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.push("vehicle")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.push("collision")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("Allows vehicles to destroy soft blocks via collision")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("是否允许载具撞坏柔软方块")
      var var10000: BooleanValue = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.define("collision_destroy_soft_blocks", false)
      COLLISION_DESTROY_SOFT_BLOCKS = (var10000 as ConfigValue) as BooleanValue
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("Allows vehicles to destroy normal blocks via collision")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("是否允许载具撞坏普通方块")
      var10000 = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.define("collision_destroy_normal_blocks", false)
      COLLISION_DESTROY_NORMAL_BLOCKS = (var10000 as ConfigValue) as BooleanValue
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("Allows vehicles to destroy hard blocks via collision")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("是否允许载具撞坏坚硬方块")
      var10000 = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.define("collision_destroy_hard_blocks", false)
      COLLISION_DESTROY_HARD_BLOCKS = (var10000 as ConfigValue) as BooleanValue
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("Allows vehicles to destroy blocks via collision like a beast")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("是否开启载具野兽撞击模式（只看方块硬度）")
      var10000 = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.define("collision_destroy_blocks_beastly", false)
      COLLISION_DESTROY_BLOCKS_BEASTLY = (var10000 as ConfigValue) as BooleanValue
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("List of entities that can be damaged by collision")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("能够被载具撞击的实体白名单")
      var var3: ConfigValue = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.defineList("collision_entity_whitelist", CollectionsKt.emptyList(), { 
         ""
      }, { it: Any ->
         it is java.lang.String
      })
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.pop()
      COLLISION_ENTITY_WHITELIST = var3
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("Allow vehicles to pick up items")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("是否允许载具拾取物品")
      var10000 = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.define("vehicle_item_pickup", true)
      VEHICLE_ITEM_PICKUP = (var10000 as ConfigValue) as BooleanValue
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("Allow certain vehicles to load chunks")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("是否允许部分载具加载区块")
      var10000 = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.define("vehicle_chunk_loading", true)
      VEHICLE_CHUNK_LOADING = (var10000 as ConfigValue) as BooleanValue
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("Set true to allow only entities in same team to enter vehicle")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("是否仅允许同队伍玩家进入同一辆载具")
      var10000 = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.define("same_team_enter_vehicle", true)
      SAME_TEAM_ENTER_VEHICLE = (var10000 as ConfigValue) as BooleanValue
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("Allow vehicles to collect drops after killing other entities by crashing")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("是否允许载具撞击击杀生物后，自动拾取掉落物")
      var10000 = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.define("collect_drops_by_crashing", true)
      COLLECT_DROPS_BY_CRASHING = (var10000 as ConfigValue) as BooleanValue
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("Within this distance, the vehicle info will be displayed at client side")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("载具信息显示的最大距离")
      val var89: IntValue = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.defineInRange("vehicle_info_display_distance", 196, 0, 1024)
      VEHICLE_INFO_DISPLAY_DISTANCE = (var89 as ConfigValue) as IntValue
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("The damage of self explosion when a vehicle is destroyed")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("载具被击毁时，乘客受到的伤害")
      val var90: IntValue = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.defineInRange("self_explosion_damage", 114514, 0, Integer.MAX_VALUE)
      SELF_EXPLOSION_DAMAGE = (var90 as ConfigValue) as IntValue
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("The damage count of self explosion when a vehicle is destroyed")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("载具被击毁时，对乘客造成的伤害次数")
      val var91: IntValue = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.defineInRange("self_explosion_count", 5, 0, 100)
      SELF_EXPLOSION_COUNT = (var91 as ConfigValue) as IntValue
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("The air crash damage when an aircraft is destroyed")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("飞行载具坠机时，乘客受到的伤害")
      val var92: IntValue = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.defineInRange("air_crash_explosion_damage", 114514, 0, Integer.MAX_VALUE)
      AIR_CRASH_EXPLOSION_DAMAGE = (var92 as ConfigValue) as IntValue
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("The air crash damage count when an aircraft is destroyed")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("飞行载具坠机时，对乘客造成的伤害次数")
      val var93: IntValue = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.defineInRange("air_crash_explosion_count", 5, 0, 100)
      AIR_CRASH_EXPLOSION_COUNT = (var93 as ConfigValue) as IntValue
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("The rate of recycling loot items from turret wreckage")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("从载具炮塔残骸中回收的材料比例")
      val var94: DoubleValue = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.defineInRange("turret_wreckage_loot_rate", 0.3, 0.0, 1.0)
      TURRET_WRECKAGE_LOOT_RATE = (var94 as ConfigValue) as DoubleValue
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("List of entity types that can be scanned by radar")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("能够被雷达扫描的实体类型白名单")
      val var95: ConfigValue = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.defineList("scan_white_list", CollectionsKt.listOf("ywzj_vehicle:*"), { 
         ""
      }, { it: Any ->
         true
      })
      SCAN_WHITE_LIST = var95
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.push("towing")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("Maximum straight-line distance for towing two vehicles together")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("两个载具能被拖绳连接的最大直线距离（格）")
      val var96: IntValue = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.defineInRange("tow_max_distance", 16, 1, 512)
      TOW_MAX_DISTANCE = (var96 as ConfigValue) as IntValue
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("Minimum distance before a towing vehicle starts pulling the towed vehicle")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("牵引载具开始拉动被牵引载具的最小距离（格）")
      val var97: IntValue = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.defineInRange("tow_pull_distance", 10, 5, 512)
      TOW_PULL_DISTANCE = (var97 as ConfigValue) as IntValue
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment(
         "Maximum distance that towline breaks when a vehicle is pulling the towed vehicle. Set to 0 to make it unbreakable"
      )
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("拖绳会断裂的最大距离（格），设置成0则不会断裂")
      val var98: IntValue = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.defineInRange("tow_break_distance", 0, 0, Integer.MAX_VALUE)
      TOW_BREAK_DISTANCE = (var98 as ConfigValue) as IntValue
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("List of entity types that can not be towed by vehicle")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("不能被载具牵引的实体类型名单")
      val var99: ConfigValue = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.defineList(
         "tow_black_list",
         CollectionsKt.listOf(
            arrayOf(
               "minecraft:experience_orb",
               "minecraft:primed_tnt",
               "minecraft:ender_pearl",
               "minecraft:interaction",
               "minecraft:marker",
               "minecraft:end_crystal",
               "minecraft:evoker_fangs",
               "minecraft:eye_of_ender",
               "minecraft:falling_block",
               "mts:builder_rendering",
               "evilcraft:vengeance_spirit",
               "touhou_little_maid:power_point",
               "create:carriage_contraption",
               "create:stationary_contraption",
               "create:gantry_contraption",
               "create:super_glue",
               "zombiekit:flares"
            )
         ),
         { it: Any ->
            true
         }
      )
      TOW_BLACK_LIST = var99
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("The extra length of tow bar")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("牵引杆的额外长度（格）")
      val itx: IntValue = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.defineInRange("tow_bar_extra_length", 2, 0, 512)
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.pop()
      TOW_BAR_EXTRA_LENGTH = (itx as ConfigValue) as IntValue
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.push("repair")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("The default cooldown of vehicle repair. Set a negative value to disable vehicle repair")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("载具自动回血的触发时间，设置为负数时禁用自动回血")
      val var100: IntValue = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.defineInRange("repair_cooldown", 200, -1, 100000000)
      REPAIR_COOLDOWN = (var100 as ConfigValue) as IntValue
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("The default amount of health restored per tick when a vehicle is self-repairing")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("载具每游戏刻自动回血的数值")
      val itxx: DoubleValue = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.defineInRange("repair_amount", 0.05, -1.0E8, 1.0E8)
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.pop()
      REPAIR_AMOUNT = (itxx as ConfigValue) as DoubleValue
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434` = SERVER_CONFIG_BUILDER
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("Per-entity Y offset for passenger seating position")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("各实体在载具座位上的Y轴偏移量")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("Format: \"entity_registry_name, offset\"")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("格式: \"entity_registry_name, offset\"")
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.comment("Example: [\"touhou_little_maid:maid, 0.75\", \"minecraft:player, -0.2\"]")
      var3 = `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.defineList("passenger_y_offset", CollectionsKt.listOf("touhou_little_maid:maid, 0.75"), { 
         ""
      }, { it: Any ->
         it is java.lang.String
      })
      `$this$PASSENGER_Y_OFFSET_u24lambda_u2434`.pop()
      PASSENGER_Y_OFFSET = var3
   }
}
