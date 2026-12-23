package fi.dy.masa.malilib.config;

import com.google.common.collect.ImmutableList;
import java.util.List;
import javax.annotation.Nullable;

public interface IConfigLockedList extends IConfigBase {
   ImmutableList<IConfigLockedListEntry> getDefaultEntries();

   List<IConfigLockedListEntry> getEntries();

   List<String> getConfigKeys();

   void setEntries(List<IConfigLockedListEntry> var1);

   @Nullable
   IConfigLockedListEntry getEmpty();

   @Nullable
   IConfigLockedListEntry getEntry(String var1);

   int getEntryIndex(IConfigLockedListEntry var1);

   void setModified();
}
