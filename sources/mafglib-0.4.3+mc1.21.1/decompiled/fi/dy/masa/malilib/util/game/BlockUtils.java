package fi.dy.masa.malilib.util.game;

import com.google.common.base.Splitter;
import com.google.common.collect.UnmodifiableIterator;
import fi.dy.masa.malilib.data.MaLiLibTag;
import fi.dy.masa.malilib.util.StringUtils;
import fi.dy.masa.malilib.util.data.ResourceLocation;
import fi.dy.masa.malilib.util.game.wrap.NbtWrap;
import fi.dy.masa.malilib.util.game.wrap.RegistryUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluids;
import org.apache.commons.lang3.tuple.Pair;

public class BlockUtils {
   private static final Splitter COMMA_SPLITTER = Splitter.on(',');
   private static final Splitter EQUAL_SPLITTER = Splitter.on('=').limit(2);

   public static Optional<BlockState> getBlockStateFromString(String str) {
      int index = str.indexOf("[");
      String blockName = index != -1 ? str.substring(0, index) : str;
      ResourceLocation id = ResourceLocation.of(blockName);
      if (RegistryUtils.getBlockById(id) == null) {
         return Optional.empty();
      }

      Block block = RegistryUtils.getBlockById(id);
      BlockState state = block.defaultBlockState();
      StateDefinition<Block, BlockState> stateManager = block.getStateDefinition();
      if (index != -1 && str.length() > index + 4 && str.charAt(str.length() - 1) == ']') {
         String propStr = str.substring(index + 1, str.length() - 1);

         for (String propAndVal : COMMA_SPLITTER.split(propStr)) {
            Iterator<String> valIter = EQUAL_SPLITTER.split(propAndVal).iterator();
            if (valIter.hasNext()) {
               Property<?> prop = stateManager.getProperty(valIter.next());
               if (prop != null && valIter.hasNext()) {
                  Comparable<?> val = getPropertyValueByName((Property<Comparable<?>>)prop, valIter.next());
                  if (val != null) {
                     state = getBlockStateWithProperty(state, prop, val);
                  }
               }
            }
         }
      }

      return Optional.of(state);
   }

   public static CompoundTag getBlockStateTagFromString(String stateString) {
      int index = stateString.indexOf("[");
      String blockName = index != -1 ? stateString.substring(0, index) : stateString;
      CompoundTag tag = new CompoundTag();
      NbtWrap.putString(tag, "Name", blockName);
      if (index != -1 && stateString.length() > index + 4 && stateString.charAt(stateString.length() - 1) == ']') {
         CompoundTag propsTag = new CompoundTag();
         String propStr = stateString.substring(index + 1, stateString.length() - 1);

         for (String propAndVal : COMMA_SPLITTER.split(propStr)) {
            Iterator<String> valIter = EQUAL_SPLITTER.split(propAndVal).iterator();
            if (valIter.hasNext()) {
               String propName = valIter.next();
               if (valIter.hasNext()) {
                  String valStr = valIter.next();
                  NbtWrap.putString(propsTag, propName, valStr);
               }
            }
         }

         NbtWrap.putTag(tag, "Properties", propsTag);
      }

      return tag;
   }

   public static String getBlockStateStringFromTag(CompoundTag stateTag) {
      String name = NbtWrap.getString(stateTag, "Name");
      if (!NbtWrap.containsCompound(stateTag, "Properties")) {
         return name;
      }

      CompoundTag propTag = NbtWrap.getCompound(stateTag, "Properties");
      ArrayList<Pair<String, String>> props = new ArrayList<>();

      for (String key : NbtWrap.getKeys(propTag)) {
         props.add(Pair.of(key, NbtWrap.getString(propTag, key)));
      }

      int size = props.size();
      if (size <= 0) {
         return name;
      }

      props.sort(Comparator.comparing(Pair::getLeft));
      StringBuilder sb = new StringBuilder();
      sb.append(name).append('[');
      Pair<String, String> pair = props.get(0);
      sb.append((String)pair.getLeft()).append('=').append((String)pair.getRight());

      for (int i = 1; i < size; i++) {
         pair = props.get(i);
         sb.append(',').append((String)pair.getLeft()).append('=').append((String)pair.getRight());
      }

      sb.append(']');
      return sb.toString();
   }

