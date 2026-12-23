package fi.dy.masa.malilib.util.restrictions;

import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.util.StringUtils;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

public class BlockRestriction extends UsageRestriction<Block> {
   @Override
   protected void setValuesForList(Set<Block> set, List<String> names) {
      for (String name : names) {
         ResourceLocation rl = null;

         try {
            rl = ResourceLocation.tryParse(name);
         } catch (Exception var7) {
         }

         Block block = rl != null ? (Block)BuiltInRegistries.BLOCK.get(rl) : null;
         if (block != null) {
            set.add(block);
         } else {
            MaLiLib.LOGGER.warn(StringUtils.translate("malilib.error.invalid_block_blacklist_entry", name));
         }
      }
   }
}
