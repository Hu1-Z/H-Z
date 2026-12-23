package fi.dy.masa.malilib.config;

import com.google.common.collect.ImmutableList;
import javax.annotation.Nullable;

public interface IConfigLockedListType {
   ImmutableList<IConfigLockedListEntry> getDefaultEntries();

   @Nullable
   IConfigLockedListEntry fromString(String var1);
}
