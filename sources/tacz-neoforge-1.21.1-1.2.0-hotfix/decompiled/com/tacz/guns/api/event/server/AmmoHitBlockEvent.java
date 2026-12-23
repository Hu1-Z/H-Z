package com.tacz.guns.api.event.server;

import com.tacz.guns.entity.EntityKineticBullet;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public class AmmoHitBlockEvent extends Event implements ICancellableEvent {
   private final Level level;
   private final BlockHitResult hitResult;
   private final BlockState state;
   private final EntityKineticBullet ammo;

   public AmmoHitBlockEvent(Level level, BlockHitResult hitResult, BlockState state, EntityKineticBullet ammo) {
      this.level = level;
      this.hitResult = hitResult;
      this.state = state;
      this.ammo = ammo;
   }

   public Level getLevel() {
      return this.level;
   }

   public BlockHitResult getHitResult() {
      return this.hitResult;
   }

   public BlockState getState() {
      return this.state;
   }

   public EntityKineticBullet getAmmo() {
      return this.ammo;
   }
}
