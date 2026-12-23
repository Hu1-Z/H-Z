package net.conczin.immersive_furniture.mixin.client;

import dev.ryanhcode.sable.companion.ClientSubLevelAccess;
import dev.ryanhcode.sable.companion.SableCompanion;
import net.conczin.immersive_furniture.InteractionManager;
import net.minecraft.client.Camera;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Camera.class, priority = 700)
public abstract class CameraMixin {
   @Shadow
   protected abstract void setRotation(float var1, float var2);

   @Shadow
   protected abstract void setPosition(double var1, double var3, double var5);

   @Shadow
   public abstract Vec3 getPosition();

   @Shadow
   protected abstract void move(float var1, float var2, float var3);

   @Inject(method = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V", at = @At("TAIL"))
   private void immersiveFurniture$setup(BlockGetter level, Entity entity, boolean detached, boolean thirdPersonReverse, float partialTick, CallbackInfo ci) {
      if (!detached && entity instanceof LivingEntity livingEntity && livingEntity.isSleeping()) {
         InteractionManager.Interaction interaction = InteractionManager.INSTANCE.getInteraction(livingEntity);
         if (interaction != null) {
            this.move(0.0F, -0.3F, 0.0F);
            this.setRotation(interaction.offset().rotation(), 0.0F);
            Vector3f offset = interaction.offset().offset();
            BlockPos pos = interaction.pos();
            Vec3 position = new Vec3((double)pos.getX() + offset.x, (double)pos.getY() + offset.y + 0.4, (double)pos.getZ() + offset.z);
            ClientSubLevelAccess subLevel = SableCompanion.INSTANCE.getContainingClient(pos);
            if (subLevel != null) {
               position = subLevel.renderPose(partialTick).transformPosition(position);
            }

            this.setPosition(position.x, position.y, position.z);
         }
      }
   }
}
