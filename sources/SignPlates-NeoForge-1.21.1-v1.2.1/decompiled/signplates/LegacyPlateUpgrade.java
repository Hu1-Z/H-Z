package signplates;

import java.util.HashMap;
import java.util.HashSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

public final class LegacyPlateUpgrade {
   private static final String CANONICAL = "sign_plates:sign_plate";
   private static final String PREVIOUS = "sign_plates:plate_empty";
   private static final String COMPONENT = "sign_plates:appearance";

   private LegacyPlateUpgrade() {
   }

   private static PlateAppearance old(String id, CompoundTag properties) {
      if (!id.startsWith("sign_plates:")) {
         return null;
      }

      String path = id.substring(12);
      String symbol;
      int frame;
      int bg;
      if (path.startsWith("spruce_plate_")) {
         symbol = path.substring(13);
         frame = 0;
         bg = 2;
      } else if (path.startsWith("clear_plate_")) {
         symbol = path.substring(12);
         frame = 0;
         bg = 0;
      } else {
         if (!path.startsWith("plate_")) {
            return null;
         }

         symbol = path.substring(6);
         frame = 1;
         bg = 1;
      }

      if (!PlateCatalog.SYMBOLS.contains(symbol)) {
         return null;
      }

      PlateTint tint = PlateTint.NONE;

      for (PlateTint t : PlateTint.values()) {
         if (t.getSerializedName().equals(properties.getString("tint"))) {
            tint = t;
            break;
         }
      }

      return new PlateAppearance(PlateCatalog.SYMBOLS.indexOf(symbol), frame, bg, tint, "true".equals(properties.getString("glow")));
   }

   public static void item(CompoundTag item) {
      String id = item.getString("id");
      CompoundTag components = item.getCompound("components");
      if (!id.equals("sign_plates:sign_plate")) {
         CompoundTag properties = components.getCompound("minecraft:block_state");
         PlateAppearance appearance = old(id, properties);
         if (appearance != null) {
            if (components.contains("sign_plates:appearance")) {
               item.putString("id", "sign_plates:sign_plate");
            } else {
               item.putString("id", "sign_plates:sign_plate");
               components = components.copy();
               components.remove("minecraft:block_state");
               components.put("sign_plates:appearance", appearance.save());
               item.put("components", components);
            }
         }
      }
   }

   public static void chunk(CompoundTag chunk) {
      int chunkX = chunk.getInt("xPos");
      int chunkZ = chunk.getInt("zPos");
      ListTag entities = chunk.getList("block_entities", 10);
      HashSet<String> occupied = new HashSet<>();

      for (int i = 0; i < entities.size(); i++) {
         CompoundTag n = entities.getCompound(i);
         occupied.add(n.getInt("x") + "," + n.getInt("y") + "," + n.getInt("z"));
      }

      boolean changed = false;
      ListTag sections = chunk.getList("sections", 10);

      for (int section = 0; section < sections.size(); section++) {
         CompoundTag part = sections.getCompound(section);
         CompoundTag states = part.getCompound("block_states");
         ListTag palette = states.getList("palette", 10);
         HashMap<Integer, PlateAppearance> legacy = new HashMap<>();

         for (int i = 0; i < palette.size(); i++) {
            CompoundTag entry = palette.getCompound(i);
            String id = entry.getString("Name");
            CompoundTag props = entry.getCompound("Properties");
            if (!id.equals("sign_plates:sign_plate")) {
               if (id.equals("sign_plates:plate_empty") && !props.contains("tint")) {
                  legacy.put(i, new PlateAppearance(0, 1, 1, PlateTint.NONE, "true".equals(props.getString("glow"))));
               } else {
                  PlateAppearance a = old(id, props);
                  if (a != null) {
                     legacy.put(i, a);
                  }
               }
            }
         }

         if (!legacy.isEmpty()) {
            int bits = Math.max(4, 32 - Integer.numberOfLeadingZeros(palette.size() - 1));
            int perLong = 64 / bits;
            long mask = (1L << bits) - 1L;
            long[] packed = states.getLongArray("data");
            if (palette.size() <= 1 || packed.length >= (4096 + perLong - 1) / perLong) {
               for (int cell = 0; cell < 4096; cell++) {
                  int index = palette.size() == 1 ? 0 : (int)(packed[cell / perLong] >>> cell % perLong * bits & mask);
                  PlateAppearance a = legacy.get(index);
                  if (a != null) {
                     int x = (chunkX << 4) + (cell & 15);
                     int y = (part.getInt("Y") << 4) + (cell >> 8 & 15);
                     int z = (chunkZ << 4) + (cell >> 4 & 15);
                     if (occupied.add(x + "," + y + "," + z)) {
                        CompoundTag be = new CompoundTag();
                        be.putString("id", "sign_plates:plate");
                        be.putInt("x", x);
                        be.putInt("y", y);
                        be.putInt("z", z);
                        be.put("appearance", a.save());
                        entities.add(be);
                     }
                  }
               }

               for (int index : legacy.keySet()) {
                  CompoundTag entry = palette.getCompound(index);
                  entry.putString("Name", "sign_plates:sign_plate");
                  CompoundTag props = entry.getCompound("Properties").copy();
                  props.remove("tint");
                  entry.put("Properties", props);
               }

               changed = true;
            }
         }
      }

      if (changed) {
         chunk.put("block_entities", entities);
         chunk.putBoolean("isLightOn", false);
      }
   }
}
