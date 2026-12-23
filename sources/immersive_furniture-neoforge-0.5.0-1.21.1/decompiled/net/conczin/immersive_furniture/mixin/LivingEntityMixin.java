package net.conczin.immersive_furniture.mixin;

import dev.ryanhcode.sable.companion.SableCompanion;
import java.util.Optional;
import net.conczin.immersive_furniture.InteractionManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {
   public LivingEntityMixin(EntityType<?> entityType, Level level) {
      super(entityType, level);
   }

   @Shadow
   public abstract Optional<BlockPos> getSleepingPos();

   @Shadow
   public abstract boolean isSleeping();

   @Inject(method = "checkBedExists()Z", at = @At("HEAD"), cancellable = true)
   private void immersiveFurniture$checkBedExists(CallbackInfoReturnable<Boolean> cir) {
      Optional<BlockPos> sleepingPos = this.getSleepingPos();
      if (sleepingPos.isPresent() && InteractionManager.isFurnitureBed(this.level(), sleepingPos.get())) {
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "getBedOrientation()Lnet/minecraft/core/Direction;", at = @At("HEAD"), cancellable = true)
   private void immersiveFurniture$getBedOrientation(CallbackInfoReturnable<Direction> cir) {
      Optional<BlockPos> sleepingPos = this.getSleepingPos();
      if (sleepingPos.isPresent() && InteractionManager.isFurnitureBed(this.level(), sleepingPos.get())) {
         cir.setReturnValue(null);
      }
   }

   @Inject(method = "setPosToBed(Lnet/minecraft/core/BlockPos;)V", at = @At("HEAD"), cancellable = true)
   private void immersiveFurniture$setPosToBed(BlockPos pos, CallbackInfo ci) {
      if (InteractionManager.isFurnitureBed(this.level(), pos)) {
         this.immersiveFurniture$MoveToBed();
         ci.cancel();
      }
   }

   @Inject(method = "tick", at = @At("TAIL"))
   private void immersiveFurniture$tick(CallbackInfo ci) {
      if (this.isSleeping()) {
         this.immersiveFurniture$MoveToBed();
      }
   }

   @Unique
   private void immersiveFurniture$MoveToBed() {
      InteractionManager.Interaction interaction = InteractionManager.INSTANCE.getInteraction((LivingEntity)this);
      if (interaction != null) {
         float rotation = interaction.offset().rotation();
         this.setYRot(-rotation - 90.0F);
         this.setYBodyRot(-rotation - 90.0F);
         this.setYHeadRot(-rotation - 90.0F);
         Vector3d position = new Vector3d(
            (double)interaction.pos().getX() + interaction.offset().offset().x(),
            (double)interaction.pos().getY() + interaction.offset().offset().y(),
            (double)interaction.pos().getZ() + interaction.offset().offset().z()
         );
         SableCompanion.INSTANCE.projectOutOfSubLevel(this.level(), position);
         this.setPos(position.x, position.y, position.z);
      }
   }
}
