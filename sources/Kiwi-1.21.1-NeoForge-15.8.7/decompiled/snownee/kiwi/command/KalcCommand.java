package snownee.kiwi.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

public class KalcCommand {
   public static <T> LiteralArgumentBuilder<T> create(ClientCommandContext<T> context) {
      return (LiteralArgumentBuilder<T>)((LiteralArgumentBuilder)context.literal("kalc")
            .executes(ctx -> KiwiCommand.evalHelp(ctx.getSource(), context::sendFailure)))
         .then(
            context.argument("expression", StringArgumentType.greedyString())
               .executes(
                  ctx -> KiwiCommand.eval(StringArgumentType.getString(ctx, "expression"), true, ctx.getSource(), context::sendSuccess, context::sendFailure)
               )
         );
   }
}
