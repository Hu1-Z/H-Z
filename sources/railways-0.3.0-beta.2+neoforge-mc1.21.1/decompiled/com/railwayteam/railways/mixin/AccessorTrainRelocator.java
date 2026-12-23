package com.railwayteam.railways.mixin;

import com.simibubi.create.content.trains.entity.TrainRelocator;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(TrainRelocator.class)
public interface AccessorTrainRelocator {
   @Accessor("relocatingTrain")
   static void railways$setRelocatingTrain(UUID trainId) {
      throw new AssertionError("Mixin failed to apply");
   }

   @Accessor("relocatingOrigin")
   static void railways$setRelocatingOrigin(BlockPos origin) {
      throw new AssertionError("Mixin failed to apply");
   }

   @Accessor("relocatingEntityId")
   static void railways$setRelocatingEntityId(int entityId) {
      throw new AssertionError("Mixin failed to apply");
   }
}
