package net.mehvahdjukaar.supplementaries.api;

import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.IFireItemBehaviorRegistry;
import net.minecraft.core.RegistryAccess;

public interface IFireItemBehaviorProvider {
   void register(RegistryAccess var1, IFireItemBehaviorRegistry var2);
}
