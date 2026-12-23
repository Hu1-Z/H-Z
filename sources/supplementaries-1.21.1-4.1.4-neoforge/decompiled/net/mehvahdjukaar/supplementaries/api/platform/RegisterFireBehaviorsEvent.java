package net.mehvahdjukaar.supplementaries.api.platform;

import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.IFireItemBehavior;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.IFireItemBehaviorRegistry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.Event;
import org.jetbrains.annotations.ApiStatus.Internal;

public class RegisterFireBehaviorsEvent extends Event implements IFireItemBehaviorRegistry {
   private final RegistryAccess registry;
   private final IFireItemBehaviorRegistry delegate;

   @Internal
   public RegisterFireBehaviorsEvent(RegistryAccess registry, IFireItemBehaviorRegistry delegate) {
      this.registry = registry;
      this.delegate = delegate;
   }

   public RegistryAccess getRegistryAccess() {
      return this.registry;
   }

   @Override
   public void registerCannonBehavior(ItemLike item, IFireItemBehavior behavior) {
      this.delegate.registerCannonBehavior(item, behavior);
   }

   @Override
   public void registerPresentBehavior(ItemLike item, IFireItemBehavior behavior) {
      this.delegate.registerPresentBehavior(item, behavior);
   }
}
