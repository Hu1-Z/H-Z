package eu.ha3.presencefootsteps.sound.generator;

import eu.ha3.presencefootsteps.sound.SoundEngine;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public enum Locomotion {
   NONE,
   BIPED((entity, engine) -> new TerrestrialStepSoundGenerator(entity, engine, new Modifier<>())),
   QUADRUPED((entity, engine) -> new TerrestrialStepSoundGenerator(entity, engine, new QuadrupedModifier())),
   FLYING((entity, engine) -> new WingedStepSoundGenerator(entity, engine, new QuadrupedModifier())),
   FLYING_BIPED((entity, engine) -> new WingedStepSoundGenerator(entity, engine, new Modifier<>()));

   private static final Map<String, Locomotion> registry = new Object2ObjectOpenHashMap();
   private final BiFunction<LivingEntity, SoundEngine, Optional<StepSoundGenerator>> constructor;
   private static final String AUTO_TRANSLATION_KEY = "menu.pf.stance.auto";
   private final String translationKey = "menu.pf.stance." + this.name().toLowerCase(Locale.ROOT);

   Locomotion() {
      this.constructor = (entity, engine) -> Optional.empty();
   }

   Locomotion(BiFunction<LivingEntity, SoundEngine, StepSoundGenerator> gen) {
      this.constructor = (entity, engine) -> Optional.of(gen.apply(entity, engine));
   }

   public Optional<StepSoundGenerator> supplyGenerator(LivingEntity entity, SoundEngine engine) {
      return this.constructor.apply(entity, engine);
   }

   public Component getOptionName() {
      return Component.translatable("menu.pf.stance", new Object[]{Component.translatable(this == NONE ? "menu.pf.stance.auto" : this.translationKey)});
   }

   public Component getOptionTooltip() {
      return Component.translatable(this.translationKey + ".tooltip");
   }

   public static Locomotion byName(String name) {
      return registry.getOrDefault(name, BIPED);
   }

   public static Locomotion forLiving(Entity entity, Locomotion fallback) {
      return MineLP.hasPonies() ? MineLP.getLocomotion(entity, fallback) : fallback;
   }

   public static Locomotion forPlayer(Player ply, Locomotion preference) {
      if (preference == NONE) {
         return ply instanceof LocalPlayer && MineLP.hasPonies() ? MineLP.getLocomotion(ply) : BIPED;
      } else {
         return preference;
      }
   }

   static {
      for (Locomotion i : values()) {
         registry.put(i.name(), i);
         registry.put(String.valueOf(i.ordinal()), i);
      }
   }
}
