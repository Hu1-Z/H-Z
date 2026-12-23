package noppes.npcs.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(BlockBehaviour.class)
public interface MixinBlockBehaviour {
   @Invoker
   void invokeOnPlace(BlockState var1, Level var2, BlockPos var3, BlockState var4, boolean var5);
}
