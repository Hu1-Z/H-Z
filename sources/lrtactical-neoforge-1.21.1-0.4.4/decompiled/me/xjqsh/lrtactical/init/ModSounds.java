package me.xjqsh.lrtactical.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {
   public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, "lrtactical");
   public static final DeferredHolder<SoundEvent, SoundEvent> GRENADE_BOUNCE = SOUNDS.register(
      "grenade_bounce", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("lrtactical", "entity.grenade.bounce"))
   );
   public static final DeferredHolder<SoundEvent, SoundEvent> DEAFENED_RING = SOUNDS.register(
      "player_ring", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("lrtactical", "player.ring"))
   );
}
