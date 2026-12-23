package net.mcreator.createstuffadditions.procedures;

import java.util.Comparator;
import net.mcreator.createstuffadditions.entity.BrassCubeREntity;
import net.mcreator.createstuffadditions.entity.LiftedBlockEntity;
import net.mcreator.createstuffadditions.item.CustomFluidHandlerItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public class BlockPickerItemInHandTickProcedure {
   public static void execute(LevelAccessor world, Entity entity, ItemStack itemstack) {
      if (entity != null) {
         double pitch_rad = 0.0;
         double yaw_rad = 0.0;
         double raytraceX = 0.0;
         double raytraceY = 0.0;
         double raytraceZ = 0.0;
         if (((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getBoolean("tagAction")
            && ((IFluidHandlerItem)itemstack.getCapability(FluidHandler.ITEM)).getFluidInTank(0).getAmount() > 0) {
            yaw_rad = -1.0F * entity.getYRot() * Math.PI / 180.0;
            pitch_rad = -1.0F * entity.getXRot() * Math.PI / 180.0;
            raytraceX = entity.getX() + 3.0 * Math.cos(pitch_rad) * Math.sin(yaw_rad);
            raytraceY = entity.getY() + entity.getBbHeight() + 3.0 * Math.sin(pitch_rad);
            raytraceZ = entity.getZ() + 3.0 * Math.cos(pitch_rad) * Math.cos(yaw_rad);
            Vec3 _center = new Vec3(entity.getX(), entity.getY() + 1.3, entity.getZ());

            for (Entity entityiterator : world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(4.0), e -> true)
               .stream()
               .sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center)))
               .toList()) {
               if (world.getEntitiesOfClass(
                        BrassCubeREntity.class,
                        AABB.ofSize(new Vec3(raytraceX, raytraceY - entityiterator.getBbHeight() * 0.5, raytraceZ), 8.0, 8.0, 8.0),
                        e -> true
                     )
                     .stream()
                     .sorted((new Object() {
                        Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                           return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
                        }
                     }).compareDistOf(raytraceX, raytraceY - entityiterator.getBbHeight() * 0.5, raytraceZ))
                     .findFirst()
                     .orElse(null)
                  == entityiterator) {
                  entityiterator.setDeltaMovement(
                     new Vec3(
                        (raytraceX - entityiterator.getX()) * 0.6,
                        (raytraceY - entityiterator.getBbHeight() * 0.5 - entityiterator.getY()) * 0.6,
                        (raytraceZ - entityiterator.getZ()) * 0.6
                     )
                  );
                  entityiterator.fallDistance = 0.0F;
                  if (((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagCooldown") >= 5.0) {
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                     String _tagName = "tagCooldown";
                     double _tagValue = 0.0;
                     CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagCooldown", 0.0));
                  } else {
                     String _tagName = "tagCooldown";
                     double _tagValue = ((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagCooldown")
                        + 1.0;
                     CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagCooldown", _tagValue));
                  }
                  break;
               }

               if (world.getEntitiesOfClass(
                        LiftedBlockEntity.class,
                        AABB.ofSize(
                           new Vec3(
                              entity.level()
                                    .clip(
                                       new ClipContext(
                                          entity.getEyePosition(1.0F),
                                          entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(3.0)),
                                          Block.COLLIDER,
                                          Fluid.NONE,
                                          entity
                                       )
                                    )
                                    .getBlockPos()
                                    .getX()
                                 + 0.5,
                              entity.level()
                                    .clip(
                                       new ClipContext(
                                          entity.getEyePosition(1.0F),
                                          entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(3.0)),
                                          Block.COLLIDER,
                                          Fluid.NONE,
                                          entity
                                       )
                                    )
                                    .getBlockPos()
                                    .getY()
                                 + 0.3,
                              entity.level()
                                    .clip(
                                       new ClipContext(
                                          entity.getEyePosition(1.0F),
                                          entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(3.0)),
                                          Block.COLLIDER,
                                          Fluid.NONE,
                                          entity
                                       )
                                    )
                                    .getBlockPos()
                                    .getZ()
                                 + 0.5
                           ),
                           8.0,
                           8.0,
                           8.0
                        ),
                        e -> true
                     )
                     .stream()
                     .sorted(
                        (new Object() {
                              Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                 return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
                              }
                           })
                           .compareDistOf(
                              entity.level()
                                    .clip(
                                       new ClipContext(
                                          entity.getEyePosition(1.0F),
                                          entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(3.0)),
                                          Block.COLLIDER,
                                          Fluid.NONE,
                                          entity
                                       )
                                    )
                                    .getBlockPos()
                                    .getX()
                                 + 0.5,
                              entity.level()
                                    .clip(
                                       new ClipContext(
                                          entity.getEyePosition(1.0F),
                                          entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(3.0)),
                                          Block.COLLIDER,
                                          Fluid.NONE,
                                          entity
                                       )
                                    )
                                    .getBlockPos()
                                    .getY()
                                 + 0.3,
                              entity.level()
                                    .clip(
                                       new ClipContext(
                                          entity.getEyePosition(1.0F),
                                          entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(3.0)),
                                          Block.COLLIDER,
                                          Fluid.NONE,
                                          entity
                                       )
                                    )
                                    .getBlockPos()
                                    .getZ()
                                 + 0.5
                           )
                     )
                     .findFirst()
                     .orElse(null)
                  == entityiterator) {
                  entityiterator.setDeltaMovement(
                     new Vec3(
                        (
                              entity.level()
                                    .clip(
                                       new ClipContext(
                                          entity.getEyePosition(1.0F),
                                          entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(3.0)),
                                          Block.COLLIDER,
                                          Fluid.NONE,
                                          entity
                                       )
                                    )
                                    .getBlockPos()
                                    .getX()
                                 + 0.5
                                 - entityiterator.getX()
                           )
                           * 0.6,
                        (
                              entity.level()
                                    .clip(
                                       new ClipContext(
                                          entity.getEyePosition(1.0F),
                                          entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(3.0)),
                                          Block.COLLIDER,
                                          Fluid.NONE,
                                          entity
                                       )
                                    )
                                    .getBlockPos()
                                    .getY()
                                 + 0.3
                                 - entityiterator.getY()
                           )
                           * 0.6,
                        (
                              entity.level()
                                    .clip(
                                       new ClipContext(
                                          entity.getEyePosition(1.0F),
                                          entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(3.0)),
                                          Block.COLLIDER,
                                          Fluid.NONE,
                                          entity
                                       )
                                    )
                                    .getBlockPos()
                                    .getZ()
                                 + 0.5
                                 - entityiterator.getZ()
                           )
                           * 0.6
                     )
                  );
                  if (((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagCooldown") >= 5.0) {
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                     String _tagName = "tagCooldown";
                     double _tagValue = 0.0;
                     CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagCooldown", 0.0));
                  } else {
                     String _tagName = "tagCooldown";
                     double _tagValue = ((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagCooldown")
                        + 1.0;
                     CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagCooldown", _tagValue));
                  }
                  break;
               }

               if (world.getEntitiesOfClass(
                        PrimedTnt.class, AABB.ofSize(new Vec3(raytraceX, raytraceY - entityiterator.getBbHeight() * 0.5, raytraceZ), 8.0, 8.0, 8.0), e -> true
                     )
                     .stream()
                     .sorted((new Object() {
                        Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                           return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
                        }
                     }).compareDistOf(raytraceX, raytraceY - entityiterator.getBbHeight() * 0.5, raytraceZ))
                     .findFirst()
                     .orElse(null)
                  == entityiterator) {
                  entityiterator.setDeltaMovement(
                     new Vec3(
                        (raytraceX - entityiterator.getX()) * 0.6,
                        (raytraceY - entityiterator.getBbHeight() * 0.5 - entityiterator.getY()) * 0.6,
                        (raytraceZ - entityiterator.getZ()) * 0.6
                     )
                  );
                  if (((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagCooldown") >= 5.0) {
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                     String _tagName = "tagCooldown";
                     double _tagValue = 0.0;
                     CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagCooldown", 0.0));
                  } else {
                     String _tagName = "tagCooldown";
                     double _tagValue = ((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagCooldown")
                        + 1.0;
                     CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagCooldown", _tagValue));
                  }
                  break;
               }

               if (itemstack.getEnchantmentLevel(
                        world.registryAccess()
                           .lookupOrThrow(Registries.ENCHANTMENT)
                           .getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse("create_sa:gravity_gun")))
                     )
                     != 0
                  && world.getEntitiesOfClass(
                           LivingEntity.class,
                           AABB.ofSize(new Vec3(raytraceX, raytraceY - entityiterator.getBbHeight() * 0.5, raytraceZ), 8.0, 8.0, 8.0),
                           e -> true
                        )
                        .stream()
                        .sorted((new Object() {
                           Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                              return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
                           }
                        }).compareDistOf(raytraceX, raytraceY - entityiterator.getBbHeight() * 0.5, raytraceZ))
                        .findFirst()
                        .orElse(null)
                     == entityiterator
                  && !entity.getDisplayName().getString().equals(entityiterator.getDisplayName().getString())) {
                  entityiterator.setDeltaMovement(
                     new Vec3(
                        (raytraceX - entityiterator.getX()) * 0.6,
                        (raytraceY - entityiterator.getBbHeight() * 0.5 - entityiterator.getY()) * 0.6,
                        (raytraceZ - entityiterator.getZ()) * 0.6
                     )
                  );
                  entityiterator.fallDistance = 0.0F;
                  if (((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagCooldown") >= 5.0) {
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                     String _tagName = "tagCooldown";
                     double _tagValue = 0.0;
                     CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagCooldown", 0.0));
                  } else {
                     String _tagName = "tagCooldown";
                     double _tagValue = ((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagCooldown")
                        + 1.0;
                     CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagCooldown", _tagValue));
                  }
                  break;
               }

               if (itemstack.getEnchantmentLevel(
                        world.registryAccess()
                           .lookupOrThrow(Registries.ENCHANTMENT)
                           .getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse("create_sa:gravity_gun")))
                     )
                     != 0
                  && world.getEntitiesOfClass(
                           Arrow.class, AABB.ofSize(new Vec3(raytraceX, raytraceY - entityiterator.getBbHeight() * 0.5, raytraceZ), 8.0, 8.0, 8.0), e -> true
                        )
                        .stream()
                        .sorted((new Object() {
                           Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                              return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
                           }
                        }).compareDistOf(raytraceX, raytraceY - entityiterator.getBbHeight() * 0.5, raytraceZ))
                        .findFirst()
                        .orElse(null)
                     == entityiterator) {
                  entityiterator.setDeltaMovement(
                     new Vec3(
                        (raytraceX - entityiterator.getX()) * 0.6,
                        (raytraceY - entityiterator.getBbHeight() * 0.5 - entityiterator.getY()) * 0.6,
                        (raytraceZ - entityiterator.getZ()) * 0.6
                     )
                  );
                  entityiterator.fallDistance = 0.0F;
                  if (((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagCooldown") >= 5.0) {
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                     String _tagName = "tagCooldown";
                     double _tagValue = 0.0;
                     CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagCooldown", 0.0));
                  } else {
                     String _tagName = "tagCooldown";
                     double _tagValue = ((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagCooldown")
                        + 1.0;
                     CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagCooldown", _tagValue));
                  }
                  break;
               }
            }
         } else {
            String _tagName = "tagAction";
            boolean _tagValue = false;
            CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putBoolean("tagAction", false));
         }
      }
   }
}
