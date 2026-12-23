package dev.lopyluna.dndesires.register.helpers.wood_types;

import com.simibubi.create.content.decoration.palettes.ConnectedPillarBlock;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import com.simibubi.create.foundation.block.connected.CTType;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;
import com.simibubi.create.foundation.block.connected.HorizontalCTBehaviour;
import com.simibubi.create.foundation.block.connected.RotatedPillarCTBehaviour;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import dev.lopyluna.dndesires.DnDesires;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;

public class BlockPattern {
   public static final BlockPattern CUT = create("cut", BlockPattern.PatternNameType.PREFIX, BlockPartial.ALL_PARTIALS);
   public static final BlockPattern BRICKS = create("cut_bricks", BlockPattern.PatternNameType.WRAP, BlockPartial.ALL_PARTIALS).textures("brick");
   public static final BlockPattern SMALL_BRICKS = create("small_bricks", BlockPattern.PatternNameType.WRAP, BlockPartial.ALL_PARTIALS).textures("small_brick");
   public static final BlockPattern POLISHED = create("polished_cut", BlockPattern.PatternNameType.PREFIX, BlockPartial.FOR_POLISHED)
      .textures("polished", "slab");
   public static final BlockPattern LAYERED = create("layered", BlockPattern.PatternNameType.PREFIX)
      .blockStateFactory(p -> p::cubeColumn)
      .textures("layered", "cap")
      .connectedTextures(v -> new HorizontalCTBehaviour(ct(v, BlockPattern.CTs.LAYERED), ct(v, BlockPattern.CTs.CAP)));
   public static final BlockPattern PILLAR = create("pillar", BlockPattern.PatternNameType.SUFFIX)
      .blockStateFactory(p -> p::pillar)
      .block(ConnectedPillarBlock::new)
      .textures("pillar", "cap")
      .connectedTextures(v -> new RotatedPillarCTBehaviour(ct(v, BlockPattern.CTs.PILLAR), ct(v, BlockPattern.CTs.CAP)));
   public static final BlockPattern[] VANILLA_RANGE = new BlockPattern[]{CUT, POLISHED, BRICKS, SMALL_BRICKS, LAYERED, PILLAR};
   public static final BlockPattern[] STANDARD_RANGE = new BlockPattern[]{CUT, POLISHED, BRICKS, SMALL_BRICKS, LAYERED, PILLAR};
   static final String TEXTURE_LOCATION = "block/palettes/stone_types/%s/%s";
   private BlockPattern.PatternNameType nameType;
   private String[] textures;
   private String id;
   private boolean isTranslucent;
   private TagKey<Block>[] blockTags;
   private TagKey<Item>[] itemTags;
   private Optional<Function<String, ConnectedTextureBehaviour>> ctFactory;
   private BlockPattern.IPatternBlockStateGenerator blockStateGenerator;
   private NonNullFunction<Properties, ? extends Block> blockFactory;
   private NonNullFunction<NonNullSupplier<Block>, NonNullBiConsumer<DataGenContext<Block, ? extends Block>, RegistrateRecipeProvider>> additionalRecipes;
   private BlockPartial<? extends Block>[] partials;
   @OnlyIn(Dist.CLIENT)
   private RenderType renderType;

   private static BlockPattern create(String name, BlockPattern.PatternNameType nameType, BlockPartial<?>... partials) {
      BlockPattern pattern = new BlockPattern();
      pattern.id = name;
      pattern.ctFactory = Optional.empty();
      pattern.nameType = nameType;
      pattern.partials = (BlockPartial<? extends Block>[])partials;
      pattern.additionalRecipes = $ -> NonNullBiConsumer.noop();
      pattern.isTranslucent = false;
      pattern.blockFactory = Block::new;
      pattern.textures = new String[]{name};
      pattern.blockStateGenerator = p -> p::cubeAll;
      return pattern;
   }

   public BlockPattern.IPatternBlockStateGenerator getBlockStateGenerator() {
      return this.blockStateGenerator;
   }

   public boolean isTranslucent() {
      return this.isTranslucent;
   }

   public TagKey<Block>[] getBlockTags() {
      return this.blockTags;
   }

   public TagKey<Item>[] getItemTags() {
      return this.itemTags;
   }

   public NonNullFunction<Properties, ? extends Block> getBlockFactory() {
      return this.blockFactory;
   }

   public BlockPartial<? extends Block>[] getPartials() {
      return this.partials;
   }

   public String getTexture(int index) {
      return this.textures[index];
   }

   public void addRecipes(NonNullSupplier<Block> baseBlock, DataGenContext<Block, ? extends Block> c, RegistrateRecipeProvider p) {
      ((NonNullBiConsumer)this.additionalRecipes.apply(baseBlock)).accept(c, p);
   }

   public Optional<Supplier<ConnectedTextureBehaviour>> createCTBehaviour(String variant) {
      return this.ctFactory.map(d -> () -> (ConnectedTextureBehaviour)d.apply(variant));
   }

   private BlockPattern blockStateFactory(BlockPattern.IPatternBlockStateGenerator factory) {
      this.blockStateGenerator = factory;
      return this;
   }

