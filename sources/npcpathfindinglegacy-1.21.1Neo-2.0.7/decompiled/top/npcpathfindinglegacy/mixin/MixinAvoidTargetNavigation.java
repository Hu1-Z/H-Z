package top.npcpathfindinglegacy.mixin;

import net.minecraft.world.entity.ai.navigation.PathNavigation;
import noppes.npcs.ai.EntityAIAvoidTarget;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EntityAIAvoidTarget.class, remap = false)
public abstract class MixinAvoidTargetNavigation {
   @Shadow
   private EntityNPCInterface npc;
   @Shadow
   private PathNavigation entityPathNavigate;

   @Inject(method = {"canUse", "canContinueToUse"}, at = @At("HEAD"), remap = false)
   private void npcpathfindinglegacy$refreshQueryNavigation(CallbackInfoReturnable<Boolean> cir) {
      this.entityPathNavigate = this.npc.getNavigation();
   }

   @Inject(method = "start", at = @At("HEAD"), remap = false)
   private void npcpathfindinglegacy$refreshStartNavigation(CallbackInfo ci) {
      this.entityPathNavigate = this.npc.getNavigation();
   }
}
