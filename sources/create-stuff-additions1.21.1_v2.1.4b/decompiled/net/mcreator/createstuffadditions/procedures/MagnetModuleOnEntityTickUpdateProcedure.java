package net.mcreator.createstuffadditions.procedures;

import java.util.Comparator;
import net.mcreator.createstuffadditions.entity.BrassDroneEntity;
import net.mcreator.createstuffadditions.entity.MagnetModuleEntity;
import net.mcreator.createstuffadditions.init.CreateSaModItems;
import net.mcreator.createstuffadditions.network.CreateSaModVariables;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

public class MagnetModuleOnEntityTickUpdateProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         double slot = 0.0;
         if (entity.isPassenger()) {
            Entity _ent = entity;
            _ent.setYRot(entity.getVehicle().getYRot());
            _ent.setXRot(0.0F);
            _ent.setYBodyRot(_ent.getYRot());
            _ent.setYHeadRot(_ent.getYRot());
            _ent.yRotO = _ent.getYRot();
            _ent.xRotO = _ent.getXRot();
            if (_ent instanceof LivingEntity _entity) {
               _entity.yBodyRotO = _entity.getYRot();
               _entity.yHeadRotO = _entity.getYRot();
            }
         }

         if (entity.getVehicle() instanceof BrassDroneEntity) {
            if (!entity.getVehicle().getPersistentData().getBoolean("tagStatic")
               && ((entity.getVehicle() instanceof TamableAnimal _tamEnt ? _tamEnt.getOwner() : null) instanceof LivingEntity _livEnt
                        ? _livEnt.getMainHandItem()
                        : ItemStack.EMPTY)
                     .getItem()
                  == CreateSaModItems.DRONE_CONTROLLER.get()
               && ((CustomData)((entity.getVehicle() instanceof TamableAnimal _tamEnt ? _tamEnt.getOwner() : null) instanceof LivingEntity _livEnt
                        ? _livEnt.getMainHandItem()
                        : ItemStack.EMPTY)
                     .getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY))
                  .copyTag()
                  .getBoolean("tagAction")) {
               Vec3 _center = new Vec3(entity.getX(), entity.getY() - 1.0, entity.getZ());

               for (Entity entityiterator : world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(4.0), e -> true)
                  .stream()
                  .sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center)))
                  .toList()) {
                  if (entityiterator instanceof ItemEntity) {
                     entityiterator.setDeltaMovement(
                        new Vec3(
                           (entity.getX() - entityiterator.getX()) * 0.2,
                           (entity.getY() - 1.0 - entityiterator.getY()) * 0.2,
                           (entity.getZ() - entityiterator.getZ()) * 0.2
                        )
                     );
                  } else if (!(entityiterator instanceof MagnetModuleEntity)
                     && !(entityiterator instanceof BrassDroneEntity)
                     && !entityiterator.getDisplayName()
                        .getString()
                        .equals((entity.getVehicle() instanceof TamableAnimal _tamEnt ? _tamEnt.getOwner() : null).getDisplayName().getString())) {
                     entityiterator.setDeltaMovement(
                        new Vec3(
                           entityiterator.getDeltaMovement().x() + (entity.getX() - entityiterator.getX()) * 0.005,
                           entityiterator.getDeltaMovement().y() + (entity.getY() - 1.0 - entityiterator.getY()) * 0.005,
                           entityiterator.getDeltaMovement().z() + (entity.getZ() - entityiterator.getZ()) * 0.005
                        )
                     );
                  }
               }

               _center = new Vec3(entity.getX(), entity.getY() - 2.0, entity.getZ());

               for (Entity entityiterator : world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(1.0), e -> true)
                  .stream()
                  .sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center)))
                  .toList()) {
                  entityiterator.setDeltaMovement(
                     new Vec3(
                        (entity.getX() - entityiterator.getX()) * 0.5,
                        (entity.getY() - 2.0 - entityiterator.getY()) * 0.5,
                        (entity.getZ() - entityiterator.getZ()) * 0.5
                     )
                  );
               }

               if (world.getBlockState(BlockPos.containing(Math.floor(entity.getX()), Math.floor(entity.getY()) - 2.0, Math.floor(entity.getZ())))
                        .getDestroySpeed(world, BlockPos.containing(Math.floor(entity.getX()), Math.floor(entity.getY()) - 2.0, Math.floor(entity.getZ())))
                     >= 0.0F
                  && world.getBlockState(BlockPos.containing(Math.floor(entity.getX()), Math.floor(entity.getY()) - 2.0, Math.floor(entity.getZ())))
                        .getDestroySpeed(world, BlockPos.containing(Math.floor(entity.getX()), Math.floor(entity.getY()) - 2.0, Math.floor(entity.getZ())))
                     < 50.0F
                  && world.getBlockState(BlockPos.containing(Math.floor(entity.getX()), Math.floor(entity.getY()) - 2.0, Math.floor(entity.getZ()))).getBlock()
                     != Blocks.SPAWNER
                  && !world.isEmptyBlock(BlockPos.containing(Math.floor(entity.getX()), Math.floor(entity.getY()) - 2.0, Math.floor(entity.getZ())))
                  && !CreateSaModVariables.MapVariables.get(world).MagnetModuleBlockLimitation
                  && ((CustomData)((entity.getVehicle() instanceof TamableAnimal _tamEnt ? _tamEnt.getOwner() : null) instanceof LivingEntity _livEnt
                           ? _livEnt.getMainHandItem()
                           : ItemStack.EMPTY)
                        .getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY))
                     .copyTag()
                     .getBoolean("tagPulseAction")) {
                  if (world instanceof ServerLevel _level) {
                     FallingBlockEntity.fall(
                        _level,
                        BlockPos.containing(Math.floor(entity.getX()) + 0.5, Math.floor(entity.getY()) - 2.0 + 0.5, Math.floor(entity.getZ()) + 0.5),
                        world.getBlockState(BlockPos.containing(Math.floor(entity.getX()), Math.floor(entity.getY()) - 2.0, Math.floor(entity.getZ())))
                     );
                  }

                  world.setBlock(
                     BlockPos.containing(Math.floor(entity.getX()), Math.floor(entity.getY()) - 2.0, Math.floor(entity.getZ())),
                     Blocks.AIR.defaultBlockState(),
                     3
                  );
                  if ((entity.getVehicle() instanceof TamableAnimal _tamEnt ? _tamEnt.getOwner() : null) instanceof Player _player) {
                     _player.getCooldowns()
                        .addCooldown(
                           ((entity.getVehicle() instanceof TamableAnimal _tamEnt ? _tamEnt.getOwner() : null) instanceof LivingEntity _livEnt
                                 ? _livEnt.getMainHandItem()
                                 : ItemStack.EMPTY)
                              .getItem(),
                           20
                        );
                  }
               }
            } else if (!entity.getVehicle().getPersistentData().getBoolean("tagStatic")
               && ((entity.getVehicle() instanceof TamableAnimal _tamEnt ? _tamEnt.getOwner() : null) instanceof LivingEntity _livEnt
                        ? _livEnt.getOffhandItem()
                        : ItemStack.EMPTY)
                     .getItem()
                  == CreateSaModItems.DRONE_CONTROLLER.get()
               && ((CustomData)((entity.getVehicle() instanceof TamableAnimal _tamEnt ? _tamEnt.getOwner() : null) instanceof LivingEntity _livEnt
                        ? _livEnt.getOffhandItem()
                        : ItemStack.EMPTY)
                     .getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY))
                  .copyTag()
                  .getBoolean("tagAction")) {
               Vec3 _center = new Vec3(entity.getX(), entity.getY() - 1.0, entity.getZ());

               for (Entity entityiterator : world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(4.0), e -> true)
                  .stream()
                  .sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center)))
                  .toList()) {
                  if (entityiterator instanceof ItemEntity) {
                     entityiterator.setDeltaMovement(
                        new Vec3(
                           (entity.getX() - entityiterator.getX()) * 0.2,
                           (entity.getY() - 1.0 - entityiterator.getY()) * 0.2,
                           (entity.getZ() - entityiterator.getZ()) * 0.2
                        )
                     );
                  } else if (!(entityiterator instanceof MagnetModuleEntity)
                     && !(entityiterator instanceof BrassDroneEntity)
                     && !entityiterator.getDisplayName()
                        .getString()
                        .equals((entity.getVehicle() instanceof TamableAnimal _tamEnt ? _tamEnt.getOwner() : null).getDisplayName().getString())) {
                     entityiterator.setDeltaMovement(
                        new Vec3(
                           entityiterator.getDeltaMovement().x() + (entity.getX() - entityiterator.getX()) * 0.005,
                           entityiterator.getDeltaMovement().y() + (entity.getY() - 1.0 - entityiterator.getY()) * 0.005,
                           entityiterator.getDeltaMovement().z() + (entity.getZ() - entityiterator.getZ()) * 0.005
                        )
                     );
                  }
               }

               _center = new Vec3(entity.getX(), entity.getY() - 2.0, entity.getZ());

               for (Entity entityiterator : world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(1.0), e -> true)
                  .stream()
                  .sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center)))
                  .toList()) {
                  entityiterator.setDeltaMovement(
                     new Vec3(
                        (entity.getX() - entityiterator.getX()) * 0.5,
                        (entity.getY() - 2.0 - entityiterator.getY()) * 0.5,
                        (entity.getZ() - entityiterator.getZ()) * 0.5
                     )
                  );
               }

               if (world.getBlockState(BlockPos.containing(Math.floor(entity.getX()), Math.floor(entity.getY()) - 2.0, Math.floor(entity.getZ())))
                        .getDestroySpeed(world, BlockPos.containing(Math.floor(entity.getX()), Math.floor(entity.getY()) - 2.0, Math.floor(entity.getZ())))
                     >= 0.0F
                  && world.getBlockState(BlockPos.containing(Math.floor(entity.getX()), Math.floor(entity.getY()) - 2.0, Math.floor(entity.getZ())))
                        .getDestroySpeed(world, BlockPos.containing(Math.floor(entity.getX()), Math.floor(entity.getY()) - 2.0, Math.floor(entity.getZ())))
                     < 50.0F
                  && world.getBlockState(BlockPos.containing(Math.floor(entity.getX()), Math.floor(entity.getY()) - 2.0, Math.floor(entity.getZ()))).getBlock()
                     != Blocks.SPAWNER
                  && !world.isEmptyBlock(BlockPos.containing(Math.floor(entity.getX()), Math.floor(entity.getY()) - 2.0, Math.floor(entity.getZ())))
                  && !CreateSaModVariables.MapVariables.get(world).MagnetModuleBlockLimitation
                  && ((CustomData)((entity.getVehicle() instanceof TamableAnimal _tamEnt ? _tamEnt.getOwner() : null) instanceof LivingEntity _livEnt
                           ? _livEnt.getOffhandItem()
                           : ItemStack.EMPTY)
                        .getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY))
                     .copyTag()
                     .getBoolean("tagPulseAction")) {
                  if (world instanceof ServerLevel _level) {
                     FallingBlockEntity.fall(
                        _level,
                        BlockPos.containing(Math.floor(entity.getX()) + 0.5, Math.floor(entity.getY()) - 2.0 + 0.5, Math.floor(entity.getZ()) + 0.5),
                        world.getBlockState(BlockPos.containing(Math.floor(entity.getX()), Math.floor(entity.getY()) - 2.0, Math.floor(entity.getZ())))
                     );
                  }

                  world.setBlock(
                     BlockPos.containing(Math.floor(entity.getX()), Math.floor(entity.getY()) - 2.0, Math.floor(entity.getZ())),
                     Blocks.AIR.defaultBlockState(),
                     3
                  );
                  if ((entity.getVehicle() instanceof TamableAnimal _tamEnt ? _tamEnt.getOwner() : null) instanceof Player _player) {
                     _player.getCooldowns()
                        .addCooldown(
                           ((entity.getVehicle() instanceof TamableAnimal _tamEnt ? _tamEnt.getOwner() : null) instanceof LivingEntity _livEnt
                                 ? _livEnt.getOffhandItem()
                                 : ItemStack.EMPTY)
                              .getItem(),
                           20
                        );
                  }
               }
            }
         } else {
            if (world instanceof ServerLevel _level) {
               ItemEntity entityToSpawn = new ItemEntity(
                  _level, entity.getX(), entity.getY(), entity.getZ(), new ItemStack((ItemLike)CreateSaModItems.COPPER_MAGNET.get())
               );
               entityToSpawn.setPickUpDelay(10);
               _level.addFreshEntity(entityToSpawn);
            }

            for (int index0 = 0; index0 < 3; index0++) {
               if (world instanceof ServerLevel _level) {
                  ItemEntity entityToSpawn = new ItemEntity(
                     _level,
                     entity.getX(),
                     entity.getY(),
                     entity.getZ(),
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

            if (world instanceof Level _level) {
               if (!_level.isClientSide()) {
                  _level.playSound(
                     null,
                     BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()),
                     (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.shield.break")),
                     SoundSource.NEUTRAL,
                     1.0F,
                     1.0F
                  );
               } else {
                  _level.playLocalSound(
                     entity.getX(),
                     entity.getY(),
                     entity.getZ(),
                     (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.shield.break")),
                     SoundSource.NEUTRAL,
                     1.0F,
                     1.0F,
                     false
                  );
               }
            }

            if (!entity.level().isClientSide()) {
               entity.discard();
            }
         }

         Vec3 _center = new Vec3(entity.getX(), entity.getY() - 1.0, entity.getZ());

         for (Entity entityiterator : world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(0.5), e -> true)
            .stream()
            .sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center)))
            .toList()) {
            if (entityiterator instanceof ItemEntity) {
               if ((
                     (new Object() {
                                 public ItemStack getItemStack(int sltid, Entity entity) {
                                    return entity.getCapability(ItemHandler.ENTITY, null) instanceof IItemHandlerModifiable _modHandler
                                       ? _modHandler.getStackInSlot(sltid).copy()
                                       : ItemStack.EMPTY;
                                 }
                              })
                              .getItemStack(0, entity)
                              .getItem()
                           == ItemStack.EMPTY.getItem()
                        || (new Object() {
                                 public ItemStack getItemStack(int sltid, Entity entity) {
                                    return entity.getCapability(ItemHandler.ENTITY, null) instanceof IItemHandlerModifiable _modHandler
                                       ? _modHandler.getStackInSlot(sltid).copy()
                                       : ItemStack.EMPTY;
                                 }
                              })
                              .getItemStack(0, entity)
                              .getItem()
                           == (entityiterator instanceof ItemEntity _itemEnt ? _itemEnt.getItem() : ItemStack.EMPTY).getItem()
                  )
                  && (new Object() {
                           public ItemStack getItemStack(int sltid, Entity entity) {
                              return entity.getCapability(ItemHandler.ENTITY, null) instanceof IItemHandlerModifiable _modHandler
                                 ? _modHandler.getStackInSlot(sltid).copy()
                                 : ItemStack.EMPTY;
                           }
                        })
                        .getItemStack(0, entity)
                        .getCount()
                     < 64) {
                  if (entity.getCapability(ItemHandler.ENTITY, null) instanceof IItemHandlerModifiable _modHandler) {
                     ItemStack _setstack = (entityiterator instanceof ItemEntity _itemEnt ? _itemEnt.getItem() : ItemStack.EMPTY).copy();
                     _setstack.setCount(
                        (new Object() {
                                 public ItemStack getItemStack(int sltid, Entity entity) {
                                    return entity.getCapability(ItemHandler.ENTITY, null) instanceof IItemHandlerModifiable _modHandler
                                       ? _modHandler.getStackInSlot(sltid).copy()
                                       : ItemStack.EMPTY;
                                 }
                              })
                              .getItemStack(0, entity)
                              .getCount()
                           + (entityiterator instanceof ItemEntity _itemEnt ? _itemEnt.getItem() : ItemStack.EMPTY).getCount()
                     );
                     _modHandler.setStackInSlot(0, _setstack);
                  }

                  if (!entityiterator.level().isClientSide()) {
                     entityiterator.discard();
                  }
               } else if ((
                     (new Object() {
                                 public ItemStack getItemStack(int sltid, Entity entity) {
                                    return entity.getCapability(ItemHandler.ENTITY, null) instanceof IItemHandlerModifiable _modHandler
                                       ? _modHandler.getStackInSlot(sltid).copy()
                                       : ItemStack.EMPTY;
                                 }
                              })
                              .getItemStack(1, entity)
                              .getItem()
                           == ItemStack.EMPTY.getItem()
                        || (new Object() {
                                 public ItemStack getItemStack(int sltid, Entity entity) {
                                    return entity.getCapability(ItemHandler.ENTITY, null) instanceof IItemHandlerModifiable _modHandler
                                       ? _modHandler.getStackInSlot(sltid).copy()
                                       : ItemStack.EMPTY;
                                 }
                              })
                              .getItemStack(1, entity)
                              .getItem()
                           == (entityiterator instanceof ItemEntity _itemEnt ? _itemEnt.getItem() : ItemStack.EMPTY).getItem()
                  )
                  && (new Object() {
                           public ItemStack getItemStack(int sltid, Entity entity) {
                              return entity.getCapability(ItemHandler.ENTITY, null) instanceof IItemHandlerModifiable _modHandler
                                 ? _modHandler.getStackInSlot(sltid).copy()
                                 : ItemStack.EMPTY;
                           }
                        })
                        .getItemStack(1, entity)
                        .getCount()
                     < 64) {
                  if (entity.getCapability(ItemHandler.ENTITY, null) instanceof IItemHandlerModifiable _modHandler) {
                     ItemStack _setstack = (entityiterator instanceof ItemEntity _itemEnt ? _itemEnt.getItem() : ItemStack.EMPTY).copy();
                     _setstack.setCount(
                        (new Object() {
                                 public ItemStack getItemStack(int sltid, Entity entity) {
                                    return entity.getCapability(ItemHandler.ENTITY, null) instanceof IItemHandlerModifiable _modHandler
                                       ? _modHandler.getStackInSlot(sltid).copy()
                                       : ItemStack.EMPTY;
                                 }
                              })
                              .getItemStack(1, entity)
                              .getCount()
                           + (entityiterator instanceof ItemEntity _itemEnt ? _itemEnt.getItem() : ItemStack.EMPTY).getCount()
                     );
                     _modHandler.setStackInSlot(1, _setstack);
                  }

                  if (!entityiterator.level().isClientSide()) {
                     entityiterator.discard();
                  }
               } else if ((
                     (new Object() {
                                 public ItemStack getItemStack(int sltid, Entity entity) {
                                    return entity.getCapability(ItemHandler.ENTITY, null) instanceof IItemHandlerModifiable _modHandler
                                       ? _modHandler.getStackInSlot(sltid).copy()
                                       : ItemStack.EMPTY;
                                 }
                              })
                              .getItemStack(2, entity)
                              .getItem()
                           == ItemStack.EMPTY.getItem()
                        || (new Object() {
                                 public ItemStack getItemStack(int sltid, Entity entity) {
                                    return entity.getCapability(ItemHandler.ENTITY, null) instanceof IItemHandlerModifiable _modHandler
                                       ? _modHandler.getStackInSlot(sltid).copy()
                                       : ItemStack.EMPTY;
                                 }
                              })
                              .getItemStack(2, entity)
                              .getItem()
                           == (entityiterator instanceof ItemEntity _itemEnt ? _itemEnt.getItem() : ItemStack.EMPTY).getItem()
                  )
                  && (new Object() {
                           public ItemStack getItemStack(int sltid, Entity entity) {
                              return entity.getCapability(ItemHandler.ENTITY, null) instanceof IItemHandlerModifiable _modHandler
                                 ? _modHandler.getStackInSlot(sltid).copy()
                                 : ItemStack.EMPTY;
                           }
                        })
                        .getItemStack(2, entity)
                        .getCount()
                     < 64) {
                  if (entity.getCapability(ItemHandler.ENTITY, null) instanceof IItemHandlerModifiable _modHandler) {
                     ItemStack _setstack = (entityiterator instanceof ItemEntity _itemEnt ? _itemEnt.getItem() : ItemStack.EMPTY).copy();
                     _setstack.setCount(
                        (new Object() {
                                 public ItemStack getItemStack(int sltid, Entity entity) {
                                    return entity.getCapability(ItemHandler.ENTITY, null) instanceof IItemHandlerModifiable _modHandler
                                       ? _modHandler.getStackInSlot(sltid).copy()
                                       : ItemStack.EMPTY;
                                 }
                              })
                              .getItemStack(2, entity)
                              .getCount()
                           + (entityiterator instanceof ItemEntity _itemEnt ? _itemEnt.getItem() : ItemStack.EMPTY).getCount()
                     );
                     _modHandler.setStackInSlot(2, _setstack);
                  }

                  if (!entityiterator.level().isClientSide()) {
                     entityiterator.discard();
                  }
               }
            }
         }
      }
   }
}
