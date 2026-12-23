package chovysapocalypsemod.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ChovysApocalypseModModSounds {
   public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(Registries.SOUND_EVENT, "chovys_apocalypse_mod");
   public static final DeferredHolder<SoundEvent, SoundEvent> PISTOL = REGISTRY.register(
      "pistol", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("chovys_apocalypse_mod", "pistol"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> CANOPEN = REGISTRY.register(
      "canopen", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("chovys_apocalypse_mod", "canopen"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> TAPE1 = REGISTRY.register(
      "tape1", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("chovys_apocalypse_mod", "tape1"))
   );
}
