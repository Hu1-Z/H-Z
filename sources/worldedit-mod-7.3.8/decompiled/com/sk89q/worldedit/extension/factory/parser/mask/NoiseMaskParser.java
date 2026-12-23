package com.sk89q.worldedit.extension.factory.parser.mask;

import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.extension.input.ParserContext;
import com.sk89q.worldedit.function.mask.Mask;
import com.sk89q.worldedit.function.mask.NoiseFilter;
import com.sk89q.worldedit.internal.registry.InputParser;
import com.sk89q.worldedit.math.noise.RandomNoise;
import java.util.stream.Stream;

public class NoiseMaskParser extends InputParser<Mask> {
   public NoiseMaskParser(WorldEdit worldEdit) {
      super(worldEdit);
   }

   @Override
   public Stream<String> getSuggestions(String input, ParserContext context) {
      if (input.isEmpty()) {
         return Stream.of("%");
      } else {
         return input.charAt(0) != '%' ? Stream.empty() : Stream.of("%10", "%25", "%50", "%75").filter(s -> s.startsWith(input));
      }
   }

   public Mask parseFromInput(String input, ParserContext context) {
      if (!input.startsWith("%")) {
         return null;
      }

      int i = Integer.parseInt(input.substring(1));
      return new NoiseFilter(new RandomNoise(), i / 100.0);
   }
}
