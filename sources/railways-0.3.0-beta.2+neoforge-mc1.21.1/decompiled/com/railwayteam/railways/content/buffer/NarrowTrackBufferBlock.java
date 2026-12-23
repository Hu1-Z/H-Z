package com.railwayteam.railways.content.buffer;

import com.mojang.serialization.MapCodec;
import com.railwayteam.railways.Railways;
import java.util.Locale;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class NarrowTrackBufferBlock extends WoodVariantTrackBufferBlock {
   public static final MapCodec<NarrowTrackBufferBlock> CODEC = simpleCodec(NarrowTrackBufferBlock::new);
   public static final EnumProperty<NarrowTrackBufferBlock.Style> STYLE = EnumProperty.create("style", NarrowTrackBufferBlock.Style.class);

   protected MapCodec<? extends NarrowTrackBufferBlock> codec() {
      return CODEC;
   }

   public NarrowTrackBufferBlock(Properties pProperties) {
      super(pProperties);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(STYLE, NarrowTrackBufferBlock.Style.STANDARD));
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder.add(new Property[]{STYLE}));
   }

   @Override
   protected BlockState getCycledStyle(BlockState originalState, Direction targetedFace) {
      return (BlockState)originalState.cycle(STYLE);
   }

   public enum Style implements StringRepresentable {
      STANDARD("narrow_buffer_stop"),
      MONO("narrow_mono_buffer_stop");

      private final String model;

      Style(String model) {
         this.model = model;
      }

      public ResourceLocation getModel() {
         return Railways.asResource("block/buffer/" + this.model);
      }

      public String getSerializedName() {
         return this.name().toLowerCase(Locale.ROOT);
      }
   }
}
