package net.mehvahdjukaar.supplementaries.common.commands;

import com.mojang.brigadier.builder.ArgumentBuilder;
import net.mehvahdjukaar.supplementaries.common.commands.platform.RecordSongCommandImpl;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;

public class RecordSongCommand {
   public static ArgumentBuilder<CommandSourceStack, ?> register(CommandBuildContext var0) {
      return RecordSongCommandImpl.register(var0);
   }
}
