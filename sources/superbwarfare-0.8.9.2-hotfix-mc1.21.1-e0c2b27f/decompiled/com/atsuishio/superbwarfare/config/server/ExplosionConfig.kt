package com.atsuishio.superbwarfare.config.server

import kotlin.jvm.internal.SourceDebugExtension
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue
import net.neoforged.neoforge.common.ModConfigSpec.Builder
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue
import net.neoforged.neoforge.common.ModConfigSpec.IntValue
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nExplosionConfig.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ExplosionConfig.kt\ncom/atsuishio/superbwarfare/config/server/ExplosionConfig\n+ 2 ServerConfig.kt\ncom/atsuishio/superbwarfare/config/ServerConfigKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,223:1\n8#2:224\n8#2:225\n8#2:226\n8#2:227\n8#2:228\n8#2:229\n8#2:231\n8#2:232\n8#2:233\n8#2:234\n8#2:235\n8#2:236\n8#2:237\n8#2:238\n8#2:239\n8#2:240\n8#2:241\n8#2:242\n8#2:243\n8#2:244\n8#2:245\n8#2:246\n8#2:247\n8#2:248\n8#2:249\n8#2:250\n8#2:251\n8#2:252\n1#3:230\n*S KotlinDebug\n*F\n+ 1 ExplosionConfig.kt\ncom/atsuishio/superbwarfare/config/server/ExplosionConfig\n*L\n8#1:224\n17#1:225\n24#1:226\n31#1:227\n38#1:228\n47#1:229\n54#1:231\n63#1:232\n70#1:233\n79#1:234\n86#1:235\n93#1:236\n102#1:237\n109#1:238\n118#1:239\n125#1:240\n134#1:241\n141#1:242\n148#1:243\n157#1:244\n164#1:245\n173#1:246\n180#1:247\n187#1:248\n196#1:249\n203#1:250\n210#1:251\n217#1:252\n*E\n"])
public object ExplosionConfig {
   @JvmField
   @NotNull
   public final val EXPLOSION_PENETRATION_RATIO: IntValue

   @JvmField
   @NotNull
   public final val EXPLOSION_DESTROY: BooleanValue

   @JvmField
   @NotNull
   public final val EXTRA_EXPLOSION_EFFECT: BooleanValue

   @JvmField
   @NotNull
   public final val FRIENDLY_MINES: BooleanValue

   @JvmField
   @NotNull
   public final val RGO_GRENADE_EXPLOSION_DAMAGE: IntValue

   @JvmField
   @NotNull
   public final val RGO_GRENADE_EXPLOSION_RADIUS: IntValue

   @JvmField
   @NotNull
   public final val M67_GRENADE_EXPLOSION_DAMAGE: IntValue

   @JvmField
   @NotNull
   public final val M67_GRENADE_EXPLOSION_RADIUS: IntValue

   @JvmField
   @NotNull
   public final val C4_EXPLOSION_COUNTDOWN: IntValue

   @JvmField
   @NotNull
   public final val C4_EXPLOSION_DAMAGE: IntValue

   @JvmField
   @NotNull
   public final val C4_EXPLOSION_RADIUS: IntValue

   @JvmField
   @NotNull
   public final val CLAYMORE_EXPLOSION_DAMAGE: IntValue

   @JvmField
   @NotNull
   public final val CLAYMORE_EXPLOSION_RADIUS: IntValue

   @JvmField
   @NotNull
   public final val BLU_43_EXPLOSION_DAMAGE: IntValue

   @JvmField
   @NotNull
   public final val BLU_43_EXPLOSION_RADIUS: IntValue

   @JvmField
   @NotNull
   public final val EDD_EXPLOSION_DAMAGE: IntValue

   @JvmField
   @NotNull
   public final val EDD_EXPLOSION_RADIUS: IntValue

   @JvmField
   @NotNull
   public final val EDD_TRACE_RANGE: IntValue

   @JvmField
   @NotNull
   public final val TM_62_EXPLOSION_DAMAGE: IntValue

   @JvmField
   @NotNull
   public final val TM_62_EXPLOSION_RADIUS: IntValue

   @JvmField
   @NotNull
   public final val LUNGE_MINE_EXPLOSION_DAMAGE: IntValue

   @JvmField
   @NotNull
   public final val LUNGE_MINE_ATTACK_DAMAGE: IntValue

