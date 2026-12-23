package bin.cnpcplus.melee;

import java.util.Map;

public interface BuffTable {
   Map<String, int[]> get();

   void put(String var1, int var2, int var3);

   void remove(String var1);

   void clear();
}
