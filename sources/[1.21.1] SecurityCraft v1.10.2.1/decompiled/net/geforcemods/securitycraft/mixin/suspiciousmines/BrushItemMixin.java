package net.geforcemods.securitycraft.mixin.suspiciousmines;

import com.llamalad7.mixinextras.sugar.Local;
import java.util.function.Predicate;
import net.geforcemods.securitycraft.SCTags;
import net.geforcemods.securitycraft.blockentities.BrushableMineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BrushItem.class)
public class BrushItemMixin {
   @Inject(method = "calculateHitResult", at = @At("HEAD"), cancellable = true)
   private void securitycraft$makeSuspiciousMinesBrushablePartTwo(Player player, CallbackInfoReturnable<HitResult> cir) {
      Vec3 eyePosition = player.getEyePosition();
      Predicate<Entity> entitySelector = e -> !(e instanceof LivingEntity livingEntity ? !livingEntity.canBeSeenByAnyone() : e.isSpectator()) && e.isPickable();
      Vec3 viewVector = player.getViewVector(0.0F).scale(player.blockInteractionRange());
      Level level = player.level();
      Vec3 direction = eyePosition.add(viewVector);
      HitResult hitResult = level.clip(new ClipContext(eyePosition, direction, Block.OUTLINE, Fluid.NONE, player));
      if (hitResult.getType() != Type.MISS) {
         direction = hitResult.getLocation();
      }

      HitResult hitResult1 = ProjectileUtil.getEntityHitResult(
         level, player, eyePosition, direction, player.getBoundingBox().expandTowards(viewVector).inflate(1.0), entitySelector
      );
      if (hitResult1 != null) {
         hitResult = hitResult1;
      }

      if (hitResult.getType() == Type.BLOCK && level.getBlockState(BlockPos.containing(hitResult.getLocation())).is(SCTags.Blocks.SUSPICIOUS_MINES)) {
         cir.setReturnValue(hitResult);
      }
   }

   @Inject(method = "onUseTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isClientSide()Z"), cancellable = true)
   private void securitycraft$checkForSuspiciousMine(
      Level level,
      LivingEntity entity,
      ItemStack stack,
      int tick,
      CallbackInfo ci,
      @Local Player player,
      @Local BlockHitResult blockHitResult,
      @Local BlockPos pos,
      @Local BlockState brushedState
   ) {
      if (!level.isClientSide() && brushedState.is(SCTags.Blocks.SUSPICIOUS_MINES) && level.getBlockEntity(pos) instanceof BrushableMineBlockEntity be) {
         boolean brushFinished = be.brush(level.getGameTime(), player, blockHitResult.getDirection());
         if (brushFinished) {
            stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
         }

         ci.cancel();
      }
   }
}
