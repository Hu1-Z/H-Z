package noppes.npcs.client;

import java.util.List;
import net.minecraft.network.syncher.SynchedEntityData.DataItem;

public interface ISynchedEntityData {
   List<DataItem<?>> getAll();
}
