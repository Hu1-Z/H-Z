package net.mcreator.createstuffadditions.procedures;

import java.util.Comparator;
import net.mcreator.createstuffadditions.entity.BrassDroneEntity;
import net.mcreator.createstuffadditions.init.CreateSaModEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class BrassDroneItemRightclickedProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Direction direction, Entity entity, ItemStack itemstack) {
      if (direction != null && entity != null) {
         double posX = 0.0;
         double posY = 0.0;
         double posZ = 0.0;
         if (direction == Direction.UP) {
            posX = x + 0.5;
            posY = y + 1.0;
            posZ = z + 0.5;
         } else if (direction == Direction.DOWN) {
            posX = x + 0.5;
            posY = y - 1.0;
            posZ = z + 0.5;
         } else if (direction == Direction.NORTH) {
            posX = x + 0.5;
            posY = y;
            posZ = z - 1.0;
         } else if (direction == Direction.SOUTH) {
            posX = x + 0.5;
            posY = y;
            posZ = z + 1.5;
         } else if (direction == Direction.WEST) {
            posX = x - 1.0;
            posY = y;
            posZ = z + 0.5;
         } else if (direction == Direction.EAST) {
            posX = x + 1.5;
            posY = y;
            posZ = z + 0.5;
         }

         if ((entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == itemstack.getItem()) {
            if (entity instanceof LivingEntity _entity) {
               _entity.swing(InteractionHand.MAIN_HAND, true);
            }

            if (world instanceof Level _level) {
               if (!_level.isClientSide()) {
                  _level.playSound(
                     null,
                     BlockPos.containing(posX, posY, posZ),
                     (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("block.metal.place")),
                     SoundSource.NEUTRAL,
                     1.0F,
                     1.0F
                  );
               } else {
                  _level.playLocalSound(
                     posX,
                     posY,
                     posZ,
                     (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("block.metal.place")),
                     SoundSource.NEUTRAL,
                     1.0F,
                     1.0F,
                     false
                  );
               }
            }

            if (world instanceof ServerLevel _level) {
               Entity entityToSpawn = ((EntityType)CreateSaModEntities.BRASS_DRONE.get())
                  .spawn(_level, BlockPos.containing(posX, posY, posZ), MobSpawnType.MOB_SUMMONED);
               if (entityToSpawn != null) {
                  entityToSpawn.setYRot(entity.getYRot() + 180.0F);
                  entityToSpawn.setYBodyRot(entity.getYRot() + 180.0F);
                  entityToSpawn.setYHeadRot(entity.getYRot() + 180.0F);
                  entityToSpawn.setDeltaMovement(0.0, 0.0, 0.0);
               }
            }

            Entity _player = world.getEntitiesOfClass(BrassDroneEntity.class, AABB.ofSize(new Vec3(posX, posY, posZ), 1.0, 1.0, 1.0), e -> true)
               .stream()
               .sorted((new Object() {
                  Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                     return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
                  }
               }).compareDistOf(posX, posY, posZ))
               .findFirst()
               .orElse(null);
            if (_player instanceof TamableAnimal _toTame && entity instanceof Player _owner) {
               _toTame.tame(_owner);
            }

            if (!(new Object() {
                     public boolean checkGamemode(Entity _ent) {
                        if (_ent instanceof ServerPlayer _serverPlayer) {
                           return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.CREATIVE;
                        } else {
                           return _ent.level().isClientSide() && _ent instanceof Player _playerx
                              ? Minecraft.getInstance().getConnection().getPlayerInfo(_playerx.getGameProfile().getId()) != null
                                 && Minecraft.getInstance().getConnection().getPlayerInfo(_playerx.getGameProfile().getId()).getGameMode() == GameType.CREATIVE
                              : false;
                        }
                     }
                  })
                  .checkGamemode(entity)
               && entity instanceof LivingEntity _entity) {
               ItemStack _setstack = ItemStack.EMPTY.copy();
               _setstack.setCount(1);
               _entity.setItemInHand(InteractionHand.MAIN_HAND, _setstack);
               if (_entity instanceof Player _playerx) {
                  _playerx.getInventory().setChanged();
               }
            }
         }
      }
   }
}
