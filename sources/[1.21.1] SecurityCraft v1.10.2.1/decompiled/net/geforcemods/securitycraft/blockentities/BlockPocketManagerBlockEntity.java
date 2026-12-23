package net.geforcemods.securitycraft.blockentities;

import java.util.ArrayList;
import java.util.List;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.CustomizableBlockEntity;
import net.geforcemods.securitycraft.api.ILockable;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.api.OwnableBlockEntity;
import net.geforcemods.securitycraft.blocks.BlockPocketBlock;
import net.geforcemods.securitycraft.blocks.BlockPocketManagerBlock;
import net.geforcemods.securitycraft.blocks.BlockPocketWallBlock;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedRotatedCrystalQuartzPillar;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedRotatedPillarBlock;
import net.geforcemods.securitycraft.inventory.BlockPocketManagerMenu;
import net.geforcemods.securitycraft.inventory.InsertOnlyItemStackHandler;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.IBlockPocket;
import net.geforcemods.securitycraft.util.ITickingBlockEntity;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.apache.commons.lang3.tuple.Pair;

public class BlockPocketManagerBlockEntity extends CustomizableBlockEntity implements MenuProvider, ITickingBlockEntity, ILockable {
   private static final int BLOCK_PLACEMENTS_PER_TICK = 4;
   private boolean enabled = false;
   private boolean showOutline = false;
   private int color = -16776961;
   private int size = 5;
   private int autoBuildOffset = 0;
   private List<BlockPos> blocks = new ArrayList<>();
   private List<BlockPos> walls = new ArrayList<>();
   private List<BlockPos> floor = new ArrayList<>();
   protected NonNullList<ItemStack> storage = NonNullList.withSize(56, ItemStack.EMPTY);
   private List<Pair<BlockPos, BlockState>> multiblockModifyQueue = new ArrayList<>();
   private boolean shouldPlaceBlocks = false;
   private boolean shouldDestroyBlocks = false;

