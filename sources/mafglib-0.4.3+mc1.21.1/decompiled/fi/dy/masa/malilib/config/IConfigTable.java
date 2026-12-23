package fi.dy.masa.malilib.config;

import com.google.common.collect.ImmutableList;
import fi.dy.masa.malilib.config.options.table.Label;
import fi.dy.masa.malilib.config.options.table.TableRow;
import fi.dy.masa.malilib.config.options.table.type.EntryTypes;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public interface IConfigTable extends IConfigBase {
   List<TableRow> getTable();

   List<List<Object>> getRawTable();

   ImmutableList<TableRow> getDefaultTable();

   ImmutableList<List<Object>> getDefaultRawTable();

   void setTable(List<TableRow> var1);

   void setModified();

   @Nullable
   String getDisplayString();

   List<EntryTypes> getTypes();

   List<Label> getLabels();

   boolean allowNewEntry();

   boolean showEntryNumbers();
}
