package bincnpc.gun.mixin.compat;

import net.minecraft.core.Position;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "com.atsuishio.superbwarfare.item.projectile.AbstractProjectileDispenseBehavior", remap = false)
public interface SuperbProjectileFactoryAccess {
   @Invoker("getProjectile")
   Projectile cnpcgun$projectile(Level var1, Position var2, ItemStack var3);
}
