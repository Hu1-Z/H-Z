package net.mehvahdjukaar.supplementaries.common.block.fire_behaviors;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public interface IFireItemBehavior {
   default boolean fire(ItemStack stack, ServerLevel level, BlockPos pos, float fireOffset, Vec3 direction, float power, int inaccuracy, @Nullable Entity owner) {
      return this.fire(stack, level, pos.getCenter(), fireOffset, direction, power, inaccuracy, owner);
   }

   default boolean fire(ItemStack stack, ServerLevel level, Vec3 pos, float fireOffset, Vec3 direction, float power, int inaccuracy, @Nullable Entity owner) {
      return this.fire(stack, level, pos.add(direction.scale(fireOffset)), direction, power, inaccuracy, owner);
   }

   boolean fire(ItemStack var1, ServerLevel var2, Vec3 var3, Vec3 var4, float var5, int var6, @Nullable Entity var7);
}
