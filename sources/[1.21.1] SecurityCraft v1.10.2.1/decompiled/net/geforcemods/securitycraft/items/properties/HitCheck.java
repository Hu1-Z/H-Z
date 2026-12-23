package net.geforcemods.securitycraft.items.properties;

import net.geforcemods.securitycraft.api.ICodebreakable;
import net.geforcemods.securitycraft.api.IExplosive;
import net.geforcemods.securitycraft.api.ILockable;
import net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

@FunctionalInterface
public interface HitCheck {
   HitCheck SECURITY_CAMERA = (level, hitResult) -> level.getBlockEntity(hitResult.getBlockPos()) instanceof SecurityCameraBlockEntity;
   HitCheck EXPLOSIVE_BLOCK = (level, hitResult) -> level.getBlockState(hitResult.getBlockPos()).getBlock() instanceof IExplosive;
   HitCheck LOCKABLE = (level, hitResult) -> level.getBlockEntity(hitResult.getBlockPos()) instanceof ILockable;
   HitCheck CODEBREAKABLE = (level, hitResult) -> level.getBlockEntity(hitResult.getBlockPos()) instanceof ICodebreakable;

   static BlockHitResult getHitResult(Level level, Player player) {
      double reachDistance = player.blockInteractionRange();
      double eyeHeight = player.getEyeHeight();
      Vec3 lookVec = new Vec3(
         player.getX() + player.getLookAngle().x * reachDistance,
         eyeHeight + player.getY() + player.getLookAngle().y * reachDistance,
         player.getZ() + player.getLookAngle().z * reachDistance
      );
      BlockHitResult hitResult = level.clip(
         new ClipContext(new Vec3(player.getX(), player.getY() + player.getEyeHeight(), player.getZ()), lookVec, Block.OUTLINE, Fluid.NONE, player)
      );
      return hitResult.getType() == Type.BLOCK ? hitResult : null;
   }

   boolean isValidHitResult(Level var1, BlockHitResult var2);
}
