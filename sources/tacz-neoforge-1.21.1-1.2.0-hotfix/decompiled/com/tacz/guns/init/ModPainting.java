package com.tacz.guns.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModPainting {
   public static final DeferredRegister<PaintingVariant> PAINTINGS = DeferredRegister.create(Registries.PAINTING_VARIANT, "tacz");
   public static final DeferredHolder<PaintingVariant, PaintingVariant> BLOOD_STRIKE_1 = PAINTINGS.register(
      "blood_strike_1", () -> new PaintingVariant(2, 2, ResourceLocation.fromNamespaceAndPath("tacz", "blood_strike_1"))
   );
}
