package net.mcreator.createstuffadditions.procedures;

import net.mcreator.createstuffadditions.item.CustomFluidHandlerItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public class LargeFillingTankRightclickedProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
      if (entity != null) {
         double maxStockValue = 0.0;
         ItemStack Itemtank = ItemStack.EMPTY;
         boolean isFillable = false;
         Itemtank = itemstack.copy();
         if (itemstack.getCapability(FluidHandler.ITEM) != null) {
            IFluidHandlerItem handler = (IFluidHandlerItem)itemstack.getCapability(FluidHandler.ITEM);
            isFillable = handler.getFluidInTank(0).getAmount() < handler.getTankCapacity(0);
         }

         if (isFillable
            && entity.level()
                  .clip(
                     new ClipContext(
                        entity.getEyePosition(1.0F),
                        entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                        Block.OUTLINE,
                        Fluid.SOURCE_ONLY,
                        entity
                     )
                  )
                  .getType()
               == Type.BLOCK
            && world.getFluidState(
                     new BlockPos(
                        entity.level()
                           .clip(
                              new ClipContext(
                                 entity.getEyePosition(1.0F),
                                 entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                                 Block.OUTLINE,
                                 Fluid.SOURCE_ONLY,
                                 entity
                              )
                           )
                           .getBlockPos()
                           .getX(),
                        entity.level()
                           .clip(
                              new ClipContext(
                                 entity.getEyePosition(1.0F),
                                 entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                                 Block.OUTLINE,
                                 Fluid.SOURCE_ONLY,
                                 entity
                              )
                           )
                           .getBlockPos()
                           .getY(),
                        entity.level()
                           .clip(
                              new ClipContext(
                                 entity.getEyePosition(1.0F),
                                 entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                                 Block.OUTLINE,
                                 Fluid.SOURCE_ONLY,
                                 entity
                              )
                           )
                           .getBlockPos()
                           .getZ()
                     )
                  )
                  .createLegacyBlock()
                  .getBlock()
               == Blocks.WATER) {
            if (world.getFluidState(
                  new BlockPos(
                     entity.level()
                        .clip(
                           new ClipContext(
                              entity.getEyePosition(1.0F),
                              entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                              Block.OUTLINE,
                              Fluid.SOURCE_ONLY,
                              entity
                           )
                        )
                        .getBlockPos()
                        .getX(),
                     entity.level()
                        .clip(
                           new ClipContext(
                              entity.getEyePosition(1.0F),
                              entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                              Block.OUTLINE,
                              Fluid.SOURCE_ONLY,
                              entity
                           )
                        )
                        .getBlockPos()
                        .getY(),
                     entity.level()
                        .clip(
                           new ClipContext(
                              entity.getEyePosition(1.0F),
                              entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                              Block.OUTLINE,
                              Fluid.SOURCE_ONLY,
                              entity
                           )
                        )
                        .getBlockPos()
                        .getZ()
                  )
               )
               .createLegacyBlock()
               .getBlock() instanceof SimpleWaterloggedBlock) {
               BlockPos _pos = new BlockPos(
                  entity.level()
                     .clip(
                        new ClipContext(
                           entity.getEyePosition(1.0F),
                           entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                           Block.OUTLINE,
                           Fluid.SOURCE_ONLY,
                           entity
                        )
                     )
                     .getBlockPos()
                     .getX(),
                  entity.level()
                     .clip(
                        new ClipContext(
                           entity.getEyePosition(1.0F),
                           entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                           Block.OUTLINE,
                           Fluid.SOURCE_ONLY,
                           entity
                        )
                     )
                     .getBlockPos()
                     .getY(),
                  entity.level()
                     .clip(
                        new ClipContext(
                           entity.getEyePosition(1.0F),
                           entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                           Block.OUTLINE,
                           Fluid.SOURCE_ONLY,
                           entity
                        )
                     )
                     .getBlockPos()
                     .getZ()
               );
               BlockState _bs = world.getBlockState(_pos);
               if (_bs.getBlock().getStateDefinition().getProperty("waterlogged") instanceof BooleanProperty _booleanProp) {
                  world.setBlock(_pos, (BlockState)_bs.setValue(_booleanProp, false), 3);
               }
            } else if (world.getBlockState(
                     new BlockPos(
                        entity.level()
                           .clip(
                              new ClipContext(
                                 entity.getEyePosition(1.0F),
                                 entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                                 Block.OUTLINE,
                                 Fluid.SOURCE_ONLY,
                                 entity
                              )
                           )
                           .getBlockPos()
                           .getX(),
                        entity.level()
                           .clip(
                              new ClipContext(
                                 entity.getEyePosition(1.0F),
                                 entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                                 Block.OUTLINE,
                                 Fluid.SOURCE_ONLY,
                                 entity
                              )
                           )
                           .getBlockPos()
                           .getY(),
                        entity.level()
                           .clip(
                              new ClipContext(
                                 entity.getEyePosition(1.0F),
                                 entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                                 Block.OUTLINE,
                                 Fluid.SOURCE_ONLY,
                                 entity
                              )
                           )
                           .getBlockPos()
                           .getZ()
                     )
                  )
                  .getBlock()
               == Blocks.WATER) {
               world.setBlock(
                  new BlockPos(
                     entity.level()
                        .clip(
                           new ClipContext(
                              entity.getEyePosition(1.0F),
                              entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                              Block.OUTLINE,
                              Fluid.SOURCE_ONLY,
                              entity
                           )
                        )
                        .getBlockPos()
                        .getX(),
                     entity.level()
                        .clip(
                           new ClipContext(
                              entity.getEyePosition(1.0F),
                              entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                              Block.OUTLINE,
                              Fluid.SOURCE_ONLY,
                              entity
                           )
                        )
                        .getBlockPos()
                        .getY(),
                     entity.level()
                        .clip(
                           new ClipContext(
                              entity.getEyePosition(1.0F),
                              entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0)),
                              Block.OUTLINE,
                              Fluid.SOURCE_ONLY,
                              entity
                           )
                        )
                        .getBlockPos()
                        .getZ()
                  ),
                  Blocks.AIR.defaultBlockState(),
                  3
               );
            }

            int filled = CustomFluidHandlerItemStack.fillTank(itemstack, new FluidStack(Fluids.WATER, 1000), false);
            if (entity instanceof LivingEntity _entity) {
               _entity.swing(InteractionHand.MAIN_HAND, true);
            }

            if (world instanceof Level _level) {
               if (!_level.isClientSide()) {
                  _level.playSound(
                     null,
                     BlockPos.containing(x, y, z),
                     (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.bottle.fill")),
                     SoundSource.NEUTRAL,
                     1.0F,
                     0.5F
                  );
               } else {
                  _level.playLocalSound(
                     x, y, z, (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.bottle.fill")), SoundSource.NEUTRAL, 1.0F, 0.5F, false
                  );
               }
            }
         }
      }
   }
}
