package net.mcreator.createstuffadditions.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CreateSaModSounds {
   public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(Registries.SOUND_EVENT, "create_sa");
   public static final DeferredHolder<SoundEvent, SoundEvent> STEAM_NOISE = REGISTRY.register(
      "steam_noise", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("create_sa", "steam_noise"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> COGS_SOUND = REGISTRY.register(
      "cogs_sound", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("create_sa", "cogs_sound"))
   );
}
