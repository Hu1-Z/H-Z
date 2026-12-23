package com.copycatsplus.copycats.neoforge.mixin.foundation.copycat;

import com.copycatsplus.copycats.content.copycat.fluid_pipe.CopycatFluidPipeBlockEntity;
import com.copycatsplus.copycats.content.copycat.fluid_pipe.CopycatStraightPipeBlockEntity;
import com.copycatsplus.copycats.content.copycat.shaft.CopycatShaftBlockEntity;
import com.copycatsplus.copycats.content.copycat.sliding_door.CopycatSlidingDoorBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.CCCopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.model.neoforge.CopycatModelNeoForge;
import com.copycatsplus.copycats.utility.neoforge.ModelDataUtils;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(
   {
         CCCopycatBlockEntity.class,
         CopycatFluidPipeBlockEntity.class,
         CopycatStraightPipeBlockEntity.class,
         CopycatShaftBlockEntity.class,
         CopycatSlidingDoorBlockEntity.class
   }
)
public abstract class CopycatBlockEntityMixin extends SmartBlockEntity implements ICopycatBlockEntity {
   public CopycatBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   @Unique
   @Override
   public void onLoad() {
      super.onLoad();
   }

   @NotNull
   public ModelData getModelData() {
      return ModelDataUtils.mergeData(super.getModelData(), ModelData.builder().with(CopycatModelNeoForge.MATERIAL_PROPERTY, this.getMaterial()).build())
         .build();
   }
}