   public BlockPocketManagerBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)SCContent.BLOCK_POCKET_MANAGER_BLOCK_ENTITY.get(), pos, state);
   }

   @Override
   public void tick(Level level, BlockPos pos, BlockState state) {
      if (this.shouldPlaceBlocks || this.shouldDestroyBlocks) {
         Player owner = PlayerUtils.getPlayerFromName(this.getOwner().getName());
         if (this.shouldPlaceBlocks && owner == null) {
            this.multiblockModifyQueue.clear();
            this.shouldPlaceBlocks = false;
            return;
         }

         boolean isCreative = owner.isCreative();
         boolean placed4Blocks = true;

         label86:
         for (int i = 0; i < 4; i++) {
            while (!this.multiblockModifyQueue.isEmpty()) {
               Pair<BlockPos, BlockState> toPlace = this.multiblockModifyQueue.remove(0);
               BlockState stateInLevel = level.getBlockState((BlockPos)toPlace.getLeft());
               BlockState stateToPlace = (BlockState)toPlace.getRight();
               BlockPos placeLocation = (BlockPos)toPlace.getLeft();
               if (stateToPlace != null && !(stateToPlace.getBlock() instanceof IBlockPocket)) {
                  throw new IllegalStateException(
                     String.format(
                        "Tried to automatically place non-block pocket block \"%s\"! This mustn't happen!",
                        ((BlockState)toPlace.getRight()).getBlock().getDescriptionId()
                     )
                  );
               }

               if (stateToPlace == null || stateInLevel != stateToPlace) {
                  if (stateToPlace == null) {
                     level.destroyBlock(placeLocation, true);
                  } else {
                     if (!stateInLevel.canBeReplaced()) {
                        PlayerUtils.sendMessageToPlayer(
                           owner,
                           Utils.localize(((BlockPocketManagerBlock)SCContent.BLOCK_POCKET_MANAGER.get()).getDescriptionId()),
                           Component.translatable(
                              "messages.securitycraft:blockpocket.assemblyFailed",
                              new Object[]{
                                 this.getFormattedRelativeCoordinates((BlockPos)toPlace.getLeft(), (Direction)state.getValue(BlockPocketManagerBlock.FACING)),
                                 Component.translatable(stateInLevel.getBlock().getDescriptionId())
                              }
                           ),
                           ChatFormatting.DARK_AQUA
                        );
                        placed4Blocks = false;
                        break label86;
                     }

                     SoundType soundType = stateToPlace.getSoundType();
                     if (!isCreative) {
                        for (int k = 0; k < this.storage.size(); k++) {
                           ItemStack stackToCheck = (ItemStack)this.storage.get(k);
                           if (!stackToCheck.isEmpty() && ((BlockItem)stackToCheck.getItem()).getBlock() == stateToPlace.getBlock()) {
                              stackToCheck.shrink(1);
                              break;
                           }
                        }
                     }

                     level.setBlockAndUpdate(placeLocation, stateToPlace);
                     level.playSound(null, placeLocation, soundType.getPlaceSound(), SoundSource.BLOCKS, soundType.getVolume(), soundType.getPitch());
                     level.gameEvent(null, GameEvent.BLOCK_PLACE, placeLocation);
                     if (level.getBlockEntity(placeLocation) instanceof OwnableBlockEntity ownable) {
                        ownable.setOwner(this.getOwner().getUUID(), this.getOwner().getName());
                     }
                  }
                  continue label86;
               }
            }

            placed4Blocks = false;
            break;
         }

         if (!placed4Blocks) {
            if (!this.multiblockModifyQueue.isEmpty()) {
               this.multiblockModifyQueue.clear();
            } else if (this.shouldPlaceBlocks) {
               this.setWalls(!this.isModuleEnabled(ModuleType.DISGUISE));
               PlayerUtils.sendMessageToPlayer(
                  owner,
                  Utils.localize(((BlockPocketManagerBlock)SCContent.BLOCK_POCKET_MANAGER.get()).getDescriptionId()),
                  Component.translatable("messages.securitycraft:blockpocket.assembled"),
                  ChatFormatting.DARK_AQUA
               );
            } else if (this.shouldDestroyBlocks) {
               PlayerUtils.sendMessageToPlayer(
                  owner,
                  Utils.localize(((BlockPocketManagerBlock)SCContent.BLOCK_POCKET_MANAGER.get()).getDescriptionId()),
                  Component.translatable("messages.securitycraft:blockpocket.disassembled"),
                  ChatFormatting.DARK_AQUA
               );
            }

            this.shouldPlaceBlocks = this.shouldDestroyBlocks = false;
         }
      }
   }

   public MutableComponent enableMultiblock() {
      if (this.level.isClientSide) {
         return Component.translatable("enableMultiblock called on client! Send a ToggleBlockPocketManager packet instead.");
      }

      if (this.isEnabled()) {
         return null;
      }

      List<BlockPos> blocks = new ArrayList<>();
      List<BlockPos> sides = new ArrayList<>();
      List<BlockPos> floor = new ArrayList<>();
      Direction managerFacing = (Direction)this.level.getBlockState(this.worldPosition).getValue(BlockPocketManagerBlock.FACING);
      Direction left = managerFacing.getClockWise();
      Direction right = left.getOpposite();
      Direction back = left.getClockWise();
      int lowest = 0;
      int highest = this.getSize() - 1;
      BlockPos pos = this.getBlockPos().immutable();
      int xi = 0;
      int yi = 0;
      int zi = 0;
      int offset = 0;
      if (!(this.level.getBlockState(pos.relative(left)).getBlock() instanceof IBlockPocket)) {
         offset = -this.getAutoBuildOffset() + this.getSize() / 2;
         pos = pos.relative(left, offset);
      } else {
         for (int i = 1; i < this.getSize() - 1; i++) {
            if (!(this.level.getBlockState(pos.relative(left, i)).getBlock() instanceof ReinforcedRotatedCrystalQuartzPillar)) {
               offset = i;
               pos = pos.relative(left, offset);
               break;
            }
         }

         if (offset == 0) {
            offset = -this.getAutoBuildOffset() + this.getSize() / 2;
            pos = pos.relative(left, offset);
         }
      }

      for (BlockPos startingPos = pos.immutable(); yi < this.getSize(); pos = startingPos.above(++yi)) {
         while (zi < this.getSize()) {
            while (xi < this.getSize()) {
               if (xi <= 0 || yi <= 0 || zi <= 0 || xi >= highest || yi >= highest || zi >= highest) {
                  BlockPos currentPos = pos.relative(right, xi);
                  BlockState currentState = this.level.getBlockState(currentPos);
                  if (currentState.getBlock() instanceof BlockPocketManagerBlock && !currentPos.equals(this.getBlockPos())) {
                     return Component.translatable("messages.securitycraft:blockpocket.multipleManagers");
                  }

                  if ((yi != 0 || currentPos.equals(this.getBlockPos())) && yi != highest) {
                     if (yi != 0
                        && yi != highest
                        && (xi == 0 && zi == 0 || xi == 0 && zi == highest || xi == highest && zi == 0 || xi == highest && zi == highest)) {
                        if (currentState.getBlock() != SCContent.REINFORCED_CRYSTAL_QUARTZ_PILLAR.get()
                           || currentState.getValue(BlockStateProperties.AXIS) != Axis.Y) {
                           if (currentState.getBlock() == SCContent.REINFORCED_CRYSTAL_QUARTZ_PILLAR.get()) {
                              return Component.translatable(
                                 "messages.securitycraft:blockpocket.invalidBlock.rotation",
                                 new Object[]{
                                    this.getFormattedRelativeCoordinates(currentPos, managerFacing),
                                    Component.translatable(currentState.getBlock().asItem().getDescriptionId())
                                 }
                              );
                           }

                           return Component.translatable(
                              "messages.securitycraft:blockpocket.invalidBlock",
                              new Object[]{
                                 this.getFormattedRelativeCoordinates(currentPos, managerFacing),
                                 Component.translatable(currentState.getBlock().asItem().getDescriptionId()),
                                 Component.translatable(
                                    ((ReinforcedRotatedCrystalQuartzPillar)SCContent.REINFORCED_CRYSTAL_QUARTZ_PILLAR.get()).getDescriptionId()
                                 )
                              }
                           );
                        }
                     } else if (yi > 0
                        && yi < highest
                        && ((zi == 0 || zi == highest) && xi > 0 && xi < highest || (xi == 0 || xi == highest) && zi > 0 && zi < highest)) {
                        if (!(currentState.getBlock() instanceof BlockPocketWallBlock)) {
                           return Component.translatable(
                              "messages.securitycraft:blockpocket.invalidBlock",
                              new Object[]{
                                 this.getFormattedRelativeCoordinates(currentPos, managerFacing),
                                 Component.translatable(currentState.getBlock().asItem().getDescriptionId()),
                                 Component.translatable(((BlockPocketWallBlock)SCContent.BLOCK_POCKET_WALL.get()).getDescriptionId())
                              }
                           );
                        }

                        sides.add(currentPos);
                     }
                  } else if ((xi != 0 || zi != 0) && (xi != 0 || zi != highest) && (xi != highest || zi != 0) && (xi != highest || zi != highest)) {
                     if ((zi == 0 || zi == highest) && xi > 0 && xi < highest) {
                        Axis typeToCheckFor = managerFacing != Direction.NORTH && managerFacing != Direction.SOUTH ? Axis.Z : Axis.X;
                        if (currentState.getBlock() != SCContent.REINFORCED_CRYSTAL_QUARTZ_PILLAR.get()
                           || currentState.getValue(BlockStateProperties.AXIS) != typeToCheckFor) {
                           if (currentState.getBlock() == SCContent.REINFORCED_CRYSTAL_QUARTZ_PILLAR.get()) {
                              return Component.translatable(
                                 "messages.securitycraft:blockpocket.invalidBlock.rotation",
                                 new Object[]{
                                    this.getFormattedRelativeCoordinates(currentPos, managerFacing),
                                    Component.translatable(currentState.getBlock().asItem().getDescriptionId())
                                 }
                              );
                           }

                           return Component.translatable(
                              "messages.securitycraft:blockpocket.invalidBlock",
                              new Object[]{
                                 this.getFormattedRelativeCoordinates(currentPos, managerFacing),
                                 Component.translatable(currentState.getBlock().asItem().getDescriptionId()),
                                 Component.translatable(
                                    ((ReinforcedRotatedCrystalQuartzPillar)SCContent.REINFORCED_CRYSTAL_QUARTZ_PILLAR.get()).getDescriptionId()
                                 )
                              }
                           );
                        }
                     } else if ((xi == 0 || xi == highest) && zi > 0 && zi < highest) {
                        Axis typeToCheckFor = managerFacing != Direction.NORTH && managerFacing != Direction.SOUTH ? Axis.X : Axis.Z;
                        if (currentState.getBlock() != SCContent.REINFORCED_CRYSTAL_QUARTZ_PILLAR.get()
                           || currentState.getValue(BlockStateProperties.AXIS) != typeToCheckFor) {
                           if (currentState.getBlock() == SCContent.REINFORCED_CRYSTAL_QUARTZ_PILLAR.get()) {
                              return Component.translatable(
                                 "messages.securitycraft:blockpocket.invalidBlock.rotation",
                                 new Object[]{
                                    this.getFormattedRelativeCoordinates(currentPos, managerFacing),
                                    Component.translatable(currentState.getBlock().asItem().getDescriptionId())
                                 }
                              );
                           }

                           return Component.translatable(
                              "messages.securitycraft:blockpocket.invalidBlock",
                              new Object[]{
                                 this.getFormattedRelativeCoordinates(currentPos, managerFacing),
                                 Component.translatable(currentState.getBlock().asItem().getDescriptionId()),
                                 Component.translatable(
                                    ((ReinforcedRotatedCrystalQuartzPillar)SCContent.REINFORCED_CRYSTAL_QUARTZ_PILLAR.get()).getDescriptionId()
                                 )
                              }
                           );
                        }
                     } else if (xi > 0 && zi > 0 && xi < highest && zi < highest) {
                        if (!(currentState.getBlock() instanceof BlockPocketWallBlock)) {
                           return Component.translatable(
                              "messages.securitycraft:blockpocket.invalidBlock",
                              new Object[]{
                                 this.getFormattedRelativeCoordinates(currentPos, managerFacing),
                                 Component.translatable(currentState.getBlock().asItem().getDescriptionId()),
                                 Component.translatable(((BlockPocketWallBlock)SCContent.BLOCK_POCKET_WALL.get()).getDescriptionId())
                              }
                           );
                        }

                        floor.add(currentPos);
                        sides.add(currentPos);
                     }
                  } else if (currentState.getBlock() != SCContent.REINFORCED_CHISELED_CRYSTAL_QUARTZ.get()) {
                     return Component.translatable(
                        "messages.securitycraft:blockpocket.invalidBlock",
                        new Object[]{
                           this.getFormattedRelativeCoordinates(currentPos, managerFacing),
                           Component.translatable(currentState.getBlock().asItem().getDescriptionId()),
                           Component.translatable(((BlockPocketBlock)SCContent.REINFORCED_CHISELED_CRYSTAL_QUARTZ.get()).getDescriptionId())
                        }
                     );
                  }

                  if (!this.getOwner().owns((OwnableBlockEntity)this.level.getBlockEntity(currentPos))) {
                     return Component.translatable(
                        "messages.securitycraft:blockpocket.unowned",
                        new Object[]{
                           this.getFormattedRelativeCoordinates(currentPos, managerFacing),
                           Component.translatable(currentState.getBlock().asItem().getDescriptionId())
                        }
                     );
                  }

                  blocks.add(currentPos);
                  xi++;
               } else {
                  xi++;
               }
            }

            xi = 0;
            pos = startingPos.above(yi).relative(back, ++zi);
         }

         zi = 0;
      }

      this.blocks = blocks;
      this.walls = sides;
      this.floor = floor;
      this.setEnabled(true);
      this.setAutoBuildOffset(-offset + this.getSize() / 2);
      this.setChanged();

      for (BlockPos blockPos : blocks) {
         if (this.level.getBlockEntity(blockPos) instanceof BlockPocketBlockEntity be) {
            be.setManager(this);
         }
      }

      for (BlockPos blockPos : floor) {
         this.level.setBlockAndUpdate(blockPos, (BlockState)this.level.getBlockState(blockPos).setValue(BlockPocketWallBlock.SOLID, true));
      }

      this.setWalls(!this.isModuleEnabled(ModuleType.DISGUISE));
      return Component.translatable("messages.securitycraft:blockpocket.activated");
   }

   public MutableComponent autoAssembleMultiblock() {
      if (this.level.isClientSide) {
         return Component.literal("autoAssembleMultiblock called on client! Send a ToggleBlockPocketManager packet instead.");
      }

      if (this.isEnabled()) {
         return null;
      }

      Direction managerFacing = (Direction)this.getBlockState().getValue(BlockPocketManagerBlock.FACING);
      Direction left = managerFacing.getClockWise();
      Direction right = left.getOpposite();
      Direction back = left.getClockWise();
      int lowest = 0;
      int half = (this.getSize() - 1) / 2 - this.getAutoBuildOffset();
      int highest = this.getSize() - 1;
      BlockPos pos = this.getBlockPos().immutable();
      int xi = 0;
      int yi = 0;
      int zi = 0;
      int wallsNeeded = 0;
      int pillarsNeeded = 0;
      int chiseledNeeded = 0;
      pos = pos.relative(right, -half);

      BlockPos startingPos;
      for (startingPos = pos.immutable(); yi < this.getSize(); pos = startingPos.above(++yi)) {
         while (zi < this.getSize()) {
            while (xi < this.getSize()) {
               if (xi <= 0 || yi <= 0 || zi <= 0 || xi >= highest || yi >= highest || zi >= highest) {
                  BlockPos currentPos = pos.relative(right, xi);
                  BlockState currentState = this.level.getBlockState(currentPos);
                  boolean replaceable = currentState.canBeReplaced();
                  if ((yi != 0 || currentPos.equals(this.getBlockPos())) && yi != highest) {
                     if (yi != 0
                        && yi != highest
                        && (xi == 0 && zi == 0 || xi == 0 && zi == highest || xi == highest && zi == 0 || xi == highest && zi == highest)) {
                        if (currentState.getBlock() != SCContent.REINFORCED_CRYSTAL_QUARTZ_PILLAR.get() && !replaceable
                           || currentState.getBlock() == SCContent.REINFORCED_CRYSTAL_QUARTZ_PILLAR.get()
                              && currentState.getValue(BlockStateProperties.AXIS) != Axis.Y) {
                           return Component.translatable(
                              "messages.securitycraft:blockpocket.blockInWay",
                              new Object[]{
                                 this.getFormattedRelativeCoordinates(currentPos, managerFacing),
                                 Component.translatable(currentState.getBlock().asItem().getDescriptionId())
                              }
                           );
                        }

                        if (replaceable) {
                           pillarsNeeded++;
                        }
                     } else if (yi > 0
                        && yi < highest
                        && ((zi == 0 || zi == highest) && xi > 0 && xi < highest || (xi == 0 || xi == highest) && zi > 0 && zi < highest)) {
                        if (!(currentState.getBlock() instanceof BlockPocketWallBlock) && !replaceable) {
                           return Component.translatable(
                              "messages.securitycraft:blockpocket.blockInWay",
                              new Object[]{
                                 this.getFormattedRelativeCoordinates(currentPos, managerFacing),
                                 Component.translatable(currentState.getBlock().asItem().getDescriptionId())
                              }
                           );
                        }

                        if (replaceable) {
                           wallsNeeded++;
                        }
                     }
                  } else if ((xi != 0 || zi != 0) && (xi != 0 || zi != highest) && (xi != highest || zi != 0) && (xi != highest || zi != highest)) {
                     if ((zi == 0 || zi == highest) && xi > 0 && xi < highest) {
                        Axis typeToCheckFor = managerFacing != Direction.NORTH && managerFacing != Direction.SOUTH ? Axis.Z : Axis.X;
                        if (currentState.getBlock() != SCContent.REINFORCED_CRYSTAL_QUARTZ_PILLAR.get() && !replaceable
                           || currentState.getBlock() == SCContent.REINFORCED_CRYSTAL_QUARTZ_PILLAR.get()
                              && currentState.getValue(BlockStateProperties.AXIS) != typeToCheckFor) {
                           return Component.translatable(
                              "messages.securitycraft:blockpocket.blockInWay",
                              new Object[]{
                                 this.getFormattedRelativeCoordinates(currentPos, managerFacing),
                                 Component.translatable(currentState.getBlock().asItem().getDescriptionId())
                              }
                           );
                        }

                        if (replaceable) {
                           pillarsNeeded++;
                        }
                     } else if ((xi == 0 || xi == highest) && zi > 0 && zi < highest) {
                        Axis typeToCheckFor = managerFacing != Direction.NORTH && managerFacing != Direction.SOUTH ? Axis.X : Axis.Z;
                        if (currentState.getBlock() != SCContent.REINFORCED_CRYSTAL_QUARTZ_PILLAR.get() && !replaceable
                           || currentState.getBlock() == SCContent.REINFORCED_CRYSTAL_QUARTZ_PILLAR.get()
                              && currentState.getValue(BlockStateProperties.AXIS) != typeToCheckFor) {
                           return Component.translatable(
                              "messages.securitycraft:blockpocket.blockInWay",
                              new Object[]{
                                 this.getFormattedRelativeCoordinates(currentPos, managerFacing),
                                 Component.translatable(currentState.getBlock().asItem().getDescriptionId())
                              }
                           );
                        }

                        if (replaceable) {
                           pillarsNeeded++;
                        }
                     } else if (xi > 0 && zi > 0 && xi < highest && zi < highest) {
                        if (!(currentState.getBlock() instanceof BlockPocketWallBlock) && !replaceable) {
                           return Component.translatable(
                              "messages.securitycraft:blockpocket.blockInWay",
                              new Object[]{
                                 this.getFormattedRelativeCoordinates(currentPos, managerFacing),
                                 Component.translatable(currentState.getBlock().asItem().getDescriptionId())
                              }
                           );
                        }

                        if (replaceable) {
                           wallsNeeded++;
                        }
                     }
                  } else {
                     if (currentState.getBlock() != SCContent.REINFORCED_CHISELED_CRYSTAL_QUARTZ.get() && !replaceable) {
                        return Component.translatable(
                           "messages.securitycraft:blockpocket.blockInWay",
                           new Object[]{
                              this.getFormattedRelativeCoordinates(currentPos, managerFacing),
                              Component.translatable(currentState.getBlock().asItem().getDescriptionId())
                           }
                        );
                     }

                     if (replaceable) {
                        chiseledNeeded++;
                     }
                  }

                  if (this.level.getBlockEntity(currentPos) instanceof OwnableBlockEntity be && !this.getOwner().owns(be)) {
                     return Component.translatable(
                        "messages.securitycraft:blockpocket.unowned",
                        new Object[]{
                           this.getFormattedRelativeCoordinates(currentPos, managerFacing),
                           Component.translatable(currentState.getBlock().asItem().getDescriptionId())
                        }
                     );
                  }

                  xi++;
               } else {
                  xi++;
               }
            }

            xi = 0;
            pos = startingPos.above(yi).relative(back, ++zi);
         }

         zi = 0;
      }

      if (chiseledNeeded + pillarsNeeded + wallsNeeded == 0) {
         return Component.translatable("messages.securitycraft:blockpocket.alreadyAssembled");
      }

      pos = this.getBlockPos().immutable().relative(right, -half);
      xi = 0;
      yi = 0;
      zi = 0;

      while (yi < this.getSize()) {
         while (zi < this.getSize()) {
            while (xi < this.getSize()) {
               if (xi > 0 && yi > 0 && zi > 0 && xi < highest && yi < highest && zi < highest) {
                  xi++;
               } else {
                  BlockPos currentPos = pos.relative(right, xi);
                  BlockState currentState = this.level.getBlockState(currentPos);
                  if (currentState.getBlock() instanceof BlockPocketManagerBlock && !currentPos.equals(this.getBlockPos())) {
                     return Component.translatable("messages.securitycraft:blockpocket.multipleManagers");
                  }

                  if ((yi != 0 || currentPos.equals(this.getBlockPos())) && yi != highest) {
                     if (yi == 0
                        || yi == highest
                        || (xi != 0 || zi != 0) && (xi != 0 || zi != highest) && (xi != highest || zi != 0) && (xi != highest || zi != highest)) {
                        if (yi > 0
                           && yi < highest
                           && ((zi == 0 || zi == highest) && xi > 0 && xi < highest || (xi == 0 || xi == highest) && zi > 0 && zi < highest)) {
                           this.multiblockModifyQueue.add(Pair.of(currentPos, ((BlockPocketWallBlock)SCContent.BLOCK_POCKET_WALL.get()).defaultBlockState()));
                        }
                     } else {
                        this.multiblockModifyQueue
                           .add(
                              Pair.of(
                                 currentPos,
                                 (BlockState)((ReinforcedRotatedCrystalQuartzPillar)SCContent.REINFORCED_CRYSTAL_QUARTZ_PILLAR.get())
                                    .defaultBlockState()
                                    .setValue(ReinforcedRotatedPillarBlock.AXIS, Axis.Y)
                              )
                           );
                     }
                  } else if ((xi != 0 || zi != 0) && (xi != 0 || zi != highest) && (xi != highest || zi != 0) && (xi != highest || zi != highest)) {
                     if ((zi == 0 || zi == highest) && xi > 0 && xi < highest) {
                        Axis typeToPlace = managerFacing != Direction.NORTH && managerFacing != Direction.SOUTH ? Axis.Z : Axis.X;
                        this.multiblockModifyQueue
                           .add(
                              Pair.of(
                                 currentPos,
                                 (BlockState)((ReinforcedRotatedCrystalQuartzPillar)SCContent.REINFORCED_CRYSTAL_QUARTZ_PILLAR.get())
                                    .defaultBlockState()
                                    .setValue(ReinforcedRotatedPillarBlock.AXIS, typeToPlace)
                              )
                           );
                     } else if ((xi == 0 || xi == highest) && zi > 0 && zi < highest) {
                        Axis typeToPlace = managerFacing != Direction.NORTH && managerFacing != Direction.SOUTH ? Axis.X : Axis.Z;
                        this.multiblockModifyQueue
                           .add(
                              Pair.of(
                                 currentPos,
                                 (BlockState)((ReinforcedRotatedCrystalQuartzPillar)SCContent.REINFORCED_CRYSTAL_QUARTZ_PILLAR.get())
                                    .defaultBlockState()
                                    .setValue(ReinforcedRotatedPillarBlock.AXIS, typeToPlace)
                              )
                           );
                     } else if (xi > 0 && zi > 0 && xi < highest && zi < highest) {
                        this.multiblockModifyQueue.add(Pair.of(currentPos, ((BlockPocketWallBlock)SCContent.BLOCK_POCKET_WALL.get()).defaultBlockState()));
                     }
                  } else {
                     this.multiblockModifyQueue
                        .add(Pair.of(currentPos, ((BlockPocketBlock)SCContent.REINFORCED_CHISELED_CRYSTAL_QUARTZ.get()).defaultBlockState()));
                  }

                  xi++;
               }
            }

            xi = 0;
            pos = startingPos.above(yi).relative(back, ++zi);
         }

         zi = 0;
         pos = startingPos.above(++yi);
      }

      this.shouldPlaceBlocks = true;
      return null;
   }

   public MutableComponent disableMultiblock() {
      if (this.level.isClientSide) {
         return Component.literal("disableMultiblock called on client! Send a ToggleBlockPocketManager packet instead.");
      }

      if (this.isEnabled()) {
         this.setEnabled(false);

         for (BlockPos pos : this.blocks) {
            if (this.level.getBlockEntity(pos) instanceof BlockPocketBlockEntity be) {
               be.removeManager();
            }
         }

         for (BlockPos pos : this.floor) {
            BlockState state = this.level.getBlockState(pos);
            if (state.hasProperty(BlockPocketWallBlock.SOLID)) {
               this.level.setBlockAndUpdate(pos, (BlockState)state.setValue(BlockPocketWallBlock.SOLID, false));
            }
         }

         if (this.isModuleEnabled(ModuleType.DISGUISE)) {
            this.setWalls(true);
         }

         this.blocks.clear();
         this.walls.clear();
         this.floor.clear();
         this.setChanged();
         this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 2);
         return Utils.localize("messages.securitycraft:blockpocket.deactivated");
      } else {
         return null;
      }
   }

   public MutableComponent disassembleMultiblock() {
      if (this.level.isClientSide()) {
         return Component.literal("disassembleMultiblock called on client! Send a ToggleBlockPocketManager packet instead.");
      }

      if (this.isEnabled()) {
         this.setEnabled(false);

         for (int i = this.blocks.size() - 1; i >= 0; i--) {
            BlockPos pos = this.blocks.get(i);
            BlockEntity be = this.level.getBlockEntity(pos);
            BlockState state = be.getBlockState();
            if (state.getBlock() instanceof IBlockPocket && be instanceof IOwnable ownable && this.getOwner().owns(ownable)) {
               this.multiblockModifyQueue.add(Pair.of(pos, null));
            }
         }

         this.shouldDestroyBlocks = true;
         this.blocks.clear();
         this.walls.clear();
         this.floor.clear();
         this.setChanged();
         this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
      }

      return null;
   }

   private Component getFormattedRelativeCoordinates(BlockPos pos, Direction managerFacing) {
      BlockPos difference = pos.subtract(this.worldPosition);
      int offsetAbove = difference.getY();
      List<Component> components = new ArrayList<>();
      int offsetBehind;

      int offsetLeft = switch (managerFacing) {
         case NORTH -> {
            offsetBehind = difference.getZ();
            yield difference.getX();
         }
         case SOUTH -> {
            offsetBehind = -difference.getZ();
            yield -difference.getX();
         }
         case WEST -> {
            offsetBehind = difference.getX();
            yield -difference.getZ();
         }
         case EAST -> {
            offsetBehind = -difference.getX();
            yield difference.getZ();
         }
         default -> throw new IllegalArgumentException("Invalid Block Pocket Manager direction: " + managerFacing.name());
      };
      if (offsetLeft > 0) {
         components.add(Utils.localize("messages.securitycraft:blockpocket.position.blocksLeft", offsetLeft));
      } else if (offsetLeft < 0) {
         components.add(Utils.localize("messages.securitycraft:blockpocket.position.blocksRight", -offsetLeft));
      }

      if (offsetBehind > 0) {
         components.add(Utils.localize("messages.securitycraft:blockpocket.position.blocksBehind", offsetBehind));
      }

      if (offsetAbove > 0) {
         components.add(Utils.localize("messages.securitycraft:blockpocket.position.blocksAbove", offsetAbove));
      }

      return Utils.localize("messages.securitycraft:blockpocket.position." + components.size(), components.toArray());
   }

   public void toggleOutline() {
      this.setShowOutline(!this.showsOutline());
      this.setChanged();
   }

   public void setWalls(boolean seeThrough) {
      for (BlockPos pos : this.walls) {
         BlockState state = this.level.getBlockState(pos);
         if (state.getBlock() instanceof BlockPocketWallBlock) {
            this.level.setBlockAndUpdate(pos, (BlockState)state.setValue(BlockPocketWallBlock.SEE_THROUGH, seeThrough));
         }
      }
   }

   public static IItemHandler getCapability(BlockPocketManagerBlockEntity be, Direction side) {
      return (IItemHandler)(!be.isModifyingBlocks() && BlockUtils.isAllowedToExtractFromProtectedObject(side, be)
         ? new BlockPocketManagerBlockEntity.ValidityCheckItemStackHandler(be.storage)
         : new BlockPocketManagerBlockEntity.ValidityCheckInsertOnlyItemStackHandler(be.storage));
   }

   public NonNullList<ItemStack> getStorage() {
      return this.storage;
   }

   @Override
   public void onModuleInserted(ItemStack stack, ModuleType module, boolean toggled) {
      super.onModuleInserted(stack, module, toggled);
      if (this.isEnabled() && module == ModuleType.DISGUISE) {
         this.setWalls(false);
      }
   }

   @Override
   public void onModuleRemoved(ItemStack stack, ModuleType module, boolean toggled) {
      super.onModuleRemoved(stack, module, toggled);
      if (this.isEnabled() && module == ModuleType.DISGUISE) {
         this.setWalls(true);
      } else if (module == ModuleType.STORAGE) {
         Containers.dropContents(this.level, this.worldPosition, this.storage);
      }
   }

   @Override
   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      tag.putBoolean("BlockPocketEnabled", this.isEnabled());
      tag.putBoolean("ShowOutline", this.showsOutline());
      tag.putInt("Size", this.getSize());
      tag.putInt("AutoBuildOffset", this.getAutoBuildOffset());
      tag.putInt("Color", this.color);
      ContainerHelper.saveAllItems(tag, this.storage, lookupProvider);

      for (int i = 0; i < this.blocks.size(); i++) {
         tag.putLong("BlocksList" + i, this.blocks.get(i).asLong());
      }

      for (int i = 0; i < this.walls.size(); i++) {
         tag.putLong("WallsList" + i, this.walls.get(i).asLong());
      }

      for (int i = 0; i < this.floor.size(); i++) {
         tag.putLong("FloorList" + i, this.floor.get(i).asLong());
      }

      super.saveAdditional(tag, lookupProvider);
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      int i = 0;
      super.loadAdditional(tag, lookupProvider);
      this.setEnabled(tag.getBoolean("BlockPocketEnabled"));
      this.setShowOutline(tag.getBoolean("ShowOutline"));
      this.setSize(tag.getInt("Size"));
      this.setAutoBuildOffset(tag.getInt("AutoBuildOffset"));
      this.setColor(tag.getInt("Color"));
      ContainerHelper.loadAllItems(tag, this.storage, lookupProvider);

      while (tag.contains("BlocksList" + i)) {
         this.blocks.add(BlockPos.of(tag.getLong("BlocksList" + i)));
         i++;
      }

      for (int var4 = 0; tag.contains("WallsList" + var4); var4++) {
         this.walls.add(BlockPos.of(tag.getLong("WallsList" + var4)));
      }

      for (int var5 = 0; tag.contains("FloorList" + var5); var5++) {
         this.floor.add(BlockPos.of(tag.getLong("FloorList" + var5)));
      }
   }

   public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
      super.writeClientSideData(menu, buffer);
      buffer.writeBlockPos(this.worldPosition);
   }

   @Override
   public ModuleType[] acceptedModules() {
      return new ModuleType[]{ModuleType.DISGUISE, ModuleType.ALLOWLIST, ModuleType.STORAGE};
   }

   @Override
   public String getModuleDescriptionId(String denotation, ModuleType module) {
      return IModuleInventory.getBaseModuleDescriptionId(denotation, module);
   }

   @Override
   public Option<?>[] customOptions() {
      return new Option[0];
   }

   public AbstractContainerMenu createMenu(int windowId, Inventory inv, Player player) {
      return new BlockPocketManagerMenu(windowId, this.level, this.worldPosition, inv);
   }

   public Component getDisplayName() {
      return super.getDisplayName();
   }

   public boolean isModifyingBlocks() {
      return this.shouldPlaceBlocks || this.shouldDestroyBlocks;
   }

   public static boolean isItemValid(ItemStack stack) {
      if (!(stack.getItem() instanceof BlockItem blockItem)) {
         return false;
      } else {
         Block block = blockItem.getBlock();
         return block == SCContent.BLOCK_POCKET_WALL.get()
            || block == SCContent.REINFORCED_CHISELED_CRYSTAL_QUARTZ.get()
            || block == SCContent.REINFORCED_CRYSTAL_QUARTZ_PILLAR.get();
      }
   }

   public void setColor(int color) {
      this.color = Mth.clamp(color | 0xFF000000, -16777216, -1);
   }

   public int getColor() {
      return this.color;
   }

   public void setSize(int size) {
      this.size = size;
   }

   public int getSize() {
      return this.size;
   }

   public void setAutoBuildOffset(int autoBuildOffset) {
      this.autoBuildOffset = autoBuildOffset;
   }

   public int getAutoBuildOffset() {
      return this.autoBuildOffset;
   }

   public void setShowOutline(boolean showOutline) {
      this.showOutline = showOutline;
   }

   public boolean showsOutline() {
      return this.showOutline;
   }

   public void setEnabled(boolean enabled) {
      this.enabled = enabled;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public static class ValidityCheckInsertOnlyItemStackHandler extends InsertOnlyItemStackHandler {
      public ValidityCheckInsertOnlyItemStackHandler(NonNullList<ItemStack> stacks) {
         super(stacks);
      }

      public boolean isItemValid(int slot, ItemStack stack) {
         return BlockPocketManagerBlockEntity.isItemValid(stack);
      }
   }

   public static class ValidityCheckItemStackHandler extends ItemStackHandler {
      public ValidityCheckItemStackHandler(NonNullList<ItemStack> stacks) {
         super(stacks);
      }

      public boolean isItemValid(int slot, ItemStack stack) {
         return BlockPocketManagerBlockEntity.isItemValid(stack);
      }
   }
}
