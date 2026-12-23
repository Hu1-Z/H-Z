package net.mehvahdjukaar.supplementaries.integration.create;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BambooSpikesBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BambooSpikesBlockTile;
import net.mehvahdjukaar.supplementaries.integration.CreateCompat;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class BambooSpikesBehavior implements MovementBehaviour {
   private static final BambooSpikesBlockTile DUMMY = new BambooSpikesBlockTile(BlockPos.ZERO, ModRegistry.BAMBOO_SPIKES.get().defaultBlockState());

   public static boolean isVecPointingTowards(Vec3 vec, Direction direction) {
      return Vec3.atLowerCornerOf(direction.getNormal()).dot(vec.normalize()) > 0.125;
   }

   public boolean isActive(MovementContext context) {
      return super.isActive(context) && !isVecPointingTowards(context.relativeMotion, (Direction)context.state.getValue(BambooSpikesBlock.FACING));
   }

   public void tick(MovementContext context) {
      this.damageEntities(context);
   }

   public void damageEntities(MovementContext context) {
      Level world = context.world;
      Vec3 pos = context.position;
      DamageSource damageSource = BambooSpikesBlock.getDamageSource(world);

      label62:
      for (Entity entity : world.getEntitiesOfClass(Entity.class, new AABB(pos.add(-0.5, -0.5, -0.5), pos.add(0.5, 0.5, 0.5)))) {
         if (!(entity instanceof ItemEntity) && !CreateCompat.isContraptionEntity(entity) && (!(entity instanceof Player player) || !player.isCreative())) {
            if (entity instanceof AbstractMinecart) {
               for (Entity passenger : entity.getIndirectPassengers()) {
                  if (CreateCompat.isContraption(context, passenger)) {
                     continue label62;
                  }
               }
            }

            if (entity.isAlive() && entity instanceof LivingEntity livingEntity && !world.isClientSide) {
               double pow = 5.0 * Math.pow(context.relativeMotion.length(), 0.4) + 1.0;
               float damage = (float)Mth.clamp(pow, 2.0, 6.0);
               entity.hurt(damageSource, damage);
               this.doTileStuff(context, world, livingEntity);
            }

            if (world.isClientSide == (entity instanceof Player)) {
               Vec3 motionBoost = context.motion.add(0.0, context.motion.length() / 4.0, 0.0);
               int maxBoost = 4;
               if (motionBoost.length() > maxBoost) {
                  motionBoost = motionBoost.subtract(motionBoost.normalize().scale(motionBoost.length() - maxBoost));
               }

               entity.setDeltaMovement(entity.getDeltaMovement().add(motionBoost));
               entity.hurtMarked = true;
            }
         }
      }
   }

   private void doTileStuff(MovementContext context, @NotNull Level world, LivingEntity le) {
      CompoundTag com = context.blockEntityData;
      if (com != null) {
         long lastTicked = com.getLong("LastTicked");
         if (!this.isOnCooldown(world, lastTicked)) {
            DUMMY.loadWithComponents(com, world.registryAccess());
            if (DUMMY.interactWithEntity(le, world)) {
               CreateCompat.changeState(context, (BlockState)context.state.setValue(BambooSpikesBlock.TIPPED, false));
            }

            com = DUMMY.saveWithFullMetadata(world.registryAccess());
            lastTicked = world.getGameTime();
            com.putLong("LastTicked", lastTicked);
            context.blockEntityData = com;
         }
      }
   }

   public boolean isOnCooldown(Level world, long lastTicked) {
      return world.getGameTime() - lastTicked < 20L;
   }
}
