package org.teacon.xkdeco.block;

import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import org.teacon.xkdeco.util.XKDPlatformBlock;
import snownee.kiwi.AbstractModule;
import snownee.kiwi.customization.block.BasicBlock;

public class XKDBlock extends BasicBlock implements XKDPlatformBlock {
   public static final TagKey<Block> AIR_DUCTS = AbstractModule.blockTag("xkdeco", "air_ducts");
   public static final TagKey<Block> ROOF_RIDGE = AbstractModule.blockTag("xkdeco", "roof_ridge");
   public static final TagKey<Block> NON_DIAGONAL_WALLS = AbstractModule.blockTag("diagonalwalls", "non_diagonal_walls");

   public XKDBlock(Properties properties) {
      super(properties);
   }
}
