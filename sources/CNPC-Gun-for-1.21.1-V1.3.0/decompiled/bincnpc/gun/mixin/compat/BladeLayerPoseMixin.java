package bincnpc.gun.mixin.compat;

import bincnpc.gun.client.animation.NpcAnimations;
import com.mojang.blaze3d.vertex.PoseStack;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "mods.flammpfeil.slashblade.client.renderer.layers.LayerSlashBlade", remap = false)
public abstract class BladeLayerPoseMixin {
   @Inject(
      method = "setUserPose(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/entity/LivingEntity;FLmods/flammpfeil/slashblade/capability/slashblade/ISlashBladeState;)V",
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void cnpcgun$sharedPose(PoseStack pose, LivingEntity entity, float partialTick, ISlashBladeState state, CallbackInfo ci) {
      if (entity instanceof EntityNPCInterface npc && NpcAnimations.nativeRoot(npc)) {
         ci.cancel();
      }
   }
}
