package com.tacz.guns.config.common;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;

public class AmmoConfig {
   public static final List<String> DEFAULT_DESTROY_BLOCKS = List.of("#c:glass_blocks", "#c:glass_panes");
   private static final List<String> LEGACY_DEFAULT_DESTROY_BLOCKS = List.of("#forge:glass", "#forge:glass_panes");
   public static final List<String> DEFAULT_BULLET_DAMAGE_IGNORE_LIST = List.of("minecraft:painting", "minecraft:item_frame", "minecraft:glow_item_frame");
   public static BooleanValue EXPLOSIVE_AMMO_DESTROYS_BLOCK;
   public static BooleanValue EXPLOSIVE_AMMO_FIRE;
   public static BooleanValue EXPLOSIVE_AMMO_KNOCK_BACK;
   public static BooleanValue SABLE_COMPAT;
   public static IntValue EXPLOSIVE_AMMO_VISIBLE_DISTANCE;
   public static ConfigValue<List<? extends String>> PASS_THROUGH_BLOCKS;
   public static BooleanValue DESTROY_GLASS;
   public static ConfigValue<List<? extends String>> DESTROY_BLOCKS;
   public static DoubleValue DESTROY_BLOCK_HARDNESS_THRESHOLD;
   public static BooleanValue IGNITE_BLOCK;
   public static BooleanValue IGNITE_ENTITY;
   public static BooleanValue IGNORE_TEAM_FRIENDLY_FIRE;
   public static BooleanValue ENABLE_BULLET_DAMAGE_IGNORE_LIST;
   public static ConfigValue<List<? extends String>> BULLET_DAMAGE_IGNORE_LIST;
   public static DoubleValue GLOBAL_BULLET_SPEED_MODIFIER;

   public static void init(Builder builder) {
      builder.push("ammo");
      builder.comment("Warning: Ammo with explosive properties can break blocks");
      EXPLOSIVE_AMMO_DESTROYS_BLOCK = builder.define("ExplosiveAmmoDestroysBlock", true);
      builder.comment("Warning: Ammo with explosive properties can set the surroundings on fire");
      EXPLOSIVE_AMMO_FIRE = builder.define("ExplosiveAmmoFire", false);
      builder.comment("Ammo with explosive properties can add knockback effect");
      EXPLOSIVE_AMMO_KNOCK_BACK = builder.define("ExplosiveAmmoKnockBack", true);
      builder.comment(
         "Enable Sable / Create Aeronautics bullet collision, attached bullet holes and explosions. Disable when another addon handles this compatibility."
      );
      SABLE_COMPAT = builder.define("EnableSableCompat", true);
      builder.comment("The distance at which the explosion effect can be seen");
      EXPLOSIVE_AMMO_VISIBLE_DISTANCE = builder.defineInRange("ExplosiveAmmoVisibleDistance", 192, 0, Integer.MAX_VALUE);
      builder.comment("Blocks that bullets can pass through. Accepts block IDs and tags prefixed with #, e.g. minecraft:glass or #c:glass_blocks.");
      PASS_THROUGH_BLOCKS = builder.defineListAllowEmpty("PassThroughBlocks", Lists.newArrayList(), value -> value instanceof String);
      builder.comment(
         "Allow bullets to destroy blocks listed in DestroyBlocks without drops. The name is retained for compatibility; the list is not limited to glass."
      );
      DESTROY_GLASS = builder.define("DestroyGlass", true);
      builder.comment(
         "Blocks that bullets can destroy when DestroyGlass is enabled, subject to DestroyBlockHardnessThreshold. Accepts block IDs and tags prefixed with #, e.g. minecraft:glass or #c:glass_blocks."
      );
      DESTROY_BLOCKS = builder.defineListAllowEmpty("DestroyBlocks", Lists.newArrayList(DEFAULT_DESTROY_BLOCKS), value -> value instanceof String);
      builder.comment(
         "Maximum block hardness for direct bullet destruction. Blocks above this threshold or with negative hardness (unbreakable) are never destroyed, even if listed in DestroyBlocks. Default: 1.0; vanilla glass has hardness 0.3."
      );
      DESTROY_BLOCK_HARDNESS_THRESHOLD = builder.defineInRange("DestroyBlockHardnessThreshold", 1.0, 0.0, Double.MAX_VALUE);
      builder.comment("Whether a ammo can ignite the block");
      IGNITE_BLOCK = builder.define("IgniteBlock", true);
      builder.comment("Whether a ammo can ignite the entity");
      IGNITE_ENTITY = builder.define("IgniteEntity", true);
      builder.comment("Bullets pass through members of the shooter's scoreboard team when friendly fire is disabled, without consuming pierce count");
      IGNORE_TEAM_FRIENDLY_FIRE = builder.define("IgnoreTeamFriendlyFire", false);
      builder.comment(
         "Enable the entity bullet damage ignore list. Listed entities are ignored by bullet hit detection and take no damage or knockback from ammo explosions."
      );
      ENABLE_BULLET_DAMAGE_IGNORE_LIST = builder.define("EnableBulletDamageIgnoreList", false);
      builder.comment("Entity type IDs protected from bullets and ammo explosions when EnableBulletDamageIgnoreList is enabled.");
      BULLET_DAMAGE_IGNORE_LIST = builder.defineListAllowEmpty(
         "BulletDamageIgnoreList",
         Lists.newArrayList(DEFAULT_BULLET_DAMAGE_IGNORE_LIST),
         value -> value instanceof String id && ResourceLocation.tryParse(id) != null
      );
      builder.comment("Global bullet speed modifier, the init speed of the bullet will be multiplied by this value, default is 2.0");
      builder.comment("This is to compensate the side effects introduced while fixing the shooter variable input issue");
      GLOBAL_BULLET_SPEED_MODIFIER = builder.defineInRange("GlobalBulletSpeedModifier", 2.0, 0.01, 20.0);
      builder.pop();
   }

   public static void migrateLegacyDestroyBlocks() {
      if (LEGACY_DEFAULT_DESTROY_BLOCKS.equals(DESTROY_BLOCKS.get())) {
         DESTROY_BLOCKS.set(Lists.newArrayList(DEFAULT_DESTROY_BLOCKS));
         DESTROY_BLOCKS.save();
      }
   }
}
