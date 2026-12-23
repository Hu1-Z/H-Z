package fi.dy.masa.litematica.util;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.UnmodifiableIterator;
import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.data.EntitiesDataStorage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.RepeaterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ComparatorMode;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

public class PlacementHandler {
   public static final ImmutableSet<Property<?>> WHITELISTED_PROPERTIES = ImmutableSet.of(
      BlockStateProperties.INVERTED,
      BlockStateProperties.OPEN,
      BlockStateProperties.BELL_ATTACHMENT,
      BlockStateProperties.AXIS,
      BlockStateProperties.HALF,
      BlockStateProperties.ATTACH_FACE,
      new Property[]{
         BlockStateProperties.CHEST_TYPE,
         BlockStateProperties.MODE_COMPARATOR,
         BlockStateProperties.DOOR_HINGE,
         BlockStateProperties.FACING,
         BlockStateProperties.HORIZONTAL_FACING,
         BlockStateProperties.FACING_HOPPER,
         BlockStateProperties.ORIENTATION,
         BlockStateProperties.RAIL_SHAPE,
         BlockStateProperties.RAIL_SHAPE_STRAIGHT,
         BlockStateProperties.SLAB_TYPE,
         BlockStateProperties.STAIRS_SHAPE,
         BlockStateProperties.BITES,
         BlockStateProperties.DELAY,
         BlockStateProperties.NOTE,
         BlockStateProperties.ROTATION_16
      }
   );
   public static final ImmutableMap<Property<?>, ? extends Comparable<?>> BLACKLISTED_PROPERTIES = ImmutableMap.of(
      BlockStateProperties.WATERLOGGED, Boolean.FALSE, BlockStateProperties.POWERED, Boolean.FALSE
   );

   public static EasyPlaceProtocol getEffectiveProtocolVersion() {
      EasyPlaceProtocol protocol = (EasyPlaceProtocol)Configs.Generic.EASY_PLACE_PROTOCOL.getOptionListValue();
      if (protocol == EasyPlaceProtocol.AUTO) {
         if (Minecraft.getInstance().isLocalServer() || EntitiesDataStorage.getInstance().hasServuxServer() || DataManager.hasServuxServer()) {
            return EasyPlaceProtocol.V3;
         } else {
            return DataManager.isCarpetServer() ? EasyPlaceProtocol.V2 : EasyPlaceProtocol.SLAB_ONLY;
         }
      } else {
         return protocol;
      }
   }

   @Nullable
   public static BlockState applyPlacementProtocolToPlacementState(BlockState state, PlacementHandler.UseContext context) {
      EasyPlaceProtocol protocol = getEffectiveProtocolVersion();
      if (protocol == EasyPlaceProtocol.V3) {
         return applyPlacementProtocolV3(state, context);
      } else {
         return protocol == EasyPlaceProtocol.V2 ? applyPlacementProtocolV2(state, context) : state;
      }
   }

   public static BlockState applyPlacementProtocolV2(BlockState state, PlacementHandler.UseContext context) {
      int protocolValue = (int)(context.getHitVec().x - context.getPos().getX()) - 2;
      if (protocolValue < 0) {
         return state;
      }

      Optional<DirectionProperty> property = fi.dy.masa.malilib.util.game.BlockUtils.getFirstDirectionProperty(state);
      if (property.isPresent()) {
         state = applyDirectionProperty(state, context, property.get(), protocolValue);
         if (state == null) {
            return null;
         }
      } else if (state.hasProperty(BlockStateProperties.AXIS)) {
         Axis axis = Axis.VALUES[(protocolValue >> 1 & 3) % 3];
         if (BlockStateProperties.AXIS.getPossibleValues().contains(axis)) {
            state = (BlockState)state.setValue(BlockStateProperties.AXIS, axis);
         }
      }

      protocolValue >>>= 5;
      if (protocolValue > 0) {
         Block block = state.getBlock();
         if (block instanceof RepeaterBlock) {
            Integer delay = protocolValue;
            if (RepeaterBlock.DELAY.getPossibleValues().contains(delay)) {
               state = (BlockState)state.setValue(RepeaterBlock.DELAY, delay);
            }
         } else if (block instanceof ComparatorBlock) {
            state = (BlockState)state.setValue(ComparatorBlock.MODE, ComparatorMode.SUBTRACT);
         }
      }

      if (state.hasProperty(BlockStateProperties.HALF)) {
         state = (BlockState)state.setValue(BlockStateProperties.HALF, protocolValue > 0 ? Half.TOP : Half.BOTTOM);
      }

      return state;
   }

