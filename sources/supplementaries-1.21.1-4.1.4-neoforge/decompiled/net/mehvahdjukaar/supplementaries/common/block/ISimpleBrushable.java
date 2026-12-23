package net.mehvahdjukaar.supplementaries.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public interface ISimpleBrushable {
   boolean brush(BlockState var1, BlockPos var2, Level var3, ItemStack var4, Player var5, HumanoidArm var6, BlockHitResult var7, Vec3 var8);
}
