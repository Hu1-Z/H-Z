package fi.dy.masa.malilib.config;

import com.google.common.collect.ImmutableList;
import java.util.List;

public interface IConfigStringList extends IConfigBase {
   List<String> getStrings();

   ImmutableList<String> getDefaultStrings();

   void setStrings(List<String> var1);

   void setModified();
}
