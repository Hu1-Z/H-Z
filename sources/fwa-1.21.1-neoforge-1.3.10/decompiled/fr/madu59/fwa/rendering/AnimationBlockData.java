package fr.madu59.fwa.rendering;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;

public class AnimationBlockData {
   private final BlockState state;
   private final int x;
   private final int y;
   private final int z;
   private final int light;
   private final boolean shaded;
   private ChunkRenderTypeSet renderTypes = null;

   public AnimationBlockData(BlockState state, BlockPos pos, int light) {
      this(state, pos, light, true);
   }

   public AnimationBlockData(BlockState state, BlockPos pos, int light, boolean shaded) {
      this.state = state;
      this.x = pos.getX();
      this.y = pos.getY();
      this.z = pos.getZ();
      this.light = light;
      this.shaded = shaded;
   }

   public boolean isShaded() {
      return this.shaded;
   }

   public int getPosX() {
      return this.x;
   }

   public int getPosY() {
      return this.y;
   }

   public int getPosZ() {
      return this.z;
   }

   public BlockState getBlockState() {
      return this.state;
   }

   public int getLight() {
      return this.light;
   }

   public void setRenderTypes(ChunkRenderTypeSet renderTypes) {
      this.renderTypes = renderTypes;
   }

   public ChunkRenderTypeSet getRenderTypes() {
      return this.renderTypes;
   }
}
