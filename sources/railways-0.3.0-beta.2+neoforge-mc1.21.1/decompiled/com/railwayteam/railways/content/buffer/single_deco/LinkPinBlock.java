package com.railwayteam.railways.content.buffer.single_deco;

import com.mojang.serialization.MapCodec;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.buffer.BlockStateBlockItemGroup;
import com.railwayteam.railways.registry.CRBlocks;
import com.railwayteam.railways.registry.CRShapes;
import java.util.Locale;
import javax.annotation.ParametersAreNonnullByDefault;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class LinkPinBlock extends AbstractDyeableSingleBufferBlock implements BlockStateBlockItemGroup.GroupedBlock {
   public static final MapCodec<LinkPinBlock> CODEC = simpleCodec(LinkPinBlock::new);
   public static final EnumProperty<LinkPinBlock.Style> STYLE = EnumProperty.create("style", LinkPinBlock.Style.class);

   public LinkPinBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(STYLE, LinkPinBlock.Style.LINK));
   }

   protected MapCodec<? extends LinkPinBlock> codec() {
      return CODEC;
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder.add(new Property[]{STYLE}));
   }

   @Override
   protected BlockState cycleStyle(BlockState originalState, Direction targetedFace) {
      return (BlockState)originalState.cycle(STYLE);
   }

   @Override
   protected VoxelShaper getShaper(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return switch ((LinkPinBlock.Style)state.getValue(STYLE)) {
         case LINK, LINKLESS -> CRShapes.LINK_PIN;
         case KNUCKLE, KNUCKLE_SPLIT -> CRShapes.KNUCKLE;
         case SCREWLINK -> CRShapes.SCREWLINK;
      };
   }

   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      return CRBlocks.LINK_AND_PIN_GROUP.get((LinkPinBlock.Style)state.getValue(STYLE)).asStack();
   }

   public enum Style implements StringRepresentable, BlockStateBlockItemGroup.IStyle<Void> {
      LINK("link_and_pin", "Link 'n Pin"),
      LINKLESS("link_and_pin_linkless", "Linkless Link 'n Pin"),
      KNUCKLE("knuckle_coupler", "Knuckle Coupler"),
      KNUCKLE_SPLIT("split_knuckle_coupler", "Split Knuckle Coupler"),
      SCREWLINK("screwlink_coupler", "Screwlink Coupler");

      private final String model;
      private final String langName;

      Style(String model, String langName) {
         this.model = model;
         this.langName = langName;
      }

      public ResourceLocation getModel() {
         return Railways.asResource("block/buffer/single_deco/" + this.model);
      }

      public ResourceLocation getModel(Void context) {
         return this.getModel();
      }

      public String getBlockId(Void context) {
         return this.model;
      }

      public String getLangName(Void context) {
         return this.langName;
      }

      public String getSerializedName() {
         return this.name().toLowerCase(Locale.ROOT);
      }
   }
}
