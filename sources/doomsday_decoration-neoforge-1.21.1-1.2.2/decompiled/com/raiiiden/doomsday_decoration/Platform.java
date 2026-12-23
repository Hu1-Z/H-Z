package com.raiiiden.doomsday_decoration;

import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.CreativeModeTab.Builder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public interface Platform {
   Builder tabBuilder();

   BlockEntityType<?> blockEntityType(BiFunction<BlockPos, BlockState, ? extends BlockEntity> var1, Block var2);
}
