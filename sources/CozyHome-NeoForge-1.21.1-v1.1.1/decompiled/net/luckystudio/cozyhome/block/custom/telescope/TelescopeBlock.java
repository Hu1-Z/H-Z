package net.luckystudio.cozyhome.block.custom.telescope;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.interfaces.SeatBlock;
import net.luckystudio.cozyhome.entity.ModEntities;
import net.luckystudio.cozyhome.entity.custom.SeatEntity;
import net.luckystudio.cozyhome.util.ModScreenTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class TelescopeBlock extends BaseEntityBlock implements SimpleWaterloggedBlock, SeatBlock {
   public static final MapCodec<TelescopeBlock> CODEC = simpleCodec(TelescopeBlock::new);
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final BooleanProperty TRIGGERED = BlockStateProperties.TRIGGERED;
   public static final VoxelShape SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 16.0, 11.0);
   private static final List<String> GENERAL_FACTS = Arrays.asList(
      "message.cozyhome.telescope.moon_fact_0", "message.cozyhome.telescope.moon_fact_1", "message.cozyhome.telescope.moon_fact_2"
   );
   private static final Supplier<List<String>> FULL_MOON_FACTS_SUPPLIER = () -> {
      List<String> facts = new ArrayList<>(
         Arrays.asList(
            "message.cozyhome.telescope.full_moon_facts_0",
            "message.cozyhome.telescope.full_moon_facts_1",
            "message.cozyhome.telescope.full_moon_facts_2",
            "message.cozyhome.telescope.full_moon_facts_3",
            "message.cozyhome.telescope.full_moon_facts_4"
         )
      );
      facts.add(randomText(GENERAL_FACTS));
      return facts;
   };
   private static final List<String> WANING_GIBBOUS_FACTS = Arrays.asList(
      "message.cozyhome.telescope.waning_gibbous_facts_0", GENERAL_FACTS.get(RandomSource.createNewThreadLocalInstance().nextInt(GENERAL_FACTS.size()))
   );
   private static final List<String> LAST_QUARTER_FACTS = Arrays.asList(
      "message.cozyhome.telescope.last_quarter_facts_0", GENERAL_FACTS.get(RandomSource.create().nextInt(GENERAL_FACTS.size()))
   );
   private static final List<String> WANING_CRESCENT_FACTS = Arrays.asList(
      "message.cozyhome.telescope.waning_crescent_facts_0", GENERAL_FACTS.get(RandomSource.create().nextInt(GENERAL_FACTS.size()))
   );
   private static final List<String> NEW_MOON_FACTS = Arrays.asList(
      "message.cozyhome.telescope.new_moon_facts_0",
      "message.cozyhome.telescope.new_moon_facts_1",
      "message.cozyhome.telescope.new_moon_facts_2",
      GENERAL_FACTS.get(RandomSource.create().nextInt(GENERAL_FACTS.size()))
   );
   private static final List<String> WAXING_CRESCENT_FACTS = Arrays.asList(
      "message.cozyhome.telescope.waxing_crescent_facts_0", GENERAL_FACTS.get(RandomSource.create().nextInt(GENERAL_FACTS.size()))
   );
   private static final List<String> FIRST_QUARTER_FACTS = Arrays.asList(
      "message.cozyhome.telescope.first_quarter_facts_0", GENERAL_FACTS.get(RandomSource.create().nextInt(GENERAL_FACTS.size()))
   );
   private static final List<String> WAXING_GIBBOUS_FACTS = Arrays.asList(
      "message.cozyhome.telescope.waxing_gibbous_facts_0", GENERAL_FACTS.get(RandomSource.create().nextInt(GENERAL_FACTS.size()))
   );

   private static List<String> getFullMoonFacts() {
      return FULL_MOON_FACTS_SUPPLIER.get();
   }

   private static String randomText(List<String> facts) {
      return facts.get(RandomSource.create().nextInt(facts.size()));
   }

   public TelescopeBlock(Properties settings) {
      super(settings);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(WATERLOGGED, Boolean.FALSE))
               .setValue(TRIGGERED, Boolean.FALSE))
            .setValue(FACING, Direction.NORTH)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, WATERLOGGED, TRIGGERED});
   }

   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TelescopeBlockEntity(pos, state);
   }

   protected MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   protected RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
      boolean bl = fluidState.getType() == Fluids.WATER;
      return (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection())).setValue(WATERLOGGED, bl);
   }

   protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
      }

      return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
   }

   protected FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
      boolean isDay = world.isDay();
      if (!player.isShiftKeyDown()) {
         this.sitDownAndAimFromPlayer(state, world, pos, player);
         return InteractionResult.SUCCESS;
      }

      if (isDay) {
         player.displayClientMessage(Component.translatable("message.cozyhome.telescope.cant_use"), true);
      } else {
         int phase = world.getMoonPhase();
         String moonPhaseSymbol = this.getMoonSymbol(phase);
         Component moonPhaseName = Component.translatable(this.getMoonPhaseName(phase));
         Component moonPhaseFact = Component.translatable(this.getMoonPhaseFact(phase));
         Component message = Component.literal(moonPhaseSymbol).append(moonPhaseName).append(": ").append(moonPhaseFact);
         player.displayClientMessage(message, true);
      }

      return super.useWithoutItem(state, world, pos, player, hit);
   }

   private void sitDownAndAimFromPlayer(BlockState state, Level world, BlockPos pos, Player player) {
      if (!world.isClientSide && !(Boolean)state.getValue(TRIGGERED)) {
         if (world.getBlockEntity(pos) instanceof TelescopeBlockEntity telescopeBlockEntity) {
            telescopeBlockEntity.setYaw(getModelYawForPlayerYaw(state, player.getYRot()));
            telescopeBlockEntity.setPitch(-player.getXRot());
         }

         SeatEntity seat = new SeatEntity(ModEntities.SEAT_ENTITY, world);
         seat.setPos(pos.getX() + 0.5F, pos.getY(), pos.getZ() + 0.5F);
         seat.setYRot(player.getYRot());
         seat.absRotateTo(player.getYRot(), 0.0F);
         if (world.addFreshEntity(seat)) {
            if (!player.startRiding(seat)) {
               seat.remove(RemovalReason.DISCARDED);
            } else {
               world.setBlockAndUpdate(pos, (BlockState)state.setValue(TRIGGERED, true));
            }
         }
      }
   }

   public static float getModelYawForPlayerYaw(BlockState state, float playerYaw) {
      return playerYaw - getRenderBaseYaw(state);
   }

   private static float getRenderBaseYaw(BlockState state) {
      Direction facing = (Direction)state.getValue(FACING);

      return switch (facing) {
         case NORTH -> 0.0F;
         case SOUTH -> 180.0F;
         case WEST -> -90.0F;
         case EAST -> 90.0F;
         default -> 0.0F;
      };
   }

   private String getMoonSymbol(int phase) {
      return switch (phase) {
         case 0 -> "§9§l\ud83c\udf15§r ";
         case 1 -> "§9§l\ud83c\udf16§r ";
         case 2 -> "§9§l\ud83c\udf17§r ";
         case 3 -> "§9§l\ud83c\udf18§r ";
         case 4 -> "§9§l\ud83c\udf11§r ";
         case 5 -> "§9§l\ud83c\udf12§r ";
         case 6 -> "§9§l\ud83c\udf13§r ";
         case 7 -> "§9§l\ud83c\udf14§r ";
         default -> throw new IllegalStateException("Unexpected value: " + phase + " from cozyhome");
      };
   }

   private String getMoonPhaseFact(int phase) {
      return switch (phase) {
         case 0 -> randomText(getFullMoonFacts());
         case 1 -> randomText(WANING_GIBBOUS_FACTS);
         case 2 -> randomText(LAST_QUARTER_FACTS);
         case 3 -> randomText(WANING_CRESCENT_FACTS);
         case 4 -> randomText(NEW_MOON_FACTS);
         case 5 -> randomText(WAXING_CRESCENT_FACTS);
         case 6 -> randomText(FIRST_QUARTER_FACTS);
         case 7 -> randomText(WAXING_GIBBOUS_FACTS);
         default -> randomText(GENERAL_FACTS);
      };
   }

   private String getMoonPhaseName(int phase) {
      return switch (phase) {
         case 0 -> "message.cozyhome.telescope.full_moon";
         case 1 -> "message.cozyhome.telescope.waning_gibbous";
         case 2 -> "message.cozyhome.telescope.last_quarter";
         case 3 -> "message.cozyhome.telescope.waning_crescent";
         case 4 -> "message.cozyhome.telescope.new_moon";
         case 5 -> "message.cozyhome.telescope.waxing_crescent";
         case 6 -> "message.cozyhome.telescope.first_quarter";
         case 7 -> "message.cozyhome.telescope.waxing_gibbous";
         default -> throw new IllegalStateException("Unexpected value: " + phase);
      };
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag options) {
      super.appendHoverText(stack, context, tooltip, options);
      tooltip.add(CommonComponents.EMPTY);
      tooltip.add(Component.translatable("tooltip.cozyhome.interact_with_hand").withStyle(ChatFormatting.GRAY));
      tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.telescope_aim")));
      tooltip.add(Component.translatable("tooltip.cozyhome.interact_with_hand_while_sneaking_at_night").withStyle(ChatFormatting.GRAY));
      tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.lunar_tips")));
   }

   protected BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   protected BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   @Override
   public float getSeatRotation(BlockState state, Level world, BlockPos pos) {
      return ModProperties.setSeatRotationFromFacing(state) + 180.0F;
   }

   @Override
   public float getSeatHeight(BlockState state) {
      return 0.2F;
   }

   public static boolean isFacingMoon(Level world, BlockState state, BlockPos pos, float rawYaw, float pitch) {
      if (world.getBlockEntity(pos) instanceof TelescopeBlockEntity telescopeBlockEntity) {
         float yaw360 = (rawYaw % 360.0F + 360.0F) % 360.0F;
         long timeOfDay = world.getDayTime();
         float moonYawNeeded = timeOfDay < 18000L ? 270.0F : 90.0F;
         float moonPitchBasedOnTime = getMoonPitchFromTime(timeOfDay);
         boolean isYawCorrect = moonPitchBasedOnTime >= 85.0F || yaw360 >= moonYawNeeded - 5.0F && yaw360 <= moonYawNeeded + 5.0F;
         boolean isPitchCorrect = pitch >= moonPitchBasedOnTime - 5.0F && pitch <= moonPitchBasedOnTime + 5.0F;
         System.out
            .println(
               (isYawCorrect && isPitchCorrect)
                  + ", Yaw: "
                  + yaw360
                  + ", Pitch: "
                  + pitch
                  + ", Moon Yaw Needed: "
                  + moonYawNeeded
                  + ", Moon Pitch Needed: "
                  + moonPitchBasedOnTime
            );
         return isYawCorrect && isPitchCorrect;
      } else {
         return false;
      }
   }

   public static float getMoonYawFromTime(long timeOfDay) {
      timeOfDay %= 24000L;
      return (float)timeOfDay / 24000.0F * 360.0F;
   }

   public static float getMoonPitchFromTime(long timeOfDay) {
      timeOfDay %= 24000L;
      if (timeOfDay < 12775L || timeOfDay > 23225L) {
         return Float.NaN;
      } else if (timeOfDay <= 18000L) {
         float t = ((float)timeOfDay - 12775.0F) / 5225.0F;
         return t * 90.0F;
      } else {
         float t = ((float)timeOfDay - 18000.0F) / 5225.0F;
         return (1.0F - t) * 90.0F;
      }
   }
}
