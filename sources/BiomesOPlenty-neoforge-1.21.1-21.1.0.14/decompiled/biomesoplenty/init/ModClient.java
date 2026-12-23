package biomesoplenty.init;

import biomesoplenty.api.block.BOPBlockEntities;
import biomesoplenty.api.block.BOPBlocks;
import biomesoplenty.api.block.BOPFluids;
import biomesoplenty.api.block.BOPWoodTypes;
import biomesoplenty.api.entity.BOPEntities;
import biomesoplenty.client.renderer.AnomalyRenderer;
import biomesoplenty.client.renderer.BoatRendererBOP;
import biomesoplenty.entity.BoatBOP;
import biomesoplenty.particle.BinaryParticle;
import biomesoplenty.particle.DripParticleBOP;
import biomesoplenty.particle.EndSporeParticle;
import biomesoplenty.particle.GlowwormParticle;
import biomesoplenty.particle.LargeLeafParticle;
import biomesoplenty.particle.LeafParticle;
import biomesoplenty.particle.NullParticle;
import biomesoplenty.particle.PusParticle;
import biomesoplenty.particle.SteamParticle;
import biomesoplenty.particle.WispBubbleParticle;
import glitchcore.event.EventManager;
import glitchcore.event.client.RegisterParticleSpritesEvent;
import glitchcore.event.client.RegisterColorsEvent.Block;
import glitchcore.event.client.RegisterColorsEvent.Item;
import glitchcore.util.RenderHelper;
import glitchcore.util.SheetHelper;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.ChestBoatModel;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.state.BlockState;

public class ModClient {
   public static void setup() {
      setupRenderTypes();
      registerRenderers();
      registerWoodTypes();
   }

   public static void addClientHandlers() {
      EventManager.addListener(ModClient::registerBlockColors);
      EventManager.addListener(ModClient::registerItemColors);
      EventManager.addListener(ModClient::registerParticleSprites);
   }

