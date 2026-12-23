package fi.dy.masa.litematica.selection;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import fi.dy.masa.malilib.config.IConfigOptionListEntry;
import fi.dy.masa.malilib.util.StringUtils;
import javax.annotation.Nonnull;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.StringRepresentable.EnumCodec;

public enum SelectionMode implements IConfigOptionListEntry, StringRepresentable {
   NORMAL("normal", "litematica.gui.label.area_selection.mode.normal"),
   SIMPLE("simple", "litematica.gui.label.area_selection.mode.simple");

   public static final EnumCodec<SelectionMode> CODEC = StringRepresentable.fromEnum(SelectionMode::values);
   public static final ImmutableList<SelectionMode> VALUES = ImmutableList.copyOf(values());
   private final String configString;
   private final String translationKey;

   SelectionMode(String configName, String translationKey) {
      this.configString = configName;
      this.translationKey = translationKey;
   }

   public Codec<SelectionMode> codec() {
      return CODEC;
   }

   public String getTranslationKey() {
      return this.translationKey;
   }

   public String getStringValue() {
      return this.configString;
   }

   public String getDisplayName() {
      return StringUtils.translate(this.translationKey, new Object[0]);
   }

   public SelectionMode cycle(boolean forward) {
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

   public SelectionMode fromString(String name) {
      return fromStringStatic(name);
   }

   public static SelectionMode fromStringStatic(String name) {
      for (SelectionMode mode : values()) {
         if (mode.name().equalsIgnoreCase(name)) {
            return mode;
         }
      }

      return NORMAL;
   }

   @Nonnull
   public String getSerializedName() {
      return this.configString;
   }
}
