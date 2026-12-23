package net.mcreator.createstuffadditions.procedures;

import net.mcreator.createstuffadditions.item.CustomFluidHandlerItemStack;
import net.mcreator.createstuffadditions.network.CreateSaModVariables;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public class PortableDrillBlockDestroyedWithToolProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, BlockState blockstate, Entity entity, ItemStack itemstack) {
      if (entity != null) {
         double level = 0.0;
         BlockState lcl_blockstate = Blocks.AIR.defaultBlockState();
         if (((IFluidHandlerItem)itemstack.getCapability(FluidHandler.ITEM)).getFluidInTank(0).getAmount() > 0
            && ((IFluidHandlerItem)itemstack.getCapability(FluidHandler.ITEM)).getFluidInTank(1).getAmount() > 0) {
            CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
            CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
            if (itemstack.getEnchantmentLevel(
                     world.registryAccess()
                        .lookupOrThrow(Registries.ENCHANTMENT)
                        .getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse("create_sa:chunk_eater")))
                  )
                  != 0
               && CreateSaModVariables.MapVariables.get(world).enableChunkEaterEnchant
               && !entity.isShiftKeyDown()
               && world.getBlockState(BlockPos.containing(x, y, z)).getDestroySpeed(world, BlockPos.containing(x, y, z)) >= 0.0F
               && world.getBlockState(BlockPos.containing(x, y, z)).getDestroySpeed(world, BlockPos.containing(x, y, z)) < 50.0F) {
               lcl_blockstate = blockstate;
               level = 2L
                  + Math.round(
                     (
                           itemstack.getEnchantmentLevel(
                                    world.registryAccess()
                                       .lookupOrThrow(Registries.ENCHANTMENT)
                                       .getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse("create_sa:chunk_eater")))
                                 )
                                 > 10
                              ? 10
                              : itemstack.getEnchantmentLevel(
                                 world.registryAccess()
                                    .lookupOrThrow(Registries.ENCHANTMENT)
                                    .getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse("create_sa:chunk_eater")))
                              )
                        )
                        * 1.5
                  );
               level = VeinMiningHandlerProcedure.execute(world, level, x, y, z, lcl_blockstate);
               CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, (int)(10.0 * level)), false);
               CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, (int)(10.0 * level)), false);
            }

            if (itemstack.getEnchantmentLevel(
                     world.registryAccess()
                        .lookupOrThrow(Registries.ENCHANTMENT)
                        .getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse("create_sa:digging")))
                  )
                  != 0
               && CreateSaModVariables.MapVariables.get(world).enableDiggingEnchant
               && !entity.isShiftKeyDown()
               && world.getBlockState(BlockPos.containing(x, y, z)).is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))) {
               if (entity.level()
                        .clip(
                           new ClipContext(
                              entity.getEyePosition(1.0F),
                              entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                              Block.OUTLINE,
                              Fluid.NONE,
                              entity
                           )
                        )
                        .getDirection()
                     != Direction.UP
                  && entity.level()
                        .clip(
                           new ClipContext(
                              entity.getEyePosition(1.0F),
                              entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                              Block.OUTLINE,
                              Fluid.NONE,
                              entity
                           )
                        )
                        .getDirection()
                     != Direction.DOWN) {
                  if (entity.level()
                           .clip(
                              new ClipContext(
                                 entity.getEyePosition(1.0F),
                                 entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                                 Block.OUTLINE,
                                 Fluid.NONE,
                                 entity
                              )
                           )
                           .getDirection()
                        != Direction.NORTH
                     && entity.level()
                           .clip(
                              new ClipContext(
                                 entity.getEyePosition(1.0F),
                                 entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                                 Block.OUTLINE,
                                 Fluid.NONE,
                                 entity
                              )
                           )
                           .getDirection()
                        != Direction.SOUTH) {
                     if (entity.level()
                              .clip(
                                 new ClipContext(
                                    entity.getEyePosition(1.0F),
                                    entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                                    Block.OUTLINE,
                                    Fluid.NONE,
                                    entity
                                 )
                              )
                              .getDirection()
                           == Direction.WEST
                        || entity.level()
                              .clip(
                                 new ClipContext(
                                    entity.getEyePosition(1.0F),
                                    entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                                    Block.OUTLINE,
                                    Fluid.NONE,
                                    entity
                                 )
                              )
                              .getDirection()
                           == Direction.EAST) {
                        if (world.getBlockState(BlockPos.containing(x, y, z + 1.0)).is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                           && world.getBlockState(BlockPos.containing(x, y, z + 1.0)).getDestroySpeed(world, BlockPos.containing(x, y, z + 1.0)) >= 0.0F
                           && world.getBlockState(BlockPos.containing(x, y, z + 1.0)).getDestroySpeed(world, BlockPos.containing(x, y, z + 1.0)) < 50.0F) {
                           BlockPos _pos = BlockPos.containing(x, y, z + 1.0);
                           net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                           world.destroyBlock(_pos, false);
                           CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                           CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                        }

                        if (world.getBlockState(BlockPos.containing(x, y, z - 1.0)).is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                           && world.getBlockState(BlockPos.containing(x, y, z - 1.0)).getDestroySpeed(world, BlockPos.containing(x, y, z - 1.0)) >= 0.0F
                           && world.getBlockState(BlockPos.containing(x, y, z - 1.0)).getDestroySpeed(world, BlockPos.containing(x, y, z - 1.0)) < 50.0F) {
                           BlockPos _pos = BlockPos.containing(x, y, z - 1.0);
                           net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                           world.destroyBlock(_pos, false);
                           CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                           CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                        }

                        if (world.getBlockState(BlockPos.containing(x, y + 1.0, z + 1.0))
                              .is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                           && world.getBlockState(BlockPos.containing(x, y, z + 1.0)).getDestroySpeed(world, BlockPos.containing(x, y, z + 1.0)) >= 0.0F
                           && world.getBlockState(BlockPos.containing(x, y, z + 1.0)).getDestroySpeed(world, BlockPos.containing(x, y, z + 1.0)) < 50.0F) {
                           BlockPos _pos = BlockPos.containing(x, y + 1.0, z + 1.0);
                           net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                           world.destroyBlock(_pos, false);
                           CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                           CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                        }

                        if (world.getBlockState(BlockPos.containing(x, y - 1.0, z + 1.0))
                              .is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                           && world.getBlockState(BlockPos.containing(x, y - 1.0, z + 1.0)).getDestroySpeed(world, BlockPos.containing(x, y - 1.0, z + 1.0))
                              >= 0.0F
                           && world.getBlockState(BlockPos.containing(x, y - 1.0, z + 1.0)).getDestroySpeed(world, BlockPos.containing(x, y - 1.0, z + 1.0))
                              < 50.0F) {
                           BlockPos _pos = BlockPos.containing(x, y - 1.0, z + 1.0);
                           net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                           world.destroyBlock(_pos, false);
                           CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                           CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                        }

                        if (world.getBlockState(BlockPos.containing(x, y - 1.0, z - 1.0))
                              .is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                           && world.getBlockState(BlockPos.containing(x, y - 1.0, z - 1.0)).getDestroySpeed(world, BlockPos.containing(x, y - 1.0, z - 1.0))
                              >= 0.0F
                           && world.getBlockState(BlockPos.containing(x, y - 1.0, z - 1.0)).getDestroySpeed(world, BlockPos.containing(x, y - 1.0, z - 1.0))
                              < 50.0F) {
                           BlockPos _pos = BlockPos.containing(x, y - 1.0, z - 1.0);
                           net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                           world.destroyBlock(_pos, false);
                           CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                           CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                        }

                        if (world.getBlockState(BlockPos.containing(x, y + 1.0, z - 1.0))
                              .is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                           && world.getBlockState(BlockPos.containing(x, y + 1.0, z - 1.0)).getDestroySpeed(world, BlockPos.containing(x, y + 1.0, z - 1.0))
                              >= 0.0F
                           && world.getBlockState(BlockPos.containing(x, y + 1.0, z - 1.0)).getDestroySpeed(world, BlockPos.containing(x, y + 1.0, z - 1.0))
                              < 50.0F) {
                           BlockPos _pos = BlockPos.containing(x, y + 1.0, z - 1.0);
                           net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                           world.destroyBlock(_pos, false);
                           CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                           CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                        }

                        if (world.getBlockState(BlockPos.containing(x, y + 1.0, z)).is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                           && world.getBlockState(BlockPos.containing(x, y + 1.0, z + 1.0)).getDestroySpeed(world, BlockPos.containing(x, y + 1.0, z + 1.0))
                              >= 0.0F
                           && world.getBlockState(BlockPos.containing(x, y + 1.0, z + 1.0)).getDestroySpeed(world, BlockPos.containing(x, y + 1.0, z + 1.0))
                              < 50.0F) {
                           BlockPos _pos = BlockPos.containing(x, y + 1.0, z);
                           net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                           world.destroyBlock(_pos, false);
                           CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                           CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                        }

                        if (world.getBlockState(BlockPos.containing(x, y - 1.0, z)).is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                           && world.getBlockState(BlockPos.containing(x, y - 1.0, z)).getDestroySpeed(world, BlockPos.containing(x, y - 1.0, z)) >= 0.0F
                           && world.getBlockState(BlockPos.containing(x, y - 1.0, z)).getDestroySpeed(world, BlockPos.containing(x, y - 1.0, z)) < 50.0F) {
                           BlockPos _pos = BlockPos.containing(x, y - 1.0, z);
                           net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                           world.destroyBlock(_pos, false);
                           CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                           CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                        }
                     }
                  } else {
                     if (world.getBlockState(BlockPos.containing(x + 1.0, y, z)).is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                        && world.getBlockState(BlockPos.containing(x + 1.0, y, z)).getDestroySpeed(world, BlockPos.containing(x + 1.0, y, z)) >= 0.0F
                        && world.getBlockState(BlockPos.containing(x + 1.0, y, z)).getDestroySpeed(world, BlockPos.containing(x + 1.0, y, z)) < 50.0F) {
                        BlockPos _pos = BlockPos.containing(x + 1.0, y, z);
                        net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                        world.destroyBlock(_pos, false);
                        CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                        CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                     }

                     if (world.getBlockState(BlockPos.containing(x - 1.0, y, z)).is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                        && world.getBlockState(BlockPos.containing(x - 1.0, y, z)).getDestroySpeed(world, BlockPos.containing(x - 1.0, y, z)) >= 0.0F
                        && world.getBlockState(BlockPos.containing(x - 1.0, y, z)).getDestroySpeed(world, BlockPos.containing(x - 1.0, y, z)) < 50.0F) {
                        BlockPos _pos = BlockPos.containing(x - 1.0, y, z);
                        net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                        world.destroyBlock(_pos, false);
                        CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                        CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                     }

                     if (world.getBlockState(BlockPos.containing(x + 1.0, y + 1.0, z))
                           .is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                        && world.getBlockState(BlockPos.containing(x + 1.0, y + 1.0, z)).getDestroySpeed(world, BlockPos.containing(x + 1.0, y + 1.0, z))
                           >= 0.0F
                        && world.getBlockState(BlockPos.containing(x + 1.0, y + 1.0, z)).getDestroySpeed(world, BlockPos.containing(x + 1.0, y + 1.0, z))
                           < 50.0F) {
                        BlockPos _pos = BlockPos.containing(x + 1.0, y + 1.0, z);
                        net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                        world.destroyBlock(_pos, false);
                        CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                        CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                     }

                     if (world.getBlockState(BlockPos.containing(x + 1.0, y - 1.0, z))
                           .is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                        && world.getBlockState(BlockPos.containing(x + 1.0, y - 1.0, z)).getDestroySpeed(world, BlockPos.containing(x + 1.0, y - 1.0, z))
                           >= 0.0F
                        && world.getBlockState(BlockPos.containing(x + 1.0, y - 1.0, z)).getDestroySpeed(world, BlockPos.containing(x + 1.0, y - 1.0, z))
                           < 50.0F) {
                        BlockPos _pos = BlockPos.containing(x + 1.0, y - 1.0, z);
                        net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                        world.destroyBlock(_pos, false);
                        CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                        CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                     }

                     if (world.getBlockState(BlockPos.containing(x - 1.0, y - 1.0, z))
                           .is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                        && world.getBlockState(BlockPos.containing(x - 1.0, y - 1.0, z)).getDestroySpeed(world, BlockPos.containing(x - 1.0, y - 1.0, z))
                           >= 0.0F
                        && world.getBlockState(BlockPos.containing(x - 1.0, y - 1.0, z)).getDestroySpeed(world, BlockPos.containing(x - 1.0, y - 1.0, z))
                           < 50.0F) {
                        BlockPos _pos = BlockPos.containing(x - 1.0, y - 1.0, z);
                        net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                        world.destroyBlock(_pos, false);
                        CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                        CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                     }

                     if (world.getBlockState(BlockPos.containing(x - 1.0, y + 1.0, z))
                           .is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                        && world.getBlockState(BlockPos.containing(x - 1.0, y + 1.0, z)).getDestroySpeed(world, BlockPos.containing(x - 1.0, y + 1.0, z))
                           >= 0.0F
                        && world.getBlockState(BlockPos.containing(x - 1.0, y + 1.0, z)).getDestroySpeed(world, BlockPos.containing(x - 1.0, y + 1.0, z))
                           < 50.0F) {
                        BlockPos _pos = BlockPos.containing(x - 1.0, y + 1.0, z);
                        net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                        world.destroyBlock(_pos, false);
                        CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                        CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                     }

                     if (world.getBlockState(BlockPos.containing(x, y + 1.0, z)).is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                        && world.getBlockState(BlockPos.containing(x, y + 1.0, z)).getDestroySpeed(world, BlockPos.containing(x, y + 1.0, z)) >= 0.0F
                        && world.getBlockState(BlockPos.containing(x, y + 1.0, z)).getDestroySpeed(world, BlockPos.containing(x, y + 1.0, z)) < 50.0F) {
                        BlockPos _pos = BlockPos.containing(x, y + 1.0, z);
                        net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                        world.destroyBlock(_pos, false);
                        CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                        CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                     }

                     if (world.getBlockState(BlockPos.containing(x, y - 1.0, z)).is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                        && world.getBlockState(BlockPos.containing(x, y - 1.0, z)).getDestroySpeed(world, BlockPos.containing(x, y - 1.0, z)) >= 0.0F
                        && world.getBlockState(BlockPos.containing(x, y - 1.0, z)).getDestroySpeed(world, BlockPos.containing(x, y - 1.0, z)) < 50.0F) {
                        BlockPos _pos = BlockPos.containing(x, y - 1.0, z);
                        net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                        world.destroyBlock(_pos, false);
                        CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                        CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                     }
                  }
               } else {
                  if (world.getBlockState(BlockPos.containing(x + 1.0, y, z)).is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                     && world.getBlockState(BlockPos.containing(x + 1.0, y, z)).getDestroySpeed(world, BlockPos.containing(x + 1.0, y, z)) >= 0.0F
                     && world.getBlockState(BlockPos.containing(x + 1.0, y, z)).getDestroySpeed(world, BlockPos.containing(x + 1.0, y, z)) < 50.0F) {
                     BlockPos _pos = BlockPos.containing(x + 1.0, y, z);
                     net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                     world.destroyBlock(_pos, false);
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                  }

                  if (world.getBlockState(BlockPos.containing(x - 1.0, y, z)).is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                     && world.getBlockState(BlockPos.containing(x - 1.0, y, z)).getDestroySpeed(world, BlockPos.containing(x - 1.0, y, z)) >= 0.0F
                     && world.getBlockState(BlockPos.containing(x - 1.0, y, z)).getDestroySpeed(world, BlockPos.containing(x - 1.0, y, z)) < 50.0F) {
                     BlockPos _pos = BlockPos.containing(x - 1.0, y, z);
                     net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                     world.destroyBlock(_pos, false);
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                  }

                  if (world.getBlockState(BlockPos.containing(x + 1.0, y, z + 1.0)).is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                     && world.getBlockState(BlockPos.containing(x + 1.0, y, z + 1.0)).getDestroySpeed(world, BlockPos.containing(x + 1.0, y, z + 1.0)) >= 0.0F
                     && world.getBlockState(BlockPos.containing(x + 1.0, y, z + 1.0)).getDestroySpeed(world, BlockPos.containing(x + 1.0, y, z + 1.0)) < 50.0F) {
                     BlockPos _pos = BlockPos.containing(x + 1.0, y, z + 1.0);
                     net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                     world.destroyBlock(_pos, false);
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                  }

                  if (world.getBlockState(BlockPos.containing(x + 1.0, y, z - 1.0)).is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                     && world.getBlockState(BlockPos.containing(x + 1.0, y, z - 1.0)).getDestroySpeed(world, BlockPos.containing(x + 1.0, y, z - 1.0)) >= 0.0F
                     && world.getBlockState(BlockPos.containing(x + 1.0, y, z - 1.0)).getDestroySpeed(world, BlockPos.containing(x + 1.0, y, z - 1.0)) < 50.0F) {
                     BlockPos _pos = BlockPos.containing(x + 1.0, y, z - 1.0);
                     net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                     world.destroyBlock(_pos, false);
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                  }

                  if (world.getBlockState(BlockPos.containing(x - 1.0, y, z - 1.0)).is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                     && world.getBlockState(BlockPos.containing(x - 1.0, y, z - 1.0)).getDestroySpeed(world, BlockPos.containing(x - 1.0, y, z - 1.0)) >= 0.0F
                     && world.getBlockState(BlockPos.containing(x - 1.0, y, z - 1.0)).getDestroySpeed(world, BlockPos.containing(x - 1.0, y, z - 1.0)) < 50.0F) {
                     BlockPos _pos = BlockPos.containing(x - 1.0, y, z - 1.0);
                     net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                     world.destroyBlock(_pos, false);
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                  }

                  if (world.getBlockState(BlockPos.containing(x - 1.0, y, z + 1.0)).is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                     && world.getBlockState(BlockPos.containing(x - 1.0, y, z + 1.0)).getDestroySpeed(world, BlockPos.containing(x - 1.0, y, z + 1.0)) >= 0.0F
                     && world.getBlockState(BlockPos.containing(x - 1.0, y, z + 1.0)).getDestroySpeed(world, BlockPos.containing(x - 1.0, y, z + 1.0)) < 50.0F) {
                     BlockPos _pos = BlockPos.containing(x - 1.0, y, z + 1.0);
                     net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                     world.destroyBlock(_pos, false);
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                  }

                  if (world.getBlockState(BlockPos.containing(x, y, z + 1.0)).is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                     && world.getBlockState(BlockPos.containing(x, y, z + 1.0)).getDestroySpeed(world, BlockPos.containing(x, y, z + 1.0)) >= 0.0F
                     && world.getBlockState(BlockPos.containing(x, y, z + 1.0)).getDestroySpeed(world, BlockPos.containing(x, y, z + 1.0)) < 50.0F) {
                     BlockPos _pos = BlockPos.containing(x, y, z + 1.0);
                     net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                     world.destroyBlock(_pos, false);
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                  }

                  if (world.getBlockState(BlockPos.containing(x, y, z - 1.0)).is(BlockTags.create(ResourceLocation.parse("minecraft:mineable/pickaxe")))
                     && world.getBlockState(BlockPos.containing(x, y, z - 1.0)).getDestroySpeed(world, BlockPos.containing(x, y, z - 1.0)) >= 0.0F
                     && world.getBlockState(BlockPos.containing(x, y, z - 1.0)).getDestroySpeed(world, BlockPos.containing(x, y, z - 1.0)) < 50.0F) {
                     BlockPos _pos = BlockPos.containing(x, y, z - 1.0);
                     net.minecraft.world.level.block.Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                     world.destroyBlock(_pos, false);
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                  }
               }
            }
         }
      }
   }
}