   public static void setupRenderTypes() {
      RenderType transparentRenderType = RenderType.cutoutMipped();
      RenderType cutoutRenderType = RenderType.cutout();
      RenderType translucentRenderType = RenderType.translucent();
      RenderHelper.setRenderType(BOPBlocks.MOSSY_BLACK_SAND, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.WISPJELLY, translucentRenderType);
      RenderHelper.setRenderType(BOPBlocks.NULL_END_STONE, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.NULL_LEAVES, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.NULL_PLANT, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.ORIGIN_LEAVES, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.FLOWERING_OAK_LEAVES, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.CYPRESS_LEAVES, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.SNOWBLOSSOM_LEAVES, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.RAINBOW_BIRCH_LEAVES, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.FIR_LEAVES, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.PINE_LEAVES, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.RED_MAPLE_LEAVES, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.ORANGE_MAPLE_LEAVES, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.YELLOW_MAPLE_LEAVES, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.REDWOOD_LEAVES, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.MAHOGANY_LEAVES, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.JACARANDA_LEAVES, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.PALM_LEAVES, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.WILLOW_LEAVES, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.DEAD_LEAVES, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.MAGIC_LEAVES, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.UMBRAN_LEAVES, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.HELLBARK_LEAVES, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.EMPYREAL_LEAVES, transparentRenderType);
      RenderHelper.setRenderType(BOPBlocks.ORIGIN_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.FLOWERING_OAK_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.CYPRESS_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.SNOWBLOSSOM_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.RAINBOW_BIRCH_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.FIR_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.PINE_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.RED_MAPLE_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.ORANGE_MAPLE_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.YELLOW_MAPLE_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.REDWOOD_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.MAHOGANY_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.JACARANDA_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.PALM_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.WILLOW_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.DEAD_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.MAGIC_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.UMBRAN_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.HELLBARK_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.EMPYREAL_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.ROSE, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.VIOLET, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.LAVENDER, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.WHITE_LAVENDER, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.WILDFLOWER, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.ORANGE_COSMOS, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.PINK_DAFFODIL, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.PINK_HIBISCUS, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.WATERLILY, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.WHITE_PETALS, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.GLOWFLOWER, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.WILTED_LILY, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.BURNING_BLOSSOM, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.TALL_LAVENDER, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.TALL_WHITE_LAVENDER, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.BLUE_HYDRANGEA, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.GOLDENROD, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.ICY_IRIS, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.WILLOW_VINE, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.SPANISH_MOSS, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.SPANISH_MOSS_PLANT, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.GLOWWORM_SILK, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.GLOWWORM_SILK_STRAND, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.HANGING_COBWEB, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.HANGING_COBWEB_STRAND, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.STRINGY_COBWEB, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.WEBBING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.SPROUT, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.BUSH, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.HIGH_GRASS, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.HIGH_GRASS_PLANT, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.CLOVER, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.HUGE_CLOVER_PETAL, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.HUGE_LILY_PAD, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.RED_MAPLE_LEAF_PILE, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.ORANGE_MAPLE_LEAF_PILE, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.YELLOW_MAPLE_LEAF_PILE, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.DUNE_GRASS, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.DESERT_GRASS, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.DEAD_GRASS, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.TUNDRA_SHRUB, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.CATTAIL, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.BARLEY, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.SEA_OATS, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.REED, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.WATERGRASS, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.DEAD_BRANCH, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.TINY_CACTUS, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.BRAMBLE, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.BRAMBLE_LEAVES, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.TOADSTOOL, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.GLOWSHROOM, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.PUS_BUBBLE, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.FLESH_TENDONS, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.FLESH_TENDONS_STRAND, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.EYEBULB, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.HAIR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.BRIMSTONE_BUD, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.BRIMSTONE_CLUSTER, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.ROSE_QUARTZ_CLUSTER, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.LARGE_ROSE_QUARTZ_BUD, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.MEDIUM_ROSE_QUARTZ_BUD, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.SMALL_ROSE_QUARTZ_BUD, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.BLACKSTONE_SPINES, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.BLACKSTONE_BULB, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.ENDBLOOM, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.ENDERPHYTE, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.LUMALOOP, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.LUMALOOP_PLANT, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.SPIDER_EGG, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.FIR_DOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.PINE_DOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.MAPLE_DOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.REDWOOD_DOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.MAHOGANY_DOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.JACARANDA_DOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.PALM_DOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.WILLOW_DOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.DEAD_DOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.MAGIC_DOOR, translucentRenderType);
      RenderHelper.setRenderType(BOPBlocks.UMBRAN_DOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.HELLBARK_DOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.EMPYREAL_DOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.FIR_TRAPDOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.PINE_TRAPDOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.MAPLE_TRAPDOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.REDWOOD_TRAPDOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.MAHOGANY_TRAPDOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.JACARANDA_TRAPDOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.PALM_TRAPDOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.WILLOW_TRAPDOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.DEAD_TRAPDOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.MAGIC_TRAPDOOR, translucentRenderType);
      RenderHelper.setRenderType(BOPBlocks.UMBRAN_TRAPDOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.HELLBARK_TRAPDOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.EMPYREAL_TRAPDOOR, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_ORIGIN_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_FLOWERING_OAK_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_CYPRESS_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_SNOWBLOSSOM_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_RAINBOW_BIRCH_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_FIR_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_PINE_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_RED_MAPLE_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_ORANGE_MAPLE_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_YELLOW_MAPLE_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_REDWOOD_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_MAHOGANY_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_JACARANDA_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_PALM_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_WILLOW_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_DEAD_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_MAGIC_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_UMBRAN_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_HELLBARK_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_EMPYREAL_SAPLING, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_ROSE, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_VIOLET, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_LAVENDER, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_WHITE_LAVENDER, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_ORANGE_COSMOS, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_PINK_DAFFODIL, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_PINK_HIBISCUS, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_GLOWFLOWER, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_WILTED_LILY, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_BURNING_BLOSSOM, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_ENDBLOOM, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_SPROUT, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_TINY_CACTUS, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_TOADSTOOL, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.POTTED_GLOWSHROOM, cutoutRenderType);
      RenderHelper.setRenderType(BOPBlocks.BLOOD, translucentRenderType);
      RenderHelper.setRenderType(BOPFluids.BLOOD, translucentRenderType);
      RenderHelper.setRenderType(BOPFluids.FLOWING_BLOOD, translucentRenderType);
      RenderHelper.setRenderType(BOPBlocks.LIQUID_NULL, translucentRenderType);
      RenderHelper.setRenderType(BOPFluids.LIQUID_NULL, translucentRenderType);
      RenderHelper.setRenderType(BOPFluids.LIQUID_NULL, translucentRenderType);
   }