   private BlockPattern textures(String... textures) {
      this.textures = textures;
      return this;
   }

   private BlockPattern block(NonNullFunction<Properties, ? extends Block> blockFactory) {
      this.blockFactory = blockFactory;
      return this;
   }

   private BlockPattern connectedTextures(Function<String, ConnectedTextureBehaviour> factory) {
      this.ctFactory = Optional.of(factory);
      return this;
   }

   public BlockPattern.IBlockStateProvider cubeAll(String variant) {
      ResourceLocation all = toLocation(variant, this.textures[0]);
      return (ctx, prov) -> prov.simpleBlock((Block)ctx.get(), prov.models().cubeAll(this.createName(variant), all));
   }

   public BlockPattern.IBlockStateProvider cubeBottomTop(String variant) {
      ResourceLocation side = toLocation(variant, this.textures[0]);
      ResourceLocation bottom = toLocation(variant, this.textures[1]);
      ResourceLocation top = toLocation(variant, this.textures[2]);
      return (ctx, prov) -> prov.simpleBlock((Block)ctx.get(), prov.models().cubeBottomTop(this.createName(variant), side, bottom, top));
   }

   public BlockPattern.IBlockStateProvider pillar(String variant) {
      ResourceLocation side = toLocation(variant, this.textures[0]);
      ResourceLocation end = toLocation(variant, this.textures[1]);
      return (ctx, prov) -> prov.getVariantBuilder((Block)ctx.getEntry())
         .forAllStatesExcept(
            state -> {
               Axis axis = (Axis)state.getValue(BlockStateProperties.AXIS);
               return axis == Axis.Y
                  ? ConfiguredModel.builder().modelFile(prov.models().cubeColumn(this.createName(variant), side, end)).uvLock(false).build()
                  : ConfiguredModel.builder()
                     .modelFile(prov.models().cubeColumnHorizontal(this.createName(variant) + "_horizontal", side, end))
                     .uvLock(false)
                     .rotationX(90)
                     .rotationY(axis == Axis.X ? 90 : 0)
                     .build();
            },
            new Property[]{
               BlockStateProperties.WATERLOGGED, ConnectedPillarBlock.NORTH, ConnectedPillarBlock.SOUTH, ConnectedPillarBlock.EAST, ConnectedPillarBlock.WEST
            }
         );
   }

   public BlockPattern.IBlockStateProvider cubeColumn(String variant) {
      ResourceLocation side = toLocation(variant, this.textures[0]);
      ResourceLocation end = toLocation(variant, this.textures[1]);
      return (ctx, prov) -> prov.simpleBlock((Block)ctx.get(), prov.models().cubeColumn(this.createName(variant), side, end));
   }

   protected String createName(String variant) {
      if (this.nameType == BlockPattern.PatternNameType.WRAP) {
         String[] split = this.id.split("_");
         if (split.length == 2) {
            String formatString = "%s_%s_%s";
            return String.format(formatString, split[0], variant, split[1]);
         }
      }

      String formatString = "%s_%s";
      return this.nameType == BlockPattern.PatternNameType.SUFFIX
         ? String.format(formatString, variant, this.id)
         : String.format(formatString, this.id, variant);
   }

   protected static ResourceLocation toLocation(String variant, String texture) {
      return DnDesires.loc(String.format("block/palettes/stone_types/%s/%s", texture, variant + (texture.equals("cut") ? "_" : "_cut_") + texture));
   }

   protected static CTSpriteShiftEntry ct(String variant, BlockPattern.CTs texture) {
      ResourceLocation resLoc = texture.srcFactory.apply(variant);
      ResourceLocation resLocTarget = texture.targetFactory.apply(variant);
      return CTSpriteShifter.getCT(
         texture.type, resLoc, ResourceLocation.fromNamespaceAndPath(resLocTarget.getNamespace(), resLocTarget.getPath() + "_connected")
      );
   }

   public enum CTs {
      PILLAR(AllCTTypes.RECTANGLE, s -> BlockPattern.toLocation(s, "pillar")),
      CAP(AllCTTypes.OMNIDIRECTIONAL, s -> BlockPattern.toLocation(s, "cap")),
      LAYERED(AllCTTypes.HORIZONTAL_KRYPPERS, s -> BlockPattern.toLocation(s, "layered"));

      public final CTType type;
      private final Function<String, ResourceLocation> srcFactory;
      private final Function<String, ResourceLocation> targetFactory;

      CTs(CTType type, Function<String, ResourceLocation> factory) {
         this(type, factory, factory);
      }

      CTs(CTType type, Function<String, ResourceLocation> srcFactory, Function<String, ResourceLocation> targetFactory) {
         this.type = type;
         this.srcFactory = srcFactory;
         this.targetFactory = targetFactory;
      }
   }

   @FunctionalInterface
   interface IBlockStateProvider extends NonNullBiConsumer<DataGenContext<Block, ? extends Block>, RegistrateBlockstateProvider> {
   }

   @FunctionalInterface
   interface IPatternBlockStateGenerator extends Function<BlockPattern, Function<String, BlockPattern.IBlockStateProvider>> {
   }

   enum PatternNameType {
      PREFIX,
      SUFFIX,
      WRAP;
   }
}
