package net.mcreator.createstuffadditions.procedures;

import java.util.Comparator;
import net.mcreator.createstuffadditions.init.CreateSaModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

public class BrassDroneOnEntityTickUpdateProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         double distance = 0.0;
         double reach = 0.0;
         double raytraceX = 0.0;
         double raytraceY = 0.0;
         double raytraceZ = 0.0;
         entity.fallDistance = 0.0F;
         if (entity.getDeltaMovement().y() <= -0.2) {
            entity.setDeltaMovement(new Vec3(entity.getDeltaMovement().x(), entity.getDeltaMovement().y() + 0.1, entity.getDeltaMovement().z()));
         }

         if (entity.isShiftKeyDown()) {
            entity.getPersistentData().putBoolean("tagStatic", true);
         } else {
            entity.getPersistentData().putBoolean("tagStatic", false);
            Vec3 _center = new Vec3(entity.getX(), entity.getY(), entity.getZ());

            for (Entity entityiterator : world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(64.0), e -> true)
               .stream()
               .sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center)))
               .toList()) {
               if ((entity instanceof TamableAnimal _tamEnt ? _tamEnt.getOwner() : null) == entityiterator) {
                  if ((entityiterator instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem()
                     == CreateSaModItems.DRONE_CONTROLLER.get()) {
                     if (((CustomData)(entityiterator instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY)
                              .getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY))
                           .copyTag()
                           .getDouble("tagReach")
                        == 0.0) {
                        distance = Math.sqrt(
                           (entityiterator.getX() - entity.getX()) * (entityiterator.getX() - entity.getX())
                              + (entityiterator.getY() + 2.8 - entity.getY()) * (entityiterator.getY() + 2.8 - entity.getY())
                              + (entityiterator.getZ() - entity.getZ()) * (entityiterator.getZ() - entity.getZ())
                        );
                        entity.setDeltaMovement(
                           new Vec3(
                              entity.getDeltaMovement().x() + (entityiterator.getX() - entity.getX()) / distance * 0.1,
                              entity.getDeltaMovement().y() + (entityiterator.getY() + 2.8 - entity.getY()) / distance * 0.1,
                              entity.getDeltaMovement().z() + (entityiterator.getZ() - entity.getZ()) / distance * 0.1
                           )
                        );
                     } else {
                        reach = 4.0
                           + ((CustomData)(entityiterator instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY)
                                 .getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY))
                              .copyTag()
                              .getDouble("tagReach");
                        raytraceX = entityiterator.getX()
                           + reach
                              * Math.cos(-1.0F * entityiterator.getXRot() * Math.PI / 180.0)
                              * Math.sin(-1.0F * entityiterator.getYRot() * Math.PI / 180.0);
                        raytraceY = entityiterator.getY() + entityiterator.getBbHeight() + reach * Math.sin(-1.0F * entityiterator.getXRot() * Math.PI / 180.0);
                        raytraceZ = entityiterator.getZ()
                           + reach
                              * Math.cos(-1.0F * entityiterator.getXRot() * Math.PI / 180.0)
                              * Math.cos(-1.0F * entityiterator.getYRot() * Math.PI / 180.0);
                        distance = Math.sqrt(
                           (raytraceX - entity.getX()) * (raytraceX - entity.getX())
                              + (raytraceY - entity.getY()) * (raytraceY - entity.getY())
                              + (raytraceZ - entity.getZ()) * (raytraceZ - entity.getZ())
                        );
                        entity.setDeltaMovement(
                           new Vec3(
                              (raytraceX - entity.getX()) / distance * 0.6,
                              entity.getDeltaMovement().y() + (raytraceY - entity.getY()) / distance * 0.1,
                              (raytraceZ - entity.getZ()) / distance * 0.6
                           )
                        );
                     }
                  } else if ((entityiterator instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY).getItem()
                     == CreateSaModItems.DRONE_CONTROLLER.get()) {
                     if (((CustomData)(entityiterator instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY)
                              .getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY))
                           .copyTag()
                           .getDouble("tagReach")
                        == 0.0) {
                        distance = Math.sqrt(
                           (entityiterator.getX() - entity.getX()) * (entityiterator.getX() - entity.getX())
                              + (entityiterator.getY() + 2.8 - entity.getY()) * (entityiterator.getY() + 2.8 - entity.getY())
                              + (entityiterator.getZ() - entity.getZ()) * (entityiterator.getZ() - entity.getZ())
                        );
                        entity.setDeltaMovement(
                           new Vec3(
                              entity.getDeltaMovement().x() + (entityiterator.getX() - entity.getX()) / distance * 0.1,
                              entity.getDeltaMovement().y() + (entityiterator.getY() + 2.8 - entity.getY()) / distance * 0.1,
                              entity.getDeltaMovement().z() + (entityiterator.getZ() - entity.getZ()) / distance * 0.1
                           )
                        );
                     } else {
                        reach = 4.0
                           + ((CustomData)(entityiterator instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY)
                                 .getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY))
                              .copyTag()
                              .getDouble("tagReach");
                        raytraceX = entityiterator.getX()
                           + reach
                              * Math.cos(-1.0F * entityiterator.getXRot() * Math.PI / 180.0)
                              * Math.sin(-1.0F * entityiterator.getYRot() * Math.PI / 180.0);
                        raytraceY = entityiterator.getY() + entityiterator.getBbHeight() + reach * Math.sin(-1.0F * entityiterator.getXRot() * Math.PI / 180.0);
                        raytraceZ = entityiterator.getZ()
                           + reach
                              * Math.cos(-1.0F * entityiterator.getXRot() * Math.PI / 180.0)
                              * Math.cos(-1.0F * entityiterator.getYRot() * Math.PI / 180.0);
                        distance = Math.sqrt(
                           (raytraceX - entity.getX()) * (raytraceX - entity.getX())
                              + (raytraceY - entity.getY()) * (raytraceY - entity.getY())
                              + (raytraceZ - entity.getZ()) * (raytraceZ - entity.getZ())
                        );
                        entity.setDeltaMovement(
                           new Vec3(
                              (raytraceX - entity.getX()) / distance * 0.6,
                              entity.getDeltaMovement().y() + (raytraceY - entity.getY()) / distance * 0.1,
                              (raytraceZ - entity.getZ()) / distance * 0.6
                           )
                        );
                     }
                  } else if (entityiterator.getCapability(ItemHandler.ENTITY, null) instanceof IItemHandlerModifiable _modHandlerIter) {
                     for (int _idx = 0; _idx < _modHandlerIter.getSlots(); _idx++) {
                        ItemStack itemstackiterator = _modHandlerIter.getStackInSlot(_idx).copy();
                        if (itemstackiterator.getItem() == CreateSaModItems.DRONE_CONTROLLER.get()) {
                           distance = Math.sqrt(
                              (entityiterator.getX() - entity.getX()) * (entityiterator.getX() - entity.getX())
                                 + (entityiterator.getY() + 2.8 - entity.getY()) * (entityiterator.getY() + 2.8 - entity.getY())
                                 + (entityiterator.getZ() - entity.getZ()) * (entityiterator.getZ() - entity.getZ())
                           );
                           entity.setDeltaMovement(
                              new Vec3(
                                 entity.getDeltaMovement().x() + (entityiterator.getX() - entity.getX()) / distance * 0.1,
                                 entity.getDeltaMovement().y() + (entityiterator.getY() + 2.8 - entity.getY()) / distance * 0.1,
                                 entity.getDeltaMovement().z() + (entityiterator.getZ() - entity.getZ()) / distance * 0.1
                              )
                           );
                           break;
                        }
                     }
                  }
               }
            }

            if (entity.onGround()) {
               entity.getPersistentData().putDouble("tagRotate", 1.0);
            } else if (entity.getPersistentData().getDouble("tagRotate") == 2.0) {
               entity.getPersistentData().putDouble("tagRotate", 1.0);
            } else {
               entity.getPersistentData().putDouble("tagRotate", entity.getPersistentData().getDouble("tagRotate") + 1.0);
            }
         }
      }
   }
}
