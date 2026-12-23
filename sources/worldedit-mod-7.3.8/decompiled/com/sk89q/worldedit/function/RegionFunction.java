package com.sk89q.worldedit.function;

import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.math.BlockVector3;

public interface RegionFunction {
   boolean apply(BlockVector3 position) throws WorldEditException;
}
