package com.sk89q.worldedit.extension.factory.parser.mask;

import com.google.common.base.Splitter;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.extension.input.InputParseException;
import com.sk89q.worldedit.extension.input.ParserContext;
import com.sk89q.worldedit.function.mask.BlockStateMask;
import com.sk89q.worldedit.function.mask.Mask;
import com.sk89q.worldedit.internal.registry.InputParser;
import com.sk89q.worldedit.util.formatting.text.TextComponent;
import com.sk89q.worldedit.util.formatting.text.TranslatableComponent;
import java.util.stream.Stream;

public class BlockStateMaskParser extends InputParser<Mask> {
   public BlockStateMaskParser(WorldEdit worldEdit) {
      super(worldEdit);
   }

   @Override
   public Stream<String> getSuggestions(String input, ParserContext context) {
      return input.isEmpty() ? Stream.of("^[", "^=[") : Stream.of("^[", "^=[").filter(s -> s.startsWith(input));
   }

   public Mask parseFromInput(String input, ParserContext context) throws InputParseException {
      if ((input.startsWith("^[") || input.startsWith("^=[")) && input.endsWith("]")) {
         boolean strict = input.charAt(1) == '=';
         String states = input.substring(2 + (strict ? 1 : 0), input.length() - 1);

         try {
            return new BlockStateMask(
               context.requireExtent(), Splitter.on(',').omitEmptyStrings().trimResults().withKeyValueSeparator('=').split(states), strict
            );
         } catch (Exception e) {
            throw new InputParseException(TranslatableComponent.of("worldedit.error.parser.bad-state-format", TextComponent.of(states)), e);
         }
      } else {
         return null;
      }
   }
}
