package net.mcreator.createstuffadditions.procedures;

import net.mcreator.createstuffadditions.init.CreateSaModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

public class DrillModuleEntityIsHurtProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      if (entity != null && sourceentity != null) {
         double slot = 0.0;
         if (entity.isPassenger()) {
            if (sourceentity instanceof Player) {
               if (sourceentity == (entity.getVehicle() instanceof TamableAnimal _tamEnt ? _tamEnt.getOwner() : null)) {
                  if (world instanceof ServerLevel _level) {
                     ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack((ItemLike)CreateSaModItems.BRASS_DRILL_HEAD.get()));
                     entityToSpawn.setPickUpDelay(10);
                     _level.addFreshEntity(entityToSpawn);
                  }

                  for (int index0 = 0; index0 < 3; index0++) {
                     if (world instanceof ServerLevel _level) {
                        ItemEntity entityToSpawn = new ItemEntity(
                           _level,
                           x,
                           y,
                           z,
                           (new Object() {
                                 public ItemStack getItemStack(int sltid, Entity entityx) {
                                    return entityx.getCapability(ItemHandler.ENTITY, null) instanceof IItemHandlerModifiable _modHandler
                                       ? _modHandler.getStackInSlot(sltid).copy()
                                       : ItemStack.EMPTY;
                                 }
                              })
                              .getItemStack((int)slot, entity)
                        );
                        entityToSpawn.setPickUpDelay(10);
                        _level.addFreshEntity(entityToSpawn);
                     }

                     slot++;
                  }

                  if (!entity.level().isClientSide()) {
                     entity.discard();
                  }
               }
            } else {
               if (world instanceof ServerLevel _level) {
                  ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack((ItemLike)CreateSaModItems.BRASS_DRILL_HEAD.get()));
                  entityToSpawn.setPickUpDelay(10);
                  _level.addFreshEntity(entityToSpawn);
               }

               for (int index1 = 0; index1 < 3; index1++) {
                  if (world instanceof ServerLevel _level) {
                     ItemEntity entityToSpawn = new ItemEntity(
                        _level,
                        x,
                        y,
                        z,
                        (new Object() {
                              public ItemStack getItemStack(int sltid, Entity entity) {
                                 return entity.getCapability(ItemHandler.ENTITY, null) instanceof IItemHandlerModifiable _modHandler
                                    ? _modHandler.getStackInSlot(sltid).copy()
                                    : ItemStack.EMPTY;
                              }
                           })
                           .getItemStack((int)slot, entity)
                     );
                     entityToSpawn.setPickUpDelay(10);
                     _level.addFreshEntity(entityToSpawn);
                  }

                  slot++;
               }

               if (!entity.level().isClientSide()) {
                  entity.discard();
               }
            }
         } else {
            if (world instanceof ServerLevel _level) {
               ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack((ItemLike)CreateSaModItems.BRASS_DRILL_HEAD.get()));
               entityToSpawn.setPickUpDelay(10);
               _level.addFreshEntity(entityToSpawn);
            }

            for (int index2 = 0; index2 < 3; index2++) {
               if (world instanceof ServerLevel _level) {
                  ItemEntity entityToSpawn = new ItemEntity(
                     _level,
                     x,
                     y,
                     z,
                     (new Object() {
                           public ItemStack getItemStack(int sltid, Entity entity) {
                              return entity.getCapability(ItemHandler.ENTITY, null) instanceof IItemHandlerModifiable _modHandler
                                 ? _modHandler.getStackInSlot(sltid).copy()
                                 : ItemStack.EMPTY;
                           }
                        })
                        .getItemStack((int)slot, entity)
                  );
                  entityToSpawn.setPickUpDelay(10);
                  _level.addFreshEntity(entityToSpawn);
               }

               slot++;
            }

            if (!entity.level().isClientSide()) {
               entity.discard();
            }
         }
      }
   }
}
