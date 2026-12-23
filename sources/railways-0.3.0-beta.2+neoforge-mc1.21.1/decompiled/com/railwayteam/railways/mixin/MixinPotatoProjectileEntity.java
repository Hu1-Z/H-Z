package com.railwayteam.railways.mixin;

import com.railwayteam.railways.content.palettes.painting.PaintPitcherItem;
import com.simibubi.create.content.equipment.potatoCannon.PotatoProjectileEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PotatoProjectileEntity.class)
public abstract class MixinPotatoProjectileEntity extends AbstractHurtingProjectile {
   @Shadow
   protected ItemStack stack;

   private MixinPotatoProjectileEntity(EntityType<? extends AbstractHurtingProjectile> entityType, Level level) {
      super(entityType, level);
   }

   @Inject(
      method = "onHitBlock",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/projectile/AbstractHurtingProjectile;onHitBlock(Lnet/minecraft/world/phys/BlockHitResult;)V"
      )
   )
   private void handleCustomHit(BlockHitResult ray, CallbackInfo ci) {
      if (this.stack.getItem() instanceof PaintPitcherItem item) {
         item.projectilePaint(this.stack, this.level(), ray);
      }
   }
}
