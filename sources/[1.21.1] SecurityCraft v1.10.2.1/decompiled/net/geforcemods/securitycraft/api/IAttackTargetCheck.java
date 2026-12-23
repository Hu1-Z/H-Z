package net.geforcemods.securitycraft.api;

import net.minecraft.world.entity.Entity;

@FunctionalInterface
public interface IAttackTargetCheck {
   boolean canAttack(Entity var1);
}