   public static <T extends Comparable<T>> BlockState getBlockStateWithProperty(BlockState state, Property<T> prop, Comparable<?> value) {
      return (BlockState)state.setValue(prop, value);
   }

   @Nullable
   public static <T extends Comparable<T>> T getPropertyValueByName(Property<T> prop, String valStr) {
      return (T)prop.getValue(valStr).orElse(null);
   }

   public static Optional<Direction> getFirstPropertyFacingValue(BlockState state) {
      Optional<DirectionProperty> propOptional = getFirstDirectionProperty(state);
      return propOptional.map(directionProperty -> Direction.from3DDataValue(((Direction)state.getValue(directionProperty)).get3DDataValue()));
   }

   public static Optional<DirectionProperty> getFirstDirectionProperty(BlockState state) {
      for (Property<?> prop : state.getProperties()) {
         if (prop instanceof DirectionProperty) {
            return Optional.of((DirectionProperty)prop);
         }
      }

      return Optional.empty();
   }

   public static List<String> getFormattedBlockStateProperties(BlockState state) {
      return getFormattedBlockStateProperties(state, ": ");
   }

   public static List<String> getFormattedBlockStateProperties(BlockState state, String separator) {
      Collection<Property<?>> properties = state.getProperties();
      if (properties.size() > 0) {
         List<String> lines = new ArrayList<>();

         try {
            for (Property<?> prop : properties) {
               Comparable<?> val = state.getValue(prop);
               String key;
               if (prop instanceof BooleanProperty) {
                  key = val.equals(Boolean.TRUE) ? "malilib.label.block_state_properties.boolean.true" : "malilib.label.block_state_properties.boolean.false";
               } else if (prop instanceof DirectionProperty) {
                  key = "malilib.label.block_state_properties.direction";
               } else if (prop instanceof EnumProperty<?> enumProperty) {
                  if (enumProperty.getValueClass().equals(FrontAndTop.class)) {
                     key = "malilib.label.block_state_properties.orientation";
                  } else {
                     key = "malilib.label.block_state_properties.enum";
                  }
               } else if (prop instanceof IntegerProperty) {
                  key = "malilib.label.block_state_properties.integer";
               } else {
                  key = "malilib.label.block_state_properties.generic";
               }

               lines.add(StringUtils.translate(key, prop.getName(), separator, val.toString().toLowerCase()));
            }
         } catch (Exception var9) {
         }

         return lines;
      } else {
         return Collections.emptyList();
      }
   }

   public static boolean isFluidBlock(BlockState state) {
      return !state.getFluidState().equals(Fluids.EMPTY.defaultFluidState());
   }

   public static boolean isFluidSourceBlock(BlockState state) {
      return state.getBlock() instanceof LiquidBlock && state.getFluidState().getAmount() == 8;
   }

   @Nullable
   public static Direction getPropertyFacingValue(BlockState state) {
      return state.hasProperty(BlockStateProperties.FACING) ? (Direction)state.getValue(BlockStateProperties.FACING) : null;
   }

   @Nullable
   public static Direction getPropertyHopperFacingValue(BlockState state) {
      return state.hasProperty(BlockStateProperties.FACING_HOPPER) ? (Direction)state.getValue(BlockStateProperties.FACING_HOPPER) : null;
   }

   @Nullable
   public static Direction getPropertyHorizontalFacingValue(BlockState state) {
      return state.hasProperty(BlockStateProperties.HORIZONTAL_FACING) ? (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING) : null;
   }

