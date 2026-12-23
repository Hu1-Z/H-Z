package com.copycatsplus.copycats.mixin.foundation.copycat;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlockEntity;
import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.content.contraptions.bearing.BearingContraption;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import org.apache.commons.lang3.tuple.Pair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BearingContraption.class, remap = false)
public class BearingContraptionMixin {
   @Inject(
      method = "getSailBlock(Lorg/apache/commons/lang3/tuple/Pair;)Lnet/minecraft/world/level/block/state/BlockState;",
      at = @At("HEAD"),
      cancellable = true
   )
   private void getSailsInCopycats(Pair<StructureBlockInfo, BlockEntity> capture, CallbackInfoReturnable<BlockState> cir) {
      BlockState state = ((StructureBlockInfo)capture.getKey()).state();
      if (state.getBlock() instanceof IMultiStateCopycatBlock && capture.getRight() instanceof IMultiStateCopycatBlockEntity copycatBE) {
         for (BlockState material : copycatBE.getMaterialItemStorage().getAllMaterials()) {
            if (AllBlockTags.WINDMILL_SAILS.matches(material)) {
               cir.setReturnValue(material);
               return;
            }
         }

         cir.setReturnValue(state);
      } else if (state.getBlock() instanceof ICopycatBlock && capture.getRight() instanceof ICopycatBlockEntity copycatBE) {
         cir.setReturnValue(copycatBE.getMaterial());
      }
   }
}