   public static <T extends Comparable<T>> BlockState applyPlacementProtocolV3(BlockState state, PlacementHandler.UseContext context) {
      int protocolValue = (int)(context.getHitVec().x - context.getPos().getX()) - 2;
      BlockState oldState = state;
      if (protocolValue < 0) {
         return oldState;
      }

      Optional<DirectionProperty> property = fi.dy.masa.malilib.util.game.BlockUtils.getFirstDirectionProperty(state);
      if (property.isPresent() && property.get() != BlockStateProperties.VERTICAL_DIRECTION) {
         state = applyDirectionProperty(state, context, property.get(), protocolValue);
         if (state == null) {
            return null;
         }

         if (Configs.Generic.EASY_PLACE_SP_VALIDATION.getBooleanValue()) {
            if (state.canSurvive(context.getWorld(), context.getPos())) {
               oldState = state;
            } else {
               state = oldState;
            }
         } else {
            oldState = state;
         }

         protocolValue >>>= 3;
      }

      protocolValue >>>= 1;
      List<Property<?>> propList = new ArrayList<>(state.getBlock().getStateDefinition().getProperties());
      propList.sort(Comparator.comparing(Property::getName));

      try {
         for (Property<?> p : propList) {
            if ((!property.isPresent() || !property.get().equals(p)) && WHITELISTED_PROPERTIES.contains(p) && !BLACKLISTED_PROPERTIES.containsKey(p)) {
               Property<T> prop = (Property<T>)p;
               List<T> list = new ArrayList<>(prop.getPossibleValues());
               list.sort(Comparable::compareTo);
               int requiredBits = Mth.log2(Mth.smallestEncompassingPowerOfTwo(list.size()));
               int bitMask = ~(-1 << requiredBits);
               int valueIndex = protocolValue & bitMask;
               if (valueIndex >= 0 && valueIndex < list.size()) {
                  T value = (T)list.get(valueIndex);
                  if (!state.getValue(prop).equals(value) && value != SlabType.DOUBLE) {
                     state = (BlockState)state.setValue(prop, value);
                     if (Configs.Generic.EASY_PLACE_SP_VALIDATION.getBooleanValue()) {
                        if (state.canSurvive(context.getWorld(), context.getPos())) {
                           oldState = state;
                        } else {
                           state = oldState;
                        }
                     } else {
                        oldState = state;
                     }
                  }

                  protocolValue >>>= requiredBits;
               }
            }
         }
      } catch (Exception e) {
         Litematica.LOGGER.warn("Exception trying to apply placement protocol value", e);
      }

      UnmodifiableIterator var16 = BLACKLISTED_PROPERTIES.keySet().iterator();

      while (var16.hasNext()) {
         Property<?> p = (Property<?>)var16.next();
         if (state.hasProperty(p)) {
            Property<T> prop = (Property<T>)p;
            state = (BlockState)state.setValue(prop, (Comparable)BLACKLISTED_PROPERTIES.get(p));
         }
      }

      if (state.hasProperty(BlockStateProperties.WATERLOGGED)
         && (
            oldState.hasProperty(BlockStateProperties.WATERLOGGED) && (Boolean)oldState.getValue(BlockStateProperties.WATERLOGGED)
               || oldState.getFluidState() != null && oldState.getFluidState().getType().isSame(Fluids.WATER)
         )) {
         state = (BlockState)state.setValue(BlockStateProperties.WATERLOGGED, true);
      }

      if (Configs.Generic.EASY_PLACE_SP_VALIDATION.getBooleanValue()) {
         return state.canSurvive(context.getWorld(), context.getPos()) ? state : null;
      } else {
         return state;
      }
   }

   private static BlockState applyDirectionProperty(BlockState state, PlacementHandler.UseContext context, DirectionProperty property, int protocolValue) {
      Direction facingOrig = (Direction)state.getValue(property);
      Direction facing = facingOrig;
      int decodedFacingIndex = (protocolValue & 15) >> 1;
      if (decodedFacingIndex == 6) {
         facing = facing.getOpposite();
      } else if (decodedFacingIndex >= 0 && decodedFacingIndex <= 5) {
         facing = Direction.from3DDataValue(decodedFacingIndex);
         if (!property.getPossibleValues().contains(facing)) {
            facing = context.getEntity().getDirection().getOpposite();
         }
      }

      if (facing != facingOrig && property.getPossibleValues().contains(facing)) {
         if (state.getBlock() instanceof BedBlock) {
            BlockPos headPos = context.pos.relative(facing);
            BlockPlaceContext ctx = context.getItemPlacementContext();
            if (!context.getWorld().getBlockState(headPos).canBeReplaced(ctx)) {
               return null;
            }
         }

         state = (BlockState)state.setValue(property, facing);
      }

      return state;
   }

   public static class UseContext {
      private final Level world;
      private final BlockPos pos;
      private final Direction side;
      private final Vec3 hitVec;
      private final LivingEntity entity;
      private final InteractionHand hand;
      @Nullable
      private final BlockPlaceContext itemPlacementContext;

      public UseContext(
         Level world, BlockPos pos, Direction side, Vec3 hitVec, LivingEntity entity, InteractionHand hand, @Nullable BlockPlaceContext itemPlacementContext
      ) {
         this.world = world;
         this.pos = pos;
         this.side = side;
         this.hitVec = hitVec;
         this.entity = entity;
         this.hand = hand;
         this.itemPlacementContext = itemPlacementContext;
      }

      public static PlacementHandler.UseContext from(BlockPlaceContext ctx, InteractionHand hand) {
         Vec3 pos = ctx.getClickLocation();
         return new PlacementHandler.UseContext(
            ctx.getLevel(), ctx.getClickedPos(), ctx.getClickedFace(), new Vec3(pos.x, pos.y, pos.z), ctx.getPlayer(), hand, ctx
         );
      }

      public Level getWorld() {
         return this.world;
      }

      public BlockPos getPos() {
         return this.pos;
      }

      public Direction getSide() {
         return this.side;
      }

      public Vec3 getHitVec() {
         return this.hitVec;
      }

      public LivingEntity getEntity() {
         return this.entity;
      }

      public InteractionHand getHand() {
         return this.hand;
      }

      @Nullable
      public BlockPlaceContext getItemPlacementContext() {
         return this.itemPlacementContext;
      }
   }
}
