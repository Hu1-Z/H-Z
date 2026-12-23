package fi.dy.masa.malilib.registry;

import fi.dy.masa.malilib.gui.config.registry.ConfigScreenRegistry;
import fi.dy.masa.malilib.interoperation.BlockPlacementPositionHandler;

public class Registry {
   public static final BlockPlacementPositionHandler BLOCK_PLACEMENT_POSITION_HANDLER = new BlockPlacementPositionHandler();
   public static final ConfigScreenRegistry CONFIG_SCREEN = new ConfigScreenRegistry();
}
