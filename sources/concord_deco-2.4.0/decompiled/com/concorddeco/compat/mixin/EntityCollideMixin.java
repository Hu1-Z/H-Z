package com.concorddeco.compat.mixin;

import com.concorddeco.block.DoorCollision;
import com.concorddeco.dugout.DugoutCollision;
import com.concorddeco.wire.Wire;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Entity.class)
public abstract class EntityCollideMixin {
   @ModifyVariable(method = "collide", at = @At("STORE"), ordinal = 0)
   private List<VoxelShape> concordDeco$barbedWire(List<VoxelShape> shapes, Vec3 movement) {
      Entity entity = (Entity)this;
      Level level = entity.level();
      AABB area = entity.getBoundingBox().expandTowards(movement);
      shapes = Wire.withStrands(level, entity, area, shapes);
      shapes = DoorCollision.withLeaves(level, entity, area, shapes);
      return DugoutCollision.withLinings(level, entity, area, shapes);
   }
}
