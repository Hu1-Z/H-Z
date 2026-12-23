package fi.dy.masa.litematica.util;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import fi.dy.masa.malilib.config.IConfigOptionListEntry;
import fi.dy.masa.malilib.util.StringUtils;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.StringRepresentable.EnumCodec;

public enum PasteNbtBehavior implements IConfigOptionListEntry, StringRepresentable {
   NONE("none", "litematica.gui.label.paste_nbt_behavior.none"),
   PLACE_MODIFY("place_data_modify", "litematica.gui.label.paste_nbt_behavior.place_data_modify"),
   PLACE_CLONE("place_clone", "litematica.gui.label.paste_nbt_behavior.place_clone");

   public static final EnumCodec<PasteNbtBehavior> CODEC = StringRepresentable.fromEnum(PasteNbtBehavior::values);
   public static final ImmutableList<PasteNbtBehavior> VALUES = ImmutableList.copyOf(values());
   private final String configString;
   private final String translationKey;

   PasteNbtBehavior(String configString, String translationKey) {
      this.configString = configString;
      this.translationKey = translationKey;
   }

   public String getSerializedName() {
      return this.configString;
   }

   public String getStringValue() {
      return this.configString;
   }

   public String getDisplayName() {
      return StringUtils.translate(this.translationKey, new Object[0]);
   }

   public IConfigOptionListEntry cycle(boolean forward) {
      int id = this.ordinal();
      if (forward) {
         if (++id >= values().length) {
            id = 0;
         }
      } else if (--id < 0) {
         id = values().length - 1;
      }

      return values()[id % values().length];
   }

   public PasteNbtBehavior fromString(String name) {
      return fromStringStatic(name);
   }

   public static PasteNbtBehavior fromStringStatic(String name) {
      UnmodifiableIterator var1 = VALUES.iterator();

      while (var1.hasNext()) {
         PasteNbtBehavior val = (PasteNbtBehavior)var1.next();
         if (val.configString.equalsIgnoreCase(name)) {
            return val;
         }
      }

      return NONE;
   }
}
