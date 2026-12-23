package com.ordana.immersive_weathering;

import com.ordana.immersive_weathering.blocks.LeafPileBlock;
import com.ordana.immersive_weathering.client.particles.EmberParticle;
import com.ordana.immersive_weathering.client.particles.LeafParticle;
import com.ordana.immersive_weathering.client.particles.NormalGravityParticle;
import com.ordana.immersive_weathering.dynamicpack.ClientDynamicResourcesHandler;
import com.ordana.immersive_weathering.items.FlowerCrownItem;
import com.ordana.immersive_weathering.reg.ModBlocks;
import com.ordana.immersive_weathering.reg.ModEntities;
import com.ordana.immersive_weathering.reg.ModItems;
import com.ordana.immersive_weathering.reg.ModParticles;
import net.mehvahdjukaar.moonlight.api.client.renderer.FallingBlockRendererGeneric;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper.BlockColorEvent;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper.EntityRendererEvent;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper.ItemColorEvent;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper.ParticleEvent;
import net.mehvahdjukaar.moonlight.api.set.leaves.LeavesType;
import net.mehvahdjukaar.moonlight.api.util.math.colors.RGBColor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.GlowParticle.ScrapeProvider;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class ImmersiveWeatheringClient {
   public static void init() {
      ClientHelper.addClientSetup(ImmersiveWeatheringClient::setup);
      ClientDynamicResourcesHandler.INSTANCE.register();
      ClientHelper.registerOptionalTexturePack(ImmersiveWeathering.res("visual_waxed_iron_items"), false);
      ClientHelper.addEntityRenderersRegistration(ImmersiveWeatheringClient::registerEntityRenderers);
      ClientHelper.addBlockColorsRegistration(ImmersiveWeatheringClient::registerBlockColors);
      ClientHelper.addItemColorsRegistration(ImmersiveWeatheringClient::registerItemColors);
      ClientHelper.addParticleRegistration(ImmersiveWeatheringClient::registerParticles);
   }

   public static void setup() {
      ClientHelper.registerRenderType(ModBlocks.GRASSY_PERMAFROST.get(), RenderType.cutoutMipped());
      ClientHelper.registerRenderType(ModBlocks.GRASSY_SILT.get(), RenderType.cutoutMipped());
      ClientHelper.registerRenderType(ModBlocks.GRASSY_EARTHEN_CLAY.get(), RenderType.cutoutMipped());
      ClientHelper.registerRenderType(ModBlocks.GRASSY_SANDY_DIRT.get(), RenderType.cutoutMipped());
      ClientHelper.registerRenderType(ModBlocks.ROOTED_GRASS_BLOCK.get(), RenderType.cutoutMipped());
      ClientHelper.registerRenderType(ModBlocks.VITRIFIED_SAND.get(), RenderType.translucent());
      ClientHelper.registerRenderType(ModBlocks.EXPOSED_IRON_DOOR.get(), RenderType.cutout());
      ClientHelper.registerRenderType(ModBlocks.WEATHERED_IRON_DOOR.get(), RenderType.cutout());
      ClientHelper.registerRenderType(ModBlocks.RUSTED_IRON_DOOR.get(), RenderType.cutout());
      ClientHelper.registerRenderType(ModBlocks.EXPOSED_IRON_TRAPDOOR.get(), RenderType.cutout());
      ClientHelper.registerRenderType(ModBlocks.WEATHERED_IRON_TRAPDOOR.get(), RenderType.cutout());
      ClientHelper.registerRenderType(ModBlocks.RUSTED_IRON_TRAPDOOR.get(), RenderType.cutout());
      ClientHelper.registerRenderType(ModBlocks.EXPOSED_IRON_BARS.get(), RenderType.cutoutMipped());
      ClientHelper.registerRenderType(ModBlocks.WEATHERED_IRON_BARS.get(), RenderType.cutoutMipped());
      ClientHelper.registerRenderType(ModBlocks.RUSTED_IRON_BARS.get(), RenderType.cutoutMipped());
      ClientHelper.registerRenderType(ModBlocks.WAXED_IRON_DOOR.get(), RenderType.cutout());
      ClientHelper.registerRenderType(ModBlocks.WAXED_EXPOSED_IRON_DOOR.get(), RenderType.cutout());
      ClientHelper.registerRenderType(ModBlocks.WAXED_WEATHERED_IRON_DOOR.get(), RenderType.cutout());
      ClientHelper.registerRenderType(ModBlocks.WAXED_RUSTED_IRON_DOOR.get(), RenderType.cutout());
      ClientHelper.registerRenderType(ModBlocks.WAXED_IRON_TRAPDOOR.get(), RenderType.cutout());
      ClientHelper.registerRenderType(ModBlocks.WAXED_EXPOSED_IRON_TRAPDOOR.get(), RenderType.cutout());
      ClientHelper.registerRenderType(ModBlocks.WAXED_WEATHERED_IRON_TRAPDOOR.get(), RenderType.cutout());
      ClientHelper.registerRenderType(ModBlocks.WAXED_RUSTED_IRON_TRAPDOOR.get(), RenderType.cutout());
      ClientHelper.registerRenderType(ModBlocks.WAXED_IRON_BARS.get(), RenderType.cutoutMipped());
      ClientHelper.registerRenderType(ModBlocks.WAXED_EXPOSED_IRON_BARS.get(), RenderType.cutoutMipped());
      ClientHelper.registerRenderType(ModBlocks.WAXED_WEATHERED_IRON_BARS.get(), RenderType.cutoutMipped());
      ClientHelper.registerRenderType(ModBlocks.WAXED_RUSTED_IRON_BARS.get(), RenderType.cutoutMipped());
      ClientHelper.registerRenderType(ModBlocks.ICICLE.get(), RenderType.cutout());
      ClientHelper.registerRenderType(ModBlocks.FULGURITE.get(), RenderType.cutout());
      ModBlocks.LEAF_PILES.values().forEach(b -> ClientHelper.registerRenderType(b, RenderType.cutoutMipped()));
      ClientHelper.registerRenderType((Block)ModBlocks.AZALEA_FLOWER_PILE.get(), RenderType.cutoutMipped());
      ClientHelper.registerRenderType(ModBlocks.WEEDS.get(), RenderType.cutoutMipped());
      ClientHelper.registerRenderType((Block)ModBlocks.IVY.get(), RenderType.cutoutMipped());
      ClientHelper.registerRenderType(ModBlocks.MOSS.get(), RenderType.cutoutMipped());
      ClientHelper.registerRenderType(ModBlocks.DUNE_GRASS.get(), RenderType.cutoutMipped());
      ClientHelper.registerRenderType(ModBlocks.SOOT.get(), RenderType.cutoutMipped());
      ClientHelper.registerRenderType(ModBlocks.SOOT.get(), RenderType.translucent());
      ClientHelper.registerRenderType(ModBlocks.FROST.get(), RenderType.cutout());
      ClientHelper.registerRenderType(ModBlocks.FROST.get(), RenderType.translucent());
      ClientHelper.registerRenderType(ModBlocks.FROSTY_GLASS.get(), RenderType.cutout());
      ClientHelper.registerRenderType(ModBlocks.FROSTY_GLASS.get(), RenderType.translucent());
      ClientHelper.registerRenderType(ModBlocks.FROSTY_GLASS_PANE.get(), RenderType.cutout());
      ClientHelper.registerRenderType(ModBlocks.FROSTY_GLASS_PANE.get(), RenderType.translucent());
      ClientHelper.registerRenderType(ModBlocks.FROSTY_GRASS.get(), RenderType.cutoutMipped());
      ClientHelper.registerRenderType(ModBlocks.FROSTY_FERN.get(), RenderType.cutoutMipped());
      ClientHelper.registerRenderType(ModBlocks.THIN_ICE.get(), RenderType.translucent());
      ClientHelper.registerRenderType(ModBlocks.TINTED_GLASS_PANE.get(), RenderType.translucent());
      ClientHelper.registerRenderType(ModBlocks.HANGING_ROOTS_WALL.get(), RenderType.cutoutMipped());
      ItemProperties.register(
         ModItems.FLOWER_CROWN.get(), ImmersiveWeathering.res("supporter"), (stack, world, entity, s) -> FlowerCrownItem.getItemTextureIndex(stack)
      );
   }

   private static void registerEntityRenderers(EntityRendererEvent event) {
      event.register(ModEntities.FALLING_ICICLE.get(), FallingBlockRendererGeneric::new);
      event.register(ModEntities.FALLING_LAYER.get(), FallingBlockRendererGeneric::new);
      event.register(ModEntities.FALLING_PROPAGULE.get(), FallingBlockRendererGeneric::new);
   }

   private static void registerParticles(ParticleEvent event) {
      event.register(ModParticles.EMBERSPARK.get(), EmberParticle.EmberFactory::new);
      event.register(ModParticles.SCRAPE_RUST.get(), ImmersiveWeatheringClient.ScrapeRustFactory::new);
      event.register(ModParticles.MOSS.get(), NormalGravityParticle.Particle::new);
      event.register(ModParticles.GRAVITY_AZALEA_FLOWER.get(), NormalGravityParticle.Particle::new);
      event.register(ModParticles.AZALEA_FLOWER.get(), LeafParticle.SimpleLeafParticle::new);
      event.register(ModParticles.FLOWER_BEE.get(), LeafParticle.SimpleLeafParticle::new);
      event.register(ModParticles.FLOWER_JAR.get(), LeafParticle.SimpleLeafParticle::new);
      event.register(ModParticles.FLOWER_BOB.get(), LeafParticle.SimpleLeafParticle::new);
      event.register(ModParticles.FLOWER_ACE.get(), LeafParticle.SimpleLeafParticle::new);
      event.register(ModParticles.FLOWER_ARO.get(), LeafParticle.SimpleLeafParticle::new);
      event.register(ModParticles.FLOWER_BI.get(), LeafParticle.SimpleLeafParticle::new);
      event.register(ModParticles.FLOWER_ENBY.get(), LeafParticle.SimpleLeafParticle::new);
      event.register(ModParticles.FLOWER_GAY.get(), LeafParticle.SimpleLeafParticle::new);
      event.register(ModParticles.FLOWER_LESBIAN.get(), LeafParticle.SimpleLeafParticle::new);
      event.register(ModParticles.FLOWER_RAINBOW.get(), LeafParticle.SimpleLeafParticle::new);
      event.register(ModParticles.FLOWER_TRANS.get(), LeafParticle.SimpleLeafParticle::new);
      event.register(ModParticles.FLOWER_GENDERQUEER.get(), LeafParticle.SimpleLeafParticle::new);
      event.register(ModParticles.FLOWER_FLUID.get(), LeafParticle.SimpleLeafParticle::new);
      event.register(ModParticles.FLOWER_INTERSEX.get(), LeafParticle.SimpleLeafParticle::new);
      event.register(ModParticles.FLOWER_PAN.get(), LeafParticle.SimpleLeafParticle::new);
      event.register(ModParticles.FLOWER_FLAX.get(), LeafParticle.SimpleLeafParticle::new);
      event.register(ModParticles.FLOWER_NEKOMASTER.get(), LeafParticle.SimpleLeafParticle::new);
      event.register(ModParticles.FLOWER_AKASHII.get(), LeafParticle.SimpleLeafParticle::new);
   }

   private static void registerBlockColors(BlockColorEvent event) {
      ModBlocks.LEAF_PILES
         .forEach(
            (type, leafPile) -> event.register(
               (blockState, blockAndTintGetter, blockPos, i) -> getLeafTypeColor(event, type, blockState, blockAndTintGetter, blockPos, i),
               new Block[]{leafPile}
            )
         );
      event.register(
         (blockState, level, blockPos, i) -> i == 0 ? -1 : event.getColor(Blocks.GRASS_BLOCK.defaultBlockState(), level, blockPos, i),
         new Block[]{
            ModBlocks.GRASSY_PERMAFROST.get(),
            ModBlocks.GRASSY_SILT.get(),
            ModBlocks.GRASSY_EARTHEN_CLAY.get(),
            ModBlocks.GRASSY_SANDY_DIRT.get(),
            ModBlocks.ROOTED_GRASS_BLOCK.get(),
            ModBlocks.FROSTY_GRASS.get(),
            ModBlocks.FROSTY_FERN.get()
         }
      );
   }

   private static int getLeafTypeColor(BlockColorEvent event, LeavesType type, BlockState state, BlockAndTintGetter level, BlockPos pos, int i) {
      int original = event.getColor(type.leaves.defaultBlockState(), level, pos, i);
      float percentage = ((Integer)state.getValue(LeafPileBlock.AGE)).intValue() / 10.0F;
      int brown = 8213010;
      return new RGBColor(original).asLAB().mixWith(new RGBColor(brown).asLAB(), percentage).asRGB().toInt();
   }

   private static void registerItemColors(ItemColorEvent event) {
      event.register(
         (itemStack, i) -> event.getColor(Items.GRASS_BLOCK.getDefaultInstance(), i),
         new ItemLike[]{
            (ItemLike)ModBlocks.ROOTED_GRASS_BLOCK.get(),
            (ItemLike)ModBlocks.GRASSY_SILT.get(),
            (ItemLike)ModBlocks.GRASSY_PERMAFROST.get(),
            (ItemLike)ModBlocks.GRASSY_SANDY_DIRT.get(),
            (ItemLike)ModBlocks.GRASSY_EARTHEN_CLAY.get()
         }
      );
      ModItems.LEAF_PILES
         .forEach((type, leafPile) -> event.register((itemStack, i) -> event.getColor(type.leaves.asItem().getDefaultInstance(), i), new ItemLike[]{leafPile}));
   }

   private static class ScrapeRustFactory extends ScrapeProvider {
      public ScrapeRustFactory(SpriteSet spriteSet) {
         super(spriteSet);
      }

      public Particle createParticle(
         SimpleParticleType particleType,
         ClientLevel level,
         double p_172207_,
         double p_172208_,
         double p_172209_,
         double p_172210_,
         double p_172211_,
         double p_172212_
      ) {
         Particle p = super.createParticle(particleType, level, p_172207_, p_172208_, p_172209_, p_172210_, p_172211_, p_172212_);
         if (p != null) {
            if (level.random.nextBoolean()) {
               p.setColor(0.76862746F, 0.4627451F, 0.28627452F);
            } else {
               p.setColor(0.6901961F, 0.24705882F, 0.15686275F);
            }
         }

         return p;
      }
   }
}
