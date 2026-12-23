package net.mcreator.createstuffadditions.procedures;

import java.util.Comparator;
import net.mcreator.createstuffadditions.entity.BrassCubeREntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class BlockPickerEntitySwingsItemProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
      if (entity != null) {
         if (((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getBoolean("tagAction")
            && ((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagWater") > 0.0) {
            String _tagName = "tagAction";
            boolean _tagValue = false;
            CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putBoolean("tagAction", false));
            if (world instanceof Level _level) {
               if (!_level.isClientSide()) {
                  _level.playSound(
                     null,
                     BlockPos.containing(x, y, z),
                     (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("block.beacon.deactivate")),
                     SoundSource.NEUTRAL,
                     0.3F,
                     -4.0F
                  );
               } else {
                  _level.playLocalSound(
                     x,
                     y,
                     z,
                     (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("block.beacon.deactivate")),
                     SoundSource.NEUTRAL,
                     0.3F,
                     -4.0F,
                     false
                  );
               }
            }

            if (itemstack.getEnchantmentLevel(
                  world.registryAccess()
                     .lookupOrThrow(Registries.ENCHANTMENT)
                     .getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse("create_sa:gravity_gun")))
               )
               != 0) {
               Vec3 _center = new Vec3(entity.getX(), entity.getY() + 1.3, entity.getZ());

               for (Entity entityiterator : world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(4.0), e -> true)
                  .stream()
                  .sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center)))
                  .toList()) {
                  if (world.getEntitiesOfClass(
                           PrimedTnt.class,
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
                     if (entity.isSprinting()) {
                        entityiterator.setDeltaMovement(
                           new Vec3(
                              entityiterator.getDeltaMovement().x() + entity.getLookAngle().x,
                              entityiterator.getDeltaMovement().y() + entity.getLookAngle().y,
                              entityiterator.getDeltaMovement().z() + entity.getLookAngle().z
                           )
                        );
                     } else {
                        entityiterator.setDeltaMovement(
                           new Vec3(
                              entityiterator.getDeltaMovement().x() + entity.getLookAngle().x * 0.5,
                              entityiterator.getDeltaMovement().y() + entity.getLookAngle().y * 0.5,
                              entityiterator.getDeltaMovement().z() + entity.getLookAngle().z * 0.5
                           )
                        );
                     }
                     break;
                  }

                  if (world.getEntitiesOfClass(
                              LivingEntity.class,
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
                        == entityiterator
                     && !entity.getDisplayName().getString().equals(entityiterator.getDisplayName().getString())) {
                     if (entity.isSprinting()) {
                        entityiterator.setDeltaMovement(
                           new Vec3(
                              entityiterator.getDeltaMovement().x() + entity.getLookAngle().x,
                              entityiterator.getDeltaMovement().y() + entity.getLookAngle().y,
                              entityiterator.getDeltaMovement().z() + entity.getLookAngle().z
                           )
                        );
                     } else {
                        entityiterator.setDeltaMovement(
                           new Vec3(
                              entityiterator.getDeltaMovement().x() + entity.getLookAngle().x * 0.5,
                              entityiterator.getDeltaMovement().y() + entity.getLookAngle().y * 0.5,
                              entityiterator.getDeltaMovement().z() + entity.getLookAngle().z * 0.5
                           )
                        );
                     }
                     break;
                  }

                  if (world.getEntitiesOfClass(
                           Arrow.class,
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
                     if (entity.isSprinting()) {
                        entityiterator.setDeltaMovement(
                           new Vec3(
                              entityiterator.getDeltaMovement().x() + entity.getLookAngle().x,
                              entityiterator.getDeltaMovement().y() + entity.getLookAngle().y,
                              entityiterator.getDeltaMovement().z() + entity.getLookAngle().z
                           )
                        );
                     } else {
                        entityiterator.setDeltaMovement(
                           new Vec3(
                              entityiterator.getDeltaMovement().x() + entity.getLookAngle().x * 0.5,
                              entityiterator.getDeltaMovement().y() + entity.getLookAngle().y * 0.5,
                              entityiterator.getDeltaMovement().z() + entity.getLookAngle().z * 0.5
                           )
                        );
                     }
                     break;
                  }
               }
            } else {
               Vec3 _center = new Vec3(entity.getX(), entity.getY() + 1.3, entity.getZ());

               for (Entity entityiterator : world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(4.0), e -> true)
                  .stream()
                  .sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center)))
                  .toList()) {
                  if (world.getEntitiesOfClass(
                           BrassCubeREntity.class,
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
                     if (entity.isSprinting()) {
                        entityiterator.setDeltaMovement(
                           new Vec3(
                              entityiterator.getDeltaMovement().x() + entity.getLookAngle().x * 0.4,
                              entityiterator.getDeltaMovement().y() + entity.getLookAngle().y * 0.4,
                              entityiterator.getDeltaMovement().z() + entity.getLookAngle().z * 0.4
                           )
                        );
                     } else {
                        entityiterator.setDeltaMovement(
                           new Vec3(
                              entityiterator.getDeltaMovement().x() + entity.getLookAngle().x * 0.2,
                              entityiterator.getDeltaMovement().y() + entity.getLookAngle().y * 0.2,
                              entityiterator.getDeltaMovement().z() + entity.getLookAngle().z * 0.2
                           )
                        );
                     }
                     break;
                  }

                  if (world.getEntitiesOfClass(
                           PrimedTnt.class,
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
                     if (entity.isSprinting()) {
                        entityiterator.setDeltaMovement(
                           new Vec3(
                              entityiterator.getDeltaMovement().x() + entity.getLookAngle().x * 0.4,
                              entityiterator.getDeltaMovement().y() + entity.getLookAngle().y * 0.4,
                              entityiterator.getDeltaMovement().z() + entity.getLookAngle().z * 0.4
                           )
                        );
                     } else {
                        entityiterator.setDeltaMovement(
                           new Vec3(
                              entityiterator.getDeltaMovement().x() + entity.getLookAngle().x * 0.2,
                              entityiterator.getDeltaMovement().y() + entity.getLookAngle().y * 0.2,
                              entityiterator.getDeltaMovement().z() + entity.getLookAngle().z * 0.2
                           )
                        );
                     }
                     break;
                  }
               }
            }
         }
      }
   }
}
