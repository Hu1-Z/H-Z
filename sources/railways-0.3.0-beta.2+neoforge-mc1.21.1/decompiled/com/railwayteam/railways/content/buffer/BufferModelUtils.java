package com.railwayteam.railways.content.buffer;

import com.railwayteam.railways.Railways;
import java.util.EnumMap;
import java.util.List;
import java.util.function.UnaryOperator;
import net.createmod.catnip.render.StitchedSprite;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public class BufferModelUtils {
   public static final StitchedSprite SPRUCE_PLANKS_TEMPLATE = new StitchedSprite(ResourceLocation.withDefaultNamespace("block/spruce_planks"));
   public static final StitchedSprite BIG_BUFFER_TEMPLATE = new StitchedSprite(Railways.asResource("block/buffer/big_buffer"));
   public static final StitchedSprite SMALL_BUFFER_TEMPLATE = new StitchedSprite(Railways.asResource("block/buffer/small_buffer"));
   public static final StitchedSprite SMALL_BUFFER_MONORAIL_TEMPLATE = new StitchedSprite(Railways.asResource("block/buffer/small_buffer_monorail"));
   public static final EnumMap<DyeColor, StitchedSprite> BIG_BUFFER_COLORS = new EnumMap<>(DyeColor.class);
   public static final EnumMap<DyeColor, StitchedSprite> SMALL_BUFFER_COLORS = new EnumMap<>(DyeColor.class);

   public static UnaryOperator<TextureAtlasSprite> getSwapper(@Nullable BlockState planksState) {
      if (planksState == null) {
         return sprite -> null;
      }

      Block planksBlock = planksState.getBlock();
      ResourceLocation id = BuiltInRegistries.BLOCK.getKey(planksBlock);
      String path = id.getPath();
      return path.endsWith("_planks") ? sprite -> sprite == SPRUCE_PLANKS_TEMPLATE.get() ? getSpriteOnSide(planksState, Direction.UP) : null : sprite -> null;
   }

   @SafeVarargs
   public static UnaryOperator<TextureAtlasSprite> combineSwappers(@Nullable UnaryOperator<TextureAtlasSprite>... swappers) {
      return sprite -> {
         for (UnaryOperator<TextureAtlasSprite> swapper : swappers) {
            if (swapper != null) {
               TextureAtlasSprite newSprite = swapper.apply(sprite);
               if (newSprite != null) {
                  return newSprite;
               }
            }
         }

         return null;
      };
   }

   public static UnaryOperator<TextureAtlasSprite> getSwapper(@Nullable DyeColor color) {
      return color == null ? sprite -> null : sprite -> {
         if (sprite == SMALL_BUFFER_TEMPLATE.get() || sprite == SMALL_BUFFER_MONORAIL_TEMPLATE.get()) {
            return SMALL_BUFFER_COLORS.get(color).get();
         } else {
            return sprite == BIG_BUFFER_TEMPLATE.get() ? BIG_BUFFER_COLORS.get(color).get() : null;
         }
      };
   }

   private static TextureAtlasSprite getSpriteOnSide(BlockState state, Direction side) {
      BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
      if (model == null) {
         return null;
      }

      RandomSource random = RandomSource.create();
      random.setSeed(42L);
      List<BakedQuad> quads = model.getQuads(state, side, random);
      if (!quads.isEmpty()) {
         return quads.get(0).getSprite();
      }

      random.setSeed(42L);
      quads = model.getQuads(state, null, random);
      if (!quads.isEmpty()) {
         for (BakedQuad quad : quads) {
            if (quad.getDirection() == side) {
               return quad.getSprite();
            }
         }
      }

      return model.getParticleIcon();
   }

   public static void register() {
   }

   static {
      for (DyeColor color : DyeColor.values()) {
         BIG_BUFFER_COLORS.put(color, new StitchedSprite(Railways.asResource("block/buffer/big_buffer/big_buffer_" + color.getName())));
         SMALL_BUFFER_COLORS.put(color, new StitchedSprite(Railways.asResource("block/buffer/small_buffer/small_buffer_" + color.getName())));
      }
   }
}
