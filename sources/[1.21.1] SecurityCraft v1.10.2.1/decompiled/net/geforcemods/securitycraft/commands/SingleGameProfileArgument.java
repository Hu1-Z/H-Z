package net.geforcemods.securitycraft.commands;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.commands.arguments.GameProfileArgument.Result;
import net.minecraft.commands.arguments.GameProfileArgument.SelectorResult;

public class SingleGameProfileArgument extends GameProfileArgument {
   public static SingleGameProfileArgument singleGameProfile() {
      return new SingleGameProfileArgument();
   }

   public static GameProfile getGameProfile(CommandContext<CommandSourceStack> ctx, String name) throws CommandSyntaxException {
      return (GameProfile)getGameProfiles(ctx, name).iterator().next();
   }

   public Result parse(StringReader reader) throws CommandSyntaxException {
      Result result = super.parse(reader);
      return result instanceof SelectorResult ? source -> {
         Collection<GameProfile> profiles = result.getNames(source);
         if (profiles.size() > 1) {
            throw EntityArgument.ERROR_NOT_SINGLE_PLAYER.create();
         } else {
            return profiles;
         }
      } : result;
   }
}
