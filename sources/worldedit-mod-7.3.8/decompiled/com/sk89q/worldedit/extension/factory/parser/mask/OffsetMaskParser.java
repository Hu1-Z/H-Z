package com.sk89q.worldedit.extension.factory.parser.mask;

import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.extension.input.InputParseException;
import com.sk89q.worldedit.extension.input.ParserContext;
import com.sk89q.worldedit.function.mask.ExistingBlockMask;
import com.sk89q.worldedit.function.mask.Mask;
import com.sk89q.worldedit.function.mask.OffsetsMask;
import com.sk89q.worldedit.internal.registry.InputParser;
import com.sk89q.worldedit.math.BlockVector3;
import java.util.stream.Stream;

public class OffsetMaskParser extends InputParser<Mask> {
   public OffsetMaskParser(WorldEdit worldEdit) {
      super(worldEdit);
   }

   @Override
   public Stream<String> getSuggestions(String input, ParserContext context) {
      if (input.isEmpty()) {
         return Stream.of(">", "<");
      }

      char firstChar = input.charAt(0);
      return firstChar != '>' && firstChar != '<'
         ? Stream.empty()
         : this.worldEdit.getMaskFactory().getSuggestions(input.substring(1), context).stream().map(s -> firstChar + s);
   }

   public Mask parseFromInput(String input, ParserContext context) throws InputParseException {
      char firstChar = input.charAt(0);
      if (firstChar != '>' && firstChar != '<') {
         return null;
      }

      Mask submask;
      if (input.length() > 1) {
         submask = this.worldEdit.getMaskFactory().parseFromInput(input.substring(1), context);
      } else {
         submask = new ExistingBlockMask(context.requireExtent());
      }

      return OffsetsMask.single(submask, BlockVector3.at(0, firstChar == '>' ? -1 : 1, 0));
   }
}
