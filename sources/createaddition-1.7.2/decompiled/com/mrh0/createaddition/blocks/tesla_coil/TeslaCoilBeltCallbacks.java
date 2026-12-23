package com.mrh0.createaddition.blocks.tesla_coil;

import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.ProcessingResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import net.minecraft.core.Direction;

public class TeslaCoilBeltCallbacks {
   public static ProcessingResult onItemReceived(TransportedItemStack transported, TransportedItemStackHandlerBehaviour handler, TeslaCoilBlockEntity te) {
      return te.getBlockState().getValue(TeslaCoilBlock.FACING) == Direction.UP ? ProcessingResult.HOLD : ProcessingResult.PASS;
   }

   public static ProcessingResult whenItemHeld(TransportedItemStack transported, TransportedItemStackHandlerBehaviour handler, TeslaCoilBlockEntity te) {
      return te.onCharge(transported, handler);
   }
}
