package noppes.npcs.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public interface EntityIMixin {
   @Accessor("removalReason")
   RemovalReason removal();

   @Accessor("removalReason")
   void removal(RemovalReason var1);

   @Accessor
   void setLevel(Level var1);

   @Invoker
   Vec3 invokeGetPassengerAttachmentPoint(Entity var1, EntityDimensions var2, float var3);
}
