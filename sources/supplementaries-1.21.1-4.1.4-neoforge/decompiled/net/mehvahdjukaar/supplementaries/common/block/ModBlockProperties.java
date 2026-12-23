package net.mehvahdjukaar.supplementaries.common.block;

import com.mojang.datafixers.util.Pair;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import net.mehvahdjukaar.moonlight.api.block.MimicBlockTile;
import net.mehvahdjukaar.moonlight.api.client.model.ModelDataKey;
import net.mehvahdjukaar.moonlight.api.fluids.MLBuiltinSoftFluids;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluid;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidStack;
import net.mehvahdjukaar.moonlight.api.fluids.FluidContainerList.Category;
import net.mehvahdjukaar.moonlight.api.platform.ForgeHelper;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BookPileBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SignPostBlockTile;
import net.mehvahdjukaar.supplementaries.common.items.components.BlackboardData;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.DecoBlocksCompat;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.HoneyBottleItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.WallSide;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ModBlockProperties {
   public static final BooleanProperty EXTENDING = BooleanProperty.create("extending");
   public static final BooleanProperty HAS_WATER = BooleanProperty.create("has_water");
   public static final BooleanProperty CONNECTED = BooleanProperty.create("connected");
   public static final BooleanProperty KNOT = BooleanProperty.create("knot");
   public static final BooleanProperty TIPPED = BooleanProperty.create("tipped");
   public static final BooleanProperty FLIPPED = BooleanProperty.create("flipped");
   public static final BooleanProperty AXIS_Y = BooleanProperty.create("axis_y");
   public static final BooleanProperty AXIS_X = BooleanProperty.create("axis_x");
   public static final BooleanProperty AXIS_Z = BooleanProperty.create("axis_z");
   public static final BooleanProperty LAVALOGGED = BooleanProperty.create("lavalogged");
   public static final BooleanProperty ANTIQUE = BooleanProperty.create("ye_olde");
   public static final BooleanProperty TREASURE = BooleanProperty.create("treasure");
   public static final BooleanProperty PACKED = BooleanProperty.create("packed");
   public static final BooleanProperty GLOWING = BooleanProperty.create("glowing");
   public static final BooleanProperty WATCHED = BooleanProperty.create("watched");
   public static final BooleanProperty CULLED = BooleanProperty.create("culled");
   public static final BooleanProperty HAS_BLOCK = BooleanProperty.create("has_block");
   public static final BooleanProperty ROTATING = BooleanProperty.create("rotating");
   public static final BooleanProperty ON_PRESSURE_PLATE = BooleanProperty.create("on_pressure_plate");
   public static final BooleanProperty TWO_FACED = BooleanProperty.create("two_faced");
   public static final BooleanProperty SLANTED = BooleanProperty.create("slanted");
   public static final BooleanProperty FLIP_TILE = BooleanProperty.create("flip_tile");
   public static final BooleanProperty DYED = BooleanProperty.create("dyed");
   public static final BooleanProperty OPEN_SIDES = BooleanProperty.create("open_sides");
   public static final EnumProperty<Rotation> ROTATE_TILE = EnumProperty.create("rotate_tile", Rotation.class);
   public static final IntegerProperty HOUR = IntegerProperty.create("hour", 0, 23);
   public static final IntegerProperty LIGHT_LEVEL_0_15 = IntegerProperty.create("light_level", 0, 15);
   public static final IntegerProperty LIGHT_LEVEL_5_15 = IntegerProperty.create("light_level", 5, 15);
   public static final IntegerProperty LIGHT_LEVEL_0_7 = IntegerProperty.create("light_level", 0, 7);
   public static final IntegerProperty WIND_STRENGTH = IntegerProperty.create("wind_strength", 0, 4);
   public static final IntegerProperty PANCAKES_1_8 = IntegerProperty.create("pancakes", 1, 8);
   public static final IntegerProperty ROTATION_4 = IntegerProperty.create("rotation", 0, 4);
   public static final IntegerProperty BURNING = IntegerProperty.create("burning", 0, 8);
   public static final IntegerProperty BOOKS = IntegerProperty.create("books", 1, 4);
   public static final IntegerProperty FINITE_FLUID_LEVEL = IntegerProperty.create("level", 1, 16);
   public static final IntegerProperty BALLS = IntegerProperty.create("balls", 1, 4);
   public static final IntegerProperty CONFETTI_AMOUNT = IntegerProperty.create("confetti_amount", 1, 4);
   public static final EnumProperty<ModBlockProperties.Topping> TOPPING = EnumProperty.create("topping", ModBlockProperties.Topping.class);
   public static final EnumProperty<ModBlockProperties.Winding> WINDING = EnumProperty.create("winding", ModBlockProperties.Winding.class);
   public static final EnumProperty<ModBlockProperties.PostType> POST_TYPE = EnumProperty.create("type", ModBlockProperties.PostType.class);
   public static final EnumProperty<ModBlockProperties.RakeDirection> RAKE_DIRECTION = EnumProperty.create("shape", ModBlockProperties.RakeDirection.class);
   public static final EnumProperty<ModBlockProperties.DisplayStatus> ITEM_STATUS = EnumProperty.create("item_status", ModBlockProperties.DisplayStatus.class);
   public static final EnumProperty<ModBlockProperties.Rune> RUNE = EnumProperty.create("rune", ModBlockProperties.Rune.class);
   public static final EnumProperty<ModBlockProperties.GrouperMatch> GROUPER_MATCH = EnumProperty.create("match", ModBlockProperties.GrouperMatch.class);
   public static final EnumProperty<ModBlockProperties.Bunting> NORTH_BUNTING = EnumProperty.create("north", ModBlockProperties.Bunting.class);
   public static final EnumProperty<ModBlockProperties.Bunting> SOUTH_BUNTING = EnumProperty.create("south", ModBlockProperties.Bunting.class);
   public static final EnumProperty<ModBlockProperties.Bunting> WEST_BUNTING = EnumProperty.create("west", ModBlockProperties.Bunting.class);
   public static final EnumProperty<ModBlockProperties.Bunting> EAST_BUNTING = EnumProperty.create("east", ModBlockProperties.Bunting.class);
   public static final ModelDataKey<BlockState> MIMIC = MimicBlockTile.MIMIC_KEY;
   public static final ModelDataKey<Boolean> FANCY = new ModelDataKey(Boolean.class);
   public static final ModelDataKey<Boolean> FRAMED = new ModelDataKey(Boolean.class);
   public static final ModelDataKey<Float> RENDER_OFFSET = new ModelDataKey(Float.class);
   public static final ModelDataKey<SignPostBlockTile.Sign> SIGN_UP = new ModelDataKey(SignPostBlockTile.Sign.class);
   public static final ModelDataKey<SignPostBlockTile.Sign> SIGN_DOWN = new ModelDataKey(SignPostBlockTile.Sign.class);
   public static final ModelDataKey<BlockState> FLOWER_0 = new ModelDataKey(BlockState.class);
   public static final ModelDataKey<BlockState> FLOWER_1 = new ModelDataKey(BlockState.class);
   public static final ModelDataKey<BlockState> FLOWER_2 = new ModelDataKey(BlockState.class);
   public static final ModelDataKey<ResourceKey<SoftFluid>> FLUID = new ModelDataKey(ResourceKey.class);
   public static final ModelDataKey<Integer> FLUID_COLOR = new ModelDataKey(Integer.class);
   public static final ModelDataKey<Float> FILL_LEVEL = new ModelDataKey(Float.class);
   public static final ModelDataKey<BlackboardData> BLACKBOARD = new ModelDataKey(BlackboardData.class);
   public static final ModelDataKey<BookPileBlockTile.BooksList> BOOKS_KEY = new ModelDataKey(BookPileBlockTile.BooksList.class);

   public enum Bunting implements StringRepresentable {
      NONE,
      ROPE,
      BUNTING;

      @Override
      public String toString() {
         return this.name().toLowerCase(Locale.ROOT);
      }

      public String getSerializedName() {
         return this.toString();
      }

      public boolean isConnected() {
         return this != NONE;
      }

      public boolean hasBunting() {
         return this == BUNTING;
      }
   }

   public enum DisplayStatus implements StringRepresentable {
      NONE,
      EMPTY,
      FULL;

      @Override
      public String toString() {
         return this.name().toLowerCase(Locale.ROOT);
      }

      public String getSerializedName() {
         return this.toString();
      }

      public boolean hasTile() {
         return this != NONE;
      }

      public boolean hasItem() {
         return this == FULL;
      }
   }

   public enum GrouperMatch implements StringRepresentable {
      NONE("none", 0),
      PARTIAL("partial", 7),
      FULL("full", 15);

      private final String name;
      public final int power;

      GrouperMatch(String name, int power) {
         this.name = name;
         this.power = power;
      }

      public String getSerializedName() {
         return this.name;
      }
   }

   public enum PostType implements StringRepresentable {
      POST("post", 4),
      PALISADE("palisade", 6),
      WALL("wall", 8),
      BEAM("beam", 10);

      private final String name;
      private final int width;
      private final float offset;

      PostType(String name, int width) {
         this.name = name;
         this.width = width;
         this.offset = (8.0F - width / 2.0F) / 16.0F;
      }

      @Nullable
      public static ModBlockProperties.PostType get(BlockState state) {
         return get(state, false);
      }

      @Nullable
      public static ModBlockProperties.PostType get(BlockState state, boolean needsFullHeight) {
         ModBlockProperties.PostType type = null;
         if (!state.is(ModTags.COLUMN_SHAPE_6X6) && (!CompatHandler.DECO_BLOCKS || !DecoBlocksCompat.isPalisade(state))) {
            if (state.is(ModTags.COLUMN_SHAPE_4X4)) {
               if (!state.hasProperty(BlockStateProperties.AXIS) || state.getValue(BlockStateProperties.AXIS) == Axis.Y) {
                  type = POST;
               }
            } else if (state.is(ModTags.COLUMN_SHAPE_8X8)) {
               if (state.getBlock() instanceof WallBlock && !(Boolean)state.getValue(WallBlock.UP)) {
                  if (needsFullHeight && (state.getValue(WallBlock.NORTH_WALL) == WallSide.LOW || state.getValue(WallBlock.WEST_WALL) == WallSide.LOW)) {
                     return null;
                  }

                  type = PALISADE;
               } else {
                  type = WALL;
               }
            } else if (state.is(ModTags.COLUMN_SHAPE_10X10)) {
               if (state.hasProperty(BlockStateProperties.ATTACHED) && (Boolean)state.getValue(BlockStateProperties.ATTACHED)) {
                  type = null;
               } else {
                  type = BEAM;
               }
            }
         } else {
            type = PALISADE;
         }

         return type;
      }

      public int getWidth() {
         return this.width;
      }

      public float getOffset() {
         return this.offset;
      }

      @Override
      public String toString() {
         return this.name;
      }

      public String getSerializedName() {
         return this.name;
      }

      public String getName() {
         return this.name;
      }
   }

   public enum RakeDirection implements StringRepresentable {
      NORTH_SOUTH("north_south", Direction.NORTH, Direction.SOUTH),
      EAST_WEST("east_west", Direction.EAST, Direction.WEST),
      SOUTH_EAST("south_east", Direction.SOUTH, Direction.EAST),
      SOUTH_WEST("south_west", Direction.SOUTH, Direction.WEST),
      NORTH_WEST("north_west", Direction.NORTH, Direction.WEST),
      NORTH_EAST("north_east", Direction.NORTH, Direction.EAST);

      private final List<Direction> directions;
      private final String name;

      RakeDirection(String name, Direction dir1, Direction dir2) {
         this.name = name;
         this.directions = Arrays.asList(dir1, dir2);
      }

      public static ModBlockProperties.RakeDirection fromDirections(List<Direction> directions) {
         for (ModBlockProperties.RakeDirection shape : values()) {
            if (new HashSet<>(shape.getDirections()).containsAll(directions)) {
               return shape;
            }
         }

         return directions.getFirst().getAxis() == Axis.Z ? NORTH_SOUTH : EAST_WEST;
      }

      @Override
      public String toString() {
         return this.name;
      }

      public String getSerializedName() {
         return this.name;
      }

      public List<Direction> getDirections() {
         return this.directions;
      }
   }

   public enum Rune implements StringRepresentable {
      A("a"),
      B("b"),
      C("c"),
      D("d"),
      E("e"),
      F("f"),
      G("g"),
      H("h"),
      I("i"),
      J("j"),
      K("k"),
      L("l"),
      M("m"),
      N("n"),
      O("o"),
      P("p"),
      Q("q"),
      R("r"),
      S("s"),
      T("t"),
      U("u"),
      V("v"),
      W("w"),
      X("x"),
      Y("y"),
      Z("z");

      private final String name;

      Rune(String name) {
         this.name = name;
      }

      public String getSerializedName() {
         return this.name;
      }
   }

   public enum Topping implements StringRepresentable {
      NONE("none"),
      HONEY("honey"),
      SYRUP("syrup"),
      CHOCOLATE("chocolate"),
      JAM("jam");

      private final String name;

      Topping(String name) {
         this.name = name;
      }

      @NotNull
      public static Pair<ModBlockProperties.Topping, Item> fromFluidItem(ItemStack item, Provider ra) {
         Pair<SoftFluidStack, Category> holder = SoftFluidStack.fromItem(item, ra);
         if (holder == null) {
            return Pair.of(NONE, null);
         } else {
            SoftFluidStack s = (SoftFluidStack)holder.getFirst();
            Category cat = (Category)holder.getSecond();
            if (!cat.isEmpty() && cat.getCapacity() == 1) {
               ModBlockProperties.Topping t = fromFluid(s);
               return t != NONE ? Pair.of(t, cat.getEmptyContainer()) : Pair.of(NONE, null);
            } else {
               return Pair.of(NONE, null);
            }
         }
      }

      public static ModBlockProperties.Topping fromFluid(SoftFluidStack stack) {
         if (stack.isEmpty()) {
            return NONE;
         } else if (stack.is(MLBuiltinSoftFluids.HONEY)) {
            return HONEY;
         } else {
            String name = ((ResourceKey)stack.getHolder().unwrapKey().orElseThrow()).location().getPath();
            if (name.contains("jam")) {
               return JAM;
            } else if (name.equals("chocolate")) {
               return CHOCOLATE;
            } else {
               return name.equals("syrup") ? SYRUP : NONE;
            }
         }
      }

      @NotNull
      public static Pair<ModBlockProperties.Topping, Item> fromItem(ItemStack item, Provider ra) {
         Pair<ModBlockProperties.Topping, Item> ff = fromFluidItem(item, ra);
         if (ff.getFirst() != NONE) {
            return ff;
         }

         ModBlockProperties.Topping t;
         if (item.is(Items.SWEET_BERRIES)) {
            t = JAM;
         } else if (item.is(ModTags.SYRUP)) {
            t = SYRUP;
         } else if (item.getItem() instanceof HoneyBottleItem) {
            t = HONEY;
         } else if (item.is(Items.COCOA_BEANS) && BuiltInRegistries.ITEM.getTag(ModTags.CHOCOLATE_BARS).isEmpty()) {
            t = CHOCOLATE;
         } else if (item.is(ModTags.CHOCOLATE_BARS)) {
            t = CHOCOLATE;
         } else {
            t = NONE;
         }

         return Pair.of(t, ForgeHelper.getCraftingRemainingItem(item).<Item>map(ItemStack::getItem).orElse(Items.AIR));
      }

      public String getSerializedName() {
         return this.name;
      }
   }

   public enum Winding implements StringRepresentable {
      NONE("none"),
      CHAIN("chain"),
      ROPE("rope");

      private final String name;

      Winding(String name) {
         this.name = name;
      }

      public String getSerializedName() {
         return this.name;
      }
   }
}
