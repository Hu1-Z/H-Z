package com.concorddeco.client.guide;

import com.concorddeco.block.AlphaContainerBlock;
import com.concorddeco.block.BedDecorationBlock;
import com.concorddeco.block.BrunoSpiralBlock;
import com.concorddeco.block.BussolBlock;
import com.concorddeco.block.CamoNetBlock;
import com.concorddeco.block.DecoStructureBlock;
import com.concorddeco.block.DugoutCandleBlock;
import com.concorddeco.block.FieldKitchenBlock;
import com.concorddeco.block.HandheldDecoItem;
import com.concorddeco.block.HatchBlock;
import com.concorddeco.block.KeroseneLampBlock;
import com.concorddeco.block.LeaningWirePostBlock;
import com.concorddeco.block.NakatBlock;
import com.concorddeco.block.PaintWorkbenchBlock;
import com.concorddeco.block.PaintableBlock;
import com.concorddeco.block.PeriscopeHoleBlock;
import com.concorddeco.block.PeriscopePartBlock;
import com.concorddeco.block.ReinforcedDoorBlock;
import com.concorddeco.block.RowBlock;
import com.concorddeco.block.StereotrubaBlock;
import com.concorddeco.block.VerticalSlabBlock;
import com.concorddeco.block.VerticalStairBlock;
import com.concorddeco.block.WeaponBoxBlock;
import com.concorddeco.block.WideHatchBlock;
import com.concorddeco.block.WirePostBlock;
import com.concorddeco.block.WireStakeBlock;
import com.concorddeco.block.WorkbenchBlock;
import com.concorddeco.block.entity.WeaponBoxBlockEntity;
import com.concorddeco.camonet.DrapedNet;
import com.concorddeco.camonet.NetDraper;
import com.concorddeco.client.clutter.ClutterClient;
import com.concorddeco.clutter.ClutterGenerator;
import com.concorddeco.clutter.Decal;
import com.concorddeco.dugout.DugoutGenerator;
import com.concorddeco.dugout.DugoutLayout;
import com.concorddeco.dugout.Lining;
import com.concorddeco.init.Category;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.init.ModBlocks;
import com.concorddeco.init.ModItems;
import com.concorddeco.item.BarbedWireItem;
import com.concorddeco.item.ClutterToolItem;
import com.concorddeco.item.DugoutToolItem;
import com.concorddeco.platform.Recipes;
import com.concorddeco.recipe.ModRecipes;
import com.concorddeco.recipe.UnwindRecipe;
import com.concorddeco.recipe.WholeIngredient;
import com.concorddeco.util.Gunnery;
import com.concorddeco.util.WorkbenchCrafting;
import com.concorddeco.wire.Wire;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

final class GuideLibrary {
   private static final String PREFIX = "guide.concord_deco.";
   private static final Direction FACING = Direction.NORTH;
   private static final BlockPos ROOM_SLAB = new BlockPos(-2, 1, -1);
   private static final BlockPos ROOM_CRATE = new BlockPos(1, 1, 2);
   private static final BlockPos ROOM_NEWCOMER = new BlockPos(1, 1, -1);
   private static final Direction ROOM_FACING = Direction.NORTH;
   private static final BlockPos TRENCH_SLUMP = new BlockPos(-1, 1, 1);
   private static final BlockPos TRENCH_HEAP = new BlockPos(-3, 1, 0);
   private static final int[] BRACKETS = new int[]{-2, 0, 2};
   private static final double BUSSOL_EYE = 1.6875;
   private static final double STEREO_EYE = 1.8125;
   private static final float[] BINOCULAR_POWERS = new float[]{2.0F, 4.0F, 6.0F, 8.0F, 12.0F, 16.0F};
   private static final float[] MOUNTED_POWERS = new float[]{2.0F, 4.0F, 6.0F, 8.0F, 12.0F, 16.0F, 20.0F};

   private GuideLibrary() {
   }

   static boolean hasGuide(ItemStack stack) {
      return !stack.isEmpty() && (DecoBlock.of(stack.getItem()) != null || ModItems.isWorkbenchItem(stack.getItem()) || stack.is(ModItems.GUIDE_BOOK.get()));
   }

   static List<GuideScene> scenesFor(ItemStack stack) {
      List<GuideScene> scenes = new ArrayList<>();
      DecoBlock block = DecoBlock.of(stack.getItem());
      if (block != null) {
         scenes.add(placement(block, stack));
         Block real = block.get();
         if (real instanceof AlphaContainerBlock) {
            scenes.add(alphaContainer(block));
         } else if (block.isContainer()) {
            scenes.add(container(block));
         }

         if (block.isStackable()) {
            scenes.add(stack(block, stack));
         }

         if (block.isScattered()) {
            scenes.add(scatter(block, stack));
         }

         if (block.isBarrier()) {
            scenes.add(barrier(block));
         }

         if (real instanceof ReinforcedDoorBlock) {
            scenes.add(doorValve(block));
            scenes.add(doorOpen(block));
         }

         if (block.isBlastproof()) {
            scenes.add(blastproof(block));
         }

         if (block.buildingTextures() != null) {
            scenes.add(variants(block));
         }

         if (real instanceof SlabBlock) {
            scenes.add(slab(block, stack));
         } else if (real instanceof VerticalSlabBlock) {
            scenes.add(verticalSlab(block, stack));
         } else if (real instanceof StairBlock) {
            scenes.add(stairs(block, stack));
         } else if (real instanceof VerticalStairBlock) {
            scenes.add(verticalStairs(block, stack));
         }

         if (real instanceof WideHatchBlock) {
            scenes.add(wideHatch(block, stack));
         }

         if (real instanceof HatchBlock) {
            scenes.add(hatchOpen(block, stack));
            scenes.add(hatchMount(block, stack));
         }

         if (real instanceof RowBlock) {
            scenes.add(row(block, stack));
         }

         if (real instanceof BedDecorationBlock) {
            scenes.add(bed(block));
         }

         if (real instanceof WorkbenchBlock) {
            scenes.add(workbench(block));
         }

         if (real instanceof PaintWorkbenchBlock) {
            scenes.add(paintAge(block));
            scenes.add(paintDye(block));
            scenes.add(paintCamo(ModBlocks.CAMO_NET_STANDARD, ModBlocks.CAMO_NET_DESERT, Items.YELLOW_DYE));
         }

         if (real instanceof PeriscopePartBlock || real instanceof PeriscopeHoleBlock) {
            scenes.add(periscopeBuild());
            scenes.add(periscopeLook());
            scenes.add(periscopeBreak());
         }

         if (real instanceof WeaponBoxBlock) {
            scenes.add(weaponBoxOpen(block));
            scenes.add(weaponBoxItems(block));
         }

         if (real instanceof FieldKitchenBlock) {
            scenes.add(fieldKitchen(block));
         }

         if (real instanceof NakatBlock) {
            scenes.add(nakatPlace(block, stack));
            scenes.add(nakatBlast(block));
         }

         if (real instanceof KeroseneLampBlock) {
            scenes.add(lampToggle(block));
            scenes.add(lampWick(block));
         }

         if (real instanceof DugoutCandleBlock) {
            scenes.add(candle(block));
         }

         if (real instanceof CamoNetBlock) {
            scenes.add(camoPattern(block));
            scenes.add(camoKinds(block));
            scenes.add(
               paintCamo(
                  block,
                  block == ModBlocks.CAMO_NET_DESERT ? ModBlocks.CAMO_NET_WINTER : ModBlocks.CAMO_NET_DESERT,
                  block == ModBlocks.CAMO_NET_DESERT ? Items.WHITE_DYE : Items.YELLOW_DYE
               )
            );
         }

         if (real instanceof PaintableBlock) {
            scenes.add(paintColors(block));
         }

         if (real instanceof BussolBlock) {
            scenes.add(bussolLook(block));
            scenes.add(bussolLay(block));
         }

         if (real instanceof StereotrubaBlock) {
            scenes.add(stereotruba(block));
         }

         if (real instanceof LeaningWirePostBlock) {
            scenes.add(wireLeaning(block));
         } else if (real instanceof WireStakeBlock) {
            scenes.add(bracketPlace(block, stack));
            scenes.add(bracketFork(block));
            scenes.add(bracketHorns(block));
         } else if (real instanceof WirePostBlock) {
            scenes.add(wireString(block));
            scenes.add(wirePatterns(block));
            scenes.add(wireHarm(block));
            scenes.add(wireCut(block));
         }

         if (real instanceof BrunoSpiralBlock) {
            scenes.add(spiralAngle(block, stack));
            scenes.add(spiralHarm(block));
            scenes.add(spiralCut(block));
         }

         if (block == ModBlocks.BARBED_WIRE_SPOOL) {
            spoolUnwind().ifPresent(scenes::add);
         }

         if (stack.getItem() instanceof HandheldDecoItem handheld) {
            scenes.add(handheld(handheld.kind(), stack));
         }
      } else if (stack.is(ModItems.BINOCULARS.get())) {
         scenes.add(binoculars(stack));
      } else if (stack.is(ModItems.ARTILLERY_NOTEBOOK.get())) {
         scenes.add(notebook(stack));
         scenes.add(bussolLay(ModBlocks.BUSSOL));
      } else if (stack.is(ModItems.BARBED_WIRE.get())) {
         scenes.add(wireString(ModBlocks.WOODEN_WIRE_POST));
         scenes.add(wirePatterns(ModBlocks.CONCRETE_WIRE_POST));
         scenes.add(wireHarm(ModBlocks.WOODEN_WIRE_POST));
         scenes.add(wireCut(ModBlocks.WOODEN_WIRE_POST));
         spoolUnwind().ifPresent(scenes::add);
      } else if (stack.is(ModItems.DOOR_VALVE.get())) {
         scenes.add(doorValve(ModBlocks.REINFORCED_DOOR));
         scenes.add(doorOpen(ModBlocks.REINFORCED_DOOR));
      } else if (stack.is(ModItems.WIRE_CUTTERS.get())) {
         scenes.add(wireCut(ModBlocks.CONCRETE_WIRE_POST));
         scenes.add(spiralCut(ModBlocks.BRUNO_SPIRAL));
      } else if (stack.is(ModItems.CLUTTER_TOOL.get())) {
         scenes.add(clutter(stack));
         scenes.add(clutterAgain(stack));
         scenes.add(dugoutClutter(stack));
      } else if (stack.is(ModItems.DUGOUT_TOOL.get())) {
         scenes.add(dugout(stack));
         scenes.add(dugoutWalls(stack));
         scenes.add(dugoutClutter(new ItemStack((ItemLike)ModItems.CLUTTER_TOOL.get())));
      } else if (stack.is(ModItems.CAMO_NET_TOOL.get())) {
         scenes.add(netDrape(stack));
         scenes.add(netRemove(stack));
      } else if (stack.is(ModItems.TAUT_CAMO_NET_TOOL.get())) {
         scenes.add(netTaut(stack));
         scenes.add(netRemove(stack));
      } else if (stack.is(ModItems.GUIDE_BOOK.get())) {
         scenes.add(guideBook(stack));
      }

      craft(stack).ifPresent(scenes::add);
      return scenes;
   }

