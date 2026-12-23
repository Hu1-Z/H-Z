package signplates.block;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import signplates.PlateAppearance;
import signplates.PlateStyle;
import signplates.PlateTint;
import signplates.PlateWax;
import signplates.menu.PlateEditorMenu;

public class PlateBlock extends Block implements SimpleWaterloggedBlock, EntityBlock {
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
   public static final EnumProperty<AttachFace> FACE = FaceAttachedHorizontalDirectionalBlock.FACE;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final BooleanProperty WAXED = BooleanProperty.create("waxed");
   public static final IntegerProperty LIGHT = IntegerProperty.create("light", 0, 15);
   public static final BooleanProperty GLOW = BooleanProperty.create("glow");

   public PlateBlock() {
      super(
         Properties.of()
            .sound(SoundType.METAL)
            .strength(0.5F, 6.0F)
            .noOcclusion()
            .lightLevel(s -> (Integer)s.getValue(LIGHT))
            .isRedstoneConductor((s, w, p) -> false)
      );
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any())
                           .setValue(FACING, Direction.NORTH))
                        .setValue(FACE, AttachFace.WALL))
                     .setValue(WATERLOGGED, false))
                  .setValue(WAXED, false))
               .setValue(GLOW, false))
            .setValue(LIGHT, 0)
      );
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new PlateBlockEntity(pos, state);
   }

   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      ItemStack result = PlateStyle.stack(level.getBlockEntity(pos) instanceof PlateBlockEntity plate ? plate.appearance() : PlateAppearance.DEFAULT);
      PlateWax.set(result, (Boolean)state.getValue(WAXED));
      return result;
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
      ItemStack tool = (ItemStack)params.getOptionalParameter(LootContextParams.TOOL);
      if (tool != null && !tool.isEmpty() && params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof PlateBlockEntity plate) {
         ServerLevel server = params.getLevel();
         Reference<Enchantment> silk = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH);
         if (EnchantmentHelper.getItemEnchantmentLevel(silk, tool) > 0) {
            ItemStack drop = PlateStyle.stack(plate.appearance());
            PlateWax.set(drop, (Boolean)state.getValue(WAXED));
            return List.of(drop);
         }
      }

      return super.getDrops(state, params);
   }

   public boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) {
      return state.getFluidState().isEmpty();
   }

   public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
      return 0;
   }

   public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return Shapes.empty();
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return switch ((Direction)state.getValue(FACING)) {
         case NORTH -> {
            switch ((AttachFace)state.getValue(FACE)) {
               case FLOOR:
                  yield box(1.0, 0.0, 1.0, 15.0, 1.0, 15.0);
               case WALL:
                  yield box(1.0, 1.0, 15.0, 15.0, 15.0, 16.0);
               case CEILING:
                  yield box(1.0, 15.0, 1.0, 15.0, 16.0, 15.0);
               default:
                  throw new MatchException(null, null);
            }
         }
         case EAST -> {
            switch ((AttachFace)state.getValue(FACE)) {
               case FLOOR:
                  yield box(1.0, 0.0, 1.0, 15.0, 1.0, 15.0);
               case WALL:
                  yield box(0.0, 1.0, 1.0, 1.0, 15.0, 15.0);
               case CEILING:
                  yield box(1.0, 15.0, 1.0, 15.0, 16.0, 15.0);
               default:
                  throw new MatchException(null, null);
            }
         }
         case WEST -> {
            switch ((AttachFace)state.getValue(FACE)) {
               case FLOOR:
                  yield box(1.0, 0.0, 1.0, 15.0, 1.0, 15.0);
               case WALL:
                  yield box(15.0, 1.0, 1.0, 16.0, 15.0, 15.0);
               case CEILING:
                  yield box(1.0, 15.0, 1.0, 15.0, 16.0, 15.0);
               default:
                  throw new MatchException(null, null);
            }
         }
         default -> {
            switch ((AttachFace)state.getValue(FACE)) {
               case FLOOR:
                  yield box(1.0, 0.0, 1.0, 15.0, 1.0, 15.0);
                  break;
               case WALL:
                  yield box(1.0, 1.0, 0.0, 15.0, 15.0, 1.0);
                  break;
               case CEILING:
                  yield box(1.0, 15.0, 1.0, 15.0, 16.0, 15.0);
                  break;
               default:
                  throw new MatchException(null, null);
            }
         }
      };
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{FACING, FACE, WATERLOGGED, WAXED, GLOW, LIGHT});
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      if (player.mayBuild() && level.mayInteract(player, pos)) {
         if (level.getBlockEntity(pos) instanceof PlateBlockEntity plate) {
            if (stack.is(Items.HONEYCOMB) && !(Boolean)state.getValue(WAXED)) {
               if (!level.isClientSide()) {
                  level.setBlock(pos, (BlockState)state.setValue(WAXED, true), 3);
                  level.playSound(null, pos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0F, 1.0F);
                  if (!player.getAbilities().instabuild) {
                     stack.shrink(1);
                  }

                  if (level instanceof ServerLevel server) {
                     server.sendParticles(ParticleTypes.WAX_ON, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 5, 0.25, 0.25, 0.25, 0.0);
                  }
               }

               return ItemInteractionResult.SUCCESS;
            } else if (stack.is(ItemTags.AXES) && (Boolean)state.getValue(WAXED)) {
               if (!level.isClientSide()) {
                  level.setBlock(pos, (BlockState)state.setValue(WAXED, false), 3);
                  level.playSound(null, pos, SoundEvents.AXE_WAX_OFF, SoundSource.BLOCKS, 1.0F, 1.0F);
                  stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                  if (level instanceof ServerLevel server) {
                     server.sendParticles(ParticleTypes.WAX_OFF, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 5, 0.25, 0.25, 0.25, 0.0);
                  }
               }

               return ItemInteractionResult.SUCCESS;
            } else {
               if ((Boolean)state.getValue(WAXED)) {
                  return ItemInteractionResult.CONSUME;
               }

               PlateAppearance a = plate.appearance();
               boolean sponge = stack.is(Items.SPONGE) || stack.is(Items.WET_SPONGE);
               PlateTint tint = PlateTint.fromItem(stack);
               if (tint == PlateTint.NONE && stack.getItem() instanceof DyeItem dye) {
                  tint = PlateTint.fromDyeColor(dye.getDyeColor());
               }

               if (!sponge && !stack.is(Items.GLOW_INK_SAC) && tint == PlateTint.NONE) {
                  return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
               }

               PlateAppearance next = new PlateAppearance(
                  a.symbol(),
                  a.frame(),
                  a.background(),
                  sponge ? PlateTint.NONE : (tint == PlateTint.NONE ? a.tint() : tint),
                  sponge ? false : stack.is(Items.GLOW_INK_SAC) || a.glow(),
                  sponge ? 0 : a.light()
               );
               if (a.equals(next)) {
                  return ItemInteractionResult.CONSUME;
               }

               if (!level.isClientSide() && plate.update(next)) {
                  if (!sponge && !player.getAbilities().instabuild) {
                     stack.shrink(1);
                  }

                  if (sponge && level instanceof ServerLevel server) {
                     Vec3 point = hit.getLocation().add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(0.04));
                     server.sendParticles(ParticleTypes.SPLASH, point.x, point.y, point.z, 8, 0.12, 0.12, 0.12, 0.02);
                     level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.45F, 1.2F);
                  }
               }

               return ItemInteractionResult.SUCCESS;
            }
         } else {
            return ItemInteractionResult.FAIL;
         }
      } else {
         return ItemInteractionResult.FAIL;
      }
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if ((Boolean)state.getValue(WAXED)) {
         return InteractionResult.CONSUME;
      }

      if (player.isShiftKeyDown()) {
         return InteractionResult.PASS;
      }

      if (player.mayBuild() && level.mayInteract(player, pos)) {
         if (player instanceof ServerPlayer serverPlayer) {
            PlateEditorMenu.openBlock(serverPlayer, pos, hit.getDirection());
         }

         return InteractionResult.sidedSuccess(level.isClientSide());
      } else {
         return InteractionResult.FAIL;
      }
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      boolean flag = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
      if (context.getClickedFace().getAxis() == Axis.Y) {
         AttachFace attachFace = context.getClickedFace() == Direction.DOWN ? AttachFace.CEILING : AttachFace.FLOOR;
         Direction facing = attachFace == AttachFace.FLOOR ? context.getHorizontalDirection().getOpposite() : context.getHorizontalDirection();
         return (BlockState)((BlockState)((BlockState)super.getStateForPlacement(context).setValue(FACE, attachFace)).setValue(FACING, facing))
            .setValue(WATERLOGGED, flag);
      } else {
         return (BlockState)((BlockState)((BlockState)super.getStateForPlacement(context).setValue(FACE, AttachFace.WALL))
               .setValue(FACING, context.getClickedFace()))
            .setValue(WATERLOGGED, flag);
      }
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirrorIn) {
      return state.rotate(mirrorIn.getRotation((Direction)state.getValue(FACING)));
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor world, BlockPos currentPos, BlockPos facingPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         world.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
      }

      return super.updateShape(state, facing, facingState, world, currentPos, facingPos);
   }
}
