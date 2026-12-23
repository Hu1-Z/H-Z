package net.geforcemods.securitycraft.misc;

import java.util.List;
import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.api.IAttackTargetCheck;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.world.entity.Entity;

public class ConfigAttackTargetCheck implements IAttackTargetCheck {
   @Override
   public boolean canAttack(Entity potentialTarget) {
      return ((List)ConfigHandler.SERVER.sentryAttackableEntitiesAllowlist.get()).contains(Utils.getRegistryName(potentialTarget.getType()).toString());
   }
}
