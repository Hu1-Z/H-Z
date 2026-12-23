package com.atsuishio.superbwarfare.config.client

import kotlin.jvm.internal.SourceDebugExtension
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue
import net.neoforged.neoforge.common.ModConfigSpec.Builder
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue
import net.neoforged.neoforge.common.ModConfigSpec.IntValue
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nDisplayConfig.kt\nKotlin\n*S Kotlin\n*F\n+ 1 DisplayConfig.kt\ncom/atsuishio/superbwarfare/config/client/DisplayConfig\n+ 2 ClientConfig.kt\ncom/atsuishio/superbwarfare/config/ClientConfigKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,176:1\n8#2:177\n8#2:178\n8#2:179\n8#2:180\n8#2:181\n8#2:182\n8#2:183\n8#2:184\n8#2:185\n8#2:186\n8#2:187\n8#2:188\n8#2:189\n8#2:190\n8#2:191\n8#2:192\n8#2:193\n8#2:194\n8#2:195\n8#2:196\n8#2:197\n8#2:198\n8#2:199\n8#2:200\n1#3:201\n*S KotlinDebug\n*F\n+ 1 DisplayConfig.kt\ncom/atsuishio/superbwarfare/config/client/DisplayConfig\n*L\n8#1:177\n17#1:178\n24#1:179\n31#1:180\n38#1:181\n45#1:182\n52#1:183\n59#1:184\n66#1:185\n73#1:186\n80#1:187\n87#1:188\n94#1:189\n101#1:190\n108#1:191\n115#1:192\n122#1:193\n129#1:194\n136#1:195\n143#1:196\n150#1:197\n157#1:198\n164#1:199\n171#1:200\n*E\n"])
public object DisplayConfig {
   @JvmField
   @NotNull
   public final val ENABLE_GUN_LOD: BooleanValue

   @JvmField
   @NotNull
   public final val VEHICLE_LOD_DISTANCE: IntValue

   @JvmField
   @NotNull
   public final val WEAPON_HUD_X_OFFSET: IntValue

   @JvmField
   @NotNull
   public final val WEAPON_HUD_Y_OFFSET: IntValue

   @JvmField
   @NotNull
   public final val ENABLE_HEAT_BAR_HUD: BooleanValue

   @JvmField
   @NotNull
   public final val HEAT_BAR_HUD_X_OFFSET: IntValue

   @JvmField
   @NotNull
   public final val HEAT_BAR_HUD_Y_OFFSET: IntValue

   @JvmField
   @NotNull
   public final val KILL_INDICATION: BooleanValue

   @JvmField
   @NotNull
   public final val AMMO_HUD: BooleanValue

   @JvmField
   @NotNull
   public final val ADVANCED_AMMO_HUD: BooleanValue

   @JvmField
   @NotNull
   public final val VEHICLE_INFO: BooleanValue

   @JvmField
   @NotNull
   public final val IFF_HUD: BooleanValue

   @JvmField
   @NotNull
   public final val FLOAT_CROSS_HAIR: BooleanValue

   @JvmField
   @NotNull
   public final val CAMERA_ROTATE: BooleanValue

   @JvmField
   @NotNull
   public final val ARMOR_PLATE_HUD: BooleanValue

   @JvmField
   @NotNull
   public final val STAMINA_HUD: BooleanValue

   @JvmField
   @NotNull
   public final val DOG_TAG_NAME_VISIBLE: BooleanValue

   @JvmField
   @NotNull
   public final val DOG_TAG_ICON_VISIBLE: BooleanValue

   @JvmField
   @NotNull
   public final val WEAPON_SCREEN_SHAKE: IntValue

   @JvmField
   @NotNull
   public final val EXPLOSION_SCREEN_SHAKE: IntValue

   @JvmField
   @NotNull
   public final val SHOCK_SCREEN_SHAKE: IntValue

   @JvmField
   @NotNull
   public final val ENABLE_VERSION_CHECK_WARNING: BooleanValue

   @JvmField
   @NotNull
   public final val ENABLE_FIRE_FLASH_LIGHT: BooleanValue

   @JvmField
   @NotNull
   public final val TACTICAL_MAP_ZOOM: DoubleValue

