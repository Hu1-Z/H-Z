package net.mcreator.createstuffadditions.procedures;

import java.util.Comparator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class FlamethrowerPr2WhileProjectileFlyingTickProcedure {
   public static void execute(LevelAccessor world, Entity immediatesourceentity) {
      if (immediatesourceentity != null) {
         ItemStack smelt = ItemStack.EMPTY;
         if (world != null) {
            if (world.getFluidState(
                     BlockPos.containing(
                        Math.floor(immediatesourceentity.getX()), Math.floor(immediatesourceentity.getY()), Math.floor(immediatesourceentity.getZ())
                     )
                  )
                  .createLegacyBlock()
                  .getBlock()
               != Blocks.WATER) {
               if (world instanceof ServerLevel _level) {
                  _level.sendParticles(
                     ParticleTypes.SOUL_FIRE_FLAME,
                     immediatesourceentity.getX(),
                     immediatesourceentity.getY(),
                     immediatesourceentity.getZ(),
                     2,
                     0.1,
                     0.1,
                     0.1,
                     0.0
                  );
               }

               if (world instanceof ServerLevel _level) {
                  _level.sendParticles(
                     ParticleTypes.SMOKE, immediatesourceentity.getX(), immediatesourceentity.getY(), immediatesourceentity.getZ(), 5, 0.2, 0.2, 0.2, 0.0
                  );
               }

               Vec3 _center = new Vec3(immediatesourceentity.getX(), immediatesourceentity.getY(), immediatesourceentity.getZ());

               for (Entity entityiterator : world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(1.0), e -> true)
                  .stream()
                  .sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center)))
                  .toList()) {
                  if (entityiterator instanceof ItemEntity
                     && world instanceof Level _level18
                     && _level18.getRecipeManager()
                        .getRecipeFor(
                           RecipeType.SMELTING,
                           new SingleRecipeInput(entityiterator instanceof ItemEntity _itemEnt ? _itemEnt.getItem() : ItemStack.EMPTY),
                           _level18
                        )
                        .isPresent()) {
                     smelt = (world instanceof Level _lvlSmeltResult
                           ? _lvlSmeltResult.getRecipeManager()
                              .getRecipeFor(
                                 RecipeType.SMELTING,
                                 new SingleRecipeInput(entityiterator instanceof ItemEntity _itemEnt ? _itemEnt.getItem() : ItemStack.EMPTY),
                                 _lvlSmeltResult
                              )
                              .map(recipe -> ((SmeltingRecipe)recipe.value()).getResultItem(_lvlSmeltResult.registryAccess()).copy())
                              .orElse(ItemStack.EMPTY)
                           : ItemStack.EMPTY)
                        .copy();
                     smelt.setCount((entityiterator instanceof ItemEntity _itemEnt ? _itemEnt.getItem() : ItemStack.EMPTY).getCount());
                     if (world instanceof ServerLevel _level) {
                        ItemEntity entityToSpawn = new ItemEntity(_level, entityiterator.getX(), entityiterator.getY(), entityiterator.getZ(), smelt);
                        entityToSpawn.setPickUpDelay(10);
                        _level.addFreshEntity(entityToSpawn);
                     }

                     if (world instanceof ServerLevel _level) {
                        _level.sendParticles(
                           ParticleTypes.LARGE_SMOKE, entityiterator.getX(), entityiterator.getY(), entityiterator.getZ(), 5, 0.2, 0.2, 0.2, 0.0
                        );
                     }

                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound(
                              null,
                              BlockPos.containing(entityiterator.getX(), entityiterator.getY(), entityiterator.getZ()),
                              (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.generic.extinguish_fire")),
                              SoundSource.NEUTRAL,
                              0.2F,
                              3.0F
                           );
                        } else {
                           _level.playLocalSound(
                              entityiterator.getX(),
                              entityiterator.getY(),
                              entityiterator.getZ(),
                              (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.generic.extinguish_fire")),
                              SoundSource.NEUTRAL,
                              0.2F,
                              3.0F,
                              false
                           );
                        }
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
}
