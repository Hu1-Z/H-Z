package com.railwayteam.railways.registry.commands;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.content.palettes.painting.RepaintingTarget;
import com.railwayteam.railways.multiloader.PlatformAbstractionHelper;
import java.util.function.Predicate;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.Nullable;

public class FillPaintCommand {
   private static final Dynamic2CommandExceptionType ERROR_AREA_TOO_LARGE = new Dynamic2CommandExceptionType(
      (max, specified) -> Component.translatable("commands.fill.toobig", new Object[]{max, specified})
   );
   private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.fill.failed"));

   public static ArgumentBuilder<CommandSourceStack, ?> register(CommandBuildContext context) {
      return ((LiteralArgumentBuilder)Commands.literal("fill_paint").requires(cs -> cs.hasPermission(2)))
         .then(
            Commands.argument("from", BlockPosArgument.blockPos())
               .then(
                  Commands.argument("to", BlockPosArgument.blockPos())
                     .then(
                        ((RequiredArgumentBuilder)((RequiredArgumentBuilder)Commands.argument(
                                    "color", PlatformAbstractionHelper.enumArgument(PalettesColor.class)
                                 )
                                 .executes(
                                    ctx -> fillColor(
                                       (CommandSourceStack)ctx.getSource(),
                                       BoundingBox.fromCorners(BlockPosArgument.getLoadedBlockPos(ctx, "from"), BlockPosArgument.getLoadedBlockPos(ctx, "to")),
                                       (PalettesColor)ctx.getArgument("color", PalettesColor.class),
                                       null,
                                       null
                                    )
                                 ))
                              .then(
                                 Commands.literal("replace")
                                    .then(
                                       ((RequiredArgumentBuilder)Commands.argument("color_filter", PlatformAbstractionHelper.enumArgument(PalettesColor.class))
                                             .executes(
                                                ctx -> fillColor(
                                                   (CommandSourceStack)ctx.getSource(),
                                                   BoundingBox.fromCorners(
                                                      BlockPosArgument.getLoadedBlockPos(ctx, "from"), BlockPosArgument.getLoadedBlockPos(ctx, "to")
                                                   ),
                                                   (PalettesColor)ctx.getArgument("color", PalettesColor.class),
                                                   null,
                                                   (PalettesColor)ctx.getArgument("color_filter", PalettesColor.class)
                                                )
                                             ))
                                          .then(
                                             Commands.literal("where")
                                                .then(
                                                   Commands.argument("block_filter", BlockPredicateArgument.blockPredicate(context))
                                                      .executes(
                                                         ctx -> fillColor(
                                                            (CommandSourceStack)ctx.getSource(),
                                                            BoundingBox.fromCorners(
                                                               BlockPosArgument.getLoadedBlockPos(ctx, "from"), BlockPosArgument.getLoadedBlockPos(ctx, "to")
                                                            ),
                                                            (PalettesColor)ctx.getArgument("color", PalettesColor.class),
                                                            BlockPredicateArgument.getBlockPredicate(ctx, "block_filter"),
                                                            (PalettesColor)ctx.getArgument("color_filter", PalettesColor.class)
                                                         )
                                                      )
                                                )
                                          )
                                    )
                              ))
                           .then(
                              Commands.literal("where")
                                 .then(
                                    Commands.argument("block_filter", BlockPredicateArgument.blockPredicate(context))
                                       .executes(
                                          ctx -> fillColor(
                                             (CommandSourceStack)ctx.getSource(),
                                             BoundingBox.fromCorners(
                                                BlockPosArgument.getLoadedBlockPos(ctx, "from"), BlockPosArgument.getLoadedBlockPos(ctx, "to")
                                             ),
                                             (PalettesColor)ctx.getArgument("color", PalettesColor.class),
                                             BlockPredicateArgument.getBlockPredicate(ctx, "block_filter"),
                                             null
                                          )
                                       )
                                 )
                           )
                     )
               )
         );
   }

   private static int fillColor(
      CommandSourceStack source,
      BoundingBox area,
      PalettesColor newColor,
      @Nullable Predicate<BlockInWorld> targetPredicate,
      @Nullable PalettesColor colorToReplace
   ) throws CommandSyntaxException {
      int targetedVolume = area.getXSpan() * area.getYSpan() * area.getZSpan();
      int max = source.getLevel().getGameRules().getInt(GameRules.RULE_COMMAND_MODIFICATION_BLOCK_LIMIT);
      if (targetedVolume > max) {
         throw ERROR_AREA_TOO_LARGE.create(max, targetedVolume);
      }

      ServerLevel level = source.getLevel();
      int count = 0;

      for (BlockPos pos : BlockPos.betweenClosed(area.minX(), area.minY(), area.minZ(), area.maxX(), area.maxY(), area.maxZ())) {
         BlockInWorld blockInWorld = new BlockInWorld(level, pos, true);
         if (targetPredicate == null || targetPredicate.test(blockInWorld)) {
            RepaintingTarget target = RepaintingTarget.get(level, pos, blockInWorld.getState());
            if (target != null && (colorToReplace == null || colorToReplace == target.getColor()) && target.repaint(newColor)) {
               count++;
            }
         }
      }

      if (count == 0) {
         throw ERROR_FAILED.create();
      }

      int finalCount = count;
      source.sendSuccess(() -> Component.translatable("commands.fill.success", new Object[]{finalCount}), true);
      return count;
   }
}
