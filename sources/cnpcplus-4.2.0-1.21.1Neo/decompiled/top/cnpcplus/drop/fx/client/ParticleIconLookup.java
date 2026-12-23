package top.cnpcplus.drop.fx.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

public final class ParticleIconLookup {
   private static final Map<String, ParticleIconLookup.Icon> ICONS = new HashMap<>();

   private static void icon(String id, String tex, int w, int h) {
      ICONS.put(id, new ParticleIconLookup.Icon(ResourceLocation.fromNamespaceAndPath("minecraft", "textures/particle/" + tex + ".png"), w, h, w, h));
   }

   private ParticleIconLookup() {
   }

   public static ParticleIconLookup.Icon of(String particleId) {
      return ICONS.get(particleId);
   }

   static {
      icon("minecraft:flame", "flame", 8, 8);
      icon("minecraft:small_flame", "flame", 8, 8);
      icon("minecraft:crit", "critical_hit", 8, 8);
      icon("minecraft:sweep_attack", "sweep_0", 32, 32);
      icon("minecraft:heart", "heart", 8, 8);
      icon("minecraft:angry_villager", "angry", 8, 8);
      icon("minecraft:note", "note", 8, 8);
      icon("minecraft:lava", "lava", 8, 8);
      icon("minecraft:glow", "glow", 8, 8);
      icon("minecraft:electric_spark", "glow", 8, 8);
      icon("minecraft:scrape", "glow", 8, 8);
      icon("minecraft:wax_on", "glow", 8, 8);
      icon("minecraft:wax_off", "glow", 8, 8);
      icon("minecraft:sonic_boom", "sonic_boom_0", 32, 32);
      icon("minecraft:bubble", "bubble", 8, 8);
      icon("minecraft:bubble_column_up", "bubble", 8, 8);
      icon("minecraft:current_down", "bubble", 8, 8);
      icon("minecraft:splash", "splash_0", 8, 8);
      icon("minecraft:fishing", "splash_0", 8, 8);
      icon("minecraft:rain", "splash_0", 8, 8);
      icon("minecraft:enchanted_hit", "enchanted_hit", 8, 8);
      icon("minecraft:soul_fire_flame", "soul_fire_flame", 8, 8);
      icon("minecraft:nautilus", "nautilus", 8, 8);
      icon("minecraft:damage_indicator", "damage", 8, 8);
      icon("minecraft:bubble_pop", "bubble_pop_0", 16, 16);
      icon("minecraft:cherry_leaves", "cherry_0", 3, 3);
      icon("minecraft:sculk_charge", "sculk_charge_0", 16, 16);
      icon("minecraft:sculk_charge_pop", "sculk_charge_pop_0", 16, 16);
      icon("minecraft:sculk_soul", "sculk_soul_0", 16, 16);
      icon("minecraft:soul", "soul_0", 16, 16);
      icon("minecraft:campfire_cosy_smoke", "big_smoke_0", 16, 16);
      icon("minecraft:campfire_signal_smoke", "big_smoke_0", 16, 16);
      icon("minecraft:explosion", "explosion_0", 32, 32);
      icon("minecraft:flash", "flash", 32, 32);
      icon("minecraft:shriek", "shriek", 13, 13);
      icon("minecraft:enchant", "sga_a", 8, 8);
      icon("minecraft:totem_of_undying", "glitter_7", 8, 8);
      icon("minecraft:end_rod", "glitter_7", 8, 8);
      icon("minecraft:dripping_water", "drip_hang", 8, 8);
      icon("minecraft:dripping_lava", "drip_hang", 8, 8);
      icon("minecraft:dripping_honey", "drip_hang", 8, 8);
      icon("minecraft:dripping_dripstone_water", "drip_hang", 8, 8);
      icon("minecraft:dripping_dripstone_lava", "drip_hang", 8, 8);
      icon("minecraft:dripping_obsidian_tear", "drip_hang", 8, 8);
      icon("minecraft:falling_water", "drip_fall", 8, 8);
      icon("minecraft:falling_lava", "drip_fall", 8, 8);
      icon("minecraft:falling_honey", "drip_fall", 8, 8);
      icon("minecraft:falling_nectar", "drip_fall", 8, 8);
      icon("minecraft:falling_dripstone_water", "drip_fall", 8, 8);
      icon("minecraft:falling_dripstone_lava", "drip_fall", 8, 8);
      icon("minecraft:falling_obsidian_tear", "drip_fall", 8, 8);
      icon("minecraft:spore_blossom_air", "drip_fall", 8, 8);
      icon("minecraft:falling_spore_blossom", "drip_fall", 8, 8);
      icon("minecraft:landing_lava", "drip_land", 8, 8);
      icon("minecraft:landing_honey", "drip_land", 8, 8);
      icon("minecraft:landing_obsidian_tear", "drip_land", 8, 8);
      icon("minecraft:happy_villager", "glint", 8, 8);
      icon("minecraft:egg_crack", "glint", 8, 8);
      icon("minecraft:composter", "glint", 8, 8);
      icon("minecraft:dust", "generic_7", 8, 8);
      icon("minecraft:dust_color_transition", "generic_7", 8, 8);
      icon("minecraft:smoke", "generic_7", 8, 8);
      icon("minecraft:large_smoke", "generic_7", 8, 8);
      icon("minecraft:poof", "generic_7", 8, 8);
      icon("minecraft:cloud", "generic_7", 8, 8);
      icon("minecraft:snowflake", "generic_7", 8, 8);
      icon("minecraft:spit", "generic_7", 8, 8);
      icon("minecraft:sneeze", "generic_7", 8, 8);
      icon("minecraft:squid_ink", "generic_7", 8, 8);
      icon("minecraft:glow_squid_ink", "generic_7", 8, 8);
      icon("minecraft:falling_dust", "generic_7", 8, 8);
      icon("minecraft:ash", "generic_0", 8, 8);
      icon("minecraft:white_ash", "generic_0", 8, 8);
      icon("minecraft:warped_spore", "generic_0", 8, 8);
      icon("minecraft:crimson_spore", "generic_0", 8, 8);
      icon("minecraft:mycelium", "generic_0", 8, 8);
      icon("minecraft:underwater", "generic_0", 8, 8);
      icon("minecraft:dolphin", "generic_0", 8, 8);
      icon("minecraft:portal", "generic_0", 8, 8);
      icon("minecraft:reverse_portal", "generic_0", 8, 8);
      icon("minecraft:dragon_breath", "generic_5", 8, 8);
      icon("minecraft:effect", "effect_7", 8, 8);
      icon("minecraft:entity_effect", "effect_7", 8, 8);
      icon("minecraft:ambient_entity_effect", "effect_7", 8, 8);
      icon("minecraft:witch", "spell_7", 8, 8);
      icon("minecraft:instant_effect", "spell_7", 8, 8);
      icon("minecraft:firework", "spark_7", 8, 8);
      ICONS.put(
         "minecraft:vibration",
         new ParticleIconLookup.Icon(ResourceLocation.fromNamespaceAndPath("minecraft", "textures/particle/vibration.png"), 18, 18, 18, 126)
      );
   }

   public record Icon(ResourceLocation texture, int srcW, int srcH, int texW, int texH) {
      public static final int DRAW = 8;
   }
}