   public static void registerRenderers() {
      LayerDefinition boatLayerDefinition = BoatModel.createBodyModel();
      LayerDefinition chestBoatLayerDefinition = ChestBoatModel.createBodyModel();

      for (BoatBOP.ModelType type : BoatBOP.ModelType.values()) {
         RenderHelper.registerLayerDefinition(BoatRendererBOP.createBoatModelName(type), () -> boatLayerDefinition);
         RenderHelper.registerLayerDefinition(BoatRendererBOP.createChestBoatModelName(type), () -> chestBoatLayerDefinition);
      }

      RenderHelper.registerBlockEntityRenderer(BOPBlockEntities.SIGN, SignRenderer::new);
      RenderHelper.registerBlockEntityRenderer(BOPBlockEntities.HANGING_SIGN, HangingSignRenderer::new);
      RenderHelper.registerBlockEntityRenderer(BOPBlockEntities.ANOMALY, AnomalyRenderer::new);
      RenderHelper.registerEntityRenderer(BOPEntities.BOAT, context -> new BoatRendererBOP(context, false));
      RenderHelper.registerEntityRenderer(BOPEntities.CHEST_BOAT, context -> new BoatRendererBOP(context, true));
   }

   public static void registerItemColors(Item event) {
      event.register(
         (ItemColor)(stack, tintIndex) -> {
            BlockState state = ((BlockItem)stack.getItem()).getBlock().defaultBlockState();
            BlockColors blockColors = Minecraft.getInstance().getBlockColors();
            return blockColors.getColor(state, null, null, tintIndex);
         },
         new ItemLike[]{
            BOPBlocks.MOSSY_BLACK_SAND,
            BOPBlocks.SPROUT,
            BOPBlocks.BUSH,
            BOPBlocks.HIGH_GRASS,
            BOPBlocks.HIGH_GRASS_PLANT,
            BOPBlocks.CLOVER,
            BOPBlocks.HUGE_CLOVER_PETAL,
            BOPBlocks.HUGE_LILY_PAD,
            BOPBlocks.FLOWERING_OAK_LEAVES,
            BOPBlocks.PINE_LEAVES,
            BOPBlocks.MAHOGANY_LEAVES,
            BOPBlocks.PALM_LEAVES,
            BOPBlocks.WILLOW_LEAVES,
            BOPBlocks.WILLOW_VINE,
            BOPBlocks.BRAMBLE_LEAVES
         }
      );
   }

   public static void registerBlockColors(Block event) {
      event.register(
         (BlockColor)(state, world, pos, tintIndex) -> world != null && pos != null ? BiomeColors.getAverageGrassColor(world, pos) : GrassColor.get(0.5, 1.0),
         new net.minecraft.world.level.block.Block[]{
            BOPBlocks.MOSSY_BLACK_SAND,
            BOPBlocks.SPROUT,
            BOPBlocks.HIGH_GRASS,
            BOPBlocks.HIGH_GRASS_PLANT,
            BOPBlocks.CLOVER,
            BOPBlocks.HUGE_CLOVER_PETAL,
            BOPBlocks.BARLEY,
            BOPBlocks.WATERGRASS,
            BOPBlocks.POTTED_SPROUT
         }
      );
      event.register(
         (BlockColor)(state, world, pos, tintIndex) -> world != null && pos != null
            ? BiomeColors.getAverageFoliageColor(world, pos)
            : FoliageColor.getDefaultColor(),
         new net.minecraft.world.level.block.Block[]{
            BOPBlocks.BUSH,
            BOPBlocks.FLOWERING_OAK_LEAVES,
            BOPBlocks.PINE_LEAVES,
            BOPBlocks.MAHOGANY_LEAVES,
            BOPBlocks.PALM_LEAVES,
            BOPBlocks.WILLOW_LEAVES,
            BOPBlocks.WILLOW_VINE,
            BOPBlocks.BRAMBLE_LEAVES
         }
      );
      event.register(
         (BlockColor)(state, world, pos, tintIndex) -> world != null && pos != null ? getRainbowBirchColor(world, pos) : FoliageColor.getDefaultColor(),
         new net.minecraft.world.level.block.Block[]{BOPBlocks.RAINBOW_BIRCH_LEAVES}
      );
      event.register((BlockColor)(state, world, pos, tintIndex) -> {
         if (tintIndex == 0) {
            return -1;
         } else {
            return world != null && pos != null ? BiomeColors.getAverageGrassColor(world, pos) : GrassColor.getDefaultColor();
         }
      }, new net.minecraft.world.level.block.Block[]{BOPBlocks.WHITE_PETALS, BOPBlocks.WILDFLOWER});
      event.register(
         (BlockColor)(state, world, pos, tintIndex) -> world != null && pos != null ? 2129968 : 7455580,
         new net.minecraft.world.level.block.Block[]{BOPBlocks.HUGE_LILY_PAD}
      );
   }

