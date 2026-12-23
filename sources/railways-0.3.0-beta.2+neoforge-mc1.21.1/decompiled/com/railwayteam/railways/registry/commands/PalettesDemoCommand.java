package com.railwayteam.railways.registry.commands;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.railwayteam.railways.content.palettes.boiler.BoilerBlock;
import com.railwayteam.railways.registry.CRPalettes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

public class PalettesDemoCommand {
   public static ArgumentBuilder<CommandSourceStack, ?> register() {
      return ((LiteralArgumentBuilder)Commands.literal("palettes_demo").requires(cs -> cs.hasPermission(2)))
         .then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(ctx -> {
            BlockPos origin = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
            PalettesDemoCommand.PatternBuilder pattern = create();
            pattern.place(((CommandSourceStack)ctx.getSource()).getLevel(), origin, null);

            for (DyeColor dyeColor : DyeColor.values()) {
               origin = origin.offset(pattern.maxWidth + 2, 0, 0);
               pattern.place(((CommandSourceStack)ctx.getSource()).getLevel(), origin, dyeColor);
            }

            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal("Placed palettes blocks"), true);
            return 1;
         }));
   }

   private static PalettesDemoCommand.PatternBuilder create() {
      return new PalettesDemoCommand.PatternBuilder()
         .next(CRPalettes.Styles.SLASHED)
         .next(CRPalettes.Styles.SLASHED)
         .next(CRPalettes.Styles.FLAT_SLASHED)
         .next(CRPalettes.Styles.SMOKEBOX)
         .transform(RotatedPillarBlock.AXIS, Axis.Y)
         .nextRow()
         .next(CRPalettes.Styles.RIVETED)
         .next(CRPalettes.Styles.RIVETED)
         .next(CRPalettes.Styles.FLAT_RIVETED)
         .next(CRPalettes.Styles.SMOKEBOX)
         .transform(RotatedPillarBlock.AXIS, Axis.Z)
         .nextRow()
         .next(CRPalettes.Styles.PILLAR)
         .transform(RotatedPillarBlock.AXIS, Axis.Y)
         .next(CRPalettes.Styles.PILLAR)
         .transform(RotatedPillarBlock.AXIS, Axis.Z)
         .next(CRPalettes.Styles.PLATED)
         .next(CRPalettes.Styles.BRASS_WRAPPED_SLASHED)
         .nextRow()
         .next(CRPalettes.Styles.IRON_WRAPPED_SLASHED)
         .next(CRPalettes.Styles.COPPER_WRAPPED_SLASHED)
         .next(CRPalettes.Styles.COPPER_WRAPPED_SLASHED)
         .next(CRPalettes.Styles.BRASS_WRAPPED_SLASHED)
         .nextRow()
         .nextRow()
         .next(CRPalettes.Styles.BOILER)
         .transform(BoilerBlock.HORIZONTAL_AXIS, Axis.X)
         .next(CRPalettes.Styles.BRASS_WRAPPED_BOILER)
         .transform(BoilerBlock.HORIZONTAL_AXIS, Axis.X)
         .next(CRPalettes.Styles.COPPER_WRAPPED_BOILER)
         .transform(BoilerBlock.HORIZONTAL_AXIS, Axis.X)
         .next(CRPalettes.Styles.IRON_WRAPPED_BOILER)
         .transform(BoilerBlock.HORIZONTAL_AXIS, Axis.X)
         .nextRow()
         .nextRow()
         .next(CRPalettes.Styles.BOILER)
         .transform(BoilerBlock.HORIZONTAL_AXIS, Axis.Z)
         .transform(BoilerBlock.STYLE, BoilerBlock.Style.GULLET)
         .skip()
         .skip()
         .next(CRPalettes.Styles.BOILER)
         .transform(BoilerBlock.HORIZONTAL_AXIS, Axis.Z)
         .transform(BoilerBlock.STYLE, BoilerBlock.Style.SMOKEBOX);
   }

   private static class Entry {
      final CRPalettes.Styles style;
      final int xOffset;
      final int yOffset;
      final List<PalettesDemoCommand.Transform<?>> transforms = new ArrayList<>();

      private Entry(CRPalettes.Styles style, int xOffset, int yOffset) {
         this.style = style;
         this.xOffset = xOffset;
         this.yOffset = yOffset;
      }
   }

   private static class PatternBuilder {
      @Nullable
      private PalettesDemoCommand.Entry latest = null;
      final List<PalettesDemoCommand.Entry> entries = new ArrayList<>();
      int xOffset = 0;
      int yOffset = 0;
      int maxWidth = 0;

      PalettesDemoCommand.PatternBuilder next(CRPalettes.Styles style) {
         this.latest = new PalettesDemoCommand.Entry(style, this.xOffset, this.yOffset);
         this.xOffset++;
         this.maxWidth = Math.max(this.maxWidth, this.xOffset);
         this.entries.add(this.latest);
         return this;
      }

      PalettesDemoCommand.PatternBuilder skip() {
         this.xOffset++;
         this.maxWidth = Math.max(this.maxWidth, this.xOffset);
         return this;
      }

      PalettesDemoCommand.PatternBuilder nextRow() {
         this.xOffset = 0;
         this.yOffset++;
         return this;
      }

      <T extends Comparable<T>> PalettesDemoCommand.PatternBuilder transform(Property<T> property, T value) {
         if (this.latest != null) {
            this.latest.transforms.add(PalettesDemoCommand.Transform.of(property, value));
         }

         return this;
      }

      void place(Level level, BlockPos pos, DyeColor color) {
         for (PalettesDemoCommand.Entry entry : this.entries) {
            BlockState state = entry.style.get(color).getDefaultState();

            for (PalettesDemoCommand.Transform<?> transform : entry.transforms) {
               state = transform.apply(state);
            }

            level.setBlockAndUpdate(pos.offset(entry.xOffset, entry.yOffset, 0), state);
         }
      }
   }

   private record Transform<T extends Comparable<T>>(Property<T> property, T value) {
      public static <T extends Comparable<T>> PalettesDemoCommand.Transform<T> of(Property<T> property, T value) {
         return new PalettesDemoCommand.Transform<>(property, value);
      }

      public BlockState apply(BlockState state) {
         return (BlockState)state.setValue(this.property, this.value);
      }
   }
}
