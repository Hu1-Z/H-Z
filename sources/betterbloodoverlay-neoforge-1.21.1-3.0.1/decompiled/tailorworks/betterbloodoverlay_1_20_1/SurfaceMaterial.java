package tailorworks.betterbloodoverlay_1_20_1;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

public enum SurfaceMaterial {
   WOOD,
   STONE,
   METAL,
   GLASS,
   DIRT,
   ORGANIC,
   SNOW,
   DEFAULT;

   public static SurfaceMaterial of(BlockState state) {
      SoundType s = state.getSoundType();
      if (s == SoundType.SNOW || s == SoundType.POWDER_SNOW) {
         return SNOW;
      } else if (s == SoundType.WOOD
         || s == SoundType.NETHER_WOOD
         || s == SoundType.CHERRY_WOOD
         || s == SoundType.BAMBOO
         || s == SoundType.BAMBOO_WOOD
         || s == SoundType.LADDER
         || s == SoundType.SCAFFOLDING) {
         return WOOD;
      } else if (s == SoundType.METAL
         || s == SoundType.COPPER
         || s == SoundType.CHAIN
         || s == SoundType.NETHERITE_BLOCK
         || s == SoundType.ANVIL
         || s == SoundType.LANTERN) {
         return METAL;
      } else if (s == SoundType.GLASS || s == SoundType.AMETHYST) {
         return GLASS;
      } else if (s == SoundType.GRAVEL
         || s == SoundType.SAND
         || s == SoundType.MUD
         || s == SoundType.SOUL_SAND
         || s == SoundType.SOUL_SOIL
         || s == SoundType.ROOTED_DIRT
         || s == SoundType.NYLIUM) {
         return DIRT;
      } else if (s == SoundType.GRASS
         || s == SoundType.WET_GRASS
         || s == SoundType.WOOL
         || s == SoundType.CROP
         || s == SoundType.MOSS
         || s == SoundType.HONEY_BLOCK
         || s == SoundType.SLIME_BLOCK
         || s == SoundType.SWEET_BERRY_BUSH
         || s == SoundType.VINE
         || s == SoundType.NETHER_SPROUTS) {
         return ORGANIC;
      } else {
         return s != SoundType.STONE
               && s != SoundType.DEEPSLATE
               && s != SoundType.CALCITE
               && s != SoundType.TUFF
               && s != SoundType.BASALT
               && s != SoundType.NETHERRACK
               && s != SoundType.NETHER_BRICKS
               && s != SoundType.DRIPSTONE_BLOCK
            ? DEFAULT
            : STONE;
      }
   }

   public float absorbency() {
      return switch (this) {
         case WOOD -> 0.5F;
         case STONE -> 0.15F;
         case METAL -> 0.05F;
         case GLASS -> 0.05F;
         case DIRT -> 0.7F;
         case ORGANIC -> 0.85F;
         case SNOW -> 0.9F;
         case DEFAULT -> 0.3F;
      };
   }

   public boolean porous() {
      return this.absorbency() > 0.45F;
   }

   public float[] holeTint() {
      return switch (this) {
         case WOOD -> new float[]{0.34F, 0.24F, 0.15F};
         case STONE, DEFAULT -> new float[]{0.72F, 0.72F, 0.74F};
         case METAL -> new float[]{0.6F, 0.63F, 0.7F};
         case GLASS -> new float[]{0.82F, 0.88F, 0.94F};
         case DIRT -> new float[]{0.32F, 0.25F, 0.18F};
         case ORGANIC -> new float[]{0.3F, 0.27F, 0.2F};
         case SNOW -> new float[]{0.74F, 0.78F, 0.86F};
      };
   }
}
