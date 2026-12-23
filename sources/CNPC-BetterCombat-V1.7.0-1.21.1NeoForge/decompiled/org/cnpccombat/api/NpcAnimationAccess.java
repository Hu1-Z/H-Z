package org.cnpccombat.api;

import dev.kosmx.playerAnim.api.layered.AnimationStack;
import java.util.List;
import net.bettercombat.api.fx.ParticlePlacement;
import net.bettercombat.api.fx.TrailAppearance;

public interface NpcAnimationAccess {
   AnimationStack cnpc$getAnimationStack();

   float cnpc$getRenderPartialTick();

   void cnpc$setRenderPartialTick(float var1);

   boolean cnpc$isAttackAnimationActive();

   boolean cnpc$isArmAnimationActive();

   void cnpc$playAttackAnimation(String var1, boolean var2, boolean var3, float var4, float var5, float var6);

   void cnpc$playAttackParticles(boolean var1, float var2, int var3, List<ParticlePlacement> var4, TrailAppearance var5);
}
