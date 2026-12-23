package net.mehvahdjukaar.supplementaries.common.worldgen;

import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.blocks.AbstractRopeBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.PulleyBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.RopeBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.TurnTableBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.PulleyBlockTile;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModWorldgen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.structures.MineshaftPieces;
import net.minecraft.world.level.levelgen.structure.structures.MineshaftPieces.MineShaftPiece;
import net.minecraft.world.level.levelgen.structure.structures.MineshaftStructure.Type;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import org.jetbrains.annotations.Nullable;

public class MineshaftElevatorPiece extends MineShaftPiece {
   private final Direction direction;
   private final byte floor;
   private final boolean hasChain;

   public MineshaftElevatorPiece(StructurePieceSerializationContext context, CompoundTag compoundTag) {
      super(ModWorldgen.MINESHAFT_ELEVATOR_PIECE.get(), compoundTag);
      this.direction = Direction.from2DDataValue(compoundTag.getInt("D"));
      this.floor = compoundTag.getByte("F");
      this.hasChain = compoundTag.getBoolean("C");
      this.setOrientation(this.direction);
   }

   public MineshaftElevatorPiece(int depth, BoundingBox boundingBox, @Nullable Direction direction, byte floor, boolean hasChain, Type type) {
      super(ModWorldgen.MINESHAFT_ELEVATOR_PIECE.get(), depth, type, boundingBox);
      this.direction = direction;
      this.floor = floor;
      this.hasChain = hasChain;
      this.setOrientation(direction);
   }

   @Nullable
   public static MineShaftPiece getElevator(
      StructurePieceAccessor pieces, RandomSource random, int x, int y, int z, Direction direction, int genDepth, Type type
   ) {
      if (y > 48) {
         return null;
      }

      if (random.nextFloat() < CommonConfigs.Redstone.MINESHAFT_ELEVATOR.get()
         && CommonConfigs.Redstone.PULLEY_ENABLED.get()
         && CommonConfigs.Redstone.TURN_TABLE_ENABLED.get()) {
         byte height = 12;
         int floor = random.nextInt(3);
         if (random.nextBoolean() && floor != 2) {
            floor++;
         }

         int yOffset = floor * 4;

         BoundingBox boundingBox = switch (direction) {
            case SOUTH -> new BoundingBox(-1, -yOffset, 0, 3, height - yOffset, 4);
            case WEST -> new BoundingBox(-4, -yOffset, -1, 0, height - yOffset, 3);
            case EAST -> new BoundingBox(0, -yOffset, -1, 4, height - yOffset, 3);
            default -> new BoundingBox(-1, -yOffset, -4, 3, height - yOffset, 0);
         };
         boundingBox.move(x, y, z);
         if (pieces.findCollisionPiece(boundingBox) == null) {
            boolean hasChain = random.nextInt(5) == 0;
            return new MineshaftElevatorPiece(genDepth, boundingBox, direction, (byte)floor, hasChain, type);
         }
      }

      return null;
   }

   private static void fillColumnBetween(WorldGenLevel level, BlockState state, MutableBlockPos pos, int minY, int maxY) {
      for (int i = minY; i < maxY; i++) {
         level.setBlock(pos.setY(i), state, 2);
      }
   }

   public static int getRopeCutout() {
      return 22;
   }

   @Nullable
   public static BlockState getMineshaftRope() {
      Block rope = CommonConfigs.getSelectedRope();
      if (rope == null) {
         return null;
      }

      BlockState ropeState = rope.defaultBlockState();
      if (rope instanceof AbstractRopeBlock) {
         ropeState = (BlockState)((BlockState)ropeState.setValue(RopeBlock.UP, true)).setValue(RopeBlock.DOWN, true);
      }

      return ropeState;
   }

   protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
      super.addAdditionalSaveData(context, tag);
      tag.putInt("D", this.direction.get2DDataValue());
      tag.putByte("F", this.floor);
      tag.putBoolean("C", this.hasChain);
   }

   public void addChildren(StructurePiece piece, StructurePieceAccessor pieces, RandomSource random) {
      int genDepth1 = this.getGenDepth();

      for (int i = 0; i < 3; i++) {
         int y = this.boundingBox.minY() + i * 4;
         int c = 2 + Mth.abs(i - this.floor);
         if (random.nextInt(c) != 0 && (i != this.floor || this.direction != Direction.SOUTH)) {
            MineshaftPieces.generateAndAddPiece(piece, pieces, random, this.boundingBox.minX() + 1, y, this.boundingBox.minZ() - 1, Direction.NORTH, genDepth1);
         }

         if (random.nextInt(c) != 0 && (i != this.floor || this.direction != Direction.EAST)) {
            MineshaftPieces.generateAndAddPiece(piece, pieces, random, this.boundingBox.minX() - 1, y, this.boundingBox.minZ() + 1, Direction.WEST, genDepth1);
         }

         if (random.nextInt(c) != 0 && (i != this.floor || this.direction != Direction.WEST)) {
            MineshaftPieces.generateAndAddPiece(piece, pieces, random, this.boundingBox.maxX() + 1, y, this.boundingBox.minZ() + 1, Direction.EAST, genDepth1);
         }

         if (random.nextInt(c) != 0 && (i != this.floor || this.direction != Direction.NORTH)) {
            MineshaftPieces.generateAndAddPiece(piece, pieces, random, this.boundingBox.minX() + 1, y, this.boundingBox.maxZ() + 1, Direction.SOUTH, genDepth1);
         }
      }
   }

   public void postProcess(
      WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator, RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos
   ) {
      if (!this.isInInvalidLocation(level, box)) {
         BlockState plank = this.type.getPlanksState();
         int minY = this.boundingBox.minY();
         int minZ = this.boundingBox.minZ();
         int maxZ = this.boundingBox.maxZ();
         int minX = this.boundingBox.minX();
         int maxX = this.boundingBox.maxX();

         for (int f = 0; f < 3; f++) {
            int yInc = f * 4;
            this.generateBox(level, box, minX + 1, minY + yInc, minZ, maxX - 1, minY + 3 - 1 + yInc, maxZ, CAVE_AIR, CAVE_AIR, false);
            this.generateBox(level, box, minX, minY + yInc, minZ + 1, maxX, minY + 3 - 1 + yInc, maxZ - 1, CAVE_AIR, CAVE_AIR, false);
            this.generateBox(level, box, minX + 1, minY + 4 + yInc - 1, minZ + 1, maxX - 1, minY + 4 + yInc - 1, maxZ - 1, CAVE_AIR, CAVE_AIR, false);
            this.maybePlaceCobWeb(level, box, random, 0.06F, minX, minY + yInc + 2, minZ + 1);
            this.maybePlaceCobWeb(level, box, random, 0.06F, minX, minY + yInc + 2, maxZ - 1);
            this.maybePlaceCobWeb(level, box, random, 0.06F, maxX, minY + yInc + 2, minZ + 1);
            this.maybePlaceCobWeb(level, box, random, 0.06F, maxX, minY + yInc + 2, maxZ - 1);
            this.maybePlaceCobWeb(level, box, random, 0.06F, minX + 1, minY + yInc + 2, minZ);
            this.maybePlaceCobWeb(level, box, random, 0.06F, maxX - 1, minY + yInc + 2, minZ);
            this.maybePlaceCobWeb(level, box, random, 0.06F, minX + 1, minY + yInc + 2, maxZ);
            this.maybePlaceCobWeb(level, box, random, 0.06F, maxX - 1, minY + yInc + 2, maxZ);
         }

         this.generateBox(level, box, minX + 1, minY + 4 + 8, minZ + 1, maxX - 1, minY + 4 + 8, maxZ - 1, CAVE_AIR, CAVE_AIR, false);
         int maxY = this.boundingBox.maxY() - 1;
         int i = minY - 1;
         BlockState wood = this.type.getWoodState();
         boolean b1 = this.fillPillarDownOrChainUp(level, wood, minX, minZ, box);
         boolean b2 = this.fillPillarDownOrChainUp(level, wood, minX, maxZ, box);
         boolean b3 = this.fillPillarDownOrChainUp(level, wood, maxX, minZ, box);
         boolean b4 = this.fillPillarDownOrChainUp(level, wood, maxX, maxZ, box);
         if (!b1 && !b2 && !b3 && !b4) {
            wood = plank;
         }

         this.placeSidePillar(level, box, minX, minY, minZ, maxY - 1, wood);
         this.placeSidePillar(level, box, minX, minY, maxZ, maxY - 1, wood);
         this.placeSidePillar(level, box, maxX, minY, minZ, maxY - 1, wood);
         this.placeSidePillar(level, box, maxX, minY, maxZ, maxY - 1, wood);

         for (int j = minX; j <= maxX; j++) {
            for (int k = minZ; k <= maxZ; k++) {
               this.setPlanksBlock(level, box, plank, j, i, k);
               if (j == minX || j == maxX || k == minZ || k == maxZ) {
                  this.setPlanksBlock(level, box, plank, j, i + 4, k);
                  this.setPlanksBlock(level, box, plank, j, i + 8, k);
                  this.placeBlock(level, plank, j, i + 12, k, box);
               }
            }
         }

         this.addPulley(level, random, box, minZ, minX, maxY);
      }
   }

   private void maybePlaceCobWeb(WorldGenLevel level, BoundingBox box, RandomSource random, float chance, int x, int y, int z) {
      if (this.isInterior(level, x, y, z, box) && random.nextFloat() < chance && this.hasSturdyNeighbours(level, box, x, y, z, 2)) {
         this.placeBlock(level, Blocks.COBWEB.defaultBlockState(), x, y, z, box);
      }
   }

   private void placeSidePillar(WorldGenLevel level, BoundingBox box, int x, int y, int z, int maxY, BlockState state) {
      if (this.isInterior(level, x, y, z, box)) {
         this.generateBox(level, box, x, y, z, x, maxY, z, state, CAVE_AIR, false);
      }
   }

   protected boolean fillPillarDownOrChainUp(WorldGenLevel level, BlockState state, int x, int z, BoundingBox box) {
      int minY = this.boundingBox.minY();
      int maxY = this.boundingBox.maxY() - 1;
      if (!this.isInterior(level, x, minY, z, box)) {
         return false;
      }

      MutableBlockPos mutableBlockPos = this.getWorldPos(x, minY, z);
      int j = 1;
      boolean canKeepGoingDown = this.isReplaceableByStructures(level.getBlockState(new BlockPos(x, minY, z)));
      boolean canKeepGoingUp = this.isReplaceableByStructures(level.getBlockState(new BlockPos(x, maxY, z)));
      if (!canKeepGoingDown) {
         return canKeepGoingUp;
      }

      for (; canKeepGoingDown || canKeepGoingUp; j++) {
         if (canKeepGoingDown) {
            mutableBlockPos.setY(minY - j);
            BlockState blockState = level.getBlockState(mutableBlockPos);
            boolean canBeReplaced = this.isReplaceableByStructures(blockState) && !blockState.is(Blocks.LAVA);
            if (!canBeReplaced && blockState.isFaceSturdy(level, mutableBlockPos, Direction.UP)) {
               fillColumnBetween(level, state, mutableBlockPos, minY - j + 1, minY);
               return true;
            }

            canKeepGoingDown = j <= 20 && canBeReplaced && mutableBlockPos.getY() > level.getMinBuildHeight() + 1;
         }

         if (canKeepGoingUp) {
            mutableBlockPos.setY(maxY + j);
            BlockState blockState = level.getBlockState(mutableBlockPos);
            boolean canBeReplaced = this.isReplaceableByStructures(blockState);
            if (!canBeReplaced && this.canHangChainBelow(level, mutableBlockPos, blockState)) {
               level.setBlock(mutableBlockPos.setY(maxY + 1), this.type.getFenceState(), 2);
               BlockState chain;
               if (maxY + 2 > getRopeCutout() && CommonConfigs.Functional.ROPE_ENABLED.get()) {
                  chain = (BlockState)((BlockState)ModRegistry.ROPE.get().defaultBlockState().setValue(RopeBlock.UP, true)).setValue(RopeBlock.DOWN, true);
               } else {
                  chain = Blocks.CHAIN.defaultBlockState();
               }

               fillColumnBetween(level, chain, mutableBlockPos, maxY + 2, maxY + j);
               return false;
            }

            canKeepGoingUp = j <= 50 && canBeReplaced && mutableBlockPos.getY() < level.getMaxBuildHeight() - 1;
         }
      }

      return false;
   }

   private boolean canHangChainBelow(LevelReader level, BlockPos pos, BlockState state) {
      return Block.canSupportCenter(level, pos, Direction.DOWN) && !(state.getBlock() instanceof FallingBlock);
   }

   private boolean hasSturdyNeighbours(WorldGenLevel level, BoundingBox box, int x, int y, int z, int required) {
      MutableBlockPos mutableBlockPos = this.getWorldPos(x, y, z);
      int i = 0;

      for (Direction direction : Direction.values()) {
         mutableBlockPos.move(direction);
         if (box.isInside(mutableBlockPos) && level.getBlockState(mutableBlockPos).isFaceSturdy(level, mutableBlockPos, direction.getOpposite())) {
            if (++i >= required) {
               return true;
            }
         }

         mutableBlockPos.move(direction.getOpposite());
      }

      return false;
   }

   private void addPulley(WorldGenLevel level, RandomSource random, BoundingBox box, int minZ, int minX, int maxY) {
      BlockState wood = this.type.getWoodState();
      BlockState plank = this.type.getPlanksState();
      Direction d = this.direction;
      BlockState ropeBlock = getMineshaftRope();
      boolean hasRope = !this.hasChain && ropeBlock != null;
      if (!hasRope) {
         ropeBlock = Blocks.CHAIN.defaultBlockState();
      }

      Item ropeItem = ropeBlock.getBlock().asItem();
      MutableBlockPos contraptionPos = new MutableBlockPos(minX + 2, maxY + 1, minZ + 2);
      this.placeBlock(
         level,
         (BlockState)((BlockState)ModRegistry.PULLEY_BLOCK
               .get()
               .defaultBlockState()
               .setValue(PulleyBlock.WINDING, hasRope ? ModBlockProperties.Winding.ROPE : ModBlockProperties.Winding.CHAIN))
            .setValue(PulleyBlock.AXIS, d.getAxis()),
         contraptionPos.getX(),
         contraptionPos.getY(),
         contraptionPos.getZ(),
         box
      );
      if (this.boundingBox.isInside(contraptionPos) && level.getBlockEntity(contraptionPos) instanceof PulleyBlockTile tile) {
         tile.setDisplayedItem(new ItemStack(ropeItem, 16 + random.nextInt(8)));
      }

      contraptionPos.move(d);
      Direction dOpposite = d.getOpposite();
      this.placeBlock(
         level,
         (BlockState)((BlockState)ModRegistry.TURN_TABLE
               .get()
               .defaultBlockState()
               .setValue(TurnTableBlock.INVERTED, d.getAxisDirection() == AxisDirection.NEGATIVE))
            .setValue(TurnTableBlock.FACING, dOpposite),
         contraptionPos.getX(),
         contraptionPos.getY(),
         contraptionPos.getZ(),
         box
      );
      contraptionPos.move(d.getClockWise());
      this.placeBlock(level, Blocks.TARGET.defaultBlockState(), contraptionPos.getX(), contraptionPos.getY(), contraptionPos.getZ(), box);
      contraptionPos.move(dOpposite, 2).move(d.getCounterClockWise());
      this.placeBlock(
         level, (BlockState)wood.setValue(RotatedPillarBlock.AXIS, d.getAxis()), contraptionPos.getX(), contraptionPos.getY(), contraptionPos.getZ(), box
      );
      contraptionPos.move(dOpposite);
      this.placeBlock(level, plank, contraptionPos.getX(), contraptionPos.getY(), contraptionPos.getZ(), box);
      contraptionPos.move(d.getClockWise());
      this.placeBlock(level, plank, contraptionPos.getX(), contraptionPos.getY(), contraptionPos.getZ(), box);
      contraptionPos.move(d.getCounterClockWise(), 2);
      this.placeBlock(level, plank, contraptionPos.getX(), contraptionPos.getY(), contraptionPos.getZ(), box);
      contraptionPos.move(d, 4);
      this.placeBlock(level, plank, contraptionPos.getX(), contraptionPos.getY(), contraptionPos.getZ(), box);
      contraptionPos.move(d.getClockWise());
      this.placeBlock(level, plank, contraptionPos.getX(), contraptionPos.getY(), contraptionPos.getZ(), box);
      contraptionPos.move(d.getClockWise());
      this.placeBlock(level, plank, contraptionPos.getX(), contraptionPos.getY(), contraptionPos.getZ(), box);
      this.placeBlock(level, ropeBlock, minX + 2, maxY, minZ + 2, box);
      this.placeBlock(level, ropeBlock, minX + 2, maxY - 1, minZ + 2, box);
      BlockState chest = (hasRope ? ModRegistry.SACK.get() : Blocks.CHEST).defaultBlockState();
      this.placeBlock(level, chest, minX + 2, maxY - 2, minZ + 2, box);
      if (this.isInterior(level, minX + 2, maxY - 2, minZ + 2, box)
         && level.getBlockEntity(new BlockPos(minX + 2, maxY - 2, minZ + 2)) instanceof RandomizableContainerBlockEntity tile) {
         tile.setLootTable(BuiltInLootTables.ABANDONED_MINESHAFT, random.nextLong());
      }
   }
}
