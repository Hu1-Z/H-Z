package fi.dy.masa.malilib.util.nbt;

import com.google.common.collect.Lists;
import fi.dy.masa.malilib.util.game.wrap.NbtWrap;
import java.util.Collections;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public class SimpleNbtStringifier extends BaseNbtStringifier {
   protected StringBuilder stringBuilder;

   public SimpleNbtStringifier() {
      super(false, true, "");
   }

   public SimpleNbtStringifier(String baseColor) {
      super(true, true, baseColor);
   }

   public String getNbtString(CompoundTag tag) {
      this.stringBuilder = new StringBuilder();
      if (this.colored) {
         this.stringBuilder.append(this.baseColor);
      }

      this.appendCompound("", tag);
      return this.stringBuilder.toString();
   }

   @Override
   protected void appendPrimitive(String tagName, Tag tag) {
      this.stringBuilder.append(this.getFormattedPrimitiveString(tag));
   }

   @Override
   protected void appendCompound(String tagName, CompoundTag tag) {
      List<String> keys = Lists.newArrayList(NbtWrap.getKeys(tag));
      Collections.sort(keys);
      boolean first = true;
      this.stringBuilder.append('{');

      for (String key : keys) {
         if (!first) {
            this.stringBuilder.append(',');
         }

         this.stringBuilder.append(this.getFormattedTagName(key));
         this.stringBuilder.append(':');
         this.appendTag(key, NbtWrap.getTag(tag, key));
         first = false;
      }

      this.stringBuilder.append('}');
   }

   @Override
   protected void appendList(String tagName, ListTag list) {
      int size = NbtWrap.getListSize(list);
      this.stringBuilder.append('[');

      for (int i = 0; i < size; i++) {
         if (i > 0) {
            this.stringBuilder.append(',');
         }

         this.appendTag("", list.get(i));
      }

      this.stringBuilder.append(']');
   }

   @Override
   protected void appendByteArray(String tagName, byte[] arr) {
      String valueColorStr = this.colored ? this.getPrimitiveColorCode(1) : null;
      String numberSuffixStr = this.useNumberSuffix ? this.getNumberSuffix(1) : null;
      int size = arr.length;
      this.stringBuilder.append('[');

      for (int i = 0; i < size; i++) {
         if (i > 0) {
            this.stringBuilder.append(',');
         }

         this.stringBuilder.append(this.getFormattedPrimitiveString(String.valueOf(arr[i]), false, valueColorStr, numberSuffixStr));
      }

      this.stringBuilder.append(']');
   }

   @Override
   protected void appendIntArray(String tagName, int[] arr) {
      String valueColorStr = this.colored ? this.getPrimitiveColorCode(3) : null;
      String numberSuffixStr = this.useNumberSuffix ? this.getNumberSuffix(3) : null;
      int size = arr.length;
      this.stringBuilder.append('[');

      for (int i = 0; i < size; i++) {
         if (i > 0) {
            this.stringBuilder.append(',');
         }

         this.stringBuilder.append(this.getFormattedPrimitiveString(String.valueOf(arr[i]), false, valueColorStr, numberSuffixStr));
      }

      this.stringBuilder.append(']');
   }

   @Override
   protected void appendLongArray(String tagName, long[] arr) {
      String valueColorStr = this.colored ? this.getPrimitiveColorCode(4) : null;
      String numberSuffixStr = this.useNumberSuffix ? this.getNumberSuffix(4) : null;
      int size = arr.length;
      this.stringBuilder.append('[');

      for (int i = 0; i < size; i++) {
         if (i > 0) {
            this.stringBuilder.append(',');
         }

         this.stringBuilder.append(this.getFormattedPrimitiveString(String.valueOf(arr[i]), false, valueColorStr, numberSuffixStr));
      }

      this.stringBuilder.append(']');
   }
}
