package fi.dy.masa.litematica.schematic.conversion;

import fi.dy.masa.litematica.mixin.block.IMixinFenceGateBlock;
import fi.dy.masa.litematica.mixin.block.IMixinRedstoneWireBlock;
import fi.dy.masa.litematica.mixin.block.IMixinStairsBlock;
import fi.dy.masa.litematica.mixin.block.IMixinVineBlock;
import fi.dy.masa.malilib.util.PositionUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.AbstractBannerBlock;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChorusPlantBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.RepeaterBlock;
import net.minecraft.world.level.block.SnowyDirtBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TripWireBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.WallSkullBlock;
import net.minecraft.world.level.block.SkullBlock.Type;
import net.minecraft.world.level.block.SkullBlock.Types;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.RedstoneSide;

public class SchematicConversionFixers {
   private static final BooleanProperty[] HORIZONTAL_CONNECTING_BLOCK_PROPS = new BooleanProperty[]{
      null, null, CrossCollisionBlock.NORTH, CrossCollisionBlock.SOUTH, CrossCollisionBlock.WEST, CrossCollisionBlock.EAST
   };
   private static final BlockState REDSTONE_WIRE_DOT_OLD = Blocks.REDSTONE_WIRE.defaultBlockState();
   private static final BlockState REDSTONE_WIRE_DOT = (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)Blocks.REDSTONE_WIRE
                  .defaultBlockState()
                  .setValue(RedStoneWireBlock.POWER, 0))
               .setValue(RedStoneWireBlock.NORTH, RedstoneSide.NONE))
            .setValue(RedStoneWireBlock.EAST, RedstoneSide.NONE))
         .setValue(RedStoneWireBlock.SOUTH, RedstoneSide.NONE))
      .setValue(RedStoneWireBlock.WEST, RedstoneSide.NONE);
   private static final BlockState REDSTONE_WIRE_CROSS = (BlockState)((BlockState)((BlockState)((BlockState)Blocks.REDSTONE_WIRE
               .defaultBlockState()
               .setValue(RedStoneWireBlock.NORTH, RedstoneSide.SIDE))
            .setValue(RedStoneWireBlock.EAST, RedstoneSide.SIDE))
         .setValue(RedStoneWireBlock.SOUTH, RedstoneSide.SIDE))
      .setValue(RedStoneWireBlock.WEST, RedstoneSide.SIDE);
   public static final SchematicConversionFixers.IStateFixer FIXER_BANNER = (reader, state, pos) -> {
      CompoundTag tag = reader.getBlockEntityData(pos);
      if (tag != null && tag.contains("Base", 3)) {
         DyeColor colorOrig = ((AbstractBannerBlock)state.getBlock()).getColor();
         DyeColor colorFromData = DyeColor.byId(15 - tag.getInt("Base"));
         if (colorOrig != colorFromData) {
            Integer rotation = (Integer)state.getValue(BannerBlock.ROTATION);
            switch (colorFromData) {
               case WHITE:
                  state = Blocks.WHITE_BANNER.defaultBlockState();
                  break;
               case ORANGE:
                  state = Blocks.ORANGE_BANNER.defaultBlockState();
                  break;
               case MAGENTA:
                  state = Blocks.MAGENTA_BANNER.defaultBlockState();
                  break;
               case LIGHT_BLUE:
                  state = Blocks.LIGHT_BLUE_BANNER.defaultBlockState();
                  break;
               case YELLOW:
                  state = Blocks.YELLOW_BANNER.defaultBlockState();
                  break;
               case LIME:
                  state = Blocks.LIME_BANNER.defaultBlockState();
                  break;
               case PINK:
                  state = Blocks.PINK_BANNER.defaultBlockState();
                  break;
               case GRAY:
                  state = Blocks.GRAY_BANNER.defaultBlockState();
                  break;
               case LIGHT_GRAY:
                  state = Blocks.LIGHT_GRAY_BANNER.defaultBlockState();
                  break;
               case CYAN:
                  state = Blocks.CYAN_BANNER.defaultBlockState();
                  break;
               case PURPLE:
                  state = Blocks.PURPLE_BANNER.defaultBlockState();
                  break;
               case BLUE:
                  state = Blocks.BLUE_BANNER.defaultBlockState();
                  break;
               case BROWN:
                  state = Blocks.BROWN_BANNER.defaultBlockState();
                  break;
               case GREEN:
                  state = Blocks.GREEN_BANNER.defaultBlockState();
                  break;
               case RED:
                  state = Blocks.RED_BANNER.defaultBlockState();
                  break;
               case BLACK:
                  state = Blocks.BLACK_BANNER.defaultBlockState();
            }

            state = (BlockState)state.setValue(BannerBlock.ROTATION, rotation);
         }
      }

      return state;
   };
   public static final SchematicConversionFixers.IStateFixer FIXER_BANNER_WALL = (reader, state, pos) -> {
      CompoundTag tag = reader.getBlockEntityData(pos);
      if (tag != null && tag.contains("Base", 3)) {
         DyeColor colorOrig = ((AbstractBannerBlock)state.getBlock()).getColor();
         DyeColor colorFromData = DyeColor.byId(15 - tag.getInt("Base"));
         if (colorOrig != colorFromData) {
            Direction facing = (Direction)state.getValue(WallBannerBlock.FACING);
            switch (colorFromData) {
               case WHITE:
                  state = Blocks.WHITE_WALL_BANNER.defaultBlockState();
                  break;
               case ORANGE:
                  state = Blocks.ORANGE_WALL_BANNER.defaultBlockState();
                  break;
               case MAGENTA:
                  state = Blocks.MAGENTA_WALL_BANNER.defaultBlockState();
                  break;
               case LIGHT_BLUE:
                  state = Blocks.LIGHT_BLUE_WALL_BANNER.defaultBlockState();
                  break;
               case YELLOW:
                  state = Blocks.YELLOW_WALL_BANNER.defaultBlockState();
                  break;
               case LIME:
                  state = Blocks.LIME_WALL_BANNER.defaultBlockState();
                  break;
               case PINK:
                  state = Blocks.PINK_WALL_BANNER.defaultBlockState();
                  break;
               case GRAY:
                  state = Blocks.GRAY_WALL_BANNER.defaultBlockState();
                  break;
               case LIGHT_GRAY:
                  state = Blocks.LIGHT_GRAY_WALL_BANNER.defaultBlockState();
                  break;
               case CYAN:
                  state = Blocks.CYAN_WALL_BANNER.defaultBlockState();
                  break;
               case PURPLE:
                  state = Blocks.PURPLE_WALL_BANNER.defaultBlockState();
                  break;
               case BLUE:
                  state = Blocks.BLUE_WALL_BANNER.defaultBlockState();
                  break;
               case BROWN:
                  state = Blocks.BROWN_WALL_BANNER.defaultBlockState();
                  break;
               case GREEN:
                  state = Blocks.GREEN_WALL_BANNER.defaultBlockState();
                  break;
               case RED:
                  state = Blocks.RED_WALL_BANNER.defaultBlockState();
                  break;
               case BLACK:
                  state = Blocks.BLACK_WALL_BANNER.defaultBlockState();
            }

            state = (BlockState)state.setValue(WallBannerBlock.FACING, facing);
         }
      }

      return state;
   };
   public static final SchematicConversionFixers.IStateFixer FIXER_BED = (reader, state, pos) -> {
      CompoundTag tag = reader.getBlockEntityData(pos);
      if (tag != null && tag.contains("color", 3)) {
         int colorId = tag.getInt("color");
         Direction facing = (Direction)state.getValue(BedBlock.FACING);
         BedPart part = (BedPart)state.getValue(BedBlock.PART);
         Boolean occupied = (Boolean)state.getValue(BedBlock.OCCUPIED);
         switch (colorId) {
            case 0:
               state = Blocks.WHITE_BED.defaultBlockState();
               break;
            case 1:
               state = Blocks.ORANGE_BED.defaultBlockState();
               break;
            case 2:
               state = Blocks.MAGENTA_BED.defaultBlockState();
               break;
            case 3:
               state = Blocks.LIGHT_BLUE_BED.defaultBlockState();
               break;
            case 4:
               state = Blocks.YELLOW_BED.defaultBlockState();
               break;
            case 5:
               state = Blocks.LIME_BED.defaultBlockState();
               break;
            case 6:
               state = Blocks.PINK_BED.defaultBlockState();
               break;
            case 7:
               state = Blocks.GRAY_BED.defaultBlockState();
               break;
            case 8:
               state = Blocks.LIGHT_GRAY_BED.defaultBlockState();
               break;
            case 9:
               state = Blocks.CYAN_BED.defaultBlockState();
               break;
            case 10:
               state = Blocks.PURPLE_BED.defaultBlockState();
               break;
            case 11:
               state = Blocks.BLUE_BED.defaultBlockState();
               break;
            case 12:
               state = Blocks.BROWN_BED.defaultBlockState();
               break;
            case 13:
               state = Blocks.GREEN_BED.defaultBlockState();
               break;
            case 14:
               state = Blocks.RED_BED.defaultBlockState();
               break;
            case 15:
               state = Blocks.BLACK_BED.defaultBlockState();
               break;
            default:
               return state;
         }

         state = (BlockState)((BlockState)((BlockState)state.setValue(BedBlock.FACING, facing)).setValue(BedBlock.PART, part))
            .setValue(BedBlock.OCCUPIED, occupied);
      }

      return state;
   };
   public static final SchematicConversionFixers.IStateFixer FIXER_CHRORUS_PLANT = (reader, state, pos) -> ChorusPlantBlock.getStateWithConnections(
      reader, pos, state
   );
   public static final SchematicConversionFixers.IStateFixer FIXER_DIRT_SNOWY = (reader, state, pos) -> {
      Block block = reader.getBlockState(pos.above()).getBlock();
      return (BlockState)state.setValue(SnowyDirtBlock.SNOWY, block == Blocks.SNOW_BLOCK || block == Blocks.SNOW);
   };
   public static final SchematicConversionFixers.IStateFixer FIXER_DOOR = (reader, state, pos) -> {
      if (state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER) {
         BlockState stateLower = reader.getBlockState(pos.below());
         if (stateLower.getBlock() == state.getBlock()) {
            state = (BlockState)state.setValue(DoorBlock.FACING, (Direction)stateLower.getValue(DoorBlock.FACING));
            state = (BlockState)state.setValue(DoorBlock.OPEN, (Boolean)stateLower.getValue(DoorBlock.OPEN));
         }
      } else {
         BlockState stateUpper = reader.getBlockState(pos.above());
         if (stateUpper.getBlock() == state.getBlock()) {
            state = (BlockState)state.setValue(DoorBlock.HINGE, (DoorHingeSide)stateUpper.getValue(DoorBlock.HINGE));
            state = (BlockState)state.setValue(DoorBlock.POWERED, (Boolean)stateUpper.getValue(DoorBlock.POWERED));
         }
      }

      return state;
   };
   public static final SchematicConversionFixers.IStateFixer FIXER_DOUBLE_PLANT = (reader, state, pos) -> {
      if (state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER) {
         BlockState stateLower = reader.getBlockState(pos.below());
         if (stateLower.getBlock() instanceof DoublePlantBlock) {
            state = (BlockState)stateLower.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER);
         }
      }

      return state;
   };
   public static final SchematicConversionFixers.IStateFixer FIXER_FENCE = (reader, state, pos) -> {
      FenceBlock fence = (FenceBlock)state.getBlock();

      for (Direction side : PositionUtils.HORIZONTAL_DIRECTIONS) {
         BlockPos posAdj = pos.relative(side);
         BlockState stateAdj = reader.getBlockState(posAdj);
         Direction sideOpposite = side.getOpposite();
         boolean flag = stateAdj.isFaceSturdy(reader, posAdj, sideOpposite);
         state = (BlockState)state.setValue(HORIZONTAL_CONNECTING_BLOCK_PROPS[side.get3DDataValue()], fence.connectsTo(stateAdj, flag, sideOpposite));
      }

      return state;
   };
   public static final SchematicConversionFixers.IStateFixer FIXER_FENCE_GATE = (reader, state, pos) -> {
      FenceGateBlock gate = (FenceGateBlock)state.getBlock();
      Direction facing = (Direction)state.getValue(FenceGateBlock.FACING);
      boolean inWall = false;
      if (facing.getAxis() == Axis.X) {
         inWall = ((IMixinFenceGateBlock)gate).litematica_invokeIsWall(reader.getBlockState(pos.relative(Direction.NORTH)))
            || ((IMixinFenceGateBlock)gate).litematica_invokeIsWall(reader.getBlockState(pos.relative(Direction.SOUTH)));
      } else {
         inWall = ((IMixinFenceGateBlock)gate).litematica_invokeIsWall(reader.getBlockState(pos.relative(Direction.WEST)))
            || ((IMixinFenceGateBlock)gate).litematica_invokeIsWall(reader.getBlockState(pos.relative(Direction.EAST)));
      }

      return (BlockState)state.setValue(FenceGateBlock.IN_WALL, inWall);
   };
   public static final SchematicConversionFixers.IStateFixer FIXER_FIRE = (reader, state, pos) -> BaseFireBlock.getState(reader, pos);
   public static final SchematicConversionFixers.IStateFixer FIXER_FLOWER_POT = (reader, state, pos) -> {
      CompoundTag tag = reader.getBlockEntityData(pos);
      if (tag != null && tag.contains("Item", 8)) {
         String itemName = tag.getString("Item");
         if (itemName.length() > 0 && tag.contains("Data")) {
            int meta = tag.getInt("Data");
            switch (itemName) {
               case "minecraft:sapling":
                  if (meta == 0) {
                     return Blocks.POTTED_OAK_SAPLING.defaultBlockState();
                  }

                  if (meta == 1) {
                     return Blocks.POTTED_SPRUCE_SAPLING.defaultBlockState();
                  }

                  if (meta == 2) {
                     return Blocks.POTTED_BIRCH_SAPLING.defaultBlockState();
                  }

                  if (meta == 3) {
                     return Blocks.POTTED_JUNGLE_SAPLING.defaultBlockState();
                  }

                  if (meta == 4) {
                     return Blocks.POTTED_ACACIA_SAPLING.defaultBlockState();
                  }

                  if (meta == 5) {
                     return Blocks.POTTED_DARK_OAK_SAPLING.defaultBlockState();
                  }
                  break;
               case "minecraft:tallgrass":
                  if (meta == 0) {
                     return Blocks.POTTED_DEAD_BUSH.defaultBlockState();
                  }

                  if (meta == 2) {
                     return Blocks.POTTED_FERN.defaultBlockState();
                  }
                  break;
               case "minecraft:red_flower":
                  if (meta == 0) {
                     return Blocks.POTTED_POPPY.defaultBlockState();
                  }

                  if (meta == 1) {
                     return Blocks.POTTED_BLUE_ORCHID.defaultBlockState();
                  }

                  if (meta == 2) {
                     return Blocks.POTTED_ALLIUM.defaultBlockState();
                  }

                  if (meta == 3) {
                     return Blocks.POTTED_AZURE_BLUET.defaultBlockState();
                  }

                  if (meta == 4) {
                     return Blocks.POTTED_RED_TULIP.defaultBlockState();
                  }

                  if (meta == 5) {
                     return Blocks.POTTED_ORANGE_TULIP.defaultBlockState();
                  }

                  if (meta == 6) {
                     return Blocks.POTTED_WHITE_TULIP.defaultBlockState();
                  }

                  if (meta == 7) {
                     return Blocks.POTTED_PINK_TULIP.defaultBlockState();
                  }

                  if (meta == 8) {
                     return Blocks.POTTED_OXEYE_DAISY.defaultBlockState();
                  }
                  break;
               case "minecraft:yellow_flower":
                  return Blocks.POTTED_DANDELION.defaultBlockState();
               case "minecraft:brown_mushroom":
                  return Blocks.POTTED_BROWN_MUSHROOM.defaultBlockState();
               case "minecraft:red_mushroom":
                  return Blocks.POTTED_RED_MUSHROOM.defaultBlockState();
               case "minecraft:deadbush":
                  return Blocks.POTTED_DEAD_BUSH.defaultBlockState();
               case "minecraft:cactus":
                  return Blocks.POTTED_CACTUS.defaultBlockState();
               default:
                  return state;
            }
         }
      }

      return state;
   };
   public static final SchematicConversionFixers.IStateFixer FIXER_NOTE_BLOCK = (reader, state, pos) -> {
      CompoundTag tag = reader.getBlockEntityData(pos);
      if (tag != null) {
         state = (BlockState)((BlockState)((BlockState)state.setValue(NoteBlock.POWERED, tag.getBoolean("powered")))
               .setValue(NoteBlock.NOTE, Mth.clamp(tag.getByte("note"), 0, 24)))
            .setValue(NoteBlock.INSTRUMENT, reader.getBlockState(pos.below()).instrument());
      }

      return state;
   };
   public static final SchematicConversionFixers.IStateFixer FIXER_PANE = (reader, state, pos) -> {
      IronBarsBlock pane = (IronBarsBlock)state.getBlock();

      for (Direction side : PositionUtils.HORIZONTAL_DIRECTIONS) {
         BlockPos posAdj = pos.relative(side);
         BlockState stateAdj = reader.getBlockState(posAdj);
         Direction sideOpposite = side.getOpposite();
         boolean flag = stateAdj.isFaceSturdy(reader, posAdj, sideOpposite);
         state = (BlockState)state.setValue(HORIZONTAL_CONNECTING_BLOCK_PROPS[side.get3DDataValue()], pane.attachsTo(stateAdj, flag));
      }

      return state;
   };
   public static final SchematicConversionFixers.IStateFixer FIXER_REDSTONE_REPEATER = (reader, state, pos) -> (BlockState)state.setValue(
      RepeaterBlock.LOCKED, getIsRepeaterPoweredOnSide(reader, pos, state)
   );
   public static final SchematicConversionFixers.IStateFixer FIXER_REDSTONE_WIRE = (reader, state, pos) -> {
      RedStoneWireBlock wire = (RedStoneWireBlock)state.getBlock();
      BlockState stateAdj = ((IMixinRedstoneWireBlock)wire).litematica_getPlacementState(reader, state, pos);
      if (!stateAdj.equals(state)) {
         stateAdj = state;
      }

      if (!stateAdj.equals(REDSTONE_WIRE_DOT) && stateAdj.setValue(RedStoneWireBlock.POWER, 0) == REDSTONE_WIRE_DOT_OLD) {
         stateAdj = (BlockState)REDSTONE_WIRE_CROSS.setValue(RedStoneWireBlock.POWER, (Integer)stateAdj.getValue(RedStoneWireBlock.POWER));
      }

      return stateAdj;
   };
   public static final SchematicConversionFixers.IStateFixer FIXER_SIGN = (reader, state, pos) -> {
      CompoundTag tag = reader.getBlockEntityData(pos);
      if (tag != null && tag.contains("Text1", 8)) {
         ListTag textList = new ListTag();
         textList.add(tag.get("Text1"));
         textList.add(tag.get("Text2"));
         textList.add(tag.get("Text3"));
         textList.add(tag.get("Text4"));
         CompoundTag frontTextTag = new CompoundTag();
         frontTextTag.put("messages", textList);
         frontTextTag.putString("color", tag.getString("Color"));
         frontTextTag.putByte("has_glowing_text", tag.getByte("GlowingText"));
         tag.put("front_text", frontTextTag);
         tag.remove("Color");
         tag.remove("GlowingText");
         tag.remove("Text1");
         tag.remove("Text2");
         tag.remove("Text3");
         tag.remove("Text4");
      }

      return state;
   };
   public static final SchematicConversionFixers.IStateFixer FIXER_SKULL = (reader, state, pos) -> {
      CompoundTag tag = reader.getBlockEntityData(pos);
      if (tag != null && tag.contains("SkullType")) {
         int id = Mth.clamp(tag.getByte("SkullType"), 0, 5);
         if (id == 2) {
            id = 3;
         } else if (id == 3) {
            id = 2;
         }

         Type typeOrig = ((AbstractSkullBlock)state.getBlock()).getType();
         Type typeFromData = Types.values()[id];
         if (typeOrig != typeFromData) {
            if (typeFromData == Types.SKELETON) {
               state = Blocks.SKELETON_SKULL.defaultBlockState();
            } else if (typeFromData == Types.WITHER_SKELETON) {
               state = Blocks.WITHER_SKELETON_SKULL.defaultBlockState();
            } else if (typeFromData == Types.PLAYER) {
               state = Blocks.PLAYER_HEAD.defaultBlockState();
            } else if (typeFromData == Types.ZOMBIE) {
               state = Blocks.ZOMBIE_HEAD.defaultBlockState();
            } else if (typeFromData == Types.CREEPER) {
               state = Blocks.CREEPER_HEAD.defaultBlockState();
            } else if (typeFromData == Types.DRAGON) {
               state = Blocks.DRAGON_HEAD.defaultBlockState();
            }
         }

         state = (BlockState)state.setValue(BannerBlock.ROTATION, Mth.clamp(tag.getByte("Rot"), 0, 15));
      }

      return state;
   };
   public static final SchematicConversionFixers.IStateFixer FIXER_SKULL_WALL = (reader, state, pos) -> {
      CompoundTag tag = reader.getBlockEntityData(pos);
      if (tag != null && tag.contains("SkullType", 1)) {
         int id = Mth.clamp(tag.getByte("SkullType"), 0, 5);
         if (id == 2) {
            id = 3;
         } else if (id == 3) {
            id = 2;
         }

         Type typeOrig = ((AbstractSkullBlock)state.getBlock()).getType();
         Type typeFromData = Types.values()[id];
         if (typeOrig != typeFromData) {
            Direction facing = (Direction)state.getValue(WallSkullBlock.FACING);
            if (typeFromData == Types.SKELETON) {
               state = Blocks.SKELETON_WALL_SKULL.defaultBlockState();
            } else if (typeFromData == Types.WITHER_SKELETON) {
               state = Blocks.WITHER_SKELETON_WALL_SKULL.defaultBlockState();
            } else if (typeFromData == Types.PLAYER) {
               state = Blocks.PLAYER_WALL_HEAD.defaultBlockState();
            } else if (typeFromData == Types.ZOMBIE) {
               state = Blocks.ZOMBIE_WALL_HEAD.defaultBlockState();
            } else if (typeFromData == Types.CREEPER) {
               state = Blocks.CREEPER_WALL_HEAD.defaultBlockState();
            } else if (typeFromData == Types.DRAGON) {
               state = Blocks.DRAGON_WALL_HEAD.defaultBlockState();
            }

            state = (BlockState)state.setValue(WallSkullBlock.FACING, facing);
         }
      }

      return state;
   };
   public static final SchematicConversionFixers.IStateFixer FIXER_STAIRS = (reader, state, pos) -> (BlockState)state.setValue(
      StairBlock.SHAPE, IMixinStairsBlock.litematica_invokeGetStairShape(state, reader, pos)
   );
   public static final SchematicConversionFixers.IStateFixer FIXER_STEM = (reader, state, pos) -> state;
   public static final SchematicConversionFixers.IStateFixer FIXER_TRIPWIRE = (reader, state, pos) -> {
      TripWireBlock wire = (TripWireBlock)state.getBlock();
      return (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(
                  TripWireBlock.NORTH, wire.shouldConnectTo(reader.getBlockState(pos.north()), Direction.NORTH)
               ))
               .setValue(TripWireBlock.SOUTH, wire.shouldConnectTo(reader.getBlockState(pos.south()), Direction.SOUTH)))
            .setValue(TripWireBlock.WEST, wire.shouldConnectTo(reader.getBlockState(pos.west()), Direction.WEST)))
         .setValue(TripWireBlock.EAST, wire.shouldConnectTo(reader.getBlockState(pos.east()), Direction.EAST));
   };
   public static final SchematicConversionFixers.IStateFixer FIXER_VINE = (reader, state, pos) -> {
      VineBlock vine = (VineBlock)state.getBlock();
      return (BlockState)state.setValue(VineBlock.UP, ((IMixinVineBlock)vine).litematica_invokeShouldConnectUp(reader, pos.above(), Direction.UP));
   };

   private static boolean getIsRepeaterPoweredOnSide(BlockGetter reader, BlockPos pos, BlockState stateRepeater) {
      Direction facing = (Direction)stateRepeater.getValue(RepeaterBlock.FACING);
      Direction sideLeft = facing.getCounterClockWise();
      Direction sideRight = facing.getClockWise();
      return getRepeaterPowerOnSide(reader, pos.relative(sideLeft), sideLeft) > 0 || getRepeaterPowerOnSide(reader, pos.relative(sideRight), sideRight) > 0;
   }

   private static int getRepeaterPowerOnSide(BlockGetter reader, BlockPos pos, Direction side) {
      BlockState state = reader.getBlockState(pos);
      Block block = state.getBlock();
      if (DiodeBlock.isDiode(state)) {
         if (block == Blocks.REDSTONE_BLOCK) {
            return 15;
         } else {
            return block == Blocks.REDSTONE_WIRE ? (Integer)state.getValue(RedStoneWireBlock.POWER) : state.getDirectSignal(reader, pos, side);
         }
      } else {
         return 0;
      }
   }

   public interface IStateFixer {
      BlockState fixState(IBlockReaderWithData var1, BlockState var2, BlockPos var3);
   }
}
