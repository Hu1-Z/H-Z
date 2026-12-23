package com.railwayteam.railways.content.palettes.painting;

import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.mixin_interfaces.CopycatDuck;
import com.railwayteam.railways.registry.CRPalettes;
import com.railwayteam.railways.util.ItemUtils;
import com.simibubi.create.content.decoration.copycat.CopycatBlock;
import com.simibubi.create.content.decoration.copycat.CopycatBlockEntity;
import net.createmod.catnip.data.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.jetbrains.annotations.Nullable;

public abstract class RepaintingTarget {
   protected final Level level;
   protected final BlockPos pos;
   protected final BlockState state;

   protected RepaintingTarget(Level level, BlockPos pos, BlockState state) {
      this.level = level;
      this.pos = pos;
      this.state = state;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public abstract PalettesColor getColor();

   public abstract boolean repaint(PalettesColor var1);

   @Nullable
   public static RepaintingTarget get(Level level, BlockPos pos, BlockState state) {
      Pair<CRPalettes.Styles, PalettesColor> style = CRPalettes.getStyleForBlock(state.getBlock());
      if (style != null) {
         return new RepaintingTarget.Simple(level, pos, state, style);
      }

      if (state.getBlock() instanceof CopycatBlock && level.getBlockEntity(pos) instanceof CopycatBlockEntity cbe) {
         BlockState material = cbe.getMaterial();
         Pair<CRPalettes.Styles, PalettesColor> materialStyle = CRPalettes.getStyleForBlock(material.getBlock());
         if (materialStyle != null) {
            return new RepaintingTarget.Copycat(level, pos, state, material, materialStyle, cbe);
         }
      }

      return null;
   }

   private static class Copycat extends RepaintingTarget {
      protected final BlockState material;
      protected final Pair<CRPalettes.Styles, PalettesColor> materialStyle;
      protected final CopycatBlockEntity copycat;

      public Copycat(
         Level level, BlockPos pos, BlockState state, BlockState material, Pair<CRPalettes.Styles, PalettesColor> materialStyle, CopycatBlockEntity copycat
      ) {
         super(level, pos, state);
         this.material = material;
         this.materialStyle = materialStyle;
         this.copycat = copycat;
      }

      @Override
      public PalettesColor getColor() {
         return (PalettesColor)this.materialStyle.getSecond();
      }

      @Override
      public boolean repaint(PalettesColor color) {
         if (this.level.isClientSide) {
            return false;
         }

         BlockState newMaterial = CRPalettes.getPaintedState(this.material, color);
         if (newMaterial == null) {
            return false;
         }

         ((CopycatDuck)this.copycat).railways$setMaterialSimple(newMaterial);
         ItemStack consumedItem = this.copycat.getConsumedItem();
         ItemStack newItem = new ItemStack(newMaterial.getBlock().asItem());
         ItemUtils.copyStackData(consumedItem, newItem);
         this.copycat.setConsumedItem(newItem);
         return true;
      }
   }

   protected static class Simple extends RepaintingTarget {
      protected final Pair<CRPalettes.Styles, PalettesColor> style;

      protected Simple(Level level, BlockPos pos, BlockState state, Pair<CRPalettes.Styles, PalettesColor> style) {
         super(level, pos, state);
         this.style = style;
      }

      @Override
      public PalettesColor getColor() {
         return (PalettesColor)this.style.getSecond();
      }

      @Override
      public boolean repaint(PalettesColor color) {
         if (this.level.isClientSide) {
            return false;
         }

         BlockPos pos = this.pos;
         BlockState newState = CRPalettes.getPaintedState(this.state, color);
         if (newState == null) {
            return false;
         }

         if (newState.hasProperty(DoorBlock.HALF)) {
            boolean lower = newState.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER;
            BlockPos otherPos = lower ? pos.above() : pos.below();
            BlockState otherNewState = CRPalettes.getPaintedState(this.level.getBlockState(otherPos), color);
            if (otherNewState == null) {
               return false;
            }

            if (lower) {
               BlockPos tmp = pos;
               pos = otherPos;
               otherPos = tmp;
               BlockState tmpState = newState;
               newState = otherNewState;
               otherNewState = tmpState;
            }

            this.level.setBlock(pos, this.level.isWaterAt(pos) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(), 27);
            if (!this.level.setBlock(otherPos, otherNewState, 3)) {
               return false;
            }
         }

         return this.level.setBlock(pos, newState, 3);
      }
   }
}
