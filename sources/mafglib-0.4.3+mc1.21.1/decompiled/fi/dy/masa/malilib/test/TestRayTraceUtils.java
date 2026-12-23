package fi.dy.masa.malilib.test;

import java.util.List;
import java.util.Optional;
import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.ApiStatus.Experimental;

@Deprecated
@Experimental
public class TestRayTraceUtils {
   @Nonnull
   public static HitResult getRayTraceFromEntity(Level worldIn, Entity entityIn, boolean useLiquids) {
      double reach = entityIn instanceof Player pe ? pe.blockInteractionRange() + 1.0 : 5.0;
      return getRayTraceFromEntity(worldIn, entityIn, useLiquids, reach);
   }

   @Nonnull
   public static HitResult getRayTraceFromEntity(Level worldIn, Entity entityIn, boolean useLiquids, double range) {
      Vec3 eyesVec = new Vec3(entityIn.getX(), entityIn.getY() + entityIn.getEyeHeight(), entityIn.getZ());
      Vec3 rangedLookRot = entityIn.getViewVector(1.0F).scale(range);
      Vec3 lookVec = eyesVec.add(rangedLookRot);
      Fluid fluidMode = useLiquids ? Fluid.SOURCE_ONLY : Fluid.NONE;
      ClipContext context = new ClipContext(eyesVec, lookVec, Block.COLLIDER, fluidMode, entityIn);
      HitResult result = worldIn.clip(context);
      if (result == null) {
         result = BlockHitResult.miss(Vec3.ZERO, Direction.UP, BlockPos.ZERO);
      }

      AABB bb = entityIn.getBoundingBox().inflate(rangedLookRot.x, rangedLookRot.y, rangedLookRot.z).inflate(1.0, 1.0, 1.0);
      List<Entity> list = worldIn.getEntities(entityIn, bb);
      double closest = result.getType() == Type.BLOCK ? eyesVec.distanceTo(result.getLocation()) : Double.MAX_VALUE;
      Optional<Vec3> entityTrace = Optional.empty();
      Entity targetEntity = null;

      for (int i = 0; i < list.size(); i++) {
         Entity entity = list.get(i);
         bb = entity.getBoundingBox();
         Optional<Vec3> traceTmp = bb.clip(lookVec, eyesVec);
         if (traceTmp.isPresent()) {
            double distance = eyesVec.distanceTo(traceTmp.get());
            if (distance <= closest) {
               targetEntity = entity;
               entityTrace = traceTmp;
               closest = distance;
            }
         }
      }

      if (targetEntity != null) {
         result = new EntityHitResult(targetEntity, entityTrace.get());
      }

      return result;
   }
}