   @JvmStatic
   fun {
      var `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`: Builder = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.push("display")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("Set true to enable gun lod")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("是否启用枪械低模")
      var var10000: BooleanValue = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.define("enable_gun_lod", false)
      ENABLE_GUN_LOD = (var10000 as ConfigValue) as BooleanValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("The global LOD distance for rendering vehicles. Set -1 to disable this config")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("渲染载具低模的最小全局距离，设置为-1则不生效")
      val var75: IntValue = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.defineInRange("vehicle_lod_distance", 64, -1, Integer.MAX_VALUE)
      VEHICLE_LOD_DISTANCE = (var75 as ConfigValue) as IntValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("The x offset of weapon hud")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("枪械HUD的水平方向偏移量")
      val var76: IntValue = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.defineInRange("weapon_hud_x_offset", 0, -1000, 1000)
      WEAPON_HUD_X_OFFSET = (var76 as ConfigValue) as IntValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("The y offset of weapon hud")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("枪械HUD的竖直方向偏移量")
      val var77: IntValue = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.defineInRange("weapon_hud_y_offset", 0, -1000, 1000)
      WEAPON_HUD_Y_OFFSET = (var77 as ConfigValue) as IntValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("Set true to enable heat bar hud")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("是否启用武器过热条HUD")
      var10000 = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.define("enable_heat_bar_hud", true)
      ENABLE_HEAT_BAR_HUD = (var10000 as ConfigValue) as BooleanValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("The x offset of heat bar hud")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("武器过热条HUD的水平偏移量")
      val var79: IntValue = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.defineInRange("heat_bar_hud_x_offset", 0, -1000, 1000)
      HEAT_BAR_HUD_X_OFFSET = (var79 as ConfigValue) as IntValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("The y offset of heat bar hud")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("武器过热条HUD的竖直偏移量")
      val var80: IntValue = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.defineInRange("heat_bar_hud_y_offset", 0, -1000, 1000)
      HEAT_BAR_HUD_Y_OFFSET = (var80 as ConfigValue) as IntValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("Set true if you want to show kill indication while killing an entity")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("是否开启准星周围的击杀提示")
      var10000 = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.define("kill_indication", true)
      KILL_INDICATION = (var10000 as ConfigValue) as BooleanValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("Set true to show ammo and gun info on HUD")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("是否开启枪械和弹药HUD")
      var10000 = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.define("ammo_hud", true)
      AMMO_HUD = (var10000 as ConfigValue) as BooleanValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("Set true to show advanced ammo info on HUD")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("是否开启高级弹药显示HUD（显示弹种）")
      var10000 = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.define("advanced_ammo_hud", true)
      ADVANCED_AMMO_HUD = (var10000 as ConfigValue) as BooleanValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("Set true to display vehicle info when aiming at a vehicle")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("是否开启看向载具时的信息显示")
      var10000 = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.define("vehicle_info", true)
      VEHICLE_INFO = (var10000 as ConfigValue) as BooleanValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("Set true to display IFF HUD")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("是否开启敌我识别装置位置HUD")
      var10000 = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.define("iff_hud", true)
      IFF_HUD = (var10000 as ConfigValue) as BooleanValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("Set true to enable float cross hair")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("是否开启浮动准星")
      var10000 = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.define("float_cross_hair", true)
      FLOAT_CROSS_HAIR = (var10000 as ConfigValue) as BooleanValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("Set true to enable camera rotate when holding a gun")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("是否开启持枪时视角晃动")
      var10000 = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.define("camera_rotate", true)
      CAMERA_ROTATE = (var10000 as ConfigValue) as BooleanValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("Set true to enable armor plate hud")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("是否开启护甲板HUD")
      var10000 = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.define("armor_plate_hud", true)
      ARMOR_PLATE_HUD = (var10000 as ConfigValue) as BooleanValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("Set true to enable stamina hud")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("是否开启耐力条HUD")
      var10000 = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.define("stamina_hud", true)
      STAMINA_HUD = (var10000 as ConfigValue) as BooleanValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("Set true to show the name of dog tag in kill messages")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("是否开启击杀提示的狗牌名称显示")
      var10000 = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.define("dog_tag_name_visible", true)
      DOG_TAG_NAME_VISIBLE = (var10000 as ConfigValue) as BooleanValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("Set true to show the icon of dog tag in kill messages")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("是否开启击杀提示的狗牌图标显示")
      var10000 = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.define("dog_tag_icon_visible", false)
      DOG_TAG_ICON_VISIBLE = (var10000 as ConfigValue) as BooleanValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("The strength of screen shaking while firing with a weapon")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("使用武器开火时的屏幕晃动强度")
      val var92: IntValue = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.defineInRange("weapon_screen_shake", 100, 0, 100)
      WEAPON_SCREEN_SHAKE = (var92 as ConfigValue) as IntValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("The strength of screen shaking while exploding")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("爆炸时的屏幕晃动强度")
      val var93: IntValue = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.defineInRange("explosion_screen_shake", 100, 0, 100)
      EXPLOSION_SCREEN_SHAKE = (var93 as ConfigValue) as IntValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("The strength of screen shaking when shocked")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("被麻痹时的屏幕晃动强度")
      val var94: IntValue = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.defineInRange("shock_screen_shake", 100, 0, 100)
      SHOCK_SCREEN_SHAKE = (var94 as ConfigValue) as IntValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("Set true to enable version check warning when version of this mod has been changed")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("是否启用版本检查警告")
      var10000 = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.define("enable_version_check_warning", true)
      ENABLE_VERSION_CHECK_WARNING = (var10000 as ConfigValue) as BooleanValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("Set true to enable flashlights when firing")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("是否启用开火时照明效果")
      var10000 = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.define("enable_fire_flash_light", true)
      ENABLE_FIRE_FLASH_LIGHT = (var10000 as ConfigValue) as BooleanValue
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424` = CLIENT_CONFIG_BUILDER
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("Zoom level for the tactical map (1=closest, 10=farthest)")
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.comment("战术地图缩放等级")
      val var3: DoubleValue = `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.defineInRange("tactical_map_zoom", 5.0, 0.05, 20.0)
      `$this$TACTICAL_MAP_ZOOM_u24lambda_u2424`.pop()
      TACTICAL_MAP_ZOOM = (var3 as ConfigValue) as DoubleValue
   }
}
