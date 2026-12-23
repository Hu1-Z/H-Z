package net.mehvahdjukaar.supplementaries.common.block.dispenser;

import net.mehvahdjukaar.supplementaries.common.entities.SlimeBallEntity;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

class ThrowableSlimeballBehavior extends ProjectileBehavior {
   protected ThrowableSlimeballBehavior(Item item) {
      super(item);
   }

   @Override
   protected SoundEvent getSound() {
      return ModSounds.SLIMEBALL_THROW.get();
   }

   @Override
   protected Projectile getProjectileEntity(BlockSource source, Position position, ItemStack stackIn) {
      return new SlimeBallEntity(source.level(), position.x(), position.y(), position.z());
   }

   @Override
   protected float getProjectileInaccuracy() {
      return 6.0F;
   }

   @Override
   protected float getProjectileVelocity() {
      return 0.9166667F;
   }
}
