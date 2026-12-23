package com.tacz.guns.compat.sable;

import com.tacz.guns.config.common.AmmoConfig;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;

public final class SableCompat {
   private SableCompat() {
   }

   public static boolean isEnabled() {
      return isLoaded() && (Boolean)AmmoConfig.SABLE_COMPAT.get();
   }

   private static boolean isLoaded() {
      return ModList.get() != null && ModList.get().isLoaded("sable");
   }

   @Nullable
   public static SableCompat.BlockRenderPose blockRenderPose(BlockEntity blockEntity, float partialTick) {
      Level level = blockEntity.getLevel();
      return level != null && level.isClientSide() && isLoaded() ? SableClientCompat.blockRenderPose(blockEntity, partialTick) : null;
   }

   public static BlockHitResult clip(Level level, ClipContext context) {
      return SableCompatImpl.clip(level, context);
   }

   public static Vec3 toWorldPosition(Level level, Vec3 position) {
      return isEnabled() ? SableCompatImpl.toWorldPosition(level, position) : position;
   }

   public static Vec3 toLocalPosition(Level level, BlockPos blockPos, Vec3 position) {
      return isEnabled() ? SableCompatImpl.toLocalPosition(level, blockPos, position) : position;
   }

   public static Vec3 worldNormal(Level level, BlockPos blockPos, Direction direction) {
      return isEnabled() ? SableCompatImpl.worldNormal(level, blockPos, direction) : Vec3.atLowerCornerOf(direction.getNormal());
   }

   @Nullable
   public static SableCompat.BulletHoleAttachment attachBulletHole(Level level, BlockPos pos, Vec3 position) {
      return isEnabled() && level.isClientSide() ? SableClientCompat.attachBulletHole(level, pos, position) : null;
   }

   @Nullable
   public static SableCompat.ExplosionTrace explosionTrace(Level level, Vec3 position, ExplosionDamageCalculator calculator, boolean knockback) {
      return isEnabled() ? SableCompatImpl.explosionTrace(level, position, calculator, knockback) : null;
   }

   public record BlockRenderPose(Vec3 origin, Vec3 center, Matrix4fc rotationAndScale) {
   }

   public interface BulletHoleAttachment {
      Vec3 localPosition();

      Vec3 worldPosition();

      SableCompat.BulletHolePose renderPose(Direction var1, float var2);

      boolean isRemoved();
   }

   public record BulletHolePose(Vec3 position, Quaternionf rotation) {
   }

   public interface ExplosionTrace {
      float sample(Explosion var1, Vec3 var2, float var3, Set<BlockPos> var4);
   }
}
