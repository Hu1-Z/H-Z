package net.mehvahdjukaar.supplementaries.mixins.neoforge;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FireBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(FireBlock.class)
public interface FireBlockAccessor {
   @Invoker("checkBurnOut")
   void invokeTryCatchFire(Level var1, BlockPos var2, int var3, RandomSource var4, int var5, Direction var6);
}
