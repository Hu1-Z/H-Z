package com.raiiiden.doomsday_decoration.init;

import com.raiiiden.doomsday_decoration.registry.ModRegistry;
import com.raiiiden.doomsday_decoration.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public class DoomsdayDecorationModSounds {
   public static final ModRegistry<SoundEvent> REGISTRY = new ModRegistry<>(Registries.SOUND_EVENT);
   public static final RegistryEntry<SoundEvent> HUZAI = REGISTRY.register(
      "huzai", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("doomsday_decoration", "huzai"))
   );
   public static final RegistryEntry<SoundEvent> OTTO = REGISTRY.register(
      "otto", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("doomsday_decoration", "otto"))
   );
   public static final RegistryEntry<SoundEvent> HHH = REGISTRY.register(
      "hhh", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("doomsday_decoration", "hhh"))
   );
   public static final RegistryEntry<SoundEvent> GGG = REGISTRY.register(
      "ggg", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("doomsday_decoration", "ggg"))
   );
   public static final RegistryEntry<SoundEvent> ROBLOX = REGISTRY.register(
      "roblox", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("doomsday_decoration", "roblox"))
   );
}
