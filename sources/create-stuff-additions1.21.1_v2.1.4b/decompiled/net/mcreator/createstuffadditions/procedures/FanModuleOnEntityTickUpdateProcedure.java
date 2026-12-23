package net.mcreator.createstuffadditions.procedures;

import java.util.Comparator;
import net.mcreator.createstuffadditions.entity.BrassDroneEntity;
import net.mcreator.createstuffadditions.init.CreateSaModItems;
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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

public class FanModuleOnEntityTickUpdateProcedure {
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
                           (entityiterator.getX() - entity.getX()) * 0.2, entityiterator.getDeltaMovement().y(), (entityiterator.getZ() - entity.getZ()) * 0.2
                        )
                     );
                  } else if (entityiterator instanceof ThrowableProjectile) {
                     entityiterator.setDeltaMovement(
                        new Vec3(
                           entityiterator.getDeltaMovement().x() + (entityiterator.getX() - entity.getX()) * 2.0,
                           entityiterator.getDeltaMovement().y(),
                           entityiterator.getDeltaMovement().z() + (entityiterator.getZ() - entity.getZ()) * 2.0
                        )
                     );
                  } else if (!(entityiterator instanceof BrassDroneEntity)
                     && !entityiterator.getDisplayName()
                        .getString()
                        .equals((entity.getVehicle() instanceof TamableAnimal _tamEnt ? _tamEnt.getOwner() : null).getDisplayName().getString())) {
                     entityiterator.setDeltaMovement(
                        new Vec3(
                           entityiterator.getDeltaMovement().x() + (entityiterator.getX() - entity.getX()) * 0.1,
                           entityiterator.getDeltaMovement().y(),
                           entityiterator.getDeltaMovement().z() + (entityiterator.getZ() - entity.getZ()) * 0.1
                        )
                     );
                  }
               }

               entity.getPersistentData().putBoolean("tagActive", true);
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
                           (entityiterator.getX() - entity.getX()) * 0.2, entityiterator.getDeltaMovement().y(), (entityiterator.getZ() - entity.getZ()) * 0.2
                        )
                     );
                  } else if (!(entityiterator instanceof BrassDroneEntity)
                     && !entityiterator.getDisplayName()
                        .getString()
                        .equals((entity.getVehicle() instanceof TamableAnimal _tamEnt ? _tamEnt.getOwner() : null).getDisplayName().getString())) {
                     entityiterator.setDeltaMovement(
                        new Vec3(
                           entityiterator.getDeltaMovement().x() + (entityiterator.getX() - entity.getX()) * 0.1,
                           entityiterator.getDeltaMovement().y(),
                           entityiterator.getDeltaMovement().z() + (entityiterator.getZ() - entity.getZ()) * 0.1
                        )
                     );
                  }
               }

               entity.getPersistentData().putBoolean("tagActive", true);
            } else {
               entity.getPersistentData().putBoolean("tagActive", false);
            }
         } else {
            if (world instanceof ServerLevel _level) {
               ItemEntity entityToSpawn = new ItemEntity(
                  _level, entity.getX(), entity.getY(), entity.getZ(), new ItemStack((ItemLike)CreateSaModItems.FAN_COMPONENT.get())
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

         Vec3 _center = new Vec3(Math.floor(entity.getX()) + 0.5, Math.floor(entity.getY()) - 1.0 + 0.5, Math.floor(entity.getZ()) + 0.5);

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
