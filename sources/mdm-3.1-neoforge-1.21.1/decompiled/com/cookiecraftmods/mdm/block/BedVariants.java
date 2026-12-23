package com.cookiecraftmods.mdm.block;

import com.cookiecraftmods.mdm.init.MdmModBlocks;
import net.minecraft.world.level.block.Block;

public final class BedVariants {
   private BedVariants() {
   }

   public static Block[] validBlocks(String id, Block original) {
      return switch (id) {
         case "bedroom_set_1grey_single_bed" -> new Block[]{
            original,
            (Block)MdmModBlocks.BEDROOM_SET_1GREY_SINGLE_BED_ORANGE.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1GREY_SINGLE_BED_MAGENTA.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1GREY_SINGLE_BED_LIGHT_BLUE.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1GREY_SINGLE_BED_YELLOW.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1GREY_SINGLE_BED_LIME.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1GREY_SINGLE_BED_PINK.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1GREY_SINGLE_BED_GRAY.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1GREY_SINGLE_BED_LIGHT_GRAY.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1GREY_SINGLE_BED_CYAN.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1GREY_SINGLE_BED_PURPLE.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1GREY_SINGLE_BED_BLUE.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1GREY_SINGLE_BED_BROWN.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1GREY_SINGLE_BED_GREEN.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1GREY_SINGLE_BED_RED.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1GREY_SINGLE_BED_BLACK.get()
         };
         case "bedroom_set_1wenge_single_bed" -> new Block[]{
            original,
            (Block)MdmModBlocks.BEDROOM_SET_1WENGE_SINGLE_BED_ORANGE.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WENGE_SINGLE_BED_MAGENTA.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WENGE_SINGLE_BED_LIGHT_BLUE.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WENGE_SINGLE_BED_YELLOW.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WENGE_SINGLE_BED_LIME.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WENGE_SINGLE_BED_PINK.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WENGE_SINGLE_BED_GRAY.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WENGE_SINGLE_BED_LIGHT_GRAY.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WENGE_SINGLE_BED_CYAN.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WENGE_SINGLE_BED_PURPLE.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WENGE_SINGLE_BED_BLUE.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WENGE_SINGLE_BED_BROWN.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WENGE_SINGLE_BED_GREEN.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WENGE_SINGLE_BED_RED.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WENGE_SINGLE_BED_BLACK.get()
         };
         case "bedroom_set_1white_singlebed" -> new Block[]{
            original,
            (Block)MdmModBlocks.BEDROOM_SET_1WHITE_SINGLEBED_ORANGE.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WHITE_SINGLEBED_MAGENTA.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WHITE_SINGLEBED_LIGHT_BLUE.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WHITE_SINGLEBED_YELLOW.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WHITE_SINGLEBED_LIME.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WHITE_SINGLEBED_PINK.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WHITE_SINGLEBED_GRAY.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WHITE_SINGLEBED_LIGHT_GRAY.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WHITE_SINGLEBED_CYAN.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WHITE_SINGLEBED_PURPLE.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WHITE_SINGLEBED_BLUE.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WHITE_SINGLEBED_BROWN.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WHITE_SINGLEBED_GREEN.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WHITE_SINGLEBED_RED.get(),
            (Block)MdmModBlocks.BEDROOM_SET_1WHITE_SINGLEBED_BLACK.get()
         };
         default -> new Block[]{original};
      };
   }
}
