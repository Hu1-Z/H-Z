package com.raiiiden.fracturepoint.init;

import com.raiiiden.fracturepoint.FracturePoint;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class FPSounds {
   public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, "fracturepoint");
   public static final DeferredHolder<SoundEvent, SoundEvent> ARMOR_EQUIP = sound("item.armor.warborn_equip");
   public static final DeferredHolder<SoundEvent, SoundEvent> ARMOR_BREAK = sound("item.armor.warborn_break");
   public static final DeferredHolder<SoundEvent, SoundEvent> NVG_TOGGLE = sound("item.armor.warborn_nvg_toggle");
   public static final DeferredHolder<SoundEvent, SoundEvent> PLATE_INSERT = sound("item.armor.warborn_plate_insert");
   public static final DeferredHolder<SoundEvent, SoundEvent> PLATE_REMOVE = sound("item.armor.warborn_plate_remove");
   public static final DeferredHolder<SoundEvent, SoundEvent> SYRINGE_USE = sound("item.syringe.warborn_syringe_use");
   public static final DeferredHolder<SoundEvent, SoundEvent> PLATE_HIT = sound("item.armor.plate_hit");

   private FPSounds() {
   }

   private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
      return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(FracturePoint.id(name)));
   }
}
