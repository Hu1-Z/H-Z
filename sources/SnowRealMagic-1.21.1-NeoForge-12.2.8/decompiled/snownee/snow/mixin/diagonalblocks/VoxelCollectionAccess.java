package snownee.snow.mixin.diagonalblocks;

import fuzs.diagonalblocks.world.phys.shapes.NoneVoxelShape;
import fuzs.diagonalblocks.world.phys.shapes.VoxelCollection;
import java.util.List;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(VoxelCollection.class)
public interface VoxelCollectionAccess {
   @Accessor
   VoxelShape getOutlineShape();

   @Accessor
   List<NoneVoxelShape> getNoneVoxels();
}
