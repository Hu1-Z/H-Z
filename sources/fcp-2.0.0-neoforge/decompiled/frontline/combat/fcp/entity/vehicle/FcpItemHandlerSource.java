package frontline.combat.fcp.entity.vehicle;

import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

public interface FcpItemHandlerSource {
   @Nullable
   IItemHandler fcp$itemHandler();
}
