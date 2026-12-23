package net.mcreator.createstuffadditions.procedures;

import java.util.Comparator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public class GrapplinWhiskRightclickedProcedure {
   public static void execute(LevelAccessor world, Entity entity, ItemStack itemstack) {
      if (entity != null) {
         double distance = 0.0;
         if (((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getBoolean("tagHooked")) {
            if (itemstack.getEnchantmentLevel(
                  world.registryAccess()
                     .lookupOrThrow(Registries.ENCHANTMENT)
                     .getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse("create_sa:impact")))
               )
               != 0) {
               Vec3 _center = new Vec3(entity.getX(), entity.getY(), entity.getZ());

               for (Entity entityiterator : world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(1.5), e -> true)
                  .stream()
                  .sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center)))
                  .toList()) {
                  if (entityiterator instanceof LivingEntity && !entityiterator.getDisplayName().getString().equals(entity.getDisplayName().getString())) {
                     entityiterator.hurt(
                        new DamageSource(
                           world.holderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.parse("create_sa:grapplin_whisk_attack"))), entity
                        ),
                        (float)(
                           (Math.abs(entity.getDeltaMovement().x()) + Math.abs(entity.getDeltaMovement().y()) + Math.abs(entity.getDeltaMovement().z()))
                              * 3.0
                              * itemstack.getEnchantmentLevel(
                                 world.registryAccess()
                                    .lookupOrThrow(Registries.ENCHANTMENT)
                                    .getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse("create_sa:impact")))
                              )
                        )
                     );
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound(
                              null,
                              BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()),
                              (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.goat.ram_impact")),
                              SoundSource.NEUTRAL,
                              1.0F,
                              1.0F
                           );
                        } else {
                           _level.playLocalSound(
                              entity.getX(),
                              entity.getY(),
                              entity.getZ(),
                              (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.goat.ram_impact")),
                              SoundSource.NEUTRAL,
                              1.0F,
                              1.0F,
                              false
                           );
                        }
                     }

                     distance = Math.sqrt(
                        (entityiterator.getX() - entity.getX()) * (entityiterator.getX() - entity.getX())
                           + (entityiterator.getY() - entity.getY()) * (entityiterator.getY() - entity.getY())
                           + (entityiterator.getZ() - entity.getZ()) * (entityiterator.getZ() - entity.getZ())
                     );
                     entity.setDeltaMovement(
                        new Vec3(
                           (entity.getX() - entityiterator.getX()) / distance * 0.75,
                           (entity.getY() - entityiterator.getY()) / distance * 0.75,
                           (entity.getZ() - entityiterator.getZ()) / distance * 0.75
                        )
                     );
                  }
               }
            }

            String _tagName = "tagHooked";
            boolean _tagValue = false;
            CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putBoolean("tagHooked", false));
         } else if (!world.isClientSide()
            && !world.isEmptyBlock(
               new BlockPos(
                  entity.level()
                     .clip(
                        new ClipContext(
                           entity.getEyePosition(1.0F),
                           entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(75.0)),
                           Block.COLLIDER,
                           Fluid.NONE,
                           entity
                        )
                     )
                     .getBlockPos()
                     .getX(),
                  entity.level()
                     .clip(
                        new ClipContext(
                           entity.getEyePosition(1.0F),
                           entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(75.0)),
                           Block.COLLIDER,
                           Fluid.NONE,
                           entity
                        )
                     )
                     .getBlockPos()
                     .getY(),
                  entity.level()
                     .clip(
                        new ClipContext(
                           entity.getEyePosition(1.0F),
                           entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(75.0)),
                           Block.COLLIDER,
                           Fluid.NONE,
                           entity
                        )
                     )
                     .getBlockPos()
                     .getZ()
               )
            )
            && !((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getBoolean("tagHooked")) {
            String _tagName = "xPostion";
            double _tagValue = entity.level()
               .clip(
                  new ClipContext(
                     entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(75.0)), Block.COLLIDER, Fluid.NONE, entity
                  )
               )
               .getBlockPos()
               .getX();
            CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("xPostion", _tagValue));
            _tagName = "yPostion";
            _tagValue = entity.level()
               .clip(
                  new ClipContext(
                     entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(75.0)), Block.COLLIDER, Fluid.NONE, entity
                  )
               )
               .getBlockPos()
               .getY();
            CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("yPostion", _tagValue));
            _tagName = "zPostion";
            _tagValue = entity.level()
               .clip(
                  new ClipContext(
                     entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(75.0)), Block.COLLIDER, Fluid.NONE, entity
                  )
               )
               .getBlockPos()
               .getZ();
            CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("zPostion", _tagValue));
            _tagName = "tagHooked";
            boolean _tagValuex = true;
            CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putBoolean("tagHooked", true));
            if (((IFluidHandlerItem)itemstack.getCapability(FluidHandler.ITEM)).getFluidInTank(0).getAmount() > 0) {
               world.levelEvent(
                  2001,
                  new BlockPos(
                     entity.level()
                        .clip(
                           new ClipContext(
                              entity.getEyePosition(1.0F),
                              entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(75.0)),
                              Block.COLLIDER,
                              Fluid.NONE,
                              entity
                           )
                        )
                        .getBlockPos()
                        .getX(),
                     entity.level()
                        .clip(
                           new ClipContext(
                              entity.getEyePosition(1.0F),
                              entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(75.0)),
                              Block.COLLIDER,
                              Fluid.NONE,
                              entity
                           )
                        )
                        .getBlockPos()
                        .getY(),
                     entity.level()
                        .clip(
                           new ClipContext(
                              entity.getEyePosition(1.0F),
                              entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(75.0)),
                              Block.COLLIDER,
                              Fluid.NONE,
                              entity
                           )
                        )
                        .getBlockPos()
                        .getZ()
                  ),
                  net.minecraft.world.level.block.Block.getId(
                     world.getBlockState(
                        new BlockPos(
                           entity.level()
                              .clip(
                                 new ClipContext(
                                    entity.getEyePosition(1.0F),
                                    entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(75.0)),
                                    Block.COLLIDER,
                                    Fluid.NONE,
                                    entity
                                 )
                              )
                              .getBlockPos()
                              .getX(),
                           entity.level()
                              .clip(
                                 new ClipContext(
                                    entity.getEyePosition(1.0F),
                                    entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(75.0)),
                                    Block.COLLIDER,
                                    Fluid.NONE,
                                    entity
                                 )
                              )
                              .getBlockPos()
                              .getY(),
                           entity.level()
                              .clip(
                                 new ClipContext(
                                    entity.getEyePosition(1.0F),
                                    entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(75.0)),
                                    Block.COLLIDER,
                                    Fluid.NONE,
                                    entity
                                 )
                              )
                              .getBlockPos()
                              .getZ()
                        )
                     )
                  )
               );
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound(
                        null,
                        BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()),
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.goat.ram_impact")),
                        SoundSource.NEUTRAL,
                        2.0F,
                        (float)(Mth.nextInt(RandomSource.create(), 35, 45) * 0.1)
                     );
                  } else {
                     _level.playLocalSound(
                        entity.getX(),
                        entity.getY(),
                        entity.getZ(),
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.goat.ram_impact")),
                        SoundSource.NEUTRAL,
                        2.0F,
                        (float)(Mth.nextInt(RandomSource.create(), 35, 45) * 0.1),
                        false
                     );
                  }
               }
            }
         }

         if ((entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == itemstack.getItem()) {
            if (entity instanceof LivingEntity _entity) {
               _entity.swing(InteractionHand.MAIN_HAND, true);
            }
         } else if (entity instanceof LivingEntity _entity) {
            _entity.swing(InteractionHand.OFF_HAND, true);
         }
      }
   }
}
