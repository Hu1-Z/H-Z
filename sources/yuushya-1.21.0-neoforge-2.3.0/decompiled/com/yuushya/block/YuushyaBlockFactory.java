package com.yuushya.block;

import com.yuushya.block.blockstate.YuushyaBlockStates;
import com.yuushya.collision.CollisionFileReader;
import com.yuushya.entity.ChairEntityUtils;
import com.yuushya.registries.YuushyaRegistries;
import com.yuushya.registries.YuushyaRegistryData;
import com.yuushya.utils.YuushyaUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class YuushyaBlockFactory {
   private static final Map<String, VoxelShape> yuushyaVoxelShapes = new HashMap<>();
   private static final Map<String, VoxelShape> yuushyaCollisionShapes = new HashMap<>();
   private final AbstractYuushyaBlockType finalKitType;
   private final YuushyaRegistryData.Block yuushyaBlock;

   public static Map<String, VoxelShape> getYuushyaVoxelShapes() {
      return yuushyaVoxelShapes;
   }

   public static Map<String, VoxelShape> getYuushyaCollisionShapes() {
      return yuushyaCollisionShapes;
   }

   public YuushyaBlockFactory(AbstractYuushyaBlockType finalKitType, YuushyaRegistryData.Block yuushyaBlock) {
      this.finalKitType = finalKitType;
      this.yuushyaBlock = yuushyaBlock;
   }

   public static Properties getBlockProperties(Properties blockProperties, YuushyaRegistryData.Block.Properties yuushyaBlockProperties) {
      blockProperties = blockProperties.strength(yuushyaBlockProperties.hardness, yuushyaBlockProperties.resistance);
      if (yuushyaBlockProperties.sound != null && !yuushyaBlockProperties.sound.isEmpty()) {
         blockProperties = blockProperties.sound(YuushyaUtils.toSound(yuushyaBlockProperties.sound));
      }

      if (yuushyaBlockProperties.lightLevel != 0) {
         blockProperties = blockProperties.lightLevel(state -> yuushyaBlockProperties.lightLevel);
      }

      if (!yuushyaBlockProperties.hasCollision) {
         blockProperties = blockProperties.noCollission();
      }

      if (yuushyaBlockProperties.isDelicate) {
         blockProperties = blockProperties.instabreak();
      }

      if (!yuushyaBlockProperties.isSolid) {
         blockProperties = blockProperties.noOcclusion();
      } else {
         blockProperties.forceSolidOn();
      }

      return blockProperties;
   }

   public static Properties getBlockProperties(YuushyaRegistryData.Block.Properties yuushyaBlockProperties) {
      if (yuushyaBlockProperties == null) {
         return Properties.of().mapColor(MapColor.METAL);
      }

      Properties blockProperties = Properties.of()
         .sound(YuushyaUtils.toSound(yuushyaBlockProperties.material))
         .mapColor(YuushyaUtils.toBlockMaterial(yuushyaBlockProperties.material));
      return getBlockProperties(blockProperties, yuushyaBlockProperties);
   }

   private static List<? extends Property<?>> getBlockStateProperties(YuushyaRegistryData.Block.BlockState yuushyaBlockState) {
      return yuushyaBlockState != null && yuushyaBlockState.states != null
         ? yuushyaBlockState.states.stream().map(YuushyaBlockStates::toBlockStateProperty).toList()
         : List.of();
   }

   public static Block create(YuushyaRegistryData.Block yuushyaBlock) {
      return create(getBlockProperties(yuushyaBlock.properties), yuushyaBlock);
   }

   public static Block create(Properties properties, YuushyaRegistryData.Block yuushyaBlock) {
      if (yuushyaBlock.autoGenerated == null) {
         yuushyaBlock.autoGenerated = new YuushyaRegistryData.Block.AutoGenerated();
         yuushyaBlock.autoGenerated.collision = "block";
      }

      AbstractYuushyaBlockType kitType = null;
      if (yuushyaBlock.blockstate.kit != null && !yuushyaBlock.blockstate.kit.isEmpty()) {
         switch (yuushyaBlock.blockstate.kit) {
            case "normal":
               kitType = new NormalBlock();
               break;
            case "attachment":
               kitType = new AttachmentBlock();
               break;
            case "line":
               kitType = new LineBlock();
               break;
            case "line_corner":
               kitType = new LineCornerBlock();
               break;
            case "face":
               kitType = new FaceBlock();
               break;
            case "pole":
               kitType = new PoleBlock();
               break;
            case "tri_part":
               kitType = new TriPartBlock();
               break;
            case "tube":
               kitType = new TubeBlock();
               break;
            case "compact":
               kitType = new CompactBlock();
               break;
            case "column":
               kitType = new ColumnBlock();
               break;
            case "pole_line":
               kitType = new PoleLineBlock();
               break;
            case "repeat":
               kitType = new RepeatBlock();
               break;
            case "line_cross":
            case "line_cross_simple":
               kitType = new LineCrossBlock();
            case "block":
            default:
               break;
            case "VanillaSlabBlock":
               return new SlabBlock(properties) {
                  public void appendHoverText(
                     @NotNull ItemStack itemStack, TooltipContext context, @NotNull List<Component> tooltips, @NotNull TooltipFlag tooltipFlag
                  ) {
                     for (int i = 1; i <= yuushyaBlock.properties.lines; i++) {
                        tooltips.add(Component.translatable(this.getDescriptionId() + ".line" + i));
                     }
                  }
               };
            case "HalfSlabBlock":
               return new HalfSlabBlock(properties) {
                  public void appendHoverText(
                     @NotNull ItemStack itemStack, TooltipContext context, @NotNull List<Component> tooltips, @NotNull TooltipFlag tooltipFlag
                  ) {
                     for (int i = 1; i <= yuushyaBlock.properties.lines; i++) {
                        tooltips.add(Component.translatable(this.getDescriptionId() + ".line" + i));
                     }
                  }
               };
            case "VanillaDoorBlock":
               return new DoorBlock(YuushyaUtils.toBlockSetType(yuushyaBlock.properties), properties) {
                  public void appendHoverText(
                     @NotNull ItemStack itemStack, TooltipContext context, @NotNull List<Component> tooltips, @NotNull TooltipFlag tooltipFlag
                  ) {
                     for (int i = 1; i <= yuushyaBlock.properties.lines; i++) {
                        tooltips.add(Component.translatable(this.getDescriptionId() + ".line" + i));
                     }
                  }
               };
            case "VanillaStairBlock":
               BlockState blockState = Blocks.OAK_PLANKS.defaultBlockState();
               if (yuushyaBlock.properties.parent != null) {
                  if (yuushyaBlock.properties.parent.contains(":")) {
                     blockState = ((Block)BuiltInRegistries.BLOCK.get(ResourceLocation.parse(yuushyaBlock.properties.parent))).defaultBlockState();
                  } else {
                     blockState = ((Block)YuushyaRegistries.BLOCKS.get(yuushyaBlock.properties.parent).get()).defaultBlockState();
                  }
               }

               return new StairBlock(blockState, properties) {
                  public void appendHoverText(
                     @NotNull ItemStack itemStack, TooltipContext context, @NotNull List<Component> tooltips, @NotNull TooltipFlag tooltipFlag
                  ) {
                     for (int i = 1; i <= yuushyaBlock.properties.lines; i++) {
                        tooltips.add(Component.translatable(this.getDescriptionId() + ".line" + i));
                     }
                  }
               };
            case "VanillaSnowLayerBlock":
               return new SnowLayerLikeBlock(properties) {
                  public void appendHoverText(
                     @NotNull ItemStack itemStack, TooltipContext context, @NotNull List<Component> tooltips, @NotNull TooltipFlag tooltipFlag
                  ) {
                     for (int i = 1; i <= yuushyaBlock.properties.lines; i++) {
                        tooltips.add(Component.translatable(this.getDescriptionId() + ".line" + i));
                     }
                  }
               };
         }
      }

      switch (yuushyaBlock.classType) {
         case "CableBlock":
            return new CableBlock(properties, yuushyaBlock.properties.lines, "CableBlock");
         case "":
            return new Block(properties);
         default:
            return yuushyaBlock.properties.isSolid
               ? new YuushyaBlockFactory(kitType, yuushyaBlock).new BlockWithClassTypeNormal(properties, yuushyaBlock.properties.lines, yuushyaBlock.classType)
               : new YuushyaBlockFactory(kitType, yuushyaBlock).new BlockWithClassTypeWaterLogged(
                  properties, yuushyaBlock.properties.lines, yuushyaBlock.classType
               );
      }
   }

   public static boolean isTheSameBlock(BlockState state1, BlockState state2) {
      return state2.getBlock() == state1.getBlock();
   }

   public static boolean isTheSameFacing(BlockState blockState1, BlockState blockState2) {
      return blockState1.getValue(BlockStateProperties.HORIZONTAL_FACING) == blockState2.getValue(BlockStateProperties.HORIZONTAL_FACING);
   }

   public static boolean isTheSameLine(BlockState blockState1, BlockState blockState2) {
      return blockState1.getValue(BlockStateProperties.HORIZONTAL_FACING) == blockState2.getValue(BlockStateProperties.HORIZONTAL_FACING)
         || blockState1.getValue(BlockStateProperties.HORIZONTAL_FACING)
            == ((Direction)blockState2.getValue(BlockStateProperties.HORIZONTAL_FACING)).getOpposite();
   }

   public static boolean isPerpendicular(BlockState blockState1, BlockState blockState2) {
      Direction direction1 = (Direction)blockState1.getValue(BlockStateProperties.HORIZONTAL_FACING);
      Direction direction2 = (Direction)blockState2.getValue(BlockStateProperties.HORIZONTAL_FACING);
      return direction1 == direction2.getClockWise() || direction1 == direction2.getCounterClockWise();
   }

   public static class BlockWithClassType extends AbstractYuushyaBlock {
      public String classType;
      private final Map<String, VoxelShape> voxelShapeCache = new HashMap<>();
      private final Map<String, VoxelShape> collisionShapeCache = new HashMap<>();

      public BlockWithClassType(Properties properties, Integer tipLines, String classType) {
         super(properties, tipLines);
         this.classType = classType;
      }

      public boolean isTheSameType(YuushyaBlockFactory.BlockWithClassType block) {
         return this.classType.equals(block.classType);
      }

      public VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
         String id = blockState.toString();
         if (!this.voxelShapeCache.containsKey(id)) {
            if (!YuushyaBlockFactory.getYuushyaVoxelShapes().containsKey(id)) {
               CollisionFileReader.readCollisionToVoxelShape(blockState, BuiltInRegistries.BLOCK.getKey(blockState.getBlock()).toString());
            }

            VoxelShape shape = YuushyaBlockFactory.getYuushyaVoxelShapes().getOrDefault(id, Shapes.block());
            this.voxelShapeCache.put(id, shape);
            return shape;
         } else {
            return this.voxelShapeCache.get(id);
         }
      }

      public VoxelShape getCollisionShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
         if (!this.hasCollision) {
            return Shapes.empty();
         }

         String id = blockState.toString();
         if (!this.collisionShapeCache.containsKey(id)) {
            if (!YuushyaBlockFactory.getYuushyaCollisionShapes().containsKey(id)) {
               VoxelShape collisionShape = this.getShape(blockState, blockGetter, blockPos, collisionContext);
               if (!YuushyaBlockFactory.getYuushyaCollisionShapes().containsKey(id)) {
                  YuushyaBlockFactory.getYuushyaCollisionShapes().put(id, CollisionFileReader.restrictShape(collisionShape));
               }
            }

            VoxelShape shape = YuushyaBlockFactory.getYuushyaCollisionShapes().getOrDefault(id, Shapes.empty());
            this.collisionShapeCache.put(id, shape);
         }

         return this.collisionShapeCache.get(id);
      }

      public BlockState rotate(BlockState state, Rotation rotation) {
         if (state.hasProperty(BlockStateProperties.FACING)) {
            state = (BlockState)state.setValue(BlockStateProperties.FACING, rotation.rotate((Direction)state.getValue(BlockStateProperties.FACING)));
         } else if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            state = (BlockState)state.setValue(
               BlockStateProperties.HORIZONTAL_FACING, rotation.rotate((Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING))
            );
         }

         if (state.hasProperty(BlockStateProperties.AXIS)) {
            state = switch (rotation) {
               case COUNTERCLOCKWISE_90, CLOCKWISE_90 -> {
                  switch ((Axis)state.getValue(BlockStateProperties.AXIS)) {
                     case X:
                        yield (BlockState)state.setValue(BlockStateProperties.AXIS, Axis.Z);
                     case Z:
                        yield (BlockState)state.setValue(BlockStateProperties.AXIS, Axis.X);
                     default:
                        yield state;
                  }
               }
               default -> state;
            };
         }

         return state;
      }

      public BlockState mirror(BlockState state, Mirror mirror) {
         if (state.hasProperty(BlockStateProperties.FACING)) {
            return (BlockState)state.setValue(BlockStateProperties.FACING, mirror.mirror((Direction)state.getValue(BlockStateProperties.FACING)));
         } else {
            return state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
               ? (BlockState)state.setValue(
                  BlockStateProperties.HORIZONTAL_FACING, mirror.mirror((Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING))
               )
               : super.mirror(state, mirror);
         }
      }

      public FluidState getFluidState(BlockState state) {
         if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
         } else {
            return super.getFluidState(state);
         }
      }
   }

   public class BlockWithClassTypeNormal extends YuushyaBlockFactory.BlockWithClassType {
      public BlockWithClassTypeNormal(Properties properties, Integer tipLines, String classType) {
         super(properties, tipLines, classType);
         this.registerDefaultState(YuushyaBlockStates.getDefaultBlockState((BlockState)this.stateDefinition.any()));
         if (YuushyaBlockFactory.this.finalKitType != null) {
            YuushyaBlockFactory.this.finalKitType.defaultBlockState = this.defaultBlockState();
         }
      }

      protected void createBlockStateDefinition(Builder<Block, BlockState> stateBuilder) {
         List<? extends Property<?>> blockStateProperties = YuushyaBlockFactory.getBlockStateProperties(YuushyaBlockFactory.this.yuushyaBlock.blockstate);
         if (YuushyaBlockFactory.this.finalKitType != null) {
            stateBuilder.add(YuushyaBlockFactory.this.finalKitType.getBlockStateProperty().toArray(Property[]::new));
         } else if (!blockStateProperties.isEmpty()) {
            stateBuilder.add(blockStateProperties.toArray(Property[]::new));
         }

         if (!YuushyaBlockFactory.this.yuushyaBlock.properties.isSolid) {
            stateBuilder.add(new Property[]{BlockStateProperties.WATERLOGGED});
         }

         if (YuushyaBlockFactory.this.yuushyaBlock.blockstate != null
            && YuushyaBlockFactory.this.yuushyaBlock.blockstate.forms != null
            && !blockStateProperties.contains(YuushyaBlockStates.FORM8)) {
            int forms = YuushyaBlockFactory.this.yuushyaBlock.blockstate.forms.size();
            if (forms > 1) {
               stateBuilder.add(new Property[]{YuushyaBlockStates.forms(forms)});
            }
         }
      }

      public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
         if (YuushyaBlockFactory.this.finalKitType != null) {
            YuushyaBlockFactory.this.finalKitType.setPlacedBy(level, pos, state, placer, stack);
         } else {
            super.setPlacedBy(level, pos, state, placer, stack);
         }
      }

      public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
         if (YuushyaBlockFactory.this.finalKitType != null) {
            YuushyaBlockFactory.this.finalKitType.playerWillDestroy(level, pos, state, player);
         }

         return super.playerWillDestroy(level, pos, state, player);
      }

      @Nullable
      public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
         BlockState res = this.defaultBlockState();
         LevelAccessor levelAccessor = blockPlaceContext.getLevel();
         BlockPos blockPos = blockPlaceContext.getClickedPos();
         if (YuushyaBlockFactory.this.finalKitType != null) {
            res = YuushyaBlockFactory.this.finalKitType.getStateForPlacement(blockPlaceContext);
         } else {
            if (res.hasProperty(BlockStateProperties.ATTACH_FACE) && res.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
               Direction direction = blockPlaceContext.getNearestLookingDirection();
               res = direction.getAxis() == Axis.Y
                  ? (BlockState)((BlockState)res.setValue(BlockStateProperties.ATTACH_FACE, direction == Direction.UP ? AttachFace.CEILING : AttachFace.FLOOR))
                     .setValue(BlockStateProperties.HORIZONTAL_FACING, blockPlaceContext.getHorizontalDirection())
                  : (BlockState)((BlockState)res.setValue(BlockStateProperties.ATTACH_FACE, AttachFace.WALL))
                     .setValue(BlockStateProperties.HORIZONTAL_FACING, direction.getOpposite());
            } else if (res.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
               res = blockPlaceContext.getClickedFace().getAxis() == Axis.Y
                  ? (BlockState)res.setValue(BlockStateProperties.HORIZONTAL_FACING, blockPlaceContext.getHorizontalDirection())
                  : (BlockState)res.setValue(BlockStateProperties.HORIZONTAL_FACING, blockPlaceContext.getClickedFace().getOpposite());
            }

            if (res.hasProperty(YuushyaBlockStates.XPOS)) {
               res = (BlockState)res.setValue(YuushyaBlockStates.XPOS, FaceBlock.getPositionOfFaceX(this.defaultBlockState(), levelAccessor, blockPos));
            }

            if (res.hasProperty(YuushyaBlockStates.ZPOS)) {
               res = (BlockState)res.setValue(YuushyaBlockStates.ZPOS, FaceBlock.getPositionOfFaceZ(this.defaultBlockState(), levelAccessor, blockPos));
            }

            if (res.hasProperty(YuushyaBlockStates.YPOS)) {
               res = (BlockState)res.setValue(YuushyaBlockStates.YPOS, PoleBlock.getPositionOfPole(this.defaultBlockState(), levelAccessor, blockPos));
            }
         }

         if (res != null && res.hasProperty(BlockStateProperties.WATERLOGGED)) {
            res = (BlockState)res.setValue(BlockStateProperties.WATERLOGGED, levelAccessor.getFluidState(blockPos).is(Fluids.WATER));
         }

         return res;
      }

      public boolean canSurvive(BlockState blockState, LevelReader levelReader, BlockPos blockPos) {
         return YuushyaBlockFactory.this.finalKitType != null
            ? YuushyaBlockFactory.this.finalKitType.canSurvive(blockState, levelReader, blockPos)
            : super.canSurvive(blockState, levelReader, blockPos);
      }

      public BlockState updateShape(
         BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos currentPos, BlockPos neighborPos
      ) {
         BlockState res = this.defaultBlockState();
         if (YuushyaBlockFactory.this.finalKitType != null) {
            res = YuushyaBlockFactory.this.finalKitType.updateShape(state, direction, neighborState, level, currentPos, neighborPos);
         } else {
            res = super.updateShape(state, direction, neighborState, level, currentPos, neighborPos);
         }

         if (res != null && res.hasProperty(BlockStateProperties.WATERLOGGED) && (Boolean)res.getValue(BlockStateProperties.WATERLOGGED)) {
            level.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
         }

         return res;
      }

      @NotNull
      protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
         YuushyaRegistryData.Block.Usage usage = YuushyaBlockFactory.this.yuushyaBlock.usage;
         if (YuushyaBlockFactory.this.yuushyaBlock.properties != null && YuushyaBlockFactory.this.yuushyaBlock.properties.food != null) {
            YuushyaRegistryData.Item.Properties.Food food = YuushyaBlockFactory.this.yuushyaBlock.properties.food;
            ResourceLocation finishedItem = null;
            if (YuushyaBlockFactory.this.yuushyaBlock.properties.food.finishedItem != null) {
               finishedItem = ResourceLocation.parse(YuushyaBlockFactory.this.yuushyaBlock.properties.food.finishedItem);
            }

            return FoodBlock.useWithoutItem(finishedItem, food.nutrition, food.saturation, state, level, pos, player, hit);
         } else {
            if (usage != null) {
               if (!level.isClientSide && usage.sound != null && !usage.sound.isBlank()) {
                  SoundEvent soundEvent = (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse(usage.sound));
                  level.playSound(null, pos, soundEvent, SoundSource.BLOCKS, 1.0F, 0.2F);
               }

               if (usage.sitPos != null && usage.sitPos.size() == 3) {
                  return ChairEntityUtils.use(
                     new Vec3(usage.sitPos.get(0).floatValue(), usage.sitPos.get(1).floatValue(), usage.sitPos.get(2).floatValue()),
                     state,
                     level,
                     pos,
                     player,
                     InteractionHand.MAIN_HAND,
                     hit
                  );
               }

               if (usage.cycleForms != null && !usage.cycleForms.isEmpty()) {
                  Property<?> property = YuushyaUtils.getFormFromState(state);
                  if (property != null) {
                     do {
                        state = (BlockState)state.cycle(property);
                     } while (!usage.cycleForms.contains(state.getValue(property)));

                     level.setBlock(pos, state, 2);
                     return InteractionResult.sidedSuccess(level.isClientSide);
                  }
               }
            }

            return super.useWithoutItem(state, level, pos, player, hit);
         }
      }

      @NotNull
      protected ItemInteractionResult useItemOn(
         ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
      ) {
         YuushyaRegistryData.Block.Usage usage = YuushyaBlockFactory.this.yuushyaBlock.usage;
         if (usage != null) {
         }

         return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
      }
   }

   public class BlockWithClassTypeWaterLogged extends YuushyaBlockFactory.BlockWithClassTypeNormal implements SimpleWaterloggedBlock {
      public BlockWithClassTypeWaterLogged(Properties properties, Integer tipLines, String classType) {
         super(properties, tipLines, classType);
      }
   }
}