   @JvmField
   @NotNull
   public final val LUNGE_MINE_EXPLOSION_RADIUS: IntValue

   @JvmField
   @NotNull
   public final val PTKM_1R_EXPLOSION_DAMAGE: IntValue

   @JvmField
   @NotNull
   public final val PTKM_1R_EXPLOSION_RADIUS: IntValue

   @JvmField
   @NotNull
   public final val PTKM_1R_PROJECTILE_HIT_DAMAGE: IntValue

   @JvmField
   @NotNull
   public final val PTKM_1R_PROJECTILE_EXPLOSION_DAMAGE: IntValue

   @JvmField
   @NotNull
   public final val PTKM_1R_PROJECTILE_EXPLOSION_RADIUS: IntValue

   @JvmStatic
   fun {
      var `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`: Builder = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.push("explosion")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The percentage of explosion damage you take behind cover")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("躲在掩体后时受到的爆炸伤害比例")
      var var10000: IntValue = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("explosion_penetration_ratio", 15, 0, 100)
      EXPLOSION_PENETRATION_RATIO = (var10000 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("Set true to allow Explosion to destroy blocks")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("是否开启爆炸破坏方块")
      val var103: BooleanValue = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.define("explosion_destroy", true)
      EXPLOSION_DESTROY = (var103 as ConfigValue) as BooleanValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment(
         "Set true to enable extra explosion effect. For example, C4 and RPG will destroy blocks before explosion"
      )
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("是否开启额外破坏效果，例如C4和RPG弹头的破坏方块效果")
      val var104: BooleanValue = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.define("extra_explosion_effect", true)
      EXTRA_EXPLOSION_EFFECT = (var104 as ConfigValue) as BooleanValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("Set true to allow mines to ignore friendly entities")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("地雷等爆炸物是否会无视友方")
      val var105: BooleanValue = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.define("friendly_mines", true)
      FRIENDLY_MINES = (var105 as ConfigValue) as BooleanValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.push("RGO Grenade")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The explosion damage of RGO grenade")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("RGO手榴弹的爆炸伤害")
      var10000 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("rgo_grenade_explosion_damage", 90, 1, 10000000)
      RGO_GRENADE_EXPLOSION_DAMAGE = (var10000 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The explosion radius of RGO grenade")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("RGO手榴弹的爆炸半径")
      var var3: IntValue = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("rgo_grenade_explosion_radius", 5, 1, 50)
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.pop()
      RGO_GRENADE_EXPLOSION_RADIUS = (var3 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.push("M67 Grenade")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The explosion damage of M67 grenade")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("M67手榴弹的爆炸伤害")
      var10000 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("m67_grenade_explosion_damage", 120, 1, 10000000)
      M67_GRENADE_EXPLOSION_DAMAGE = (var10000 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The explosion radius of M67 grenade")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("M67手榴弹的爆炸半径")
      var3 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("m67_grenade_explosion_radius", 6, 1, 50)
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.pop()
      M67_GRENADE_EXPLOSION_RADIUS = (var3 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.push("C4")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The explosion countdown of C4")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("定时C4炸弹的爆炸倒计时")
      var10000 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("c4_explosion_countdown", 514, 1, Integer.MAX_VALUE)
      C4_EXPLOSION_COUNTDOWN = (var10000 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The explosion damage of C4")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("C4炸弹的爆炸伤害")
      var10000 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("c4_explosion_damage", 300, 1, Integer.MAX_VALUE)
      C4_EXPLOSION_DAMAGE = (var10000 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The explosion radius of C4")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("C4炸弹的爆炸半径")
      var3 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("c4_explosion_radius", 10, 1, Integer.MAX_VALUE)
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.pop()
      C4_EXPLOSION_RADIUS = (var3 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.push("Claymore")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The explosion damage of Claymore")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("阔剑地雷的爆炸伤害")
      var10000 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("claymore_explosion_damage", 140, 1, Integer.MAX_VALUE)
      CLAYMORE_EXPLOSION_DAMAGE = (var10000 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The explosion radius of Claymore")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("阔剑地雷的爆炸半径")
      var3 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("claymore_explosion_radius", 4, 1, Integer.MAX_VALUE)
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.pop()
      CLAYMORE_EXPLOSION_RADIUS = (var3 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.push("Blu 43")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The explosion damage of Blu 43")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("蝴蝶雷的爆炸伤害")
      var10000 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("blu_43_explosion_damage", 10, 1, Integer.MAX_VALUE)
      BLU_43_EXPLOSION_DAMAGE = (var10000 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The explosion radius of Blu 43")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("蝴蝶雷的爆炸半径")
      var3 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("blu_43_explosion_radius", 2, 1, Integer.MAX_VALUE)
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.pop()
      BLU_43_EXPLOSION_RADIUS = (var3 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.push("EDD")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The explosion damage of EDD")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("防止攻入装置的爆炸伤害")
      var10000 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("edd_explosion_damage", 60, 1, Integer.MAX_VALUE)
      EDD_EXPLOSION_DAMAGE = (var10000 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The explosion radius of EDD")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("防止攻入装置的爆炸半径")
      var10000 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("edd_explosion_radius", 3, 1, Integer.MAX_VALUE)
      EDD_EXPLOSION_RADIUS = (var10000 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The trace range of EDD")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("防止攻入装置的触发距离")
      var3 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("edd_trace_range", 2, 1, Integer.MAX_VALUE)
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.pop()
      EDD_TRACE_RANGE = (var3 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.push("Tm 62")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The explosion damage of Tm 62")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("TM62反坦克地雷的爆炸伤害")
      var10000 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("tm_62_explosion_damage", 450, 1, Integer.MAX_VALUE)
      TM_62_EXPLOSION_DAMAGE = (var10000 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The explosion radius of Tm 62")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("TM62反坦克地雷的爆炸半径")
      var3 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("tm_62_explosion_radius", 13, 1, Integer.MAX_VALUE)
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.pop()
      TM_62_EXPLOSION_RADIUS = (var3 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.push("Lunge Mine")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The explosion damage of Lunge Mine")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("突刺爆雷的爆炸伤害")
      var10000 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("lunge_mine_explosion_damage", 60, 1, Integer.MAX_VALUE)
      LUNGE_MINE_EXPLOSION_DAMAGE = (var10000 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The attack damage of Lunge Mine")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("突刺爆雷的直击伤害")
      var10000 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("lunge_mine_attack_damage", 600, 1, Integer.MAX_VALUE)
      LUNGE_MINE_ATTACK_DAMAGE = (var10000 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The explosion radius of Lunge Mine")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("突刺爆雷的爆炸半径")
      var3 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("lunge_mine_explosion_radius", 4, 1, Integer.MAX_VALUE)
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.pop()
      LUNGE_MINE_EXPLOSION_RADIUS = (var3 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.push("Ptkm 1r")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The explosion damage of Ptkm 1r")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("PTKM1R地雷的爆炸伤害")
      var10000 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("ptkm_1r_explosion_damage", 100, 1, Integer.MAX_VALUE)
      PTKM_1R_EXPLOSION_DAMAGE = (var10000 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The explosion radius of Ptkm 1r")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("PTKM1R地雷的爆炸半径")
      var10000 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("ptkm_1r_explosion_radius", 6, 1, Integer.MAX_VALUE)
      PTKM_1R_EXPLOSION_RADIUS = (var10000 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The hit damage of projectile launched by Ptkm 1r")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("PTKM1R地雷发射的投射物的直击伤害")
      var10000 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("ptkm_1r_projectile_hit_damage", 500, 1, Integer.MAX_VALUE)
      PTKM_1R_PROJECTILE_HIT_DAMAGE = (var10000 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The explosion damage of projectile launched by Ptkm 1r")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("PTKM1R地雷发射的投射物的爆炸伤害")
      var10000 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("ptkm_1r_projectile_explosion_damage", 80, 1, Integer.MAX_VALUE)
      PTKM_1R_PROJECTILE_EXPLOSION_DAMAGE = (var10000 as ConfigValue) as IntValue
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436` = SERVER_CONFIG_BUILDER
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("The explosion radius of projectile launched by Ptkm 1r")
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.comment("PTKM1R地雷发射的投射物的爆炸半径")
      var3 = `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.defineInRange("ptkm_1r_projectile_explosion_radius", 7, 1, Integer.MAX_VALUE)
      `$this$PTKM_1R_PROJECTILE_EXPLOSION_RADIUS_u24lambda_u2436`.pop(2)
      PTKM_1R_PROJECTILE_EXPLOSION_RADIUS = (var3 as ConfigValue) as IntValue
   }
}