   private static GuideScene placement(DecoBlock block, ItemStack stack) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.placement"));
      AABB bounds = bounds(block);
      plateAround(b, bounds, 1, 1);
      int t = b.now();
      b.add(new GuideScene.Input(new Vec3(0.5, 0.0, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(30));
      b.add(structure(block, BlockPos.ZERO, UnaryOperator.identity()).from(t + 12));
      b.frame(bounds);
      b.add(new GuideScene.Callout(tr("placement.place"), top(bounds), -854017).<GuideScene.Element>from(t + 22).lasting(80));
      int dims = t + 30;
      Vec3 corner = new Vec3(bounds.maxX, 0.0, bounds.minZ);
      b.add(
         new GuideScene.Dimension(new Vec3(bounds.minX, 0.0, bounds.minZ), corner, new Vec3(0.0, 0.0, -0.6), size(bounds.getXsize()))
            .<GuideScene.Element>from(dims)
            .lasting(80)
      );
      b.add(
         new GuideScene.Dimension(corner, new Vec3(bounds.maxX, 0.0, bounds.maxZ), new Vec3(0.6, 0.0, 0.0), size(bounds.getZsize()))
            .<GuideScene.Element>from(dims + 6)
            .lasting(74)
      );
      b.add(
         new GuideScene.Dimension(corner, new Vec3(bounds.maxX, bounds.maxY, bounds.minZ), new Vec3(0.45, 0.0, -0.45), size(bounds.maxY))
            .<GuideScene.Element>from(dims + 12)
            .lasting(68)
      );
      b.wait(112);
      if (block.get() instanceof DecoStructureBlock structure && structure.decoShape().cellCount() > 1) {
         t = b.now();
         int cells = structure.decoShape().cellCount();
         BlockPos min = null;
         BlockPos max = null;

         for (int cell = 0; cell < cells; cell++) {
            BlockPos offset = structure.decoShape().offset(FACING, cell);
            min = min == null
               ? offset
               : new BlockPos(Math.min(min.getX(), offset.getX()), Math.min(min.getY(), offset.getY()), Math.min(min.getZ(), offset.getZ()));
            max = max == null
               ? offset
               : new BlockPos(Math.max(max.getX(), offset.getX()), Math.max(max.getY(), offset.getY()), Math.max(max.getZ(), offset.getZ()));
            b.add(new GuideScene.Outline(new AABB(offset).deflate(0.02), -6101761).<GuideScene.Element>from(t + cell * 3).lasting(90));
         }

         b.add(
            new GuideScene.Callout(
                  tr("placement.cells", cells, max.getX() - min.getX() + 1, max.getY() - min.getY() + 1, max.getZ() - min.getZ() + 1), top(bounds), -6101761
               )
               .<GuideScene.Element>from(t + 6)
               .lasting(90)
         );
         b.wait(100);
         t = b.now();
         b.add(new GuideScene.Outline(bounds.inflate(0.05), -22374).<GuideScene.Element>from(t).lasting(70));
         b.add(new GuideScene.Callout(tr("placement.whole"), top(bounds), -22374).<GuideScene.Element>from(t + 4).lasting(70));
         b.wait(80);
      }

      if (block.headroom() > 0) {
         t = b.now();
         AABB column = new AABB(
            Mth.floor(bounds.minX + 0.001), 0.0, Mth.floor(bounds.minZ + 0.001), Mth.ceil(bounds.maxX - 0.001), block.headroom(), Mth.ceil(bounds.maxZ - 0.001)
         );
         b.frame(column);
         b.add(new GuideScene.Outline(column.deflate(0.02), -7275).<GuideScene.Element>from(t).lasting(90));
         b.add(new GuideScene.Callout(tr("placement.headroom", block.headroom()), top(column), -7275).<GuideScene.Element>from(t + 4).lasting(86));
         b.wait(100);
      }

      t = b.now();
      b.add(new GuideScene.Callout(Component.translatable(block.tooltipKey()), top(bounds), -854017).<GuideScene.Element>from(t).lasting(90));
      if (isPlainDecor(block)) {
         b.add(new GuideScene.Callout(tr("placement.decor"), null, -5256986).<GuideScene.Element>from(t + 20).lasting(70));
      }

      b.wait(95);
      return b.build();
   }

   private static GuideScene container(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.container"));
      AABB bounds = bounds(block);
      plateAround(b, bounds, 1, 1);
      b.add(structure(block, BlockPos.ZERO, UnaryOperator.identity()).from(b.now()));
      b.frame(bounds);
      b.wait(16);
      int t = b.now();
      Vec3 top = top(bounds);
      b.add(new GuideScene.Input(top, GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(40));
      b.add(
         new GuideScene.Popup(
               top,
               Component.translatable(block.containerNameKey()),
               new ItemStack(block),
               162,
               block.containerRows() * 18,
               GuidePopups.chest(block.containerRows(), sampleItems(block))
            )
            .<GuideScene.Element>from(t + 10)
            .lasting(150)
      );
      b.add(
         new GuideScene.Callout(tr("container.open", block.containerSize(), block.containerRows()), top, -854017).<GuideScene.Element>from(t + 14).lasting(80)
      );
      b.add(new GuideScene.Callout(tr("container.spill"), top, -5256986).<GuideScene.Element>from(t + 90).lasting(70));
      b.wait(170);
      return b.build();
   }

   private static GuideScene alphaContainer(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.alpha"));
      AABB one = bounds(block);
      BlockPos left = new BlockPos(-2, 0, 0);
      BlockPos right = new BlockPos(2, 0, 0);
      AABB both = one.move(left).minmax(one.move(right));
      plateAround(b, both, 1, 1);
      b.add(structure(block, left, UnaryOperator.identity()).from(b.now()));
      b.add(structure(block, right, UnaryOperator.identity()).from(b.now() + 6));
      b.frame(both);
      b.wait(20);
      Vec3 topLeft = top(one.move(left));
      Vec3 topRight = top(one.move(right));
      List<ItemStack> ender = List.of(
         new ItemStack(Items.ENDER_PEARL, 16),
         new ItemStack(Items.DIAMOND, 5),
         new ItemStack(Items.EMERALD, 12),
         new ItemStack(Items.GOLDEN_APPLE, 2),
         new ItemStack(Items.NAME_TAG),
         new ItemStack(Items.EXPERIENCE_BOTTLE, 10),
         new ItemStack(Items.ENDER_EYE, 3)
      );
      Component title = Component.translatable("container.enderchest");
      int t = b.now();
      b.add(new GuideScene.Input(topLeft, GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(36));
      GuideScene.Popup first = b.add(
         new GuideScene.Popup(topLeft, title, new ItemStack(Items.ENDER_CHEST), 162, 54, GuidePopups.chest(3, ender))
            .<GuideScene.Element>from(t + 10)
            .lasting(70)
      );
      first.accent = -2702593;
      b.add(new GuideScene.Callout(tr("alpha.ender"), topLeft, -2702593).<GuideScene.Element>from(t + 14).lasting(80));
      b.wait(90);
      t = b.now();
      GuideScene.Path link = b.add(
         new GuideScene.Path(-2702593, topLeft.add(0.0, 0.2, 0.0), topLeft.add(topRight).scale(0.5).add(0.0, 1.4, 0.0), topRight.add(0.0, 0.2, 0.0))
            .<GuideScene.Element>from(t)
            .lasting(130)
      );
      link.grow = 20.0F;
      b.add(new GuideScene.Input(topRight, GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t + 20).lasting(36));
      GuideScene.Popup second = b.add(
         new GuideScene.Popup(topRight, title, new ItemStack(Items.ENDER_CHEST), 162, 54, GuidePopups.chest(3, ender))
            .<GuideScene.Element>from(t + 30)
            .lasting(100)
      );
      second.accent = -2702593;
      b.add(new GuideScene.Callout(tr("alpha.same"), topRight, -2702593).<GuideScene.Element>from(t + 34).lasting(90));
      b.wait(130);
      return b.build();
   }

   private static GuideScene stack(DecoBlock block, ItemStack stack) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.stack"));
      DecoStructureBlock structure = (DecoStructureBlock)block.get();
      AABB bounds = bounds(block);
      double height = structure.decoShape().extent(FACING).maxY;
      int limit = structure.countProperty() == null ? 1 : structure.countProperty().getPossibleValues().size();
      plateAround(b, bounds, 1, 1);
      b.add(structure(block, BlockPos.ZERO, UnaryOperator.identity()).from(b.now()));
      b.frame(bounds.expandTowards(0.0, height * (limit - 1), 0.0));
      b.wait(16);
      int first = b.now();

      for (int layer = 1; layer < limit; layer++) {
         int t = b.now();
         Vec3 aim = new Vec3(bounds.getCenter().x, layer * height, bounds.getCenter().z);
         b.add(new GuideScene.Input(aim, GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(24));
         GuideScene.Blocks next = structure(block, BlockPos.ZERO, UnaryOperator.identity());
         GuideScene.Blocks raised = GuideScene.Blocks.empty(new Vec3(0.0, layer * height, 0.0));

         for (int i = 0; i < next.states.size(); i++) {
            raised.add(next.states.get(i), next.offsets.get(i));
         }

         raised.dropHeight = 0.8F;
         b.add(raised.from(t + 10));
         b.wait(28);
      }

      Vec3 top = new Vec3(bounds.getCenter().x, limit * height, bounds.getCenter().z);
      b.add(new GuideScene.Callout(tr("stack.how", limit), top, -854017).<GuideScene.Element>from(first + 4).lasting(Math.max(90, b.now() - first + 30)));
      int t = b.now() + 20;
      b.add(new GuideScene.Callout(tr("stack.break"), top, -5256986).<GuideScene.Element>from(t).lasting(70));
      b.wait(100);
      return b.build();
   }

   private static GuideScene scatter(DecoBlock block, ItemStack stack) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.scatter"));
      b.plate(-2, -1, 5, 3);
      int t = b.now();
      b.add(new GuideScene.Input(new Vec3(-1.5, 0.0, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(26));
      b.add(structure(block, new BlockPos(-2, 0, 0), UnaryOperator.identity()).from(t + 10));
      b.add(new GuideScene.Callout(tr("scatter.normal"), new Vec3(-1.5, 1.0, 0.5), -854017).<GuideScene.Element>from(t + 16).lasting(70));
      b.wait(60);
      RandomSource random = RandomSource.create(block.name().hashCode());
      BlockPos[] spots = new BlockPos[]{new BlockPos(0, 0, -1), new BlockPos(1, 0, 1), new BlockPos(2, 0, 0), new BlockPos(0, 0, 1)};
      int first = b.now();

      for (BlockPos spot : spots) {
         t = b.now();
         Direction facing = Direction.from2DDataValue(random.nextInt(4));
         int turn = random.nextInt(4);
         int x = random.nextInt(5);
         int z = random.nextInt(5);
         b.add(new GuideScene.Input(Vec3.atBottomCenterOf(spot), GuideScene.Input.Kind.SHIFT_RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(22));
         b.add(
            structure(
                  block,
                  spot,
                  state -> (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(DecoStructureBlock.FACING, facing))
                           .setValue(DecoStructureBlock.TURN, turn))
                        .setValue(DecoStructureBlock.OFFSET_X, x))
                     .setValue(DecoStructureBlock.OFFSET_Z, z)
               )
               .from(t + 9)
         );
         b.wait(26);
      }

      b.add(new GuideScene.Callout(tr("scatter.shift"), new Vec3(1.0, 1.0, 0.5), -854017).<GuideScene.Element>from(first + 4).lasting(130));
      b.wait(110);
      return b.build();
   }

   private static GuideScene barrier(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.barrier"));
      AABB one = bounds(block);
      boolean single = cellCount(block) == 1;
      List<BlockPos> anchors = single ? List.of(new BlockPos(-1, 0, 0), BlockPos.ZERO, new BlockPos(1, 0, 0)) : List.of(BlockPos.ZERO);
      AABB all = one;

      for (BlockPos anchor : anchors) {
         all = all.minmax(one.move(anchor));
      }

      plateAround(b, all, 1, 3);

      for (int i = 0; i < anchors.size(); i++) {
         b.add(structure(block, anchors.get(i), UnaryOperator.identity()).from(b.now() + i * 5));
      }

      b.frame(all.expandTowards(0.0, 3.5 - all.getYsize(), 0.0));
      b.wait(20 + anchors.size() * 5);
      int t = b.now();

      for (BlockPos anchor : anchors) {
         for (BlockPos cell : cells(block, anchor)) {
            if (cell.getY() == 0) {
               b.add(
                  new GuideScene.Outline(new AABB(cell.getX(), 0.0, cell.getZ(), cell.getX() + 1.0, 3.5, cell.getZ() + 1.0), -22374)
                     .<GuideScene.Element>from(t)
                     .lasting(90)
               );
            }
         }
      }

      b.add(new GuideScene.Callout(tr("barrier.column"), top(all), -22374).<GuideScene.Element>from(t + 6).lasting(90));
      double cx = all.getCenter().x;
      Vec3 start = new Vec3(cx, 0.1, all.minZ - 2.2);
      b.add(
         new GuideScene.Path(-22374, start, new Vec3(cx, 1.2, all.minZ - 0.8), new Vec3(cx, 1.55, all.minZ - 0.25))
            .<GuideScene.Element>from(t + 20)
            .lasting(70)
      );
      b.add(new GuideScene.FloatingText(Component.literal("✖"), new Vec3(cx, 1.7, all.minZ - 0.2), -22374).<GuideScene.Element>from(t + 34).lasting(40));
      b.wait(100);
      t = b.now();
      GuideScene.Path around = b.add(
         new GuideScene.Path(
               -5312324, start, new Vec3(all.minX - 1.0, 0.1, all.minZ - 1.0), new Vec3(all.minX - 1.0, 0.1, all.maxZ + 1.0), new Vec3(cx, 0.1, all.maxZ + 2.2)
            )
            .<GuideScene.Element>from(t)
            .lasting(90)
      );
      around.grow = 30.0F;
      b.add(new GuideScene.Callout(tr("barrier.mobs"), new Vec3(all.minX - 1.0, 0.1, all.getCenter().z), -5312324).<GuideScene.Element>from(t + 10).lasting(85));
      b.wait(100);
      return b.build();
   }

   private static GuideScene row(DecoBlock block, ItemStack stack) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.row"));
      AABB all = new AABB(-1.0, 0.0, 0.0, 3.0, 1.0, 2.0);
      plateAround(b, all, 1, 1);
      b.frame(all);
      GuideScene.Blocks[] standing = new GuideScene.Blocks[3];
      int t = b.now();
      b.add(new GuideScene.Input(new Vec3(0.5, 0.0, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(26));
      standing[1] = b.add(rowBlock(block, 0, RowBlock.Join.NONE).from(t + 10));
      b.add(new GuideScene.Callout(tr("row.single"), new Vec3(0.5, 1.0, 0.5), -854017).<GuideScene.Element>from(t + 18).lasting(70));
      b.wait(90);
      t = b.now();
      b.add(new GuideScene.Input(new Vec3(1.5, 0.0, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(26));
      GuideScene.Blocks dropped = b.add(rowBlock(block, 1, RowBlock.Join.NONE).from(t + 10));
      int landed = t + 20;
      standing[2] = b.add(rowBlock(block, 1, RowBlock.Join.RIGHT).replacing(dropped, landed));
      standing[1] = b.add(rowBlock(block, 0, RowBlock.Join.LEFT).replacing(standing[1], landed));
      b.add(new GuideScene.Outline(new AABB(0.0, 0.0, 0.0, 2.0, 1.0, 1.0).inflate(0.03), -6101761).<GuideScene.Element>from(landed).lasting(70));
      b.add(new GuideScene.Callout(tr("row.join"), new Vec3(1.0, 1.0, 0.5), -854017).<GuideScene.Element>from(t + 14).lasting(80));
      b.wait(100);
      t = b.now();
      b.add(new GuideScene.Input(new Vec3(-0.5, 0.0, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(26));
      dropped = b.add(rowBlock(block, -1, RowBlock.Join.NONE).from(t + 10));
      landed = t + 20;
      standing[0] = b.add(rowBlock(block, -1, RowBlock.Join.LEFT).replacing(dropped, landed));
      standing[1] = b.add(rowBlock(block, 0, RowBlock.Join.BOTH).replacing(standing[1], landed));
      b.add(new GuideScene.Outline(new AABB(-1.0, 0.0, 0.0, 2.0, 1.0, 1.0).inflate(0.03), -6101761).<GuideScene.Element>from(landed).lasting(80));
      b.add(new GuideScene.Callout(tr("row.long"), new Vec3(0.5, 1.0, 0.5), -854017).<GuideScene.Element>from(t + 14).lasting(90));
      b.wait(110);
      t = b.now();
      b.add(new GuideScene.Input(new Vec3(2.5, 0.0, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(26));
      GuideScene.Blocks across = b.add(
         GuideScene.Blocks.of((BlockState)rowState(block, RowBlock.Join.NONE).setValue(DecoStructureBlock.FACING, Direction.EAST), new Vec3(2.0, 0.0, 0.0))
            .from(t + 10)
      );
      b.add(new GuideScene.Outline(new AABB(2.0, 0.0, 0.0, 3.0, 1.0, 1.0).inflate(0.03), -22374).<GuideScene.Element>from(t + 20).lasting(70));
      b.add(new GuideScene.Callout(tr("row.line"), new Vec3(2.5, 1.0, 0.5), -22374).<GuideScene.Element>from(t + 16).lasting(90));
      b.wait(100);
      across.until(b.now());
      t = b.now();
      b.add(new GuideScene.Input(new Vec3(1.5, 0.0, 1.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(26));
      dropped = b.add(
         GuideScene.Blocks.of((BlockState)rowState(block, RowBlock.Join.NONE).setValue(DecoStructureBlock.FACING, Direction.EAST), new Vec3(1.0, 0.0, 1.0))
            .from(t + 10)
      );
      landed = t + 20;
      GuideScene.Blocks behind = b.add(
         GuideScene.Blocks.of((BlockState)rowState(block, RowBlock.Join.RIGHT).setValue(DecoStructureBlock.FACING, Direction.EAST), new Vec3(1.0, 0.0, 1.0))
            .replacing(dropped, landed)
      );
      standing[2] = b.add(rowBlock(block, 1, RowBlock.Join.RIGHT_BACK).replacing(standing[2], landed));
      b.add(new GuideScene.Outline(new AABB(-1.0, 0.0, 0.0, 2.0, 1.0, 1.0).inflate(0.03), -6101761).<GuideScene.Element>from(landed).lasting(80));
      b.add(new GuideScene.Outline(new AABB(1.0, 0.0, 1.0, 2.0, 1.0, 2.0).inflate(0.03), -6101761).<GuideScene.Element>from(landed).lasting(80));
      b.add(new GuideScene.Callout(tr("row.corner"), new Vec3(1.5, 1.0, 1.5), -854017).<GuideScene.Element>from(t + 14).lasting(90));
      b.wait(110);
      t = b.now() + 10;
      b.add(new GuideScene.Input(new Vec3(0.5, 0.5, 0.5), GuideScene.Input.Kind.LEFT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(26));
      standing[1].until(t + 10);
      b.add(rowBlock(block, -1, RowBlock.Join.NONE).replacing(standing[0], t + 16));
      b.add(rowBlock(block, 1, RowBlock.Join.NONE).replacing(standing[2], t + 16));
      b.add(
         GuideScene.Blocks.of((BlockState)rowState(block, RowBlock.Join.NONE).setValue(DecoStructureBlock.FACING, Direction.EAST), new Vec3(1.0, 0.0, 1.0))
            .replacing(behind, t + 16)
      );
      b.add(new GuideScene.Callout(tr("row.break"), new Vec3(0.5, 1.0, 0.5), -5256986).<GuideScene.Element>from(t + 12).lasting(80));
      b.wait(110);
      return b.build();
   }

   private static BlockState rowState(DecoBlock block, RowBlock.Join join) {
      return (BlockState)((RowBlock)block.get()).stateFor(FACING, 0).setValue(RowBlock.JOIN, join);
   }

   private static GuideScene.Blocks rowBlock(DecoBlock block, int x, RowBlock.Join join) {
      return GuideScene.Blocks.of(rowState(block, join), new Vec3(x, 0.0, 0.0));
   }

   private static GuideLibrary.Room room() {
      Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
      RandomSource bricks = RandomSource.create(7L);

      for (int x = -3; x <= 2; x++) {
         for (int z = -2; z <= 3; z++) {
            blocks.put(new BlockPos(x, 0, z), Blocks.SPRUCE_PLANKS.defaultBlockState());
            boolean wall = x == -3 || z == 3;

            for (int y = 1; y <= 3 && wall; y++) {
               float roll = bricks.nextFloat();
               blocks.put(
                  new BlockPos(x, y, z),
                  (roll < 0.15F ? Blocks.MOSSY_STONE_BRICKS : (roll < 0.3F ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS)).defaultBlockState()
               );
            }

            if (x <= -2 || z >= 2) {
               blocks.put(new BlockPos(x, 4, z), Blocks.DARK_OAK_PLANKS.defaultBlockState());
            }
         }
      }

      blocks.put(ROOM_SLAB, Blocks.SMOOTH_STONE_SLAB.defaultBlockState());
      blocks.put(ROOM_CRATE, ((DecoStructureBlock)ModBlocks.RATION_BOX.get()).stateFor(ROOM_FACING, 0));
      Set<BlockPos> cavity = new HashSet<>();

      for (int x = -2; x <= 2; x++) {
         for (int y = 1; y <= 3; y++) {
            for (int z = -2; z <= 2; z++) {
               BlockPos cell = new BlockPos(x, y, z);
               if (!blocks.containsKey(cell)) {
                  cavity.add(cell);
               }
            }
         }
      }

      return new GuideLibrary.Room(blocks, cavity, new AABB(-3.0, 0.0, -2.0, 3.0, 5.0, 4.0));
   }

   private static GuideScene clutter(ItemStack tool) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.clutter"));
      GuideLibrary.Room room = room();
      plateAround(b, room.bounds(), 1, 1);
      b.add(room.element().from(b.now()));
      b.frame(room.bounds());
      b.wait(20);
      int t = b.now();
      Vec3 floor = new Vec3(0.5, 1.0, 0.5);
      b.add(new GuideScene.Input(floor, GuideScene.Input.Kind.RIGHT_CLICK, tool).<GuideScene.Element>from(t).lasting(30));
      b.add(new GuideScene.Outline(new AABB(-2.0, 1.0, -2.0, 3.0, 4.0, 3.0).deflate(0.02), -6101761).<GuideScene.Element>from(t + 10).lasting(110));
      b.add(new GuideScene.Callout(tr("clutter.select", 8000), floor, -6101761).<GuideScene.Element>from(t + 12).lasting(100));
      b.wait(120);
      t = b.now();
      b.add(new GuideScene.Input(floor, GuideScene.Input.Kind.RIGHT_CLICK, tool).<GuideScene.Element>from(t).lasting(30));
      GuideScene.Clutter clutter = b.add(new GuideScene.Clutter(room.clutter(1945L, 2), 1L).from(t + 10));
      b.add(new GuideScene.Callout(tr("clutter.apply"), new Vec3(-1.5, 3.0, 2.5), -854017).<GuideScene.Element>from(t + 16).lasting(100));
      b.wait(115);
      t = b.now();
      b.add(new GuideScene.Callout(tr("clutter.no_collision"), null, -5256986).<GuideScene.Element>from(t).lasting(80));
      b.wait(85);
      t = b.now();
      Vec3 slab = new Vec3(ROOM_SLAB.getX() + 0.5, 1.5, ROOM_SLAB.getZ() + 0.5);
      b.add(new GuideScene.Outline(new AABB(ROOM_SLAB).contract(0.0, 0.5, 0.0).inflate(0.03), -7275).<GuideScene.Element>from(t).lasting(80));
      b.add(new GuideScene.Outline(new AABB(ROOM_CRATE).inflate(0.03), -7275).<GuideScene.Element>from(t).lasting(80));
      b.add(new GuideScene.Callout(tr("clutter.partial"), slab, -7275).<GuideScene.Element>from(t + 4).lasting(80));
      b.wait(90);
      t = b.now();
      b.add(
         new GuideScene.Input(Vec3.atBottomCenterOf(ROOM_NEWCOMER), GuideScene.Input.Kind.RIGHT_CLICK, new ItemStack(ModBlocks.RATION_BOX))
            .<GuideScene.Element>from(t)
            .lasting(26)
      );
      GuideScene.Blocks newcomer = b.add(
         GuideScene.Blocks.of(((DecoStructureBlock)ModBlocks.RATION_BOX.get()).stateFor(ROOM_FACING, 0), Vec3.atLowerCornerOf(ROOM_NEWCOMER)).from(t + 10)
      );
      b.add(
         new GuideScene.Callout(tr("clutter.frozen"), Vec3.atCenterOf(ROOM_NEWCOMER).add(0.0, 0.5, 0.0), -5312324).<GuideScene.Element>from(t + 16).lasting(90)
      );
      b.wait(105);
      t = b.now();
      b.add(new GuideScene.Input(floor, GuideScene.Input.Kind.SHIFT_RIGHT_CLICK, tool).<GuideScene.Element>from(t).lasting(30));
      clutter.until(t + 12);
      newcomer.until(t + 60);
      b.add(new GuideScene.Callout(tr("clutter.remove"), floor, -5256986).<GuideScene.Element>from(t + 14).lasting(70));
      b.wait(85);
      return b.build();
   }

   private static GuideScene clutterAgain(ItemStack tool) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.clutter_more"));
      GuideLibrary.Room room = room();
      plateAround(b, room.bounds(), 1, 1);
      b.add(room.element().from(b.now()));
      b.frame(room.bounds());
      GuideScene.Clutter light = b.add(new GuideScene.Clutter(room.clutter(11L, 0), 2L).from(b.now() + 16));
      b.wait(70);
      int t = b.now();
      Vec3 air = new Vec3(1.5, 2.5, -1.5);
      b.add(new GuideScene.Input(air, GuideScene.Input.Kind.SHIFT_RIGHT_CLICK, tool).<GuideScene.Element>from(t).lasting(50));
      b.add(
         new GuideScene.ActionBar(Component.translatable("message.concord_deco.clutter_tool.density", new Object[]{ClutterToolItem.densityName(1)}))
            .<GuideScene.Element>from(t + 8)
            .lasting(16)
      );
      b.add(
         new GuideScene.ActionBar(Component.translatable("message.concord_deco.clutter_tool.density", new Object[]{ClutterToolItem.densityName(2)}))
            .<GuideScene.Element>from(t + 38)
            .lasting(50)
      );
      b.add(new GuideScene.Callout(tr("clutter.density"), air, -854017).<GuideScene.Element>from(t + 6).lasting(80));
      b.wait(90);
      t = b.now();
      Vec3 floor = new Vec3(0.5, 1.0, 0.5);
      b.add(new GuideScene.Input(floor, GuideScene.Input.Kind.RIGHT_CLICK, tool).<GuideScene.Element>from(t).lasting(46));
      light.until(t + 30);
      b.add(new GuideScene.Clutter(room.clutter(1946L, 2), 3L).from(t + 34));
      b.add(new GuideScene.Callout(tr("clutter.unique"), new Vec3(-1.5, 3.0, 2.5), -854017).<GuideScene.Element>from(t + 40).lasting(110));
      b.wait(150);
      return b.build();
   }

   private static GuideLibrary.Trench trench() {
      Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
      RandomSource earth = RandomSource.create(41L);
      BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
      Supplier<BlockState> soil = () -> (earth.nextFloat() < 0.25F ? Blocks.COARSE_DIRT : Blocks.DIRT).defaultBlockState();

      for (int x = -4; x <= 3; x++) {
         for (int z = 0; z <= 2; z++) {
            blocks.put(new BlockPos(x, 0, z), soil.get());
         }

         blocks.put(new BlockPos(x, 1, 2), soil.get());
         blocks.put(new BlockPos(x, 2, 2), soil.get());
         blocks.put(new BlockPos(x, 3, 2), grass);
      }

      for (int z = 0; z <= 1; z++) {
         blocks.put(new BlockPos(-4, 1, z), soil.get());
         blocks.put(new BlockPos(-4, 2, z), soil.get());
         blocks.put(new BlockPos(-4, 3, z), grass);

         for (int x = -3; x <= 0; x++) {
            blocks.put(new BlockPos(x, 3, z), grass);
         }
      }

      Set<BlockPos> covered = new HashSet<>();

      for (int x = -3; x <= 0; x++) {
         for (int y = 1; y <= 2; y++) {
            for (int z = 0; z <= 1; z++) {
               covered.add(new BlockPos(x, y, z));
            }
         }
      }

      return new GuideLibrary.Trench(blocks, covered, new AABB(-4.0, 0.0, -1.0, 4.0, 4.5, 3.0));
   }

   private static GuideScene dugout(ItemStack tool) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.dugout"));
      GuideLibrary.Trench trench = trench();
      plateAround(b, trench.bounds(), 1, 1);
      b.add(trench.element().from(b.now()));
      b.frame(trench.bounds());
      b.add(new GuideScene.Callout(tr("dugout.dig"), new Vec3(-1.5, 4.0, 1.0), -854017).<GuideScene.Element>from(b.now() + 10).lasting(80));
      b.wait(95);
      int t = b.now();
      Vec3 floor = new Vec3(-1.5, 1.0, 0.5);
      b.add(new GuideScene.Input(floor, GuideScene.Input.Kind.RIGHT_CLICK, tool).<GuideScene.Element>from(t).lasting(30));
      b.add(new GuideScene.Outline(new AABB(-3.0, 1.0, 0.0, 1.0, 3.0, 2.0).deflate(0.02), -6101761).<GuideScene.Element>from(t + 10).lasting(200));
      b.add(new GuideScene.Callout(tr("dugout.select", 4), floor, -6101761).<GuideScene.Element>from(t + 12).lasting(100));
      b.wait(110);
      t = b.now();
      b.add(new GuideScene.Outline(new AABB(1.0, 1.0, 0.0, 4.0, 3.0, 2.0).deflate(0.02), -22374).<GuideScene.Element>from(t).lasting(90));
      b.add(new GuideScene.Callout(tr("dugout.sky"), new Vec3(2.5, 2.0, 1.0), -22374).<GuideScene.Element>from(t + 4).lasting(90));
      b.wait(100);
      t = b.now();
      b.add(new GuideScene.Input(floor, GuideScene.Input.Kind.RIGHT_CLICK, tool).<GuideScene.Element>from(t).lasting(30));
      GuideScene.Dugout dugout = b.add(trench.dugout(0, 1943L).from(t + 10));
      b.add(new GuideScene.Callout(tr("dugout.apply"), new Vec3(-2.5, 2.4, 1.6), -854017).<GuideScene.Element>from(t + 40).lasting(100));
      b.wait(145);
      t = b.now();
      b.add(new GuideScene.Callout(tr("dugout.tent"), new Vec3(0.6, 2.8, 0.5), -5312324).<GuideScene.Element>from(t).lasting(110));
      b.add(new GuideScene.Callout(tr("dugout.solid"), new Vec3(-2.0, 1.1, 1.4), -7275).<GuideScene.Element>from(t + 116).lasting(100));
      b.wait(225);
      t = b.now();
      b.add(
         new GuideScene.Callout(tr("dugout.collapse"), Vec3.atBottomCenterOf(TRENCH_SLUMP).add(0.0, 0.3, 0.4), -7275).<GuideScene.Element>from(t).lasting(90)
      );
      b.wait(100);
      t = b.now();
      b.add(new GuideScene.Callout(tr("dugout.frozen"), null, -5256986).<GuideScene.Element>from(t).lasting(90));
      b.wait(100);
      t = b.now();
      b.add(new GuideScene.Input(floor, GuideScene.Input.Kind.SHIFT_RIGHT_CLICK, tool).<GuideScene.Element>from(t).lasting(30));
      dugout.until(t + 12);
      b.add(new GuideScene.Callout(tr("dugout.remove"), floor, -5256986).<GuideScene.Element>from(t + 14).lasting(70));
      b.wait(85);
      return b.build();
   }

   private static GuideScene dugoutWalls(ItemStack tool) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.dugout_walls"));
      GuideLibrary.Trench trench = trench();
      plateAround(b, trench.bounds(), 1, 1);
      b.add(trench.element().from(b.now()));
      b.frame(trench.bounds());
      GuideScene.Dugout shown = b.add(trench.dugout(0, 7L).from(b.now() + 12));
      b.wait(70);
      Vec3 air = new Vec3(2.5, 2.5, 0.5);
      Vec3 floor = new Vec3(-1.5, 1.0, 0.5);
      b.add(new GuideScene.Callout(tr("dugout.walls"), air, -854017).<GuideScene.Element>from(b.now() + 6).lasting(220));

      for (int style : new int[]{1, 2}) {
         int t = b.now();
         b.add(new GuideScene.Input(air, GuideScene.Input.Kind.SHIFT_RIGHT_CLICK, tool).<GuideScene.Element>from(t).lasting(26));
         b.add(
            new GuideScene.ActionBar(Component.translatable("message.concord_deco.dugout_tool.style", new Object[]{DugoutToolItem.styleName(style)}))
               .<GuideScene.Element>from(t + 8)
               .lasting(40)
         );
         b.add(new GuideScene.Input(floor, GuideScene.Input.Kind.RIGHT_CLICK, tool).<GuideScene.Element>from(t + 40).lasting(46));
         shown.until(t + 56);
         shown = b.add(trench.dugout(style, 7L + style).from(t + 72));
         b.wait(150);
      }

      return b.build();
   }

   private static GuideScene dugoutClutter(ItemStack clutterTool) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.dugout_clutter"));
      GuideLibrary.Trench trench = trench();
      plateAround(b, trench.bounds(), 1, 1);
      b.add(trench.element().from(b.now()));
      b.frame(trench.bounds());
      GuideScene.Dugout dugout = b.add(trench.dugout(2, 1942L).from(b.now() + 10));
      b.wait(70);
      int t = b.now();
      Vec3 floor = new Vec3(-1.5, 1.0, 0.5);
      b.add(new GuideScene.Input(floor, GuideScene.Input.Kind.RIGHT_CLICK, clutterTool).<GuideScene.Element>from(t).lasting(24));
      b.add(new GuideScene.Outline(new AABB(-3.0, 1.0, 0.0, 1.0, 3.0, 2.0).deflate(0.02), -6101761).<GuideScene.Element>from(t + 8).lasting(40));
      b.add(new GuideScene.Input(floor, GuideScene.Input.Kind.RIGHT_CLICK, clutterTool).<GuideScene.Element>from(t + 40).lasting(24));
      b.add(trench.clutter(dugout, 1949L).from(t + 50));
      b.add(new GuideScene.Callout(tr("dugout.clutter"), new Vec3(-2.5, 2.4, 1.6), -854017).<GuideScene.Element>from(t + 70).lasting(130));
      b.wait(210);
      return b.build();
   }

   private static GuideScene.Blocks posts(DecoBlock post, int x, int z, int height) {
      GuideScene.Blocks column = GuideScene.Blocks.empty(new Vec3(x, 0.0, z));

      for (int y = 0; y < height; y++) {
         column.add(post.get().defaultBlockState(), new Vec3(0.0, y, 0.0));
      }

      return column;
   }

   private static Vec3 tie(int x, int z, double height) {
      return new Vec3(x + 0.5, height, z + 0.5);
   }

   private static GuideScene wireLeaning(DecoBlock post) {
      ItemStack coil = new ItemStack((ItemLike)ModItems.BARBED_WIRE.get());
      GuideScene.Builder b = GuideScene.builder(tr("scene.wire_leaning"));
      AABB all = new AABB(-2.0, 0.0, 0.0, 3.0, 2.0, 1.0);
      plateAround(b, all, 1, 2);
      b.frame(all);
      GuideScene.Blocks wall = GuideScene.Blocks.empty(new Vec3(-2.0, 0.0, 0.0));

      for (int x = 0; x < 5; x++) {
         wall.add(Blocks.STONE_BRICKS.defaultBlockState(), new Vec3(x, 0.0, 0.0));
      }

      b.add(wall.from(b.now()));
      LeaningWirePostBlock block = (LeaningWirePostBlock)post.get();
      BlockState leaning = (BlockState)block.defaultBlockState().setValue(LeaningWirePostBlock.FACING, FACING);
      int[] xs = new int[]{-2, 0, 2};
      int t = b.now() + 10;

      for (int i = 0; i < xs.length; i++) {
         b.add(GuideScene.Blocks.of(leaning, new Vec3(xs[i], 1.0, 0.0)).from(t + i * 6));
      }

      b.wait(40);
      b.add(new GuideScene.Callout(tr("wire.leaning"), new Vec3(0.5, 2.0, 0.5), -854017).<GuideScene.Element>from(b.now()).lasting(90));
      b.wait(30);
      t = b.now();
      float[] heights = new float[]{0.2F, 0.42F, 0.64F};

      for (int h = 0; h < heights.length; h++) {
         for (int i = 0; i + 1 < xs.length; i++) {
            Vec3 from = block.axis(leaning, heights[h]).add(xs[i], 1.0, 0.0);
            Vec3 to = block.axis(leaning, heights[h]).add(xs[i + 1], 1.0, 0.0);
            int at = t + (h * (xs.length - 1) + i) * 14;
            b.add(new GuideScene.Input(to, GuideScene.Input.Kind.RIGHT_CLICK, coil).<GuideScene.Element>from(at).lasting(14));
            b.add(new GuideScene.Strand(from, to, 0).from(at + 6));
         }
      }

      b.add(new GuideScene.Callout(tr("wire.slant"), new Vec3(0.5, 2.0, 1.0), -6101761).<GuideScene.Element>from(t + 30).lasting(100));
      b.wait(heights.length * (xs.length - 1) * 14 + 70);
      return b.build();
   }

   private static BlockState bracket(DecoBlock bracket) {
      return (BlockState)bracket.get().defaultBlockState().setValue(WireStakeBlock.FACING, FACING);
   }

   private static void bracketRow(GuideScene.Builder b, DecoBlock bracket, int from) {
      for (int i = 0; i < BRACKETS.length; i++) {
         b.add(GuideScene.Blocks.of(bracket(bracket), new Vec3(BRACKETS[i], 0.0, 0.0)).from(from + i * 6));
      }
   }

   private static int bracketStrands(GuideScene.Builder b, DecoBlock bracket, float tie, Vec3 click, ItemStack coil, int from) {
      WireStakeBlock block = (WireStakeBlock)bracket.get();
      BlockState state = bracket(bracket);

      for (int i = 0; i + 1 < BRACKETS.length; i++) {
         Vec3 at = block.axis(state, tie);
         int t = from + i * 18;
         b.add(new GuideScene.Input(click.add(BRACKETS[i + 1], 0.0, 0.0), GuideScene.Input.Kind.RIGHT_CLICK, coil).<GuideScene.Element>from(t).lasting(18));
         b.add(new GuideScene.Strand(at.add(BRACKETS[i], 0.0, 0.0), at.add(BRACKETS[i + 1], 0.0, 0.0), 0).from(t + 6));
      }

      return from + (BRACKETS.length - 1) * 18;
   }

   private static GuideScene bracketPlace(DecoBlock bracket, ItemStack stack) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.bracket_place"));
      AABB all = new AABB(-2.0, 0.0, -0.4, 3.0, 1.0, 1.4);
      plateAround(b, all, 1, 2);
      b.frame(all);
      Vec3 player = new Vec3(0.5, 1.6, -1.6);
      int t = b.now();
      b.add(new GuideScene.FloatingItem(playerHead(), player, 0.7F).<GuideScene.Element>from(t).lasting(140));
      b.add(new GuideScene.Input(new Vec3(0.5, 0.0, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t + 6).lasting(26));
      b.add(GuideScene.Blocks.of(bracket(bracket), Vec3.ZERO).from(t + 16));
      b.add(
         new GuideScene.Dimension(new Vec3(0.5, 0.0, -0.4), new Vec3(0.5, 0.0, 1.4), new Vec3(-0.7, 0.0, 0.0), tr("bracket.horns_span"))
            .<GuideScene.Element>from(t + 26)
            .lasting(90)
      );
      b.add(new GuideScene.Callout(tr("bracket.place"), new Vec3(0.5, 1.0, 0.5), -854017).<GuideScene.Element>from(t + 24).lasting(100));
      b.wait(120);
      t = b.now();
      b.add(GuideScene.Blocks.of(bracket(bracket), new Vec3(-2.0, 0.0, 0.0)).from(t));
      b.add(GuideScene.Blocks.of(bracket(bracket), new Vec3(2.0, 0.0, 0.0)).from(t + 6));
      b.add(new GuideScene.Callout(tr("bracket.row"), new Vec3(0.5, 1.0, 0.5), -6101761).<GuideScene.Element>from(t + 14).lasting(100));
      b.wait(120);
      return b.build();
   }

   private static GuideScene bracketFork(DecoBlock bracket) {
      ItemStack coil = new ItemStack((ItemLike)ModItems.BARBED_WIRE.get());
      GuideScene.Builder b = GuideScene.builder(tr("scene.bracket_fork"));
      AABB all = new AABB(-2.0, 0.0, -0.4, 3.0, 1.0, 1.4);
      plateAround(b, all, 1, 2);
      b.frame(all);
      bracketRow(b, bracket, b.now());
      b.wait(24);
      int t = b.now();
      b.add(new GuideScene.Callout(tr("bracket.fork"), new Vec3(0.5, 0.6, 0.5), -854017).<GuideScene.Element>from(t).lasting(110));
      int done = bracketStrands(b, bracket, Wire.tie(0.3125F, WireStakeBlock.Horn.FORK.ordinal()), new Vec3(0.5, 0.15, 0.6), coil, t + 10);
      b.wait(done - t + 20);
      b.add(new GuideScene.Callout(tr("bracket.fork_low"), new Vec3(0.5, 0.3, 0.5), -22374).<GuideScene.Element>from(b.now()).lasting(90));
      b.wait(100);
      return b.build();
   }

   private static GuideScene bracketHorns(DecoBlock bracket) {
      ItemStack coil = new ItemStack((ItemLike)ModItems.BARBED_WIRE.get());
      GuideScene.Builder b = GuideScene.builder(tr("scene.bracket_horns"));
      AABB all = new AABB(-2.0, 0.0, -0.4, 3.0, 1.0, 1.4);
      plateAround(b, all, 1, 2);
      b.frame(all);
      bracketRow(b, bracket, b.now());
      b.wait(24);
      WireStakeBlock block = (WireStakeBlock)bracket.get();
      BlockState state = bracket(bracket);
      float front = Wire.tie(0.7F, WireStakeBlock.Horn.FRONT.ordinal());
      float back = Wire.tie(0.45F, WireStakeBlock.Horn.BACK.ordinal());
      int t = b.now();
      b.add(new GuideScene.Callout(tr("bracket.horns"), block.axis(state, front).add(0.0, 0.3, 0.0), -854017).<GuideScene.Element>from(t).lasting(110));
      int done = bracketStrands(b, bracket, front, block.axis(state, front), coil, t + 10);
      b.wait(done - t + 20);
      t = b.now();
      b.add(new GuideScene.Callout(tr("bracket.horn_height"), block.axis(state, back).add(0.0, 0.3, 0.0), -6101761).<GuideScene.Element>from(t).lasting(110));
      done = bracketStrands(b, bracket, back, block.axis(state, back), coil, t + 10);
      b.wait(done - t + 20);
      t = b.now();
      done = bracketStrands(b, bracket, Wire.tie(0.3125F, WireStakeBlock.Horn.FORK.ordinal()), new Vec3(0.5, 0.15, 0.6), coil, t);
      b.add(new GuideScene.Callout(tr("bracket.all"), new Vec3(0.5, 1.0, 0.5), -5312324).<GuideScene.Element>from(done).lasting(90));
      b.wait(done - t + 100);
      return b.build();
   }

   private static void pricks(GuideScene.Builder b, Vec3 at, int from, int until, int every) {
      int t = from;

      while (t < until) {
         b.add(new GuideScene.FloatingText(Component.literal("❤"), at, -22374).<GuideScene.Element>from(t).lasting(18));
         t += every;
      }
   }

   private static GuideScene wireString(DecoBlock post) {
      ItemStack coil = new ItemStack((ItemLike)ModItems.BARBED_WIRE.get());
      GuideScene.Builder b = GuideScene.builder(tr("scene.wire_string"));
      AABB all = new AABB(-2.0, 0.0, 0.0, 3.0, 2.0, 1.0);
      plateAround(b, all, 1, 2);
      b.add(posts(post, -2, 0, 2).from(b.now()));
      b.add(posts(post, 2, 0, 2).from(b.now() + 5));
      b.frame(all);
      b.wait(20);
      Vec3 left = tie(-2, 0, 1.5);
      Vec3 right = tie(2, 0, 1.5);
      int t = b.now();
      b.add(new GuideScene.Input(left, GuideScene.Input.Kind.RIGHT_CLICK, coil).<GuideScene.Element>from(t).lasting(30));
      b.add(new GuideScene.Callout(tr("wire.tie"), left, -854017).<GuideScene.Element>from(t + 8).lasting(80));
      b.wait(90);
      t = b.now();
      b.add(new GuideScene.Input(right, GuideScene.Input.Kind.RIGHT_CLICK, coil).<GuideScene.Element>from(t).lasting(30));
      b.add(new GuideScene.Strand(left, right, 0).from(t + 10));
      b.add(new GuideScene.Dimension(tie(-2, 0, 0.0), tie(2, 0, 0.0), new Vec3(0.0, 0.0, -1.0), tr("wire.max", 5)).<GuideScene.Element>from(t + 14).lasting(90));
      b.add(new GuideScene.Callout(tr("wire.string", 5), right, -854017).<GuideScene.Element>from(t + 14).lasting(90));
      b.wait(105);
      t = b.now();
      Vec3[] knots = new Vec3[]{tie(-2, 0, 0.5), tie(2, 0, 0.5), tie(-2, 0, 1.875), tie(2, 0, 1.875)};
      Vec3 last = right;

      for (int i = 0; i < knots.length; i++) {
         int at = t + i * 22;
         b.add(new GuideScene.Input(knots[i], GuideScene.Input.Kind.RIGHT_CLICK, coil).<GuideScene.Element>from(at).lasting(20));
         b.add(new GuideScene.Strand(last, knots[i], 0).from(at + 8));
         last = knots[i];
      }

      b.add(new GuideScene.Callout(tr("wire.chain"), tie(0, 0, 2.0), -6101761).<GuideScene.Element>from(t + 4).lasting(110));
      b.wait(knots.length * 22 + 40);
      t = b.now();
      Vec3 air = tie(0, -2, 1.6);
      b.add(new GuideScene.Input(air, GuideScene.Input.Kind.RIGHT_CLICK, coil).<GuideScene.Element>from(t).lasting(40));
      b.add(new GuideScene.Callout(tr("wire.release"), air, -5256986).<GuideScene.Element>from(t + 6).lasting(80));
      b.wait(95);
      return b.build();
   }

   private static GuideScene wirePatterns(DecoBlock post) {
      ItemStack coil = new ItemStack((ItemLike)ModItems.BARBED_WIRE.get());
      GuideScene.Builder b = GuideScene.builder(tr("scene.wire_patterns"));
      AABB all = new AABB(-2.0, 0.0, 0.0, 3.0, 3.0, 1.0);
      plateAround(b, all, 1, 2);
      b.add(posts(post, -2, 0, 3).from(b.now()));
      b.add(posts(post, 2, 0, 3).from(b.now() + 5));
      b.frame(all);
      b.wait(20);
      int t = b.now();
      b.add(new GuideScene.Callout(tr("wire.patterns", 5), null, -854017).<GuideScene.Element>from(t).lasting(190));
      Vec3 air = tie(3, -1, 1.5);

      for (int pattern = 0; pattern < 5; pattern++) {
         int at = t + pattern * 30;
         double height = 0.3 + pattern * 0.55;
         if (pattern > 0) {
            b.add(new GuideScene.Input(air, GuideScene.Input.Kind.SHIFT_RIGHT_CLICK, coil).<GuideScene.Element>from(at - 12).lasting(14));
         }

         b.add(new GuideScene.Strand(tie(-2, 0, height), tie(2, 0, height), pattern).from(at));
         b.add(new GuideScene.FloatingText(BarbedWireItem.patternName(pattern), tie(0, 0, height + 0.25), -7275).<GuideScene.Element>from(at + 2).lasting(26));
      }

      b.wait(200);
      return b.build();
   }

   private static GuideScene wireHarm(DecoBlock post) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.wire_harm"));
      AABB all = new AABB(-2.0, 0.0, 0.0, 3.0, 2.0, 1.0);
      plateAround(b, all, 1, 3);
      b.add(posts(post, -2, 0, 2).from(b.now()));
      b.add(posts(post, 2, 0, 2).from(b.now() + 5));
      b.add(new GuideScene.Strand(tie(-2, 0, 0.5), tie(2, 0, 0.5), 0).from(b.now() + 10));
      b.add(new GuideScene.Strand(tie(-2, 0, 1.25), tie(2, 0, 1.25), 2).from(b.now() + 14));
      b.frame(all);
      b.wait(26);
      int t = b.now();
      Vec3 start = new Vec3(0.5, 0.1, -2.5);
      Vec3 stop = new Vec3(0.5, 0.1, 0.2);
      GuideScene.Path walk = b.add(new GuideScene.Path(-22374, start, stop).<GuideScene.Element>from(t).lasting(100));
      walk.grow = 30.0F;
      b.add(new GuideScene.FloatingText(Component.literal("✖"), stop.add(0.0, 1.0, 0.0), -22374).<GuideScene.Element>from(t + 30).lasting(40));
      pricks(b, new Vec3(0.5, 0.9, 0.4), t + 34, t + 100, 14);
      b.add(new GuideScene.Callout(tr("wire.harm", 4), new Vec3(0.5, 1.3, 0.5), -22374).<GuideScene.Element>from(t + 30).lasting(90));
      b.wait(110);
      t = b.now();
      b.add(new GuideScene.Outline(new AABB(-1.5, 0.45, 0.4, 2.5, 2.75, 0.6), -22374).<GuideScene.Element>from(t).lasting(100));
      GuideScene.Path jump = b.add(
         new GuideScene.Path(-22374, new Vec3(1.5, 0.1, -1.8), new Vec3(1.5, 1.6, -0.6), new Vec3(1.5, 1.8, 0.25)).<GuideScene.Element>from(t + 6).lasting(90)
      );
      jump.grow = 24.0F;
      b.add(new GuideScene.FloatingText(Component.literal("✖"), new Vec3(1.5, 2.1, 0.3), -22374).<GuideScene.Element>from(t + 30).lasting(40));
      b.add(new GuideScene.Callout(tr("wire.fence", 1.5), new Vec3(0.5, 2.75, 0.5), -22374).<GuideScene.Element>from(t + 8).lasting(95));
      b.wait(110);
      t = b.now();
      b.add(new GuideScene.Callout(tr("wire.creative"), null, -5256986).<GuideScene.Element>from(t).lasting(80));
      b.wait(90);
      return b.build();
   }

   private static GuideScene wireCut(DecoBlock post) {
      ItemStack cutters = new ItemStack((ItemLike)ModItems.WIRE_CUTTERS.get());
      GuideScene.Builder b = GuideScene.builder(tr("scene.wire_cut"));
      AABB all = new AABB(-2.0, 0.0, 0.0, 3.0, 2.0, 1.0);
      plateAround(b, all, 1, 2);
      GuideScene.Blocks leftPost = b.add(posts(post, -2, 0, 2).from(b.now()));
      b.add(posts(post, 2, 0, 2).from(b.now() + 5));
      Vec3 left = tie(-2, 0, 1.0);
      Vec3 right = tie(2, 0, 1.0);
      GuideScene.Strand first = b.add(new GuideScene.Strand(left, right, 0).from(b.now() + 10));
      b.frame(all);
      b.wait(26);
      int t = b.now();
      Vec3 middle = Wire.point(left, right, 0.5);
      b.add(new GuideScene.Input(middle, GuideScene.Input.Kind.HOLD_LEFT, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(96));
      b.add(new GuideScene.Callout(tr("wire.cut_hand", 8), middle, -22374).<GuideScene.Element>from(t + 6).lasting(96));
      pricks(b, middle.add(0.0, 0.3, 0.0), t + 10, t + 90, 20);
      first.until(t + 90);
      b.wait(110);
      t = b.now();
      GuideScene.Strand second = b.add(new GuideScene.Strand(left, right, 3).from(t));
      b.add(new GuideScene.Input(middle, GuideScene.Input.Kind.HOLD_LEFT, cutters).<GuideScene.Element>from(t + 16).lasting(30));
      second.until(t + 16 + 8 + 20);
      b.add(new GuideScene.Callout(tr("wire.cut_cutters"), middle, -5312324).<GuideScene.Element>from(t + 20).lasting(80));
      b.wait(100);
      t = b.now();
      GuideScene.Strand third = b.add(new GuideScene.Strand(tie(-2, 0, 0.5), tie(2, 0, 0.5), 0).from(t));
      GuideScene.Strand fourth = b.add(new GuideScene.Strand(tie(-2, 0, 1.5), tie(2, 0, 1.5), 0).from(t + 4));
      b.add(new GuideScene.Input(tie(-2, 0, 1.0), GuideScene.Input.Kind.LEFT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t + 20).lasting(26));
      leftPost.until(t + 34);
      third.until(t + 34);
      fourth.until(t + 34);
      b.add(new GuideScene.Callout(tr("wire.post"), tie(0, 0, 1.6), -5256986).<GuideScene.Element>from(t + 28).lasting(80));
      b.wait(110);
      return b.build();
   }

   private static GuideScene spiralAngle(DecoBlock block, ItemStack stack) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.spiral_angle"));
      AABB all = new AABB(-3.0, 0.0, -1.0, 3.0, 1.0, 2.0);
      plateAround(b, all, 1, 1);
      b.frame(all);
      BrunoSpiralBlock spiral = (BrunoSpiralBlock)block.get();
      int t = b.now();

      for (int i = 0; i < 2; i++) {
         BlockPos pos = new BlockPos(-3 + i, 0, 0);
         b.add(new GuideScene.Input(Vec3.atBottomCenterOf(pos), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t + i * 16).lasting(18));
         b.add(GuideScene.Blocks.of(spiral.stateFor(Direction.NORTH, 0), Vec3.atLowerCornerOf(pos)).from(t + i * 16 + 8));
      }

      b.add(new GuideScene.Callout(tr("spiral.straight"), new Vec3(-2.0, 1.0, 0.5), -854017).<GuideScene.Element>from(t + 20).lasting(70));
      b.wait(80);
      t = b.now();

      for (int i = 0; i < 3; i++) {
         BlockPos pos = new BlockPos(i, 0, i - 1);
         b.add(new GuideScene.Input(Vec3.atBottomCenterOf(pos), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t + i * 16).lasting(18));
         b.add(
            GuideScene.Blocks.of((BlockState)spiral.stateFor(Direction.SOUTH, 0).setValue(BrunoSpiralBlock.DIAGONAL, true), Vec3.atLowerCornerOf(pos))
               .from(t + i * 16 + 8)
         );
      }

      b.add(new GuideScene.Callout(tr("spiral.diagonal"), new Vec3(1.5, 1.0, 0.5), -854017).<GuideScene.Element>from(t + 20).lasting(110));
      b.wait(130);
      return b.build();
   }

   private static GuideScene spiralHarm(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.spiral_harm"));
      AABB all = new AABB(-1.0, 0.0, 0.0, 2.0, 1.0, 1.0);
      plateAround(b, all, 1, 3);

      for (int x = -1; x <= 1; x++) {
         b.add(structure(block, new BlockPos(x, 0, 0), UnaryOperator.identity()).from(b.now() + (x + 1) * 5));
      }

      b.frame(all);
      b.wait(30);
      int t = b.now();
      Vec3 front = new Vec3(0.5, 0.1, -0.15);
      GuideScene.Path walk = b.add(new GuideScene.Path(-22374, new Vec3(0.5, 0.1, -2.5), front).<GuideScene.Element>from(t).lasting(110));
      walk.grow = 30.0F;
      b.add(new GuideScene.FloatingText(Component.literal("✖"), front.add(0.0, 1.1, 0.0), -22374).<GuideScene.Element>from(t + 30).lasting(40));
      pricks(b, new Vec3(0.5, 0.9, 0.0), t + 34, t + 100, 10);
      b.add(new GuideScene.Outline(new AABB(-1.0, 0.0, 0.0, 2.0, 1.5, 1.0).deflate(0.02), -22374).<GuideScene.Element>from(t + 20).lasting(90));
      b.add(new GuideScene.Callout(tr("spiral.harm", 1.5), new Vec3(0.5, 1.5, 0.5), -22374).<GuideScene.Element>from(t + 20).lasting(95));
      b.wait(120);
      t = b.now();
      GuideScene.Path around = b.add(
         new GuideScene.Path(-5312324, new Vec3(0.5, 0.1, -2.5), new Vec3(-2.0, 0.1, -1.0), new Vec3(-2.0, 0.1, 2.0), new Vec3(0.5, 0.1, 3.0))
            .<GuideScene.Element>from(t)
            .lasting(90)
      );
      around.grow = 30.0F;
      b.add(new GuideScene.Callout(tr("spiral.mobs"), new Vec3(-2.0, 0.1, 0.5), -5312324).<GuideScene.Element>from(t + 10).lasting(85));
      b.wait(100);
      return b.build();
   }

   private static GuideScene spiralCut(DecoBlock block) {
      ItemStack cutters = new ItemStack((ItemLike)ModItems.WIRE_CUTTERS.get());
      GuideScene.Builder b = GuideScene.builder(tr("scene.spiral_cut"));
      AABB bounds = bounds(block);
      plateAround(b, bounds, 1, 1);
      GuideScene.Blocks first = b.add(structure(block, BlockPos.ZERO, UnaryOperator.identity()).from(b.now()));
      b.frame(bounds);
      b.wait(16);
      int t = b.now();
      Vec3 top = top(bounds);
      b.add(new GuideScene.Input(top, GuideScene.Input.Kind.HOLD_LEFT, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(96));
      b.add(new GuideScene.Callout(tr("spiral.cut_hand", 8), top, -22374).<GuideScene.Element>from(t + 6).lasting(96));
      pricks(b, top, t + 10, t + 90, 20);
      first.until(t + 90);
      b.wait(110);
      t = b.now();
      GuideScene.Blocks second = b.add(structure(block, BlockPos.ZERO, UnaryOperator.identity()).from(t));
      b.add(new GuideScene.Input(top, GuideScene.Input.Kind.HOLD_LEFT, cutters).<GuideScene.Element>from(t + 16).lasting(50));
      second.until(t + 16 + 8 + 40);
      b.add(new GuideScene.Callout(tr("spiral.cut_cutters", 2), top, -5312324).<GuideScene.Element>from(t + 20).lasting(90));
      b.wait(110);
      return b.build();
   }

   private static GuideScene variants(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.variants"));
      List<DecoBlock> family = ModBlocks.all().stream().filter(entry -> block.buildingTextures().equals(entry.buildingTextures())).toList();
      double step = 1.5;
      AABB all = new AABB(0.0, 0.0, 0.0, (family.size() - 1) * step + 1.0, 1.0, 1.0);
      plateAround(b, all, 1, 1);
      b.frame(all);

      for (int i = 0; i < family.size(); i++) {
         b.add(GuideScene.Blocks.of(showcase(family.get(i)), new Vec3(i * step, 0.0, 0.0)).from(b.now() + i * 5));
      }

      b.wait(20 + family.size() * 5);
      int t = b.now();
      int own = family.indexOf(block);
      AABB box = shapeBounds(showcase(block)).move(own * step, 0.0, 0.0);
      b.add(new GuideScene.Outline(box.inflate(0.05), -854017).<GuideScene.Element>from(t).lasting(150));
      b.add(new GuideScene.Marker(new ItemStack(block).getHoverName(), top(box), -854017).<GuideScene.Element>from(t).lasting(150));
      b.add(new GuideScene.Callout(tr("building.variants"), top(all), -854017).<GuideScene.Element>from(t + 6).lasting(80));
      b.add(new GuideScene.Callout(tr("building.stonecutter"), top(all), -6101761).<GuideScene.Element>from(t + 80).lasting(80));
      b.wait(170);
      return b.build();
   }

   private static BlockState showcase(DecoBlock block) {
      BlockState state = block.get().defaultBlockState();
      return block.get() instanceof StairBlock ? (BlockState)state.setValue(StairBlock.FACING, Direction.SOUTH) : state;
   }

   private static GuideScene slab(DecoBlock block, ItemStack stack) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.slab"));
      BlockState lower = (BlockState)block.get().defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
      AABB all = new AABB(-1.0, 0.0, 0.0, 2.0, 1.0, 1.0);
      plateAround(b, all, 1, 1);
      b.frame(all);
      b.add(GuideScene.Blocks.of(Blocks.STONE.defaultBlockState(), new Vec3(-1.0, 0.0, 0.0)).from(b.now()));
      b.wait(14);
      int t = b.now();
      b.add(new GuideScene.Input(new Vec3(0.0, 0.25, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(26));
      GuideScene.Blocks bottom = b.add(GuideScene.Blocks.of(lower, Vec3.ZERO).from(t + 10));
      b.add(new GuideScene.Input(new Vec3(0.0, 0.75, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t + 40).lasting(26));
      GuideScene.Blocks upper = b.add(GuideScene.Blocks.of((BlockState)lower.setValue(SlabBlock.TYPE, SlabType.TOP), new Vec3(0.0, 0.0, 0.0)).from(t + 50));
      upper.dropHeight = 0.0F;
      b.add(new GuideScene.Callout(tr("slab.halves"), new Vec3(0.5, 1.0, 0.5), -854017).<GuideScene.Element>from(t + 14).lasting(90));
      b.wait(100);
      t = b.now();
      b.add(new GuideScene.Outline(new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0).inflate(0.04), -6101761).<GuideScene.Element>from(t).lasting(70));
      b.add(GuideScene.Blocks.of((BlockState)lower.setValue(SlabBlock.TYPE, SlabType.DOUBLE), Vec3.ZERO).replacing(bottom, t));
      upper.until(t);
      upper.leave = 0;
      b.add(new GuideScene.Callout(tr("slab.double"), new Vec3(0.5, 1.0, 0.5), -6101761).<GuideScene.Element>from(t + 4).lasting(80));
      b.wait(90);
      t = b.now();
      b.add(new GuideScene.Input(new Vec3(1.5, 0.0, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(24));
      GuideScene.Blocks floor = b.add(GuideScene.Blocks.of(lower, new Vec3(1.0, 0.0, 0.0)).from(t + 10));
      b.add(new GuideScene.Input(new Vec3(1.5, 0.5, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t + 36).lasting(24));
      b.add(GuideScene.Blocks.of((BlockState)lower.setValue(SlabBlock.TYPE, SlabType.DOUBLE), new Vec3(1.0, 0.0, 0.0)).replacing(floor, t + 46));
      b.add(new GuideScene.Callout(tr("slab.stack"), new Vec3(1.5, 1.0, 0.5), -854017).<GuideScene.Element>from(t + 6).lasting(80));
      b.wait(100);
      return b.build();
   }

   private static GuideScene verticalSlab(DecoBlock block, ItemStack stack) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.vertical_slab"));
      BlockState half = block.get().defaultBlockState();
      AABB all = new AABB(-1.0, 0.0, 0.0, 2.0, 1.0, 2.0);
      plateAround(b, all, 1, 1);
      b.frame(all);
      b.add(GuideScene.Blocks.of(Blocks.STONE.defaultBlockState(), new Vec3(0.0, 0.0, 1.0)).from(b.now()));
      b.wait(14);
      int t = b.now();
      b.add(new GuideScene.Input(new Vec3(0.5, 0.5, 1.0), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(26));
      GuideScene.Blocks standing = b.add(GuideScene.Blocks.of((BlockState)half.setValue(VerticalSlabBlock.FACING, Direction.SOUTH), Vec3.ZERO).from(t + 10));
      b.add(new GuideScene.Callout(tr("vertical_slab.wall"), new Vec3(0.5, 1.0, 0.5), -854017).<GuideScene.Element>from(t + 14).lasting(80));
      b.wait(90);
      t = b.now();
      b.add(new GuideScene.Input(new Vec3(0.5, 0.5, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(26));
      b.add(GuideScene.Blocks.of((BlockState)half.setValue(VerticalSlabBlock.DOUBLE, true), Vec3.ZERO).replacing(standing, t + 10));
      b.add(new GuideScene.Outline(new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0).inflate(0.04), -6101761).<GuideScene.Element>from(t + 10).lasting(70));
      b.add(new GuideScene.Callout(tr("vertical_slab.double"), new Vec3(0.5, 1.0, 0.5), -6101761).<GuideScene.Element>from(t + 12).lasting(80));
      b.wait(90);
      t = b.now();
      b.add(new GuideScene.Input(new Vec3(1.5, 0.0, 0.15), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(24));
      b.add(GuideScene.Blocks.of((BlockState)half.setValue(VerticalSlabBlock.FACING, Direction.NORTH), new Vec3(1.0, 0.0, 0.0)).from(t + 10));
      b.add(new GuideScene.Input(new Vec3(1.85, 0.0, 1.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t + 34).lasting(24));
      b.add(GuideScene.Blocks.of((BlockState)half.setValue(VerticalSlabBlock.FACING, Direction.EAST), new Vec3(1.0, 0.0, 1.0)).from(t + 44));
      b.add(new GuideScene.Callout(tr("vertical_slab.ground"), new Vec3(1.5, 1.0, 1.0), -854017).<GuideScene.Element>from(t + 6).lasting(90));
      b.wait(110);
      return b.build();
   }

   private static GuideScene stairs(DecoBlock block, ItemStack stack) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.stairs"));
      BlockState up = (BlockState)block.get().defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH);
      AABB all = new AABB(-1.0, 0.0, 0.0, 2.0, 1.0, 1.0);
      plateAround(b, all, 1, 1);
      b.frame(all);
      int t = b.now();
      b.add(new GuideScene.Input(new Vec3(-0.5, 0.0, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(26));
      b.add(GuideScene.Blocks.of(up, new Vec3(-1.0, 0.0, 0.0)).from(t + 10));
      b.add(new GuideScene.Callout(tr("stairs.place"), new Vec3(-0.5, 1.0, 0.5), -854017).<GuideScene.Element>from(t + 14).lasting(80));
      b.wait(90);
      t = b.now();
      b.add(GuideScene.Blocks.of(Blocks.STONE.defaultBlockState(), new Vec3(1.0, 0.0, 0.0)).from(t));
      b.add(new GuideScene.Input(new Vec3(1.0, 0.8, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t + 12).lasting(26));
      b.add(GuideScene.Blocks.of((BlockState)up.setValue(StairBlock.HALF, Half.TOP), Vec3.ZERO).from(t + 22));
      b.add(new GuideScene.Callout(tr("stairs.upside"), new Vec3(0.5, 1.0, 0.5), -854017).<GuideScene.Element>from(t + 24).lasting(80));
      b.wait(100);
      t = b.now();
      b.add(new GuideScene.Callout(tr("stairs.corner"), null, -5256986).<GuideScene.Element>from(t).lasting(80));
      b.wait(90);
      return b.build();
   }

   private static GuideScene verticalStairs(DecoBlock block, ItemStack stack) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.vertical_stairs"));
      BlockState corner = block.get().defaultBlockState();
      AABB all = new AABB(-1.0, 0.0, -1.0, 3.0, 1.0, 2.0);
      plateAround(b, all, 1, 1);
      b.frame(all);
      Vec3[] players = new Vec3[]{new Vec3(1.6, 0.4, -0.6), new Vec3(1.4, 0.4, 1.6)};
      Vec3[] spots = new Vec3[]{Vec3.ZERO, new Vec3(2.0, 0.0, 0.0)};
      int first = b.now();

      for (int i = 0; i < spots.length; i++) {
         int t = b.now();
         Vec3 centre = spots[i].add(0.5, 0.0, 0.5);
         Vec3 toward = players[i].subtract(centre);
         Direction facing = VerticalStairBlock.facingTowards(toward.x, toward.z);
         GuideScene.FloatingItem head = b.add(new GuideScene.FloatingItem(playerHead(), players[i], 0.7F));
         head.<GuideScene.Element>from(t).lasting(70);
         head.spin = false;
         head.facing = (float)Math.toDegrees(Math.atan2(-toward.x, -toward.z));
         b.add(new GuideScene.Input(centre, GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t + 8).lasting(24));
         b.add(GuideScene.Blocks.of((BlockState)corner.setValue(VerticalStairBlock.FACING, facing), spots[i]).from(t + 18));
         double x = spots[i].x + (toward.x >= 0.0 ? 0.5 : 0.0);
         double z = spots[i].z + (toward.z >= 0.0 ? 0.5 : 0.0);
         b.add(new GuideScene.Outline(new AABB(x, 0.0, z, x + 0.5, 1.0, z + 0.5).inflate(0.02), -5312324).<GuideScene.Element>from(t + 26).lasting(60));
         b.wait(80);
      }

      b.add(new GuideScene.Callout(tr("vertical_stairs.turn"), new Vec3(1.5, 1.0, 0.5), -854017).<GuideScene.Element>from(first + 10).lasting(140));
      int t = b.now();
      b.add(new GuideScene.Callout(tr("vertical_stairs.use"), null, -5256986).<GuideScene.Element>from(t).lasting(80));
      b.wait(90);
      return b.build();
   }

   private static BlockState hatch(DecoBlock block, HatchBlock.Mount mount, Direction facing, boolean open) {
      return (BlockState)((BlockState)((BlockState)block.get().defaultBlockState().setValue(HatchBlock.MOUNT, mount)).setValue(HatchBlock.FACING, facing))
         .setValue(HatchBlock.OPEN, open);
   }

   private static GuideScene hatchOpen(DecoBlock block, ItemStack stack) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.hatch_open"));
      AABB all = new AABB(0.0, 0.0, 0.0, 2.0, 1.0, 1.0);
      plateAround(b, all, 1, 1);
      b.frame(all);
      Vec3 top = new Vec3(0.5, 1.0, 0.5);
      GuideScene.Blocks shut = b.add(GuideScene.Blocks.of(hatch(block, HatchBlock.Mount.FLOOR, Direction.NORTH, false), Vec3.ZERO).from(b.now()));
      b.wait(16);
      int t = b.now();
      b.add(new GuideScene.Input(new Vec3(0.5, 0.2, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(26));
      GuideScene.Blocks open = b.add(GuideScene.Blocks.of(hatch(block, HatchBlock.Mount.FLOOR, Direction.NORTH, true), Vec3.ZERO).replacing(shut, t + 8));
      b.add(new GuideScene.Callout(tr("hatch.open"), top, -854017).<GuideScene.Element>from(t + 10).lasting(80));
      b.wait(90);
      t = b.now();
      GuideScene.Path down = b.add(
         new GuideScene.Path(-5312324, new Vec3(0.5, 1.6, 0.5), new Vec3(0.5, 0.6, 0.5), new Vec3(0.5, -0.8, 0.5)).<GuideScene.Element>from(t).lasting(80)
      );
      down.grow = 20.0F;
      b.add(new GuideScene.Callout(tr("hatch.through"), top, -5312324).<GuideScene.Element>from(t + 4).lasting(80));
      b.wait(90);
      t = b.now();
      b.add(new GuideScene.Input(new Vec3(0.5, 0.2, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(26));
      shut = b.add(GuideScene.Blocks.of(hatch(block, HatchBlock.Mount.FLOOR, Direction.NORTH, false), Vec3.ZERO).replacing(open, t + 8));
      b.wait(40);
      BlockState lever = (BlockState)((BlockState)Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE, AttachFace.FLOOR))
         .setValue(LeverBlock.FACING, Direction.WEST);
      Vec3 leverAt = new Vec3(1.0, 0.0, 0.0);
      GuideScene.Blocks off = b.add(GuideScene.Blocks.of(lever, leverAt).from(b.now() - 30));
      t = b.now();
      b.add(new GuideScene.Input(new Vec3(1.5, 0.3, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(26));
      GuideScene.Blocks on = b.add(GuideScene.Blocks.of((BlockState)lever.setValue(LeverBlock.POWERED, true), leverAt).replacing(off, t + 8));
      open = b.add(GuideScene.Blocks.of(hatch(block, HatchBlock.Mount.FLOOR, Direction.NORTH, true), Vec3.ZERO).replacing(shut, t + 10));
      b.add(new GuideScene.Callout(tr("hatch.redstone"), top, -22374).<GuideScene.Element>from(t + 10).lasting(90));
      b.wait(80);
      t = b.now();
      b.add(new GuideScene.Input(new Vec3(1.5, 0.3, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(26));
      b.add(GuideScene.Blocks.of(lever, leverAt).replacing(on, t + 8));
      b.add(GuideScene.Blocks.of(hatch(block, HatchBlock.Mount.FLOOR, Direction.NORTH, false), Vec3.ZERO).replacing(open, t + 10));
      b.wait(50);
      return b.build();
   }

   private static GuideScene hatchMount(DecoBlock block, ItemStack stack) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.hatch_mount"));
      AABB all = new AABB(-3.0, 0.0, 0.0, 4.0, 2.0, 2.0);
      plateAround(b, all, 1, 1);
      b.frame(all);
      BlockState stone = Blocks.STONE.defaultBlockState();

      record Way(HatchBlock.Mount mount, Direction facing, Vec3 at, Vec3 support, Vec3 click, GuideScene.Input.Kind kind, String text) {
      }

      List<Way> ways = List.of(
         new Way(
            HatchBlock.Mount.FLOOR, Direction.NORTH, new Vec3(-3.0, 0.0, 0.0), null, new Vec3(-2.5, 0.0, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, "hatch.floor"
         ),
         new Way(
            HatchBlock.Mount.ROOF,
            Direction.NORTH,
            new Vec3(-1.0, 0.0, 0.0),
            new Vec3(-1.0, 0.0, 1.0),
            new Vec3(-0.5, 0.8, 1.0),
            GuideScene.Input.Kind.RIGHT_CLICK,
            "hatch.roof"
         ),
         new Way(
            HatchBlock.Mount.CEILING,
            Direction.NORTH,
            new Vec3(1.0, 0.0, 0.0),
            new Vec3(1.0, 1.0, 0.0),
            new Vec3(1.5, 1.0, 0.5),
            GuideScene.Input.Kind.RIGHT_CLICK,
            "hatch.ceiling"
         ),
         new Way(
            HatchBlock.Mount.WALL,
            Direction.NORTH,
            new Vec3(3.0, 0.0, 0.0),
            new Vec3(3.0, 0.0, 1.0),
            new Vec3(3.5, 0.5, 1.0),
            GuideScene.Input.Kind.SHIFT_RIGHT_CLICK,
            "hatch.wall"
         )
      );
      List<GuideScene.Blocks> placed = new ArrayList<>();

      for (Way way : ways) {
         int t = b.now();
         if (way.support() != null) {
            b.add(GuideScene.Blocks.of(stone, way.support()).from(t));
         }

         b.add(new GuideScene.Input(way.click(), way.kind(), stack).<GuideScene.Element>from(t + 8).lasting(26));
         placed.add(b.add(GuideScene.Blocks.of(hatch(block, way.mount(), way.facing(), false), way.at()).from(t + 18)));
         b.add(new GuideScene.Callout(tr(way.text()), way.at().add(0.5, 1.0, 0.5), -854017).<GuideScene.Element>from(t + 20).lasting(70));
         b.wait(80);
      }

      int t = b.now();

      for (int i = 0; i < ways.size(); i++) {
         Way way = ways.get(i);
         b.add(GuideScene.Blocks.of(hatch(block, way.mount(), way.facing(), true), way.at()).replacing(placed.get(i), t + i * 6));
      }

      b.add(new GuideScene.Callout(tr("hatch.any"), top(all), -854017).<GuideScene.Element>from(t + 6).lasting(90));
      b.wait(110);
      return b.build();
   }

   private static GuideScene bed(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.bed"));
      AABB bounds = bounds(block);
      plateAround(b, bounds, 1, 1);
      b.add(structure(block, BlockPos.ZERO, UnaryOperator.identity()).from(b.now()));
      b.frame(bounds.expandTowards(0.0, 1.0, 0.0));
      b.wait(16);
      int t = b.now();
      Vec3 top = top(bounds);
      b.add(new GuideScene.Input(top, GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(36));
      b.add(new GuideScene.Callout(tr("bed.sleep"), top, -854017).<GuideScene.Element>from(t + 10).lasting(90));

      for (int i = 0; i < 6; i++) {
         GuideScene.FloatingText z = b.add(
            new GuideScene.FloatingText(Component.literal(i % 2 == 0 ? "Z" : "z"), top.add(0.25 * (i % 3) - 0.25, 0.1, 0.0), -4667137)
               .<GuideScene.Element>from(t + 16 + i * 10)
               .lasting(30)
         );
         z.rise = 1.0F;
      }

      b.add(new GuideScene.ActionBar(Component.translatable("block.concord_deco.bed.respawn_set")).<GuideScene.Element>from(t + 50).lasting(70));
      b.add(new GuideScene.Callout(tr("bed.respawn"), top, -5312324).<GuideScene.Element>from(t + 60).lasting(80));
      b.wait(150);
      return b.build();
   }

   private static GuideScene workbench(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.workbench"));
      AABB bounds = bounds(block);
      plateAround(b, bounds, 1, 1);
      b.add(structure(block, BlockPos.ZERO, UnaryOperator.identity()).from(b.now()));
      b.frame(bounds);
      b.wait(16);
      List<ItemStack> tabs = new ArrayList<>();
      Map<Category, ItemStack> firsts = new EnumMap<>(Category.class);

      for (DecoBlock entry : ModBlocks.all()) {
         firsts.putIfAbsent(entry.category(), new ItemStack(entry));
      }

      tabs.addAll(firsts.values());
      List<ItemStack> entries = ModBlocks.all().stream().limit(21L).<ItemStack>map(ItemStack::new).toList();
      int t = b.now();
      Vec3 top = top(bounds);
      b.add(new GuideScene.Input(top, GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(36));
      b.add(
         new GuideScene.Popup(
               top,
               Component.translatable("container.concord_deco.workbench"),
               new ItemStack(block),
               Math.max(GuidePopups.catalogueWidth(), tabs.size() * 20),
               GuidePopups.catalogueHeight(entries.size()),
               GuidePopups.catalogue(tabs, entries)
            )
            .<GuideScene.Element>from(t + 10)
            .lasting(170)
      );
      b.add(new GuideScene.Callout(tr("workbench.catalogue"), top, -854017).<GuideScene.Element>from(t + 14).lasting(80));
      b.add(new GuideScene.Callout(tr("workbench.craft"), top, -854017).<GuideScene.Element>from(t + 96).lasting(80));
      b.wait(190);
      return b.build();
   }

   private static GuideLibrary.SceneBlocks vehicle() {
      GuideLibrary.SceneBlocks blocks = new GuideLibrary.SceneBlocks();
      BlockState hull = Blocks.GREEN_CONCRETE.defaultBlockState();

      for (int x = 0; x < 3; x++) {
         for (int z = 0; z < 4; z++) {
            for (int y = 0; y < 2; y++) {
               blocks.put(x, y, z, hull);
            }
         }
      }

      blocks.put(1, 2, 1, hull);
      blocks.put(1, 2, 2, hull);
      return blocks;
   }

   private static GuideScene netDrape(ItemStack tool) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.net_drape"));
      GuideLibrary.SceneBlocks scene = vehicle();
      AABB area = new AABB(-1.0, 0.0, -1.0, 4.0, 3.0, 5.0);
      plateAround(b, area, 0, 0);
      b.add(scene.element().from(b.now()));
      b.frame(area);
      b.wait(16);
      int t = b.now();
      Vec3 first = new Vec3(-0.5, 0.0, -0.5);
      Vec3 second = new Vec3(3.5, 0.0, 4.5);
      b.add(new GuideScene.Input(first, GuideScene.Input.Kind.RIGHT_CLICK, tool).<GuideScene.Element>from(t).lasting(26));
      b.add(new GuideScene.Callout(tr("net.corner"), first, -854017).<GuideScene.Element>from(t + 10).lasting(70));
      b.add(new GuideScene.Outline(new AABB(-1.0, -0.02, -1.0, 4.0, 0.02, 5.0), -6101761).<GuideScene.Element>from(t + 10).lasting(110));
      b.wait(70);
      t = b.now();
      b.add(new GuideScene.Input(second, GuideScene.Input.Kind.RIGHT_CLICK, tool).<GuideScene.Element>from(t).lasting(26));
      DrapedNet net = new DrapedNet(1L, 0, Direction.UP, -1, -1, 5, 6, NetDraper.drape(scene, Direction.UP, -1, -1, 5, 6, 3, -1, List.of()), 7L);
      b.add(new GuideScene.Net(net).from(t + 10));
      b.add(new GuideScene.Callout(tr("net.laid"), top(area), -854017).<GuideScene.Element>from(t + 14).lasting(100));
      b.add(new GuideScene.Callout(tr("net.through"), first, -5312324).<GuideScene.Element>from(t + 116).lasting(90));
      b.wait(210);
      t = b.now();
      b.add(new GuideScene.Callout(tr("net.terrain"), top(area), -854017).<GuideScene.Element>from(t).lasting(90));
      b.add(new GuideScene.Input(top(area).add(0.0, 1.0, 0.0), GuideScene.Input.Kind.SHIFT_RIGHT_CLICK, tool).<GuideScene.Element>from(t).lasting(26));
      b.wait(100);
      return b.build();
   }

   private static GuideScene netRemove(ItemStack tool) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.net_remove"));
      GuideLibrary.SceneBlocks scene = vehicle();
      AABB area = new AABB(-1.0, 0.0, -1.0, 4.0, 3.0, 5.0);
      plateAround(b, area, 0, 0);
      b.add(scene.element().from(b.now()));
      b.frame(area);
      DrapedNet net = new DrapedNet(2L, 0, Direction.UP, -1, -1, 5, 6, NetDraper.drape(scene, Direction.UP, -1, -1, 5, 6, 3, -1, List.of()), 9L);
      GuideScene.Net shown = b.add(new GuideScene.Net(net).from(b.now()));
      b.wait(20);
      int t = b.now();
      Vec3 top = new Vec3(1.5, 3.1, 1.5);
      b.add(new GuideScene.Input(top, GuideScene.Input.Kind.SHIFT_RIGHT_CLICK, tool).<GuideScene.Element>from(t).lasting(26));
      shown.until(t + 10);
      b.add(new GuideScene.Callout(tr("net.remove"), top, -854017).<GuideScene.Element>from(t + 12).lasting(90));
      b.wait(100);
      t = b.now();
      b.add(new GuideScene.Callout(tr("net.breaks"), top, -7275).<GuideScene.Element>from(t).lasting(100));
      b.wait(110);
      return b.build();
   }

   private static GuideScene netTaut(ItemStack tool) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.net_taut"));
      GuideLibrary.SceneBlocks scene = new GuideLibrary.SceneBlocks();
      BlockState post = Blocks.OAK_FENCE.defaultBlockState();

      for (int y = 0; y < 3; y++) {
         scene.put(0, y, 0, post);
         scene.put(4, y, 4, post);
      }

      AABB area = new AABB(0.0, 0.0, 0.0, 5.0, 3.5, 5.0);
      plateAround(b, area, 1, 1);
      b.add(scene.element().from(b.now()));
      b.frame(area);
      b.wait(16);
      int t = b.now();
      Vec3 first = new Vec3(0.5, 3.0, 0.5);
      Vec3 second = new Vec3(4.5, 3.0, 4.5);
      b.add(new GuideScene.Input(first, GuideScene.Input.Kind.RIGHT_CLICK, tool).<GuideScene.Element>from(t).lasting(26));
      b.add(new GuideScene.Callout(tr("net.taut_first"), first, -854017).<GuideScene.Element>from(t + 10).lasting(70));
      b.wait(70);
      t = b.now();
      b.add(new GuideScene.Input(second, GuideScene.Input.Kind.RIGHT_CLICK, tool).<GuideScene.Element>from(t).lasting(26));
      DrapedNet net = new DrapedNet(3L, 0, Direction.UP, 0, 0, 5, 5, NetDraper.stretch(Direction.UP, 0, 0, 5, 5, 0.5, 0.5, 3.05, 4.5, 4.5, 3.05), 11L);
      b.add(new GuideScene.Net(net).from(t + 10));
      b.add(new GuideScene.Callout(tr("net.taut"), top(area), -854017).<GuideScene.Element>from(t + 14).lasting(110));
      b.add(new GuideScene.Callout(tr("net.screen"), second, -854017).<GuideScene.Element>from(t + 126).lasting(90));
      b.wait(230);
      return b.build();
   }

   private static GuideScene.Blocks door(DecoBlock block, Function<Float, BlockState> stateAt) {
      ReinforcedDoorBlock door = (ReinforcedDoorBlock)block.get();
      GuideScene.Blocks blocks = GuideScene.Blocks.ownEntity(block, door.stateFor(FACING, 0), Vec3.ZERO);
      blocks.stateAt = stateAt;
      return blocks;
   }

   private static GuideScene.Blocks weaponBox(DecoBlock block, int[] openAt, Function<Float, List<ItemStack>> itemsAt) {
      WeaponBoxBlock box = (WeaponBoxBlock)block.get();
      BlockState shut = box.stateFor(FACING, 0);
      GuideScene.Blocks blocks = GuideScene.Blocks.ownEntity(block, shut, Vec3.ZERO);
      blocks.stateAt = time -> (BlockState)shut.setValue(WeaponBoxBlock.OPEN, time >= openAt[0] && time < openAt[1]);
      blocks.entityAt = (entity, time) -> {
         if (entity instanceof WeaponBoxBlockEntity weapons) {
            List<ItemStack> items = itemsAt.apply(time);

            for (int slot = 0; slot < 3; slot++) {
               weapons.items().set(slot, slot < items.size() ? items.get(slot) : ItemStack.EMPTY);
            }
         }
      };
      return blocks;
   }

   private static GuideScene weaponBoxOpen(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.weapon_box_open"));
      AABB bounds = bounds(block);
      AABB all = bounds.expandTowards(0.0, 0.6, 0.0);
      int[] openAt = new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE};
      plateAround(b, all, 1, 1);
      b.add(weaponBox(block, openAt, time -> List.of()).from(b.now()));
      b.frame(all);
      b.wait(16);
      Vec3 lid = top(bounds);
      int t = b.now();
      openAt[0] = t + 10;
      b.add(new GuideScene.Input(lid, GuideScene.Input.Kind.SHIFT_RIGHT_CLICK, new ItemStack(Items.IRON_SWORD)).<GuideScene.Element>from(t).lasting(26));
      b.add(new GuideScene.Callout(tr("weapon_box.open"), lid, -854017).<GuideScene.Element>from(t + 14).lasting(90));
      b.wait(110);
      t = b.now();
      b.add(
         new GuideScene.Outline(new AABB(bounds.minX, bounds.maxY, bounds.minZ, bounds.maxX, bounds.maxY + 1.0, bounds.maxZ), -7275)
            .<GuideScene.Element>from(t)
            .lasting(80)
      );
      b.add(new GuideScene.Callout(tr("weapon_box.room"), lid, -7275).<GuideScene.Element>from(t + 4).lasting(80));
      b.wait(90);
      t = b.now();
      openAt[1] = t + 10;
      b.add(new GuideScene.Input(lid, GuideScene.Input.Kind.SHIFT_RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(26));
      b.wait(60);
      return b.build();
   }

   private static GuideScene weaponBoxItems(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.weapon_box_items"));
      AABB bounds = bounds(block);
      AABB all = bounds.expandTowards(0.0, 0.6, 0.0);
      ItemStack[] laid = new ItemStack[]{new ItemStack(Items.CROSSBOW), new ItemStack(Items.IRON_SWORD), new ItemStack(Items.BOW)};
      int[] laidAt = new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE};
      int[] takenAt = new int[]{Integer.MAX_VALUE};
      int[] openAt = new int[]{0, Integer.MAX_VALUE};
      plateAround(b, all, 1, 1);
      b.add(weaponBox(block, openAt, time -> {
         List<ItemStack> items = new ArrayList<>();

         for (int slot = 0; slot < laid.length; slot++) {
            items.add(!(time >= laidAt[slot]) || slot == 1 && time >= takenAt[0] ? ItemStack.EMPTY : laid[slot]);
         }

         return items;
      }).from(b.now()));
      b.frame(all);
      b.wait(16);
      int t = b.now();
      b.add(new GuideScene.Callout(tr("weapon_box.lay"), top(bounds), -854017).<GuideScene.Element>from(t).lasting(120));

      for (int slot = 0; slot < laid.length; slot++) {
         Vec3 at = WeaponBoxBlock.slotCentre(BlockPos.ZERO, FACING, slot);
         laidAt[slot] = t + 10;
         b.add(new GuideScene.Input(at, GuideScene.Input.Kind.RIGHT_CLICK, laid[slot]).<GuideScene.Element>from(t).lasting(24));
         b.wait(40);
         t = b.now();
      }

      b.wait(20);
      t = b.now();
      Vec3 middle = WeaponBoxBlock.slotCentre(BlockPos.ZERO, FACING, 1);
      takenAt[0] = t + 10;
      b.add(new GuideScene.Input(middle, GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(26));
      b.add(new GuideScene.FloatingItem(laid[1], middle.add(0.0, 0.5, 0.0), 0.5F).<GuideScene.Element>from(t + 10).lasting(40));
      b.add(new GuideScene.Callout(tr("weapon_box.take"), top(bounds), -854017).<GuideScene.Element>from(t + 14).lasting(80));
      b.wait(100);
      t = b.now();
      openAt[1] = t + 10;
      b.add(new GuideScene.Input(top(bounds), GuideScene.Input.Kind.SHIFT_RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(26));
      b.add(new GuideScene.Callout(tr("weapon_box.close"), top(bounds), -5256986).<GuideScene.Element>from(t + 14).lasting(90));
      b.wait(110);
      return b.build();
   }

   private static GuideScene doorValve(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.door_valve"));
      ReinforcedDoorBlock door = (ReinforcedDoorBlock)block.get();
      BlockState closed = door.stateFor(FACING, 0);
      BlockState fitted = (BlockState)closed.setValue(ReinforcedDoorBlock.VALVE_FRONT, true);
      AABB bounds = bounds(block);
      AABB valve = door.valveBox(closed, BlockPos.ZERO, ReinforcedDoorBlock.Side.FRONT);
      Vec3 wheel = valve.getCenter();
      ItemStack valveItem = new ItemStack((ItemLike)ModItems.DOOR_VALVE.get());
      int[] fittedAt = new int[]{Integer.MAX_VALUE};
      plateAround(b, bounds, 1, 2);
      b.add(door(block, time -> time >= fittedAt[0] ? fitted : closed).from(b.now()));
      b.frame(bounds);
      b.wait(16);
      int t = b.now();
      b.add(new GuideScene.Input(wheel, GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(26));
      b.add(new GuideScene.ActionBar(Component.translatable("message.concord_deco.door.no_valve")).<GuideScene.Element>from(t + 10).lasting(70));
      b.add(new GuideScene.Callout(tr("door.locked"), top(bounds), -22374).<GuideScene.Element>from(t + 12).lasting(80));
      b.wait(96);
      t = b.now();
      b.add(new GuideScene.FloatingItem(valveItem, wheel.add(0.0, 0.0, -0.9), 0.5F).<GuideScene.Element>from(t).lasting(60));
      b.add(new GuideScene.Outline(valve.inflate(0.03), -7275).<GuideScene.Element>from(t + 6).lasting(64));
      b.add(new GuideScene.Callout(tr("door.highlight"), wheel, -7275).<GuideScene.Element>from(t + 8).lasting(70));
      b.wait(80);
      t = b.now();
      fittedAt[0] = t + 10;
      b.add(new GuideScene.Input(wheel, GuideScene.Input.Kind.RIGHT_CLICK, valveItem).<GuideScene.Element>from(t).lasting(26));
      b.add(new GuideScene.Callout(tr("door.valve"), top(bounds), -854017).<GuideScene.Element>from(t + 14).lasting(90));
      b.wait(110);
      return b.build();
   }

   private static GuideScene doorOpen(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.door_open"));
      ReinforcedDoorBlock door = (ReinforcedDoorBlock)block.get();
      BlockState fitted = (BlockState)door.stateFor(FACING, 0).setValue(ReinforcedDoorBlock.VALVE_FRONT, true);
      BlockState open = (BlockState)fitted.setValue(ReinforcedDoorBlock.OPEN, true);
      AABB bounds = bounds(block);
      AABB all = bounds.inflate(bounds.getXsize() * 0.8, 0.0, bounds.getXsize() * 0.8);
      Vec3 wheel = door.valveBox(fitted, BlockPos.ZERO, ReinforcedDoorBlock.Side.FRONT).getCenter();
      int[] times = new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE};
      plateAround(b, all, 0, 0);
      b.add(
         door(
               block,
               time -> time >= times[2]
                  ? (BlockState)fitted.setValue(ReinforcedDoorBlock.VALVE_FRONT, false)
                  : (time >= times[0] && time < times[1] ? open : fitted)
            )
            .from(b.now())
      );
      b.frame(all);
      b.wait(16);
      int t = b.now();
      times[0] = t + 10;
      b.add(new GuideScene.Input(wheel, GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(26));
      b.add(new GuideScene.Callout(tr("door.open"), top(bounds), -854017).<GuideScene.Element>from(t + 14).lasting(90));
      b.wait(110);
      t = b.now();
      times[1] = t + 10;
      b.add(new GuideScene.Input(wheel, GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(26));
      b.add(new GuideScene.Callout(tr("door.side"), top(bounds), -854017).<GuideScene.Element>from(t + 14).lasting(90));
      b.wait(110);
      t = b.now();
      times[2] = t + 10;
      b.add(new GuideScene.Input(wheel, GuideScene.Input.Kind.SHIFT_RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(26));
      b.add(
         new GuideScene.FloatingItem(new ItemStack((ItemLike)ModItems.DOOR_VALVE.get()), wheel.add(0.0, 0.0, -0.6), 0.5F)
            .<GuideScene.Element>from(t + 12)
            .lasting(50)
      );
      b.add(new GuideScene.Callout(tr("door.take"), top(bounds), -5256986).<GuideScene.Element>from(t + 14).lasting(90));
      b.wait(110);
      return b.build();
   }

   private static GuideScene blastproof(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.blastproof"));
      AABB bounds = bounds(block);
      AABB all = bounds.minmax(new AABB(bounds.maxX + 0.5, 0.0, 0.0, bounds.maxX + 1.5, 1.0, 1.0));
      plateAround(b, all, 1, 1);
      b.add(structure(block, BlockPos.ZERO, UnaryOperator.identity()).from(b.now()));
      b.frame(all);
      b.wait(16);
      int t = b.now();
      Vec3 tnt = new Vec3(Math.floor(bounds.maxX + 0.5), 0.0, 0.0);
      GuideScene.Blocks charge = b.add(GuideScene.Blocks.of(Blocks.TNT.defaultBlockState(), tnt).from(t));
      charge.until(t + 40);
      GuideScene.FloatingText boom = b.add(
         new GuideScene.FloatingText(Component.literal("*"), tnt.add(0.5, 1.0, 0.5), -19641).<GuideScene.Element>from(t + 40).lasting(30)
      );
      boom.rise = 1.0F;
      b.add(new GuideScene.Callout(tr("blast.proof"), top(bounds), -5312324).<GuideScene.Element>from(t + 46).lasting(90));
      b.wait(140);
      return b.build();
   }

   private static BlockState widePiece(DecoBlock block, RowBlock.Join join, boolean open) {
      return (BlockState)((BlockState)((BlockState)((BlockState)block.get().defaultBlockState().setValue(HatchBlock.FACING, FACING))
               .setValue(HatchBlock.MOUNT, HatchBlock.Mount.FLOOR))
            .setValue(WideHatchBlock.JOIN, join))
         .setValue(HatchBlock.OPEN, open);
   }

   private static GuideScene wideHatch(DecoBlock block, ItemStack stack) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.hatch_wide"));
      AABB all = new AABB(-1.0, 0.0, 0.0, 2.0, 1.0, 1.0);
      plateAround(b, all, 1, 1);
      b.frame(all);
      int t = b.now();
      b.add(new GuideScene.Input(new Vec3(-0.5, 0.0, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(22));
      GuideScene.Blocks west = b.add(GuideScene.Blocks.of(widePiece(block, RowBlock.Join.NONE, false), new Vec3(-1.0, 0.0, 0.0)).from(t + 8));
      b.add(new GuideScene.Callout(tr("hatch.wide_single"), new Vec3(-0.5, 0.3, 0.5), -854017).<GuideScene.Element>from(t + 12).lasting(60));
      b.wait(70);
      t = b.now();
      b.add(new GuideScene.Input(new Vec3(0.5, 0.0, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(22));
      int landed = t + 10;
      west = b.add(GuideScene.Blocks.of(widePiece(block, RowBlock.Join.LEFT, false), new Vec3(-1.0, 0.0, 0.0)).replacing(west, landed));
      GuideScene.Blocks middle = b.add(GuideScene.Blocks.of(widePiece(block, RowBlock.Join.RIGHT, false), Vec3.ZERO).from(landed));
      b.wait(30);
      t = b.now();
      b.add(new GuideScene.Input(new Vec3(1.5, 0.0, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(22));
      landed = t + 10;
      middle = b.add(GuideScene.Blocks.of(widePiece(block, RowBlock.Join.BOTH, false), Vec3.ZERO).replacing(middle, landed));
      GuideScene.Blocks east = b.add(GuideScene.Blocks.of(widePiece(block, RowBlock.Join.RIGHT, false), new Vec3(1.0, 0.0, 0.0)).from(landed));
      b.add(new GuideScene.Outline(all.inflate(0.03), -6101761).<GuideScene.Element>from(landed).lasting(80));
      b.add(new GuideScene.Callout(tr("hatch.wide_join"), new Vec3(0.5, 0.3, 0.5), -854017).<GuideScene.Element>from(landed + 4).lasting(90));
      b.wait(100);

      for (boolean open : new boolean[]{true, false}) {
         t = b.now();
         b.add(new GuideScene.Input(new Vec3(1.5, 0.1, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(22));
         landed = t + 8;
         west = b.add(GuideScene.Blocks.of(widePiece(block, RowBlock.Join.LEFT, open), new Vec3(-1.0, 0.0, 0.0)).replacing(west, landed));
         middle = b.add(GuideScene.Blocks.of(widePiece(block, RowBlock.Join.BOTH, open), Vec3.ZERO).replacing(middle, landed));
         east = b.add(GuideScene.Blocks.of(widePiece(block, RowBlock.Join.RIGHT, open), new Vec3(1.0, 0.0, 0.0)).replacing(east, landed));
         if (open) {
            b.add(new GuideScene.Callout(tr("hatch.wide_open"), new Vec3(0.5, 1.0, 0.5), -854017).<GuideScene.Element>from(landed + 2).lasting(80));
         }

         b.wait(90);
      }

      return b.build();
   }

   private static BlockState periscopePart(DecoBlock part, Direction side) {
      return (BlockState)part.get().defaultBlockState().setValue(DecoStructureBlock.FACING, side);
   }

   private static GuideScene.Blocks periscopeRoof() {
      BlockState concrete = ModBlocks.REINFORCED_CONCRETE.get().defaultBlockState();
      return GuideScene.Blocks.of(concrete, new Vec3(-1.0, 3.0, 0.0)).add(concrete, new Vec3(2.0, 0.0, 0.0));
   }

   private static GuideScene.Blocks periscopeColumn(Direction view, boolean withTube) {
      GuideScene.Blocks column = GuideScene.Blocks.of(periscopePart(ModBlocks.PERISCOPE_OCULUS, view.getOpposite()), new Vec3(0.0, 1.0, 0.0));
      if (withTube) {
         column.add(periscopePart(ModBlocks.PERISCOPE_TUBE, view.getOpposite()), new Vec3(0.0, 1.0, 0.0));
      }

      column.add(periscopePart(ModBlocks.PERISCOPE_VISOR, view), new Vec3(0.0, 3.0, 0.0));
      return column;
   }

   private static AABB periscopeFrame(GuideScene.Builder b) {
      AABB all = new AABB(-1.0, 0.0, 0.0, 2.0, 5.0, 1.0);
      plateAround(b, all, 1, 1);
      b.frame(all);
      return all;
   }

   private static GuideScene periscopeBuild() {
      GuideScene.Builder b = GuideScene.builder(tr("scene.periscope_build"));
      periscopeFrame(b);
      b.add(periscopeRoof().from(b.now()));
      b.wait(16);
      Object[][] steps = new Object[][]{
         {ModBlocks.PERISCOPE_OCULUS, 1, Direction.NORTH, "periscope.oculus"},
         {ModBlocks.PERISCOPE_TUBE, 2, Direction.NORTH, "periscope.tube"},
         {ModBlocks.REINFORCED_CONCRETE_PERISCOPE_HOLE, 3, Direction.NORTH, "periscope.hole"},
         {ModBlocks.PERISCOPE_VISOR, 4, Direction.SOUTH, "periscope.visor"}
      };

      for (Object[] step : steps) {
         DecoBlock part = (DecoBlock)step[0];
         int y = (Integer)step[1];
         int t = b.now();
         b.add(new GuideScene.Input(new Vec3(0.5, y, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, new ItemStack(part)).<GuideScene.Element>from(t).lasting(22));
         b.add(GuideScene.Blocks.of(periscopePart(part, (Direction)step[2]), new Vec3(0.0, y, 0.0)).from(t + 8));
         b.add(new GuideScene.Callout(tr((String)step[3]), new Vec3(0.5, y + 0.5, 0.5), -854017).<GuideScene.Element>from(t + 12).lasting(64));
         b.wait(76);
      }

      b.add(new GuideScene.Outline(new AABB(0.0, 1.0, 0.0, 1.0, 5.0, 1.0).inflate(0.03), -5312324).<GuideScene.Element>from(b.now()).lasting(80));
      b.add(new GuideScene.Callout(tr("periscope.whole"), new Vec3(0.5, 5.0, 0.5), -5312324).<GuideScene.Element>from(b.now() + 4).lasting(80));
      b.wait(96);
      return b.build();
   }

   private static GuideScene periscopeLook() {
      GuideScene.Builder b = GuideScene.builder(tr("scene.periscope_look"));
      periscopeFrame(b);
      b.add(periscopeRoof().add(ModBlocks.REINFORCED_CONCRETE_PERISCOPE_HOLE.get().defaultBlockState(), new Vec3(1.0, 0.0, 0.0)).from(b.now()));
      GuideScene.Blocks shown = b.add(periscopeColumn(Direction.SOUTH, true).from(b.now()));
      b.wait(20);
      int t = b.now();
      b.add(new GuideScene.Input(new Vec3(0.5, 1.5, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(24));
      b.add(new GuideScene.Callout(tr("periscope.look"), new Vec3(0.5, 1.5, 0.5), -854017).<GuideScene.Element>from(t + 8).lasting(90));
      b.wait(100);
      t = b.now();
      b.add(new GuideScene.Callout(tr("periscope.turn"), new Vec3(0.5, 4.6, 0.5), -6101761).<GuideScene.Element>from(t).lasting(150));

      for (Direction view : new Direction[]{Direction.WEST, Direction.NORTH, Direction.EAST, Direction.SOUTH}) {
         shown = b.add(periscopeColumn(view, true).replacing(shown, b.now() + 4));
         b.wait(36);
      }

      b.wait(20);
      return b.build();
   }

   private static GuideScene periscopeBreak() {
      GuideScene.Builder b = GuideScene.builder(tr("scene.periscope_break"));
      periscopeFrame(b);
      b.add(periscopeRoof().add(ModBlocks.REINFORCED_CONCRETE_PERISCOPE_HOLE.get().defaultBlockState(), new Vec3(1.0, 0.0, 0.0)).from(b.now()));
      GuideScene.Blocks shown = b.add(periscopeColumn(Direction.EAST, true).from(b.now()));
      b.wait(30);
      int t = b.now();
      b.add(new GuideScene.Input(new Vec3(0.5, 2.5, 0.5), GuideScene.Input.Kind.LEFT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(24));
      b.add(periscopeColumn(Direction.SOUTH, false).replacing(shown, t + 16));
      b.add(new GuideScene.Outline(new AABB(0.0, 2.0, 0.0, 1.0, 3.0, 1.0).inflate(0.03), -22374).<GuideScene.Element>from(t + 16).lasting(90));
      b.add(new GuideScene.Callout(tr("periscope.broken"), new Vec3(0.5, 2.5, 0.5), -22374).<GuideScene.Element>from(t + 18).lasting(100));
      b.wait(116);
      return b.build();
   }

   private static GuideScene fieldKitchen(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.field_kitchen"));
      AABB bounds = bounds(block);
      plateAround(b, bounds, 1, 1);
      b.frame(bounds);
      GuideScene.Blocks shown = b.add(structure(block, BlockPos.ZERO, UnaryOperator.identity()).from(b.now()));
      b.wait(16);
      List<Ingredient> raw = new ArrayList<>();

      for (Item item : new Item[]{
         Items.BEEF, Items.PORKCHOP, Items.CHICKEN, Items.MUTTON, Items.RABBIT, Items.COD, Items.SALMON, Items.POTATO, Items.KELP, Items.BEEF
      }) {
         raw.add(Ingredient.of(new ItemLike[]{item}));
      }

      int t = b.now();
      Vec3 cabinet = new Vec3(0.5, 0.6, 0.0);
      b.add(new GuideScene.Input(cabinet, GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(26));
      b.add(
         new GuideScene.Popup(
               top(bounds),
               Component.translatable("container.concord_deco.field_kitchen"),
               new ItemStack(Items.COOKED_BEEF),
               GuidePopups.recipeWidth(5),
               44,
               GuidePopups.recipe(raw, 5, new ItemStack(Items.COOKED_BEEF))
            )
            .<GuideScene.Element>from(t + 10)
            .lasting(120)
      );
      b.add(new GuideScene.Callout(tr("kitchen.load"), cabinet, -854017).<GuideScene.Element>from(t + 14).lasting(100));
      b.wait(130);
      t = b.now();
      b.add(structure(block, BlockPos.ZERO, state -> (BlockState)state.setValue(FieldKitchenBlock.LIT, true)).replacing(shown, t));
      Vec3 chimney = FieldKitchenBlock.chimneyTop(BlockPos.ZERO, FACING);

      for (int i = 0; i < 9; i++) {
         GuideScene.FloatingText puff = b.add(
            new GuideScene.FloatingText(Component.literal("☁"), chimney.add(0.0, 0.1, 0.0), -4671304).<GuideScene.Element>from(t + i * 12).lasting(30)
         );
         puff.rise = 1.2F;
      }

      b.add(new GuideScene.Callout(tr("kitchen.smoke"), chimney, -7275).<GuideScene.Element>from(t + 6).lasting(100));
      b.wait(116);
      return b.build();
   }

   private static BlockState nakat(DecoBlock block, Direction restsOn, int layers) {
      return (BlockState)((BlockState)block.get().defaultBlockState().setValue(NakatBlock.FACING, restsOn)).setValue(NakatBlock.LAYERS, layers);
   }

   private static GuideScene nakatPlace(DecoBlock block, ItemStack stack) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.nakat_place"));
      AABB all = new AABB(-2.0, 0.0, 0.0, 3.0, 3.0, 1.0);
      plateAround(b, all, 1, 1);
      b.frame(all);
      BlockState stone = Blocks.STONE_BRICKS.defaultBlockState();
      b.add(
         GuideScene.Blocks.of(stone, new Vec3(2.0, 0.0, 0.0))
            .add(stone, new Vec3(0.0, 0.0, 0.0))
            .add(stone, new Vec3(0.0, 1.0, 0.0))
            .add(stone, new Vec3(0.0, 2.0, 0.0))
            .add(stone, new Vec3(-1.0, 2.0, 0.0))
            .from(b.now())
      );
      b.wait(16);
      int t = b.now();
      b.add(new GuideScene.Input(new Vec3(-1.5, 0.0, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(24));
      b.add(GuideScene.Blocks.of(nakat(block, Direction.DOWN, 3), new Vec3(-2.0, 0.0, 0.0)).from(t + 8));
      b.add(new GuideScene.Callout(tr("nakat.floor"), new Vec3(-1.5, 1.0, 0.5), -854017).<GuideScene.Element>from(t + 12).lasting(70));
      b.wait(80);
      t = b.now();
      b.add(new GuideScene.Input(new Vec3(2.0, 0.5, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(24));
      b.add(GuideScene.Blocks.of(nakat(block, Direction.EAST, 3), new Vec3(1.0, 0.0, 0.0)).from(t + 8));
      b.add(new GuideScene.Callout(tr("nakat.wall"), new Vec3(1.5, 1.0, 0.5), -854017).<GuideScene.Element>from(t + 12).lasting(70));
      b.wait(80);
      t = b.now();
      b.add(new GuideScene.Input(new Vec3(-0.5, 2.0, 0.5), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(24));
      b.add(GuideScene.Blocks.of(nakat(block, Direction.UP, 3), new Vec3(-1.0, 1.0, 0.0)).from(t + 8));
      b.add(new GuideScene.Callout(tr("nakat.ceiling"), new Vec3(-0.5, 1.0, 0.5), -854017).<GuideScene.Element>from(t + 12).lasting(80));
      b.wait(96);
      return b.build();
   }

   private static GuideScene nakatBlast(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.nakat_blast"));
      AABB all = new AABB(-1.0, 0.0, 0.0, 2.0, 1.0, 1.0);
      plateAround(b, all, 1, 1);
      b.frame(all);
      GuideScene.Blocks shown = b.add(GuideScene.Blocks.of(nakat(block, Direction.DOWN, 3), Vec3.ZERO).from(b.now()));
      b.wait(20);
      Vec3 tnt = new Vec3(1.0, 0.0, 0.0);

      for (int layers = 2; layers >= 0; layers--) {
         int t = b.now();
         GuideScene.Blocks charge = b.add(GuideScene.Blocks.of(Blocks.TNT.defaultBlockState(), tnt).from(t));
         charge.until(t + 30);
         GuideScene.FloatingText boom = b.add(
            new GuideScene.FloatingText(Component.literal("*"), tnt.add(0.5, 1.0, 0.5), -19641).<GuideScene.Element>from(t + 30).lasting(24)
         );
         boom.rise = 1.0F;
         if (layers > 0) {
            shown = b.add(GuideScene.Blocks.of(nakat(block, Direction.DOWN, layers), Vec3.ZERO).replacing(shown, t + 30));
         } else {
            shown.until(t + 30);
         }

         String key = layers == 2 ? "nakat.blast" : (layers > 0 ? "nakat.thinner" : "nakat.gone");
         b.add(new GuideScene.Callout(tr(key), new Vec3(0.5, 1.0, 0.5), layers > 0 ? -7275 : -22374).<GuideScene.Element>from(t + 34).lasting(56));
         b.wait(70);
      }

      b.wait(10);
      return b.build();
   }

   private static GuideScene lampToggle(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.lamp_toggle"));
      AABB bounds = bounds(block);
      plateAround(b, bounds, 1, 1);
      b.frame(bounds);
      GuideScene.Blocks shown = b.add(structure(block, BlockPos.ZERO, UnaryOperator.identity()).from(b.now()));
      b.add(new GuideScene.Callout(tr("lamp.lit"), top(bounds), -7275).<GuideScene.Element>from(b.now() + 12).lasting(60));
      b.wait(76);
      Vec3 glass = bounds.getCenter();
      boolean lit = true;

      for (String key : new String[]{"lamp.off", "lamp.on"}) {
         lit = !lit;
         boolean now = lit;
         int t = b.now();
         b.add(new GuideScene.Input(glass, GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(22));
         shown = b.add(structure(block, BlockPos.ZERO, state -> (BlockState)state.setValue(KeroseneLampBlock.LIT, now)).replacing(shown, t + 8));
         b.add(new GuideScene.Callout(tr(key), top(bounds), now ? -7275 : -5256986).<GuideScene.Element>from(t + 10).lasting(70));
         b.wait(84);
      }

      return b.build();
   }

   private static GuideScene lampWick(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.lamp_wick"));
      AABB bounds = bounds(block);
      plateAround(b, bounds, 1, 1);
      b.frame(bounds);
      b.add(structure(block, BlockPos.ZERO, UnaryOperator.identity()).from(b.now()));
      b.wait(16);
      Vec3 glass = bounds.getCenter();
      b.add(new GuideScene.Callout(tr("lamp.wick"), top(bounds), -854017).<GuideScene.Element>from(b.now()).lasting(164));

      for (int step = 0; step < 4; step++) {
         int wick = (3 + step) % 4 + 1;
         int t = b.now();
         b.add(new GuideScene.Input(glass, GuideScene.Input.Kind.SHIFT_RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(20));
         b.add(
            new GuideScene.ActionBar(Component.translatable("message.concord_deco.kerosene_lamp.wick", new Object[]{wick, 4}))
               .<GuideScene.Element>from(t + 6)
               .lasting(28)
         );
         GuideScene.FloatingText glow = b.add(
            new GuideScene.FloatingText(Component.literal("☀ " + (3 + 3 * wick)), top(bounds).add(0.0, 0.3, 0.0), -7275)
               .<GuideScene.Element>from(t + 6)
               .lasting(28)
         );
         glow.rise = 0.4F;
         b.wait(36);
      }

      b.wait(20);
      return b.build();
   }

   private static GuideScene candle(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.candle"));
      AABB bounds = bounds(block);
      plateAround(b, bounds, 1, 1);
      b.frame(bounds.inflate(0.3));
      GuideScene.Blocks shown = b.add(structure(block, BlockPos.ZERO, UnaryOperator.identity()).from(b.now()));
      Vec3 wick = top(bounds);
      int t = b.now();

      for (int i = 0; i < 4; i++) {
         GuideScene.FloatingText flame = b.add(
            new GuideScene.FloatingText(Component.literal("✦"), wick.add(0.0, 0.05, 0.0), -19641).<GuideScene.Element>from(t + 8 + i * 16).lasting(14)
         );
         flame.rise = 0.15F;
      }

      b.add(new GuideScene.Callout(tr("candle.flame"), wick, -7275).<GuideScene.Element>from(t + 10).lasting(70));
      b.wait(84);
      t = b.now();
      b.add(new GuideScene.Input(wick, GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(22));
      shown = b.add(structure(block, BlockPos.ZERO, state -> (BlockState)state.setValue(DugoutCandleBlock.LIT, false)).replacing(shown, t + 8));
      b.add(new GuideScene.Callout(tr("candle.out"), wick, -5256986).<GuideScene.Element>from(t + 10).lasting(80));
      b.wait(94);
      return b.build();
   }

   private static GuideScene camoPattern(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.camo_pattern"));
      AABB bounds = bounds(block);
      plateAround(b, bounds, 1, 1);
      b.frame(bounds);
      GuideScene.Blocks shown = b.add(structure(block, BlockPos.ZERO, UnaryOperator.identity()).from(b.now()));
      b.wait(20);
      Vec3 face = bounds.getCenter();

      for (int pattern = 2; pattern <= 4; pattern++) {
         int next = (pattern - 1) % 3 + 1;
         int t = b.now();
         b.add(new GuideScene.Input(face, GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(20));
         shown = b.add(structure(block, BlockPos.ZERO, state -> (BlockState)state.setValue(CamoNetBlock.PATTERN, next)).replacing(shown, t + 8));
         if (pattern == 2) {
            b.add(new GuideScene.Callout(tr("camo.pattern"), top(bounds), -854017).<GuideScene.Element>from(t + 10).lasting(110));
         }

         b.wait(40);
      }

      b.wait(20);
      return b.build();
   }

   private static GuideScene camoKinds(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.camo_kinds"));
      List<DecoBlock> kinds = ModBlocks.all().stream().filter(entry -> entry.get() instanceof CamoNetBlock).toList();
      AABB one = bounds(block);
      int first = -(kinds.size() / 2);
      AABB all = one.move(first, 0.0, 0.0).minmax(one.move(first + kinds.size() - 1, 0.0, 0.0));
      plateAround(b, all, 1, 1);
      b.frame(all);
      int t = b.now();

      for (int i = 0; i < kinds.size(); i++) {
         b.add(structure(kinds.get(i), new BlockPos(first + i, 0, 0), UnaryOperator.identity()).from(t + i * 8));
      }

      b.add(new GuideScene.Callout(tr("camo.kinds"), top(all), -854017).<GuideScene.Element>from(t + kinds.size() * 8 + 6).lasting(120));
      b.wait(kinds.size() * 8 + 140);
      return b.build();
   }

   private static GuideScene paintCamo(DecoBlock from, DecoBlock to, Item dye) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.paint_camo"));
      Vec3 top = top(paintWorkbench(b));
      ItemStack result = new ItemStack(to);
      int t = b.now();
      b.add(new GuideScene.Input(top, GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(34));
      b.add(
         paintPopup(top, List.of(Ingredient.of(new ItemLike[]{from}), Ingredient.of(new ItemLike[]{dye})), result)
            .<GuideScene.Element>from(t + 10)
            .lasting(150)
      );
      b.add(new GuideScene.Callout(tr("paint.camo"), top, -854017).<GuideScene.Element>from(t + 14).lasting(130));
      b.wait(170);
      return b.build();
   }

   private static AABB paintWorkbench(GuideScene.Builder b) {
      AABB bounds = bounds(ModBlocks.VRSTK_PAINT);
      plateAround(b, bounds, 1, 1);
      b.add(structure(ModBlocks.VRSTK_PAINT, BlockPos.ZERO, UnaryOperator.identity()).from(b.now()));
      b.frame(bounds);
      b.wait(16);
      return bounds;
   }

   private static GuideScene.Popup paintPopup(Vec3 top, List<Ingredient> ingredients, ItemStack result) {
      return new GuideScene.Popup(
         top,
         Component.translatable("container.concord_deco.paint_workbench"),
         result,
         GuidePopups.recipeWidth(ingredients.size()),
         26,
         GuidePopups.recipe(ingredients, ingredients.size(), result)
      );
   }

   private static GuideScene paintAge(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.paint_age"));
      Vec3 top = top(paintWorkbench(b));
      ItemStack old = new ItemStack(ModBlocks.BOX_1_OLD);
      int t = b.now();
      b.add(new GuideScene.Input(top, GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(34));
      b.add(paintPopup(top, List.of(Ingredient.of(new ItemLike[]{ModBlocks.BOX_1})), old).<GuideScene.Element>from(t + 10).lasting(160));
      b.add(new GuideScene.Callout(tr("paint.age"), top, -854017).<GuideScene.Element>from(t + 14).lasting(90));
      b.add(new GuideScene.Callout(tr("paint.free"), top, -5256986).<GuideScene.Element>from(t + 104).lasting(66));
      b.wait(180);
      return b.build();
   }

   private static GuideScene paintDye(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.paint_dye"));
      Vec3 top = top(paintWorkbench(b));
      ItemStack post = new ItemStack(ModBlocks.BORDER_STOLB);
      ItemStack red = PaintableBlock.painted(post, PaintableBlock.Part.LIGHT, DyeColor.RED);
      ItemStack redGreen = PaintableBlock.painted(red, PaintableBlock.Part.DARK, DyeColor.GREEN);
      int t = b.now();
      b.add(new GuideScene.Input(top, GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(34));
      b.add(
         paintPopup(top, List.of(Ingredient.of(new ItemStack[]{post}), Ingredient.of(new ItemLike[]{Items.RED_DYE})), red)
            .<GuideScene.Element>from(t + 10)
            .lasting(100)
      );
      b.add(new GuideScene.Callout(tr("paint.dye"), top, -854017).<GuideScene.Element>from(t + 14).lasting(90));
      b.wait(110);
      t = b.now();
      b.add(
         paintPopup(top, List.of(Ingredient.of(new ItemStack[]{red}), Ingredient.of(new ItemLike[]{Items.GREEN_DYE})), redGreen)
            .<GuideScene.Element>from(t)
            .lasting(110)
      );
      b.add(new GuideScene.Callout(tr("paint.part"), top, -854017).<GuideScene.Element>from(t + 4).lasting(100));
      b.wait(120);
      return b.build();
   }

   private static GuideScene paintColors(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.paint_colors"));
      AABB one = bounds(block);
      AABB all = one.minmax(one.move(-2.0, 0.0, 0.0)).minmax(one.move(2.0, 0.0, 0.0));
      plateAround(b, all, 1, 1);
      b.frame(all);
      DyeColor[][] colors = new DyeColor[][]{{DyeColor.WHITE, DyeColor.BLACK}, {DyeColor.RED, DyeColor.GREEN}, {DyeColor.YELLOW, DyeColor.BLUE}};
      int t = b.now();

      for (int i = 0; i < colors.length; i++) {
         DyeColor light = colors[i][0];
         DyeColor dark = colors[i][1];
         b.add(
            structure(
                  block,
                  new BlockPos((i - 1) * 2, 0, 0),
                  state -> (BlockState)((BlockState)state.setValue(PaintableBlock.LIGHT, light)).setValue(PaintableBlock.DARK, dark)
               )
               .from(t + i * 12)
         );
      }

      b.add(new GuideScene.Callout(tr("paint.colors"), top(all), -854017).<GuideScene.Element>from(t + 40).lasting(110));
      b.wait(160);
      return b.build();
   }

   private static GuideScene.Blocks flag(DecoBlock block, BlockPos pos, Direction facing) {
      return structure(
         block, pos, state -> state.hasProperty(DecoStructureBlock.FACING) ? (BlockState)state.setValue(DecoStructureBlock.FACING, facing) : state
      );
   }

   private static Component range(Vec3 eye, float bearing, List<Vec3> landmarks) {
      Vec3 best = null;
      double closest = 6.0;

      for (Vec3 landmark : landmarks) {
         double off = Math.abs(Mth.wrapDegrees(Gunnery.azimuth(eye, landmark) - bearing));
         if (off < closest) {
            closest = off;
            best = landmark;
         }
      }

      return best == null
         ? Component.translatable("hud.concord_deco.binoculars.no_range")
         : Component.translatable("hud.concord_deco.binoculars.range", new Object[]{Math.round(Gunnery.groundRange(eye, best) * 40.0)});
   }

   private static float stepping(float[] powers, float time, int from, int every) {
      float step = Mth.clamp((time - from) / every, 0.0F, powers.length - 1.0F);
      int whole = (int)step;
      float glide = GuideDraw.easeInOut(Mth.clamp((step - whole) * 3.0F, 0.0F, 1.0F));
      return whole >= powers.length - 1 ? powers[powers.length - 1] : Mth.lerp(glide, powers[whole], powers[whole + 1]);
   }

   private static GuideScene bussolLook(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.bussol_look"));
      AABB bounds = bounds(block);
      BlockPos flagPos = new BlockPos(-1, 0, 5);
      AABB flagBounds = boundsFacing(ModBlocks.USSR_FLAG, Direction.NORTH).move(flagPos);
      plateAround(b, bounds.minmax(flagBounds), 1, 1);
      GuideScene.Blocks bussol = b.add(structure(block, BlockPos.ZERO, UnaryOperator.identity()).from(b.now()));
      b.add(flag(ModBlocks.USSR_FLAG, flagPos, Direction.NORTH).from(b.now() + 6));
      b.frame(bounds.minmax(flagBounds));
      b.wait(20);
      int t = b.now();
      Vec3 eye = new Vec3(0.5, 1.6875, 0.5);
      Vec3 landmark = flagBounds.getCenter();
      float rest = (float)Gunnery.azimuth(eye, landmark);
      Function<Float, Float> bearing = time -> rest + Mth.sin(Math.max(0.0F, time - t - 30.0F) * 0.05F) * 7.0F;
      bussol.headTurn = time -> -bearing.apply(time);
      b.add(new GuideScene.Input(eye, GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(34));
      GuideScene.Path sight = b.add(new GuideScene.Path(-6101761, eye, landmark).<GuideScene.Element>from(t + 10).lasting(160));
      sight.head = false;
      GuideScene.Scope scope = b.add(
         new GuideScene.Scope(GuideScene.Scope.Optic.MONOCULAR, eye, Component.translatable("block.concord_deco.bussol"), new ItemStack(block), eye, bearing)
      );
      scope.<GuideScene.Element>from(t + 12).lasting(160);
      scope.lookHeight = landmark.y;
      scope.magnification = time -> 3.7F;
      scope.readouts = time -> List.of(
         tr("readout.azimuth"),
         Component.literal(Gunnery.bearing(bearing.apply(time).floatValue())),
         tr("readout.power"),
         Component.literal("×3.7"),
         tr("readout.range"),
         range(eye, bearing.apply(time), List.of(landmark))
      );
      b.add(new GuideScene.Callout(tr("bussol.look"), eye, -854017).<GuideScene.Element>from(t + 14).lasting(80));
      b.add(new GuideScene.Callout(tr("bussol.scale"), eye, -6101761).<GuideScene.Element>from(t + 70).lasting(80));
      b.add(new GuideScene.Callout(Component.translatable("hud.concord_deco.bussol.exit"), eye, -5256986).<GuideScene.Element>from(t + 120).lasting(60));
      b.wait(185);
      return b.build();
   }

   private static GuideScene bussolLay(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.bussol_lay"));
      AABB bounds = bounds(block);
      BlockPos target = new BlockPos(-4, 0, 3);
      BlockPos decoy = new BlockPos(1, 0, 5);
      plateAround(b, bounds.minmax(new AABB(target)).minmax(new AABB(decoy)), 1, 1);
      GuideScene.Blocks bussol = b.add(structure(block, BlockPos.ZERO, UnaryOperator.identity()).from(b.now()));
      b.add(GuideScene.Blocks.of(Blocks.TARGET.defaultBlockState(), Vec3.atLowerCornerOf(target)).from(b.now() + 6));
      b.add(GuideScene.Blocks.of(Blocks.HAY_BLOCK.defaultBlockState(), Vec3.atLowerCornerOf(decoy)).from(b.now() + 9));
      b.frame(bounds.minmax(new AABB(target)).minmax(new AABB(decoy)));
      Vec3 aim = Vec3.atCenterOf(target).add(0.0, 0.5, 0.0);
      b.add(new GuideScene.Marker(tr("bussol.target"), aim, -22374).from(b.now() + 14));
      b.wait(24);
      ItemStack notebook = new ItemStack((ItemLike)ModItems.ARTILLERY_NOTEBOOK.get());
      int t = b.now();
      b.add(
         new GuideScene.Popup(null, Component.translatable("item.concord_deco.artillery_notebook"), notebook, 120, 74, GuidePopups.notebook(-4, 64, 3))
            .<GuideScene.Element>from(t)
            .lasting(80)
      );
      b.add(new GuideScene.Callout(tr("bussol.write"), null, -854017).<GuideScene.Element>from(t + 6).lasting(80));
      b.wait(90);
      t = b.now();
      Vec3 eye = new Vec3(0.5, 1.6875, 0.5);
      Vec3 centre = Vec3.atCenterOf(target);
      float rest = (float)Gunnery.azimuth(eye, Vec3.atCenterOf(decoy));
      float onTarget = (float)Gunnery.azimuth(eye, centre);
      float delta = Mth.wrapDegrees(onTarget - rest);
      int turnStart = t + 14;
      Function<Float, Float> bearing = time -> rest + delta * GuideDraw.easeInOut((time - turnStart) / 34.0F);
      bussol.headTurn = time -> -bearing.apply(time);
      b.add(new GuideScene.Input(eye, GuideScene.Input.Kind.SHIFT_RIGHT_CLICK, notebook).<GuideScene.Element>from(t).lasting(34));
      GuideScene.Path line = b.add(new GuideScene.Path(-7275, eye, aim).<GuideScene.Element>from(t + 46).lasting(130));
      line.head = false;
      double range = Gunnery.groundRange(eye, centre);
      b.add(
         new GuideScene.ActionBar(Component.translatable("message.concord_deco.bussol.laid", new Object[]{Gunnery.bearing(onTarget), Math.round(range * 40.0)}))
            .<GuideScene.Element>from(t + 48)
            .lasting(70)
      );
      b.add(new GuideScene.Callout(tr("bussol.lay"), eye, -854017).<GuideScene.Element>from(t + 10).lasting(90));
      GuideScene.Scope scope = b.add(
         new GuideScene.Scope(GuideScene.Scope.Optic.MONOCULAR, eye, Component.translatable("block.concord_deco.bussol"), new ItemStack(block), eye, bearing)
      );
      scope.<GuideScene.Element>from(t + 4).lasting(170);
      scope.lookHeight = 0.5;
      scope.magnification = time -> 3.7F;
      scope.readouts = time -> {
         boolean laid = time > turnStart + 34;
         return List.of(
            tr("readout.azimuth"),
            Component.literal(Gunnery.bearing(bearing.apply(time).floatValue())),
            tr("readout.range"),
            Component.literal(Math.round(range * 40.0) + " м"),
            Component.translatable(laid ? "hud.concord_deco.bussol.on_target" : "hud.concord_deco.bussol.turn"),
            laid ? Component.literal("✔") : Component.literal(Math.round(Mth.wrapDegrees(onTarget - bearing.apply(time))) + "°")
         );
      };
      b.add(new GuideScene.Callout(tr("bussol.view"), eye, -6101761).<GuideScene.Element>from(t + 104).lasting(80));
      b.wait(190);
      return b.build();
   }

   private static GuideScene stereotruba(DecoBlock block) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.stereotruba"));
      AABB bounds = bounds(block);
      BlockPos flagPos = new BlockPos(-3, 0, 5);
      BlockPos target = new BlockPos(2, 0, 6);
      BlockPos hedgehog = new BlockPos(0, 0, 4);
      AABB flagBounds = boundsFacing(ModBlocks.US_FLAG, Direction.NORTH).move(flagPos);
      AABB scene = bounds.minmax(flagBounds).minmax(new AABB(target)).minmax(bounds(ModBlocks.EZH_1).move(hedgehog));
      plateAround(b, scene, 1, 1);
      GuideScene.Blocks stereo = b.add(structure(block, BlockPos.ZERO, UnaryOperator.identity()).from(b.now()));
      b.add(flag(ModBlocks.US_FLAG, flagPos, Direction.NORTH).from(b.now() + 4));
      b.add(structure(ModBlocks.EZH_1, hedgehog, UnaryOperator.identity()).from(b.now() + 7));
      b.add(GuideScene.Blocks.of(Blocks.TARGET.defaultBlockState(), Vec3.atLowerCornerOf(target)).from(b.now() + 10));
      b.frame(scene);
      b.wait(22);
      int t = b.now();
      Vec3 eye = new Vec3(0.5, 1.8125, 0.5);
      List<Vec3> landmarks = List.of(flagBounds.getCenter(), Vec3.atCenterOf(target), Vec3.atCenterOf(hedgehog));
      int sweep = t + 40;
      int zoomFrom = t + 96;
      float onTarget = (float)Gunnery.azimuth(eye, Vec3.atCenterOf(target));
      float lowest = 360.0F;
      float highest = 0.0F;

      for (Vec3 landmark : landmarks) {
         float a = (float)Gunnery.azimuth(eye, landmark);
         lowest = Math.min(lowest, a);
         highest = Math.max(highest, a);
      }

      float middle = (lowest + highest) / 2.0F;
      float swing = (highest - lowest) / 2.0F + 4.0F;
      Function<Float, Float> sweeping = time -> time < sweep
         ? 180.0F
         : Mth.lerp(GuideDraw.easeInOut((time - sweep) / 20.0F), 180.0F, middle + Mth.sin((time - sweep) * 0.03F) * swing);
      Function<Float, Float> bearing = time -> time < zoomFrom
         ? sweeping.apply(time)
         : Mth.lerp(GuideDraw.easeInOut((time - zoomFrom) / 20.0F), sweeping.apply((float)zoomFrom), onTarget);
      stereo.headTurn = time -> 180.0F - bearing.apply(time);
      b.add(new GuideScene.Input(eye, GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(32));
      b.add(new GuideScene.Input(eye, GuideScene.Input.Kind.SHIFT_RIGHT_CLICK, new ItemStack(Items.STICK)).<GuideScene.Element>from(t + 40).lasting(32));
      b.add(new GuideScene.Callout(tr("stereotruba.look"), eye, -854017).<GuideScene.Element>from(t + 8).lasting(80));
      GuideScene.Scope scope = b.add(
         new GuideScene.Scope(
            GuideScene.Scope.Optic.BINOCULAR, eye, Component.translatable("block.concord_deco.stereotruba"), new ItemStack(block), eye, bearing
         )
      );
      scope.<GuideScene.Element>from(t + 10).lasting(220);
      scope.field = 16.0F;
      scope.lookHeight = 0.6;
      scope.magnification = time -> time < zoomFrom + 10 ? 4.0F : stepping(MOUNTED_POWERS, time, zoomFrom - 20, 16);
      scope.readouts = time -> List.of(range(eye, bearing.apply(time), landmarks));
      b.add(new GuideScene.Callout(tr("stereotruba.turn"), eye, -6101761).<GuideScene.Element>from(t + 50).lasting(70));
      b.wait(90);
      t = b.now();
      b.add(new GuideScene.Input(eye, GuideScene.Input.Kind.SCROLL, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(110));
      b.add(new GuideScene.Callout(tr("stereotruba.zoom"), eye, -854017).<GuideScene.Element>from(t + 6).lasting(90));
      b.add(new GuideScene.Callout(tr("stereotruba.exit"), eye, -5256986).<GuideScene.Element>from(t + 80).lasting(60));
      b.wait(150);
      return b.build();
   }

   private static GuideScene binoculars(ItemStack stack) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.binoculars"));
      BlockPos flagPos = new BlockPos(-3, 0, 1);
      BlockPos target = new BlockPos(-4, 0, -2);
      DecoBlock flag = ModBlocks.US_FLAG;
      AABB flagBounds = boundsFacing(flag, Direction.EAST).move(flagPos);
      Vec3 eye = new Vec3(3.5, 1.6, 0.5);
      AABB scene = flagBounds.minmax(new AABB(eye, eye).inflate(0.5)).minmax(new AABB(target));
      plateAround(b, scene, 1, 1);
      b.add(flag(flag, flagPos, Direction.EAST).from(b.now()));
      b.add(GuideScene.Blocks.of(Blocks.TARGET.defaultBlockState(), Vec3.atLowerCornerOf(target)).from(b.now() + 5));
      b.frame(scene);
      Vec3 landmark = flagBounds.getCenter();
      Vec3 toward = new Vec3(landmark.x - eye.x, 0.0, landmark.z - eye.z).normalize();
      float facing = (float)Math.toDegrees(Math.atan2(toward.x, toward.z));
      GuideScene.FloatingItem player = b.add(new GuideScene.FloatingItem(playerHead(), eye, 0.8F));
      player.from(b.now() + 4);
      player.spin = false;
      player.facing = facing;
      Vec3 lenses = eye.add(toward.scale(0.5));
      GuideScene.FloatingItem glasses = b.add(new GuideScene.FloatingItem(stack, lenses, 0.5F));
      glasses.from(b.now() + 10);
      glasses.spin = false;
      glasses.facing = facing;
      b.wait(24);
      int t = b.now();
      float straight = (float)Gunnery.azimuth(eye, landmark);
      float other = (float)Gunnery.azimuth(eye, Vec3.atCenterOf(target));
      int pan = t + 150;
      Function<Float, Float> bearing = time -> Mth.lerp(GuideDraw.easeInOut((time - pan) / 30.0F), straight, straight + Mth.wrapDegrees(other - straight));
      List<Vec3> landmarks = List.of(landmark, Vec3.atCenterOf(target));
      int zoomFrom = t + 80;
      b.add(new GuideScene.Input(lenses, GuideScene.Input.Kind.HOLD_RIGHT, stack).<GuideScene.Element>from(t).lasting(210));
      GuideScene.Path view = b.add(new GuideScene.Path(-6101761, lenses, landmark).<GuideScene.Element>from(t + 10).lasting(200));
      view.head = false;
      GuideScene.Scope scope = b.add(
         new GuideScene.Scope(GuideScene.Scope.Optic.BINOCULAR, lenses, Component.translatable("item.concord_deco.binoculars"), stack, eye, bearing)
      );
      scope.<GuideScene.Element>from(t + 12).lasting(200);
      scope.field = 18.0F;
      scope.lookHeight = 0.7;
      scope.magnification = time -> time < zoomFrom
         ? 8.0F
         : (time < pan ? stepping(BINOCULAR_POWERS, time, zoomFrom - 54, 18) : Mth.lerp(GuideDraw.easeInOut((time - pan + 10.0F) / 20.0F), 16.0F, 6.0F));
      scope.readouts = time -> List.of(range(eye, bearing.apply(time), landmarks));
      b.add(new GuideScene.Callout(tr("binoculars.hold"), eye, -854017).<GuideScene.Element>from(t + 8).lasting(70));
      b.wait(80);
      t = b.now();
      b.add(new GuideScene.Input(lenses.add(0.0, -0.6, 0.0), GuideScene.Input.Kind.SCROLL, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(70));
      b.add(new GuideScene.Callout(tr("binoculars.zoom"), eye, -854017).<GuideScene.Element>from(t + 4).lasting(70));
      b.add(new GuideScene.Callout(tr("binoculars.range"), landmark, -6101761).<GuideScene.Element>from(t + 60).lasting(80));
      b.wait(150);
      return b.build();
   }

   private static GuideScene handheld(HandheldDecoItem.Kind kind, ItemStack stack) {
      boolean sign = kind == HandheldDecoItem.Kind.SIGN;
      GuideScene.Builder b = GuideScene.builder(tr("scene.handheld"));
      b.plate(0, 0, 1, 1);
      Vec3 position = new Vec3(0.5, 0.8, 0.5);
      GuideScene.FloatingItem item = b.add(new GuideScene.FloatingItem(stack, position, 1.4F));
      item.from(b.now());
      item.spin = false;
      b.frame(new AABB(position, position).inflate(0.7));
      b.wait(14);
      int t = b.now();
      b.add(new GuideScene.Callout(tr(sign ? "handheld.carry_sign" : "handheld.carry_flag"), position, -854017).<GuideScene.Element>from(t).lasting(70));
      b.wait(76);
      t = b.now();
      b.add(new GuideScene.Input(position, GuideScene.Input.Kind.HOLD_RIGHT, stack).<GuideScene.Element>from(t).lasting(80));
      b.add(new GuideScene.Callout(tr(sign ? "handheld.raise_sign" : "handheld.raise_flag"), position, -854017).<GuideScene.Element>from(t + 6).lasting(74));
      b.wait(86);
      t = b.now();
      b.add(new GuideScene.Input(position, GuideScene.Input.Kind.LEFT_CLICK, stack).<GuideScene.Element>from(t).lasting(80));
      if (sign) {
         b.add(new GuideScene.Callout(tr("handheld.strike"), position, -854017).<GuideScene.Element>from(t + 6).lasting(74));
         b.wait(86);
         t = b.now();
         b.add(new GuideScene.Callout(tr("handheld.slam"), position, -854017).<GuideScene.Element>from(t).lasting(80));
         b.wait(86);
      } else {
         b.add(new GuideScene.Callout(tr("handheld.wave"), position, -854017).<GuideScene.Element>from(t + 6).lasting(74));
         b.wait(86);
         t = b.now();
         b.add(new GuideScene.Callout(tr("handheld.cloth"), position, -6101761).<GuideScene.Element>from(t).lasting(80));
         b.wait(86);
      }

      t = b.now();
      b.add(new GuideScene.Input(position.add(0.0, -0.6, 0.0), GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(60));
      b.add(new GuideScene.Callout(tr("handheld.place"), position, -854017).<GuideScene.Element>from(t + 4).lasting(70));
      b.wait(80);
      return b.build();
   }

   private static GuideScene guideBook(ItemStack stack) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.book"));
      b.plate(-1, -1, 3, 3);
      Vec3 position = new Vec3(0.5, 0.9, 0.5);
      b.add(new GuideScene.FloatingItem(stack, position, 0.9F).from(b.now()));
      b.frame(new AABB(position, position).inflate(0.6));
      b.wait(14);
      int t = b.now();
      List<Component> lines = List.of(
         Component.translatable("category.concord_deco.flags"),
         Component.translatable("category.concord_deco.crates"),
         Component.translatable("category.concord_deco.optics"),
         Component.literal("…")
      );
      b.add(new GuideScene.Input(position, GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(30));
      b.add(
         new GuideScene.Popup(
               position,
               Component.translatable("item.concord_deco.guide_book"),
               stack,
               Math.max(110, GuidePopups.linesWidth(Minecraft.getInstance().font, lines)),
               lines.size() * 11,
               GuidePopups.lines(lines, -854017)
            )
            .<GuideScene.Element>from(t + 10)
            .lasting(120)
      );
      b.add(new GuideScene.Callout(tr("book.open"), position, -854017).<GuideScene.Element>from(t + 12).lasting(80));
      b.add(new GuideScene.Callout(tr("book.hold"), null, -6101761).<GuideScene.Element>from(t + 70).lasting(80));
      b.wait(160);
      return b.build();
   }

   private static GuideScene notebook(ItemStack stack) {
      GuideScene.Builder b = GuideScene.builder(tr("scene.notebook"));
      b.plate(-1, -1, 3, 3);
      Vec3 position = new Vec3(0.5, 0.9, 0.5);
      b.add(new GuideScene.FloatingItem(stack, position, 0.9F).from(b.now()));
      b.frame(new AABB(position, position).inflate(0.6));
      b.wait(14);
      int t = b.now();
      b.add(new GuideScene.Input(position, GuideScene.Input.Kind.RIGHT_CLICK, stack).<GuideScene.Element>from(t).lasting(30));
      b.add(
         new GuideScene.Popup(position, Component.translatable("item.concord_deco.artillery_notebook"), stack, 120, 74, GuidePopups.notebook(128, 64, -212))
            .<GuideScene.Element>from(t + 10)
            .lasting(110)
      );
      b.add(new GuideScene.Callout(tr("notebook.write"), position, -854017).<GuideScene.Element>from(t + 12).lasting(80));
      b.add(
         new GuideScene.Callout(Component.translatable("item.concord_deco.artillery_notebook.target", new Object[]{128, 64, -212}), position, -854017)
            .<GuideScene.Element>from(t + 60)
            .lasting(70)
      );
      b.wait(140);
      return b.build();
   }

   private static Optional<GuideScene> craft(ItemStack stack) {
      Level level = Minecraft.getInstance().level;
      if (level == null) {
         return Optional.empty();
      }

      List<CraftingRecipe> recipes = Recipes.crafting(level.getRecipeManager())
         .keySet()
         .stream()
         .filter(recipex -> recipex.getResultItem(level.registryAccess()).is(stack.getItem()))
         .toList();
      Optional<CraftingRecipe> found = recipes.stream()
         .filter(recipex -> WorkbenchCrafting.isWorkbenchRecipe(recipex, recipex.getResultItem(level.registryAccess())))
         .findFirst()
         .or(() -> recipes.stream().filter(recipex -> recipex.getType() == RecipeType.CRAFTING).findFirst());
      if (found.isEmpty()) {
         return aged(stack, level);
      }

      CraftingRecipe recipe = found.get();
      List<Ingredient> ingredients = recipe.getIngredients();
      int width = recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : (ingredients.size() == 4 ? 2 : Math.min(3, ingredients.size()));
      ItemStack result = recipe.getResultItem(level.registryAccess()).copy();
      boolean vanilla = recipe.getType() == RecipeType.CRAFTING;
      GuideScene.Builder b = GuideScene.builder(tr("scene.craft"));
      GuideScene.Blocks station;
      AABB bounds;
      if (vanilla) {
         station = GuideScene.Blocks.of(Blocks.CRAFTING_TABLE.defaultBlockState(), Vec3.ZERO);
         bounds = new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
      } else {
         station = structure(ModBlocks.VRSTK, BlockPos.ZERO, UnaryOperator.identity());
         bounds = bounds(ModBlocks.VRSTK);
      }

      plateAround(b, bounds, 1, 1);
      b.add(station.from(b.now()));
      b.frame(bounds);
      b.wait(16);
      int t = b.now();
      Vec3 top = top(bounds);
      int rows = Math.max(1, (ingredients.size() + width - 1) / width);
      b.add(new GuideScene.Input(top, GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(34));
      b.add(
         new GuideScene.Popup(
               top, result.getHoverName(), result, GuidePopups.recipeWidth(width), Math.max(26, rows * 18), GuidePopups.recipe(ingredients, width, result)
            )
            .<GuideScene.Element>from(t + 10)
            .lasting(150)
      );
      b.add(new GuideScene.Callout(tr(vanilla ? "craft.table" : "craft.workbench"), top, -854017).<GuideScene.Element>from(t + 14).lasting(90));
      if (ingredients.stream().anyMatch(WholeIngredient::is)) {
         b.add(new GuideScene.Callout(tr("craft.whole"), top, -7275).<GuideScene.Element>from(t + 100).lasting(60));
      } else if (!vanilla) {
         b.add(new GuideScene.Callout(tr("craft.batch"), top, -5256986).<GuideScene.Element>from(t + 100).lasting(60));
      }

      b.wait(170);
      return Optional.of(b.build());
   }

   private static Optional<GuideScene> spoolUnwind() {
      Level level = Minecraft.getInstance().level;
      return level == null
         ? Optional.empty()
         : level.getRecipeManager()
            .getRecipes()
            .stream()
            .filter(UnwindRecipe.class::isInstance)
            .map(UnwindRecipe.class::cast)
            .filter(recipe -> recipe.getIngredients().stream().anyMatch(ingredient -> ingredient.test(new ItemStack(ModBlocks.BARBED_WIRE_SPOOL.asItem()))))
            .findFirst()
            .map(
               recipe -> {
                  ItemStack result = recipe.getResultItem(level.registryAccess()).copy();
                  GuideScene.Builder b = GuideScene.builder(tr("scene.spool_unwind"));
                  AABB bounds = new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                  plateAround(b, bounds, 1, 1);
                  b.add(GuideScene.Blocks.of(Blocks.CRAFTING_TABLE.defaultBlockState(), Vec3.ZERO).from(b.now()));
                  b.frame(bounds);
                  b.wait(16);
                  int t = b.now();
                  Vec3 top = top(bounds);
                  b.add(new GuideScene.Input(top, GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(34));
                  b.add(
                     new GuideScene.Popup(
                           top, result.getHoverName(), result, GuidePopups.recipeWidth(1), 26, GuidePopups.recipe(recipe.getIngredients(), 1, result)
                        )
                        .<GuideScene.Element>from(t + 10)
                        .lasting(150)
                  );
                  b.add(new GuideScene.Callout(tr("spool.unwind"), top, -854017).<GuideScene.Element>from(t + 14).lasting(90));
                  b.add(new GuideScene.Callout(tr("spool.whole"), top, -5256986).<GuideScene.Element>from(t + 100).lasting(60));
                  b.wait(170);
                  return b.build();
               }
            );
   }

   private static Optional<GuideScene> aged(ItemStack stack, Level level) {
      return Recipes.all(level.getRecipeManager(), ModRecipes.AGING_TYPE.get())
         .stream()
         .filter(recipe -> recipe.getResultItem(level.registryAccess()).is(stack.getItem()))
         .findFirst()
         .map(recipe -> {
            GuideScene.Builder b = GuideScene.builder(tr("scene.craft"));
            Vec3 top = top(paintWorkbench(b));
            int t = b.now();
            b.add(new GuideScene.Input(top, GuideScene.Input.Kind.RIGHT_CLICK, ItemStack.EMPTY).<GuideScene.Element>from(t).lasting(34));
            b.add(paintPopup(top, List.of(recipe.ingredient()), recipe.getResultItem(level.registryAccess())).<GuideScene.Element>from(t + 10).lasting(150));
            b.add(new GuideScene.Callout(tr("craft.paint"), top, -854017).<GuideScene.Element>from(t + 14).lasting(130));
            b.wait(170);
            return b.build();
         });
   }

   private static Component size(double blocks) {
      double rounded = Math.round(blocks * 10.0) / 10.0;
      String text = rounded == Math.rint(rounded) ? String.valueOf((long)rounded) : String.format(Locale.ROOT, "%.1f", rounded);
      return tr("unit", text);
   }

   static Component tr(String key, Object... args) {
      return Component.translatable("guide.concord_deco." + key, args);
   }

   private static void plateAround(GuideScene.Builder builder, AABB bounds, int marginX, int marginZ) {
      int minX = Mth.floor(bounds.minX + 0.001) - marginX;
      int maxX = Mth.ceil(bounds.maxX - 0.001) + marginX;
      int minZ = Mth.floor(bounds.minZ + 0.001) - marginZ;
      int maxZ = Mth.ceil(bounds.maxZ - 0.001) + marginZ;
      builder.plate(minX, minZ, Math.max(3, maxX - minX), Math.max(3, maxZ - minZ));
   }

   private static AABB bounds(DecoBlock block) {
      return boundsFacing(block, FACING);
   }

   private static AABB boundsFacing(DecoBlock block, Direction facing) {
      return block.get() instanceof DecoStructureBlock structure ? structure.decoShape().bounds(facing) : shapeBounds(block.get().defaultBlockState());
   }

   private static AABB shapeBounds(BlockState state) {
      VoxelShape shape = state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
      return shape.isEmpty() ? new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0) : shape.bounds();
   }

   private static Vec3 top(AABB bounds) {
      return new Vec3(bounds.getCenter().x, bounds.maxY, bounds.getCenter().z);
   }

   private static int cellCount(DecoBlock block) {
      return block.get() instanceof DecoStructureBlock structure ? structure.decoShape().cellCount() : 1;
   }

   private static List<BlockPos> cells(DecoBlock block, BlockPos anchor) {
      List<BlockPos> cells = new ArrayList<>();
      if (block.get() instanceof DecoStructureBlock structure) {
         for (int cell = 0; cell < structure.decoShape().cellCount(); cell++) {
            cells.add(anchor.offset(structure.decoShape().offset(FACING, cell)));
         }
      } else {
         cells.add(anchor);
      }

      return cells;
   }

   private static GuideScene.Blocks structure(DecoBlock block, BlockPos anchor, UnaryOperator<BlockState> tweak) {
      Block real = block.get();
      Vec3 origin = Vec3.atLowerCornerOf(anchor);
      if (!(real instanceof DecoStructureBlock structure)) {
         return GuideScene.Blocks.of(tweak.apply(real.defaultBlockState()), origin);
      } else {
         if (real instanceof ReinforcedDoorBlock) {
            return GuideScene.Blocks.ownEntity(block, tweak.apply(structure.stateFor(FACING, 0)), origin);
         }

         if (block.isAnimated()) {
            return GuideScene.Blocks.animated(block, tweak.apply(structure.stateFor(FACING, 0)), origin);
         }

         GuideScene.Blocks blocks = GuideScene.Blocks.empty(origin);

         for (int cell = 0; cell < structure.decoShape().cellCount(); cell++) {
            BlockState state = tweak.apply(structure.stateFor(FACING, cell));
            Direction facing = (Direction)state.getValue(DecoStructureBlock.FACING);
            blocks.add(state, Vec3.atLowerCornerOf(structure.decoShape().offset(facing, cell)));
         }

         return blocks;
      }
   }

   private static boolean isPlainDecor(DecoBlock block) {
      Block real = block.get();
      return !block.isContainer() && !block.isStackable() && !block.isScattered() && !block.isBarrier() && real.getClass() == DecoStructureBlock.class;
   }

   private static ItemStack playerHead() {
      ItemStack head = new ItemStack(Items.PLAYER_HEAD);
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         head.set(DataComponents.PROFILE, new ResolvableProfile(minecraft.player.getGameProfile()));
      }

      return head;
   }

   private static List<ItemStack> sampleItems(DecoBlock block) {
      if (block.name().contains("medic")) {
         return List.of(
            PotionContents.createItemStack(Items.POTION, Potions.HEALING),
            new ItemStack(Items.GOLDEN_APPLE, 3),
            new ItemStack(Items.HONEY_BOTTLE, 4),
            new ItemStack(Items.PAPER, 9),
            PotionContents.createItemStack(Items.SPLASH_POTION, Potions.REGENERATION),
            new ItemStack(Items.GLISTERING_MELON_SLICE, 6),
            new ItemStack(Items.MILK_BUCKET)
         );
      }

      return switch (block.category()) {
         case AMMO -> List.of(
            new ItemStack(Items.GUNPOWDER, 16),
            new ItemStack(Items.ARROW, 32),
            new ItemStack(Items.TNT, 4),
            new ItemStack(Items.FIRE_CHARGE, 8),
            new ItemStack(Items.IRON_NUGGET, 24),
            new ItemStack(Items.SPECTRAL_ARROW, 12),
            new ItemStack(Items.FIREWORK_ROCKET, 16)
         );
         case SUPPLIES -> List.of(
            new ItemStack(Items.BREAD, 12),
            new ItemStack(Items.COOKED_BEEF, 8),
            new ItemStack(Items.APPLE, 6),
            new ItemStack(Items.GOLDEN_CARROT, 10),
            new ItemStack(Items.BAKED_POTATO, 16),
            new ItemStack(Items.COOKIE, 20),
            PotionContents.createItemStack(Items.POTION, Potions.WATER)
         );
         case FURNITURE -> List.of(
            new ItemStack(Items.CROSSBOW),
            new ItemStack(Items.BOW),
            new ItemStack(Items.IRON_SWORD),
            new ItemStack(Items.SHIELD),
            new ItemStack(Items.ARROW, 64),
            new ItemStack(Items.IRON_CHESTPLATE),
            new ItemStack(Items.TRIDENT)
         );
         default -> List.of(
            new ItemStack(Items.IRON_INGOT, 16),
            new ItemStack(Items.TORCH, 32),
            new ItemStack(Items.OAK_PLANKS, 48),
            new ItemStack(Items.COAL, 20),
            new ItemStack(Items.LEATHER, 7),
            new ItemStack(Items.STRING, 12),
            new ItemStack(Items.IRON_PICKAXE),
            new ItemStack(Items.LANTERN, 4)
         );
      };
   }

   private record Room(Map<BlockPos, BlockState> blocks, Set<BlockPos> cavity, AABB bounds) {
      GuideScene.Blocks element() {
         GuideScene.Blocks element = GuideScene.Blocks.empty(Vec3.ZERO);
         this.blocks.forEach((pos, state) -> element.add(state, Vec3.atLowerCornerOf(pos)));
         element.dropHeight = 0.6F;
         return element;
      }

      ClutterGenerator.Space space() {
         return new ClutterGenerator.Space() {
            @Override
            public BlockState state(BlockPos pos) {
               return Room.this.blocks.getOrDefault(pos, Blocks.AIR.defaultBlockState());
            }

            @Override
            public VoxelShape shape(BlockPos pos) {
               return this.state(pos).getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
            }
         };
      }

      List<Decal> clutter(long seed, int density) {
         return ClutterGenerator.generate(this.space(), this.cavity, RandomSource.create(seed), density);
      }
   }

   private static final class SceneBlocks implements BlockGetter {
      private final Map<BlockPos, BlockState> states = new HashMap<>();

      GuideLibrary.SceneBlocks put(int x, int y, int z, BlockState state) {
         this.states.put(new BlockPos(x, y, z), state);
         return this;
      }

      GuideScene.Blocks element() {
         GuideScene.Blocks blocks = GuideScene.Blocks.empty(Vec3.ZERO);
         this.states.forEach((pos, state) -> blocks.add(state, Vec3.atLowerCornerOf(pos)));
         return blocks;
      }

      @Nullable
      public BlockEntity getBlockEntity(BlockPos pos) {
         return null;
      }

      public BlockState getBlockState(BlockPos pos) {
         return pos.getY() < 0 ? Blocks.STONE.defaultBlockState() : this.states.getOrDefault(pos, Blocks.AIR.defaultBlockState());
      }

      public FluidState getFluidState(BlockPos pos) {
         return this.getBlockState(pos).getFluidState();
      }

      public int getHeight() {
         return 16;
      }

      public int getMinBuildHeight() {
         return -8;
      }
   }

   private record Trench(Map<BlockPos, BlockState> blocks, Set<BlockPos> covered, AABB bounds) {
      GuideScene.Blocks element() {
         GuideScene.Blocks element = GuideScene.Blocks.empty(Vec3.ZERO);
         this.blocks.forEach((pos, state) -> element.add(state, Vec3.atLowerCornerOf(pos)));
         element.dropHeight = 0.6F;
         return element;
      }

      boolean open(BlockPos pos) {
         return !this.blocks.containsKey(pos);
      }

      DugoutGenerator.Site site() {
         return new DugoutGenerator.Site() {
            @Override
            public BlockState state(BlockPos pos) {
               return Trench.this.blocks.getOrDefault(pos, Blocks.AIR.defaultBlockState());
            }

            @Override
            public VoxelShape shape(BlockPos pos) {
               return this.state(pos).getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
            }

            @Override
            public boolean open(BlockPos pos) {
               return Trench.this.open(pos);
            }
         };
      }

      List<Lining> linings(int style, long seed) {
         List<Lining> linings = new ArrayList<>();

         for (Lining lining : DugoutGenerator.generate(this.site(), this.covered, RandomSource.create(seed), style)) {
            int openings = lining.openings() & ~(1 << Direction.NORTH.get2DDataValue());
            int collapse = lining.cell().equals(GuideLibrary.TRENCH_SLUMP)
               ? Direction.SOUTH.get2DDataValue() + 4
               : (lining.cell().equals(GuideLibrary.TRENCH_HEAP) ? Direction.WEST.get2DDataValue() : -1);
            linings.add(new Lining(lining.cell(), lining.walls(), openings, collapse, lining.style(), lining.seed()));
         }

         return linings;
      }

      DugoutLayout.View view(List<Lining> linings) {
         final Map<BlockPos, Lining> cells = new HashMap<>();
         linings.forEach(lining -> cells.put(lining.cell(), lining));
         return new DugoutLayout.View() {
            @Override
            public Lining at(BlockPos cell) {
               return cells.get(cell);
            }

            @Override
            public boolean open(BlockPos pos) {
               return Trench.this.open(pos);
            }
         };
      }

      GuideScene.Dugout dugout(int style, long seed) {
         List<Lining> linings = this.linings(style, seed);
         return new GuideScene.Dugout(linings, this.view(linings), seed);
      }

      GuideScene.Clutter clutter(GuideScene.Dugout dugout, long seed) {
         ClutterGenerator.Space space = new ClutterGenerator.Space() {
            @Override
            public BlockState state(BlockPos pos) {
               return Trench.this.blocks.getOrDefault(pos, Blocks.AIR.defaultBlockState());
            }

            @Override
            public VoxelShape shape(BlockPos pos) {
               return this.state(pos).getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
            }
         };
         Map<BlockPos, Lining> cells = new HashMap<>();
         dugout.linings.forEach(lining -> cells.put(lining.cell(), lining));
         GuideScene.Clutter clutter = new GuideScene.Clutter(ClutterGenerator.generate(space, this.covered, RandomSource.create(seed), 2), seed);
         clutter.shift = decal -> ClutterClient.shift(decal, cells::get);
         return clutter;
      }
   }
}
