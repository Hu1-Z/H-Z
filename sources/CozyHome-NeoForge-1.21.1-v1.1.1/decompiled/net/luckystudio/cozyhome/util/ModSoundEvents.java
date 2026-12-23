package net.luckystudio.cozyhome.util;

import java.util.ArrayList;
import java.util.List;
import net.luckystudio.cozyhome.CozyHome;
import net.luckystudio.cozyhome.registry.ModRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

public class ModSoundEvents {
   private static final List<ModRegistries.Entry<SoundEvent>> SOUNDS = new ArrayList<>();
   public static final SoundEvent LAMP_TOGGLE = registerSoundEvent("lamp_toggle");
   public static final SoundEvent FIREPLACE_LOOP = registerSoundEvent("fireplace_loop");
   public static final SoundEvent GRANDFATHER_CLOCK_TICK = registerSoundEvent("grandfather_clock_tick");
   public static final SoundEvent GRANDFATHER_CLOCK_MIDNIGHT = registerSoundEvent("grandfather_clock_midnight");
   public static final SoundEvent LIGHT_WATER_FLOW = registerSoundEvent("light_water_flow");
   public static final SoundEvent SPLASH = registerSoundEvent("splash");
   public static final SoundEvent SINK_TOGGLE = registerSoundEvent("sink_toggle");
   public static final SoundEvent RUNNING_WATER = registerSoundEvent("running_water");

   private static SoundEvent registerSoundEvent(String name) {
      ResourceLocation id = ResourceLocation.fromNamespaceAndPath("cozyhome", name);
      return ModRegistries.queue(SOUNDS, name, SoundEvent.createVariableRangeEvent(id));
   }

   public static void onRegister(RegisterEvent event) {
      ModRegistries.registerAll(event, Registries.SOUND_EVENT, SOUNDS);
   }

   public static void registerSounds() {
      CozyHome.LOGGER.info("Registering Sounds for cozyhome");
   }
}
