package snownee.kiwi.mixin.customization.sit;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public interface EntityAccess {
   @Invoker
   boolean callCanRide(Entity var1);
}
