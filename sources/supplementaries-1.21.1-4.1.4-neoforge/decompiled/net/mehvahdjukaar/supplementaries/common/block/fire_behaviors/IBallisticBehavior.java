package net.mehvahdjukaar.supplementaries.common.block.fire_behaviors;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public interface IBallisticBehavior extends IFireItemBehavior {
   BallisticData calculateBallisticData(ItemStack var1, Level var2);

   @Override
   default boolean fire(ItemStack stack, ServerLevel level, Vec3 firePos, Vec3 direction, float power, int inaccuracy, @Nullable Entity owner) {
      BallisticData data = this.calculateBallisticData(stack, level);
      return this.fireInner(stack, level, firePos, direction, power * data.drag() * data.initialSpeed(), inaccuracy, owner);
   }

   boolean fireInner(ItemStack var1, ServerLevel var2, Vec3 var3, Vec3 var4, float var5, int var6, @Nullable Entity var7);
}