   public static void registerParticleSprites(RegisterParticleSpritesEvent event) {
      event.registerSpriteSet(ModParticles.DRIPPING_BLOOD, DripParticleBOP.BloodHangProvider::new);
      event.registerSpriteSet(ModParticles.FALLING_BLOOD, DripParticleBOP.BloodFallProvider::new);
      event.registerSpriteSet(ModParticles.LANDING_BLOOD, DripParticleBOP.BloodLandProvider::new);
      event.registerSpriteSet(ModParticles.PUS, PusParticle.Provider::new);
      event.registerSpriteSet(ModParticles.GLOWWORM, GlowwormParticle.Provider::new);
      event.registerSpriteSet(ModParticles.STEAM, SteamParticle.Provider::new);
      event.registerSpriteSet(ModParticles.END_SPORE, EndSporeParticle.Provider::new);
      event.registerSpriteSet(ModParticles.WISP_BUBBLE, WispBubbleParticle.Provider::new);
      event.registerSpriteSet(ModParticles.NULL, NullParticle.Provider::new);
      event.registerSpriteSet(ModParticles.BINARY, BinaryParticle.Provider::new);
      event.registerSpriteSet(
         ModParticles.JACARANDA_LEAVES,
         p_277215_ -> (p_277217_, p_277218_, p_277219_, p_277220_, p_277221_, p_277222_, p_277223_, p_277224_) -> new LeafParticle(
            p_277218_, p_277219_, p_277220_, p_277221_, p_277215_
         )
      );
      event.registerSpriteSet(
         ModParticles.SNOWBLOSSOM_LEAVES,
         p_277215_ -> (p_277217_, p_277218_, p_277219_, p_277220_, p_277221_, p_277222_, p_277223_, p_277224_) -> new LeafParticle(
            p_277218_, p_277219_, p_277220_, p_277221_, p_277215_
         )
      );
      event.registerSpriteSet(
         ModParticles.RED_MAPLE_LEAVES,
         p_277215_ -> (p_277217_, p_277218_, p_277219_, p_277220_, p_277221_, p_277222_, p_277223_, p_277224_) -> new LargeLeafParticle(
            p_277218_, p_277219_, p_277220_, p_277221_, p_277215_
         )
      );
      event.registerSpriteSet(
         ModParticles.ORANGE_MAPLE_LEAVES,
         p_277215_ -> (p_277217_, p_277218_, p_277219_, p_277220_, p_277221_, p_277222_, p_277223_, p_277224_) -> new LargeLeafParticle(
            p_277218_, p_277219_, p_277220_, p_277221_, p_277215_
         )
      );
      event.registerSpriteSet(
         ModParticles.YELLOW_MAPLE_LEAVES,
         p_277215_ -> (p_277217_, p_277218_, p_277219_, p_277220_, p_277221_, p_277222_, p_277223_, p_277224_) -> new LargeLeafParticle(
            p_277218_, p_277219_, p_277220_, p_277221_, p_277215_
         )
      );
   }

   public static void registerWoodTypes() {
      SheetHelper.addWoodType(BOPWoodTypes.FIR);
      SheetHelper.addWoodType(BOPWoodTypes.PINE);
      SheetHelper.addWoodType(BOPWoodTypes.MAPLE);
      SheetHelper.addWoodType(BOPWoodTypes.REDWOOD);
      SheetHelper.addWoodType(BOPWoodTypes.MAHOGANY);
      SheetHelper.addWoodType(BOPWoodTypes.JACARANDA);
      SheetHelper.addWoodType(BOPWoodTypes.PALM);
      SheetHelper.addWoodType(BOPWoodTypes.WILLOW);
      SheetHelper.addWoodType(BOPWoodTypes.DEAD);
      SheetHelper.addWoodType(BOPWoodTypes.MAGIC);
      SheetHelper.addWoodType(BOPWoodTypes.UMBRAN);
      SheetHelper.addWoodType(BOPWoodTypes.HELLBARK);
   }

   public static int getRainbowBirchColor(BlockAndTintGetter world, BlockPos pos) {
      float saturation;
      if (world.getBlockState(pos.above()).is(BlockTags.SNOW)) {
         saturation = 0.3F;
      } else if (world.getBlockState(pos.above(2)).is(BlockTags.SNOW)) {
         saturation = 0.45F;
      } else {
         saturation = 0.6F;
      }

      Color foliage = Color.getHSBColor(
         ((float)pos.getX() + pos.getY() + pos.getZ() + Mth.sin(((float)pos.getX() + pos.getY() + pos.getZ()) / 16.0F) * 16.0F % 100.0F) / 100.0F,
         saturation,
         1.0F
      );
      return foliage.getRGB();
   }
}
