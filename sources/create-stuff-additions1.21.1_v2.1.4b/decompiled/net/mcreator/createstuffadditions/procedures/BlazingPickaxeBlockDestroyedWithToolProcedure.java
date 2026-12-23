package net.mcreator.createstuffadditions.procedures;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class BlazingPickaxeBlockDestroyedWithToolProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
      if (entity != null) {
         boolean removeBlock = false;
         if (world.getBlockState(BlockPos.containing(x, y, z)).is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
            && itemstack.isCorrectToolForDrops(world.getBlockState(BlockPos.containing(x, y, z)))) {
            if (world instanceof ServerLevel _level) {
               if ((world instanceof Level _lvlSmeltResult
                        ? _lvlSmeltResult.getRecipeManager()
                           .getRecipeFor(
                              RecipeType.SMELTING,
                              new SingleRecipeInput(
                                 (ItemStack)Block.getDrops(
                                       world.getBlockState(BlockPos.containing(x, y, z)), _level, BlockPos.containing(x, y, z), null, null, itemstack
                                    )
                                    .get(0)
                              ),
                              _lvlSmeltResult
                           )
                           .map(recipe -> ((SmeltingRecipe)recipe.value()).getResultItem(_lvlSmeltResult.registryAccess()).copy())
                           .orElse(ItemStack.EMPTY)
                        : ItemStack.EMPTY)
                     .getItem()
                  == ItemStack.EMPTY.getItem()) {
                  removeBlock = false;
               } else {
                  for (ItemStack stack : Block.getDrops(
                     world.getBlockState(BlockPos.containing(x, y, z)), _level, BlockPos.containing(x, y, z), null, null, itemstack
                  )) {
                     ItemEntity entityToSpawn = new ItemEntity(
                        _level,
                        x + 0.5,
                        y + 0.5,
                        z + 0.5,
                        world instanceof Level _lvlSmeltResult
                           ? _lvlSmeltResult.getRecipeManager()
                              .getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(stack), _lvlSmeltResult)
                              .map(recipe -> ((SmeltingRecipe)recipe.value()).getResultItem(_lvlSmeltResult.registryAccess()).copy())
                              .orElse(ItemStack.EMPTY)
                           : ItemStack.EMPTY
                     );
                     entityToSpawn.setPickUpDelay(10);
                     _level.addFreshEntity(entityToSpawn);
                  }

                  removeBlock = true;
               }
            }

            if (removeBlock) {
               if (world instanceof ServerLevel _level) {
                  _level.sendParticles(ParticleTypes.FLAME, x + 0.5, y + 0.5, z + 0.5, 10, 0.25, 0.25, 0.25, 0.0);
               }

               world.setBlock(BlockPos.containing(x, y, z), Blocks.AIR.defaultBlockState(), 3);
            }
         }

         if (entity.level().dimension() == Level.NETHER) {
            itemstack.setDamageValue(itemstack.getDamageValue() - 1);
         }
      }
   }
}
