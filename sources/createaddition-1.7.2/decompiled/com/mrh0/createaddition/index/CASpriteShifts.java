package com.mrh0.createaddition.index;

import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import net.minecraft.resources.ResourceLocation;

public class CASpriteShifts {
   public static final CTSpriteShiftEntry ACCUMULATOR = CTSpriteShifter.getCT(
      AllCTTypes.RECTANGLE,
      ResourceLocation.fromNamespaceAndPath("createaddition", "block/modular_accumulator/block"),
      ResourceLocation.fromNamespaceAndPath("createaddition", "block/modular_accumulator/block_connected")
   );
   public static final CTSpriteShiftEntry ACCUMULATOR_TOP = CTSpriteShifter.getCT(
      AllCTTypes.RECTANGLE,
      ResourceLocation.fromNamespaceAndPath("createaddition", "block/modular_accumulator/block_top"),
      ResourceLocation.fromNamespaceAndPath("createaddition", "block/modular_accumulator/block_top_connected")
   );
   public static final CTSpriteShiftEntry COPPER_WIRE_CASING = CTSpriteShifter.getCT(
      AllCTTypes.OMNIDIRECTIONAL,
      ResourceLocation.fromNamespaceAndPath("createaddition", "block/copper_wire_casing/block"),
      ResourceLocation.fromNamespaceAndPath("createaddition", "block/copper_wire_casing/block_connected")
   );
}
