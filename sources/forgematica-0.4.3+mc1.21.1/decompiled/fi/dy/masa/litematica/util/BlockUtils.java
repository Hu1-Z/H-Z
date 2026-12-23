package fi.dy.masa.litematica.util;

import com.google.common.base.Splitter;
import fi.dy.masa.litematica.schematic.conversion.SchematicConversionMaps;
import java.util.Iterator;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.Property;

public class BlockUtils {
   private static final Splitter COMMA_SPLITTER = Splitter.on(',');
   private static final Splitter EQUAL_SPLITTER = Splitter.on('=').limit(2);

   public static BlockState fixMirrorDoubleChest(BlockState state, Mirror mirror, ChestType type) {
      Direction facing = (Direction)state.getValue(ChestBlock.FACING);
      Axis axis = facing.getAxis();
      if (mirror == Mirror.FRONT_BACK) {
         state = (BlockState)state.setValue(ChestBlock.TYPE, type.getOpposite());
         if (axis == Axis.X) {
            state = (BlockState)state.setValue(ChestBlock.FACING, facing.getOpposite());
         }
      } else if (mirror == Mirror.LEFT_RIGHT) {
         state = (BlockState)state.setValue(ChestBlock.TYPE, type.getOpposite());
         if (axis == Axis.Z) {
            state = (BlockState)state.setValue(ChestBlock.FACING, facing.getOpposite());
         }
      }

      return state;
   }

   public static Optional<BlockState> getBlockStateFromString(String str, int minecraftDataVersion) {
      int index = str.indexOf("[");
      String blockName = index != -1 ? str.substring(0, index) : str;

      try {
         blockName = SchematicConversionMaps.updateBlockName(blockName, minecraftDataVersion);
         ResourceLocation id = ResourceLocation.tryParse(blockName);
         if (BuiltInRegistries.BLOCK.containsKey(id)) {
            Block block = (Block)BuiltInRegistries.BLOCK.get(id);
            BlockState state = block.defaultBlockState();
            if (index != -1 && str.length() > index + 4 && str.charAt(str.length() - 1) == ']') {
               StateDefinition<Block, BlockState> stateManager = block.getStateDefinition();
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
      } catch (Exception e) {
         return Optional.empty();
      }

      return Optional.empty();
   }

   public static <T extends Comparable<T>> BlockState getBlockStateWithProperty(BlockState state, Property<T> prop, Comparable<?> value) {
      return (BlockState)state.setValue(prop, value);
   }

   @Nullable
   public static <T extends Comparable<T>> T getPropertyValueByName(Property<T> prop, String valStr) {
      return (T)prop.getValue(valStr).orElse(null);
   }

   public static boolean blocksHaveSameProperties(BlockState state1, BlockState state2) {
      StateDefinition<Block, BlockState> stateManager1 = state1.getBlock().getStateDefinition();
      StateDefinition<Block, BlockState> stateManager2 = state2.getBlock().getStateDefinition();
      return stateManager1.getProperties().equals(stateManager2.getProperties());
   }

   public static Optional<Block> getBlockFromString(String str) {
      int index = str.indexOf("[");
      String blockName = index != -1 ? str.substring(0, index) : str;

      try {
         ResourceLocation id = ResourceLocation.tryParse(blockName);
         if (BuiltInRegistries.BLOCK.containsKey(id)) {
            Block block = (Block)BuiltInRegistries.BLOCK.get(id);
            return Optional.of(block);
         }
      } catch (Exception e) {
         return Optional.empty();
      }

      return Optional.empty();
   }

   public static Optional<TagKey<Block>> getBlockTagFromString(String str) {
      if (str.startsWith("#")) {
         try {
            String tagName = str.substring(1);
            ResourceLocation id = ResourceLocation.tryParse(tagName);
            TagKey<Block> blockTag = TagKey.create(Registries.BLOCK, id);
            return Optional.of(blockTag);
         } catch (Exception e) {
            return Optional.empty();
         }
      } else {
         return Optional.empty();
      }
   }
}
