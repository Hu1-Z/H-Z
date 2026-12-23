package com.copycatsplus.copycats.foundation.copycat;

import com.simibubi.create.content.decoration.copycat.CopycatBlock;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import org.jetbrains.annotations.ApiStatus.Internal;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Internal
public final class WrappedCopycatBlock extends CopycatBlock {
   private final ThreadLocal<ICopycatBlock> wrapped = new ThreadLocal<>();

   public WrappedCopycatBlock(Properties pProperties) {
      super(pProperties);
   }

   public ICopycatBlock getWrapped() {
      return this.wrapped.get();
   }

   public void setWrapped(ICopycatBlock wrapped) {
      this.wrapped.set(wrapped);
   }

   public boolean isIgnoredConnectivitySide(BlockAndTintGetter reader, BlockState state, Direction face, BlockPos fromPos, @Nullable BlockPos toPos) {
      return this.wrapped.get().isIgnoredConnectivitySide(reader, state, face, fromPos, toPos, toPos == null ? null : reader.getBlockState(toPos));
   }

   public boolean canConnectTexturesToward(BlockAndTintGetter reader, BlockPos fromPos, BlockPos toPos, BlockState state) {
      return this.wrapped.get().canConnectTexturesToward(reader, fromPos, toPos, state);
   }
}