   @Nullable
   public static FrontAndTop getPropertyOrientationValue(BlockState state) {
      return state.hasProperty(BlockStateProperties.ORIENTATION) ? (FrontAndTop)state.getValue(BlockStateProperties.ORIENTATION) : null;
   }

   @Nullable
   public static Direction getPropertyOrientationFacing(BlockState state) {
      FrontAndTop o = getPropertyOrientationValue(state);
      return o != null ? o.front() : null;
   }

   @Nullable
   public static Direction getPropertyOrientationRotation(BlockState state) {
      FrontAndTop o = getPropertyOrientationValue(state);
      return o != null ? o.top() : null;
   }

   public static boolean isFacingValidForDirection(ItemStack stack, Direction facing) {
      Item item = stack.getItem();
      if (!stack.isEmpty() && item instanceof BlockItem) {
         Block block = ((BlockItem)item).getBlock();
         BlockState state = block.defaultBlockState();

         for (Property<?> prop : state.getProperties()) {
            if (prop instanceof DirectionProperty) {
               return ((DirectionProperty)prop).getPossibleValues().contains(facing);
            }
         }
      }

      return false;
   }

   public static int getDirectionFacingIndex(ItemStack stack, Direction facing) {
      return isFacingValidForDirection(stack, facing) ? facing.get3DDataValue() : -1;
   }

   public static boolean isFacingValidForOrientation(ItemStack stack, Direction facing) {
      Item item = stack.getItem();
      if (!stack.isEmpty() && item instanceof BlockItem) {
         Block block = ((BlockItem)item).getBlock();
         BlockState state = block.defaultBlockState();
         return state.hasProperty(BlockStateProperties.ORIENTATION);
      } else {
         return false;
      }
   }

   public static int getOrientationFacingIndex(ItemStack stack, Direction facing) {
      if (stack.getItem() instanceof BlockItem blockItem) {
         BlockState defaultState = blockItem.getBlock().defaultBlockState();
         if (defaultState.hasProperty(BlockStateProperties.ORIENTATION)) {
            List<FrontAndTop> list = Arrays.stream(FrontAndTop.values()).toList();

            for (int i = 0; i < list.size(); i++) {
               FrontAndTop o = list.get(i);
               if (o.front().equals(facing)) {
                  return i;
               }
            }
         }
      }

      return -1;
   }

   public static Set<Integer> getDisabledSlots(CrafterBlockEntity ce) {
      Set<Integer> list = new HashSet<>();
      if (ce != null) {
         for (int i = 0; i < 9; i++) {
            if (ce.isSlotDisabled(i)) {
               list.add(i);
            }
         }
      }

      return list;
   }

   public static void setStackNbt(@Nonnull ItemStack stack, @Nonnull BlockEntity be, @Nonnull RegistryAccess registry) {
      CompoundTag nbt = be.saveCustomOnly(registry);
      BlockItem.setBlockEntityData(stack, be.getType(), nbt);
      stack.applyComponents(be.collectComponents());
   }

   public static boolean isInSameGroup(BlockState left, BlockState right) {
      UnmodifiableIterator var2 = MaLiLibTag.Blocks.REPLACEABLE_GROUPS.iterator();

      while (var2.hasNext()) {
         TagKey<Block> tagKey = (TagKey<Block>)var2.next();
         if (left.is(tagKey) && right.is(tagKey)) {
            return true;
         }
      }

      return false;
   }

   public static boolean matchPropertiesOnly(BlockState left, BlockState right) {
      return compareProperties(left, right) && compareProperties(right, left);
   }

   public static <T extends Comparable<T>> boolean compareProperties(BlockState state, BlockState otherState) {
      for (Property<?> entry : state.getProperties()) {
         Property<T> p = (Property<T>)entry;
         if (!otherState.hasProperty(p)) {
            return false;
         }

         T value = (T)state.getValue(p);
         if (!value.equals(otherState.getValue(p))) {
            return false;
         }
      }

      return true;
   }
}
