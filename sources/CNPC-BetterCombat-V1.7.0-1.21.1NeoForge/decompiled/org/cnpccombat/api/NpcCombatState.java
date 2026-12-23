package org.cnpccombat.api;

import net.bettercombat.api.AttackHand;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

public interface NpcCombatState {
   int cnpc$getComboCount();

   void cnpc$setComboCount(int var1);

   int cnpc$getAttackCooldown();

   void cnpc$setAttackCooldown(int var1);

   int cnpc$getWindupTicks();

   void cnpc$setWindupTicks(int var1);

   int cnpc$getComboResetTicks();

   void cnpc$setComboResetTicks(int var1);

   @Nullable
   AttackHand cnpc$getPendingAttack();

   void cnpc$setPendingAttack(@Nullable AttackHand var1);

   int cnpc$getIntendedTargetId();

   void cnpc$setIntendedTargetId(int var1);

   boolean cnpc$isCallingVanillaAttack();

   void cnpc$setCallingVanillaAttack(boolean var1);

   void cnpc$beginCombatAttack(Entity var1);

   void cnpc$tickCombatAttack();
}
