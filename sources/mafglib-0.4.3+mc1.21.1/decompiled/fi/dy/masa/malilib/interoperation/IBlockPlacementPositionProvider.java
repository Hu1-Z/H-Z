package fi.dy.masa.malilib.interoperation;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import org.apache.http.annotation.Experimental;

@Experimental
public interface IBlockPlacementPositionProvider {
   @Nullable
   BlockPos getPlacementPosition();
}
