package bin.cnpcplus.mixin;

import bin.cnpcplus.util.FreezeHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.client.EntityUtil;
import noppes.npcs.entity.EntityCustomNpc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityCustomNpc.class)
public class EntityCustomNpcMixin {
   @Unique
   private double cnpcplus$savedX;
   @Unique
   private double cnpcplus$savedY;
   @Unique
   private double cnpcplus$savedZ;
   @Unique
   private float cnpcplus$savedYRot;
   @Unique
   private float cnpcplus$savedYBodyRot;
   @Unique
   private float cnpcplus$savedYHeadRot;
   @Unique
   private double cnpcplus$modelDeathX;
   @Unique
   private double cnpcplus$modelDeathY;
   @Unique
   private double cnpcplus$modelDeathZ;
   @Unique
   private boolean cnpcplus$modelDeathPosSaved;
   @Unique
   private boolean cnpcplus$everAlive;

   @Redirect(
      method = "tick",
      at = @At(
         value = "INVOKE",
         target = "Lnoppes/npcs/client/EntityUtil;Copy(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;)V"
      ),
      remap = false
   )
   private void cnpcplus$redirectEntityCopy(LivingEntity copied, LivingEntity entity) {
      EntityCustomNpc self = (EntityCustomNpc)this;
      if (!self.isKilled()) {
         EntityUtil.Copy(copied, entity);
      }
   }

   @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;tick()V"), remap = false)
   private void cnpcplus$skipModelEntityTick(LivingEntity entity) {
      EntityCustomNpc self = (EntityCustomNpc)this;
      if (!self.isKilled()) {
         entity.tick();
      }
   }

   @Inject(method = "tick", at = @At("HEAD"), remap = false)
   private void cnpcplus$savePosition(CallbackInfo ci) {
      EntityCustomNpc self = (EntityCustomNpc)this;
      this.cnpcplus$savedX = self.getX();
      this.cnpcplus$savedY = self.getY();
      this.cnpcplus$savedZ = self.getZ();
      this.cnpcplus$savedYRot = self.getYRot();
      this.cnpcplus$savedYBodyRot = self.yBodyRot;
      this.cnpcplus$savedYHeadRot = self.yHeadRot;
      if (self.isKilled()) {
         Entity modelEntity = self.modelData.getEntity(self);
         if (modelEntity != null && !this.cnpcplus$modelDeathPosSaved) {
            this.cnpcplus$modelDeathX = modelEntity.getX();
            this.cnpcplus$modelDeathY = modelEntity.getY();
            this.cnpcplus$modelDeathZ = modelEntity.getZ();
            this.cnpcplus$modelDeathPosSaved = true;
         }
      } else {
         this.cnpcplus$everAlive = true;
         this.cnpcplus$modelDeathPosSaved = false;
         Entity modelEntity = self.modelData.getEntity(self);
         if (modelEntity instanceof LivingEntity living) {
            if (living.isInvisible()) {
               living.setInvisible(false);
            }

            if (living.deathTime != 0) {
               living.deathTime = 0;
            }

            if (living.getHealth() <= 0.0F) {
               living.setHealth(living.getMaxHealth());
            }
         }

         if (self.level().isClientSide && self.deathTime != 0) {
            self.deathTime = 0;
         }
      }
   }

   @Inject(method = "tick", at = @At("TAIL"), remap = false)
   private void cnpcplus$freezeDeadNpcAndModel(CallbackInfo ci) {
      EntityCustomNpc self = (EntityCustomNpc)this;
      if (self.isKilled()) {
         if (self.level().isClientSide && !this.cnpcplus$everAlive && self.deathTime < 20) {
            self.deathTime = 20;
         }

         self.setPos(this.cnpcplus$savedX, this.cnpcplus$savedY, this.cnpcplus$savedZ);
         self.setYRot(this.cnpcplus$savedYRot);
         self.yBodyRot = this.cnpcplus$savedYBodyRot;
         self.yHeadRot = this.cnpcplus$savedYHeadRot;
         self.setDeltaMovement(0.0, 0.0, 0.0);
         FreezeHelper.freezeAnimation(self);
         FreezeHelper.freezePosition(self);
         self.attackAnim = 0.0F;
         self.oAttackAnim = 0.0F;
         self.hurtTime = 0;
         Entity modelEntity = self.modelData.getEntity(self);
         if (modelEntity instanceof LivingEntity living) {
            living.setHealth(0.0F);
            living.deathTime = self.deathTime;
            living.setPos(this.cnpcplus$modelDeathX, this.cnpcplus$modelDeathY, this.cnpcplus$modelDeathZ);
            living.setYRot(this.cnpcplus$savedYRot);
            living.setDeltaMovement(0.0, 0.0, 0.0);
            FreezeHelper.freezePosition(living);
            FreezeHelper.freezeAnimation(living);
            FreezeHelper.freezeRotation(living);
            living.attackAnim = 0.0F;
            living.oAttackAnim = 0.0F;
            living.hurtTime = 0;
            if (self.deathTime > 20 && self.stats.hideKilledBody) {
               living.setInvisible(true);
            }
         }
      }
   }
}
