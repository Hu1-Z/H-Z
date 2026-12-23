package fi.dy.masa.malilib.util.nbt;

import com.google.common.collect.Lists;
import fi.dy.masa.malilib.util.game.wrap.NbtWrap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public class PrettyNbtStringifier extends BaseNbtStringifier {
   protected List<String> lines;
   protected String indentation = "";
   protected boolean printTagType;
   protected int indentationLevel;

   public PrettyNbtStringifier() {
      super(false, false, "");
   }

   public PrettyNbtStringifier(String baseColor) {
      super(true, false, baseColor);
   }

   public void setPrintTagType(boolean printTagType) {
      this.printTagType = printTagType;
   }

   public List<String> getNbtLines(CompoundTag tag) {
      this.lines = new ArrayList<>();
      this.setIndentationLevel(0);
      this.appendCompound("", tag);
      return this.lines;
   }

   protected void setIndentationLevel(int level) {
      this.indentationLevel = level;
      StringBuilder sb = new StringBuilder();

      for (int i = 0; i < level; i++) {
         sb.append("    ");
      }

      this.indentation = sb.toString();
   }

   protected String getIndentation() {
      return this.indentation;
   }

   protected void addIndentedLine(String str) {
      if (this.colored && !str.startsWith(this.baseColor)) {
         str = this.baseColor + str;
      }

      this.lines.add(this.getIndentation() + str);
   }

   @Override
   protected void appendPrimitive(String tagName, Tag tag) {
      String value = this.getFormattedPrimitiveString(tag);
      String name = this.getFormattedTagName(tagName);
      if (this.printTagType) {
         String tagType = NbtWrap.getCommandFeedbackName(tag);
         this.addIndentedLine(String.format("[%s] %s: %s", tagType, name, value));
      } else if (!StringUtils.isBlank(name)) {
         this.addIndentedLine(String.format("%s: %s", name, value));
      } else {
         this.addIndentedLine(value);
      }
   }

   @Override
   protected void appendCompound(String tagName, CompoundTag compound) {
      List<String> keys = Lists.newArrayList(NbtWrap.getKeys(compound));
      Collections.sort(keys);
      String name = this.getFormattedTagName(tagName);
      if (this.printTagType) {
         String tagType = "TAG_Compound";
         this.addIndentedLine(String.format("[%s (%d values)] %s", tagType, keys.size(), name));
      } else {
         this.addIndentedLine(String.format("%s (%d values)", name, keys.size()));
      }

      this.addIndentedLine("{");
      this.setIndentationLevel(this.indentationLevel + 1);

      for (String key : keys) {
         this.appendTag(key, NbtWrap.getTag(compound, key));
      }

      this.setIndentationLevel(this.indentationLevel - 1);
      this.addIndentedLine("}");
   }

   @Override
   protected void appendList(String tagName, ListTag list) {
      int size = NbtWrap.getListSize(list);
      String containedTypeName = size > 0 ? NbtWrap.getCommandFeedbackName(list.get(0)) : "?";
      String name = this.getFormattedTagName(tagName);
      if (this.printTagType) {
         String tagType = "TAG_List";
         this.addIndentedLine(String.format("[%s (%d values of type %s)] %s", tagType, size, containedTypeName, name));
      } else {
         this.addIndentedLine(String.format("%s (%d values of type %s)", name, size, containedTypeName));
      }

      this.addIndentedLine("[");
      this.setIndentationLevel(this.indentationLevel + 1);

      for (int i = 0; i < size; i++) {
         this.appendTag("", list.get(i));
      }

      this.setIndentationLevel(this.indentationLevel - 1);
      this.addIndentedLine("]");
   }

   protected void appendNumericArrayStart(String tagName, String tagType, int arraySize) {
      String name = this.getFormattedTagName(tagName);
      if (this.printTagType) {
         this.addIndentedLine(String.format("[%s (%d entries)] %s", tagType, arraySize, name));
      } else {
         this.addIndentedLine(String.format("%s (%d entries)", name, arraySize));
      }

      this.addIndentedLine("[");
   }

   @Override
   protected void appendByteArray(String tagName, byte[] arr) {
      int tagId = 1;
      String valueColorStr = this.colored ? this.getPrimitiveColorCode(tagId) : null;
      String numberSuffixStr = this.useNumberSuffix ? this.getNumberSuffix(tagId) : null;
      int size = arr.length;
      String tagType = "TAG_Byte_Array";
      this.appendNumericArrayStart(tagName, tagType, size);
      this.setIndentationLevel(this.indentationLevel + 1);
      if (size <= 16) {
         for (int i = 0; i < size; i++) {
            String hex = String.format("0x%02X", arr[i]);
            String dec = String.format("%4d", arr[i]);
            hex = this.getFormattedPrimitiveString(hex, false, valueColorStr, numberSuffixStr);
            dec = this.getFormattedPrimitiveString(dec, false, valueColorStr, numberSuffixStr);
            this.addIndentedLine(String.format("%3d: %s (%s)", i, hex, dec));
         }
      } else {
         int pos = 0;

         while (pos < size) {
            StringBuilder sb = new StringBuilder(256);
            sb.append(String.format("%5d:", pos));

            for (int i = 0; i < 4 && pos < size; pos++) {
               String hex = String.format("0x%02X", arr[pos]);
               String dec = String.format("%4d", arr[pos]);
               hex = this.getFormattedPrimitiveString(hex, false, valueColorStr, numberSuffixStr);
               dec = this.getFormattedPrimitiveString(dec, false, valueColorStr, numberSuffixStr);
               if (i > 0) {
                  sb.append(",");
               }

               sb.append(String.format(" %s (%s)", hex, dec));
               i++;
            }

            this.addIndentedLine(sb.toString());
         }
      }

      this.setIndentationLevel(this.indentationLevel - 1);
      this.addIndentedLine("]");
   }

   @Override
   protected void appendIntArray(String tagName, int[] arr) {
      int tagId = 3;
      String valueColorStr = this.colored ? this.getPrimitiveColorCode(tagId) : null;
      String numberSuffixStr = this.useNumberSuffix ? this.getNumberSuffix(tagId) : null;
      int size = arr.length;
      String tagType = "TAG_Int_Array";
      this.appendNumericArrayStart(tagName, tagType, size);
      this.setIndentationLevel(this.indentationLevel + 1);
      if (size <= 16) {
         for (int i = 0; i < size; i++) {
            String hex = String.format("0x%08X", arr[i]);
            String dec = String.format("%4d", arr[i]);
            hex = this.getFormattedPrimitiveString(hex, false, valueColorStr, numberSuffixStr);
            dec = this.getFormattedPrimitiveString(dec, false, valueColorStr, numberSuffixStr);
            this.addIndentedLine(String.format("%3d: %s (%s)", i, hex, dec));
         }
      } else {
         int pos = 0;

         while (pos < size) {
            StringBuilder sb = new StringBuilder(256);
            sb.append(String.format("%5d:", pos));

            for (int i = 0; i < 2 && pos < size; pos++) {
               String hex = String.format("0x%08X", arr[pos]);
               String dec = String.format("%4d", arr[pos]);
               hex = this.getFormattedPrimitiveString(hex, false, valueColorStr, numberSuffixStr);
               dec = this.getFormattedPrimitiveString(dec, false, valueColorStr, numberSuffixStr);
               if (i > 0) {
                  sb.append(",");
               }

               sb.append(String.format(" %s (%s)", hex, dec));
               i++;
            }

            this.addIndentedLine(sb.toString());
         }
      }

      this.setIndentationLevel(this.indentationLevel - 1);
      this.addIndentedLine("]");
   }

   @Override
   protected void appendLongArray(String tagName, long[] arr) {
      int tagId = 4;
      String valueColorStr = this.colored ? this.getPrimitiveColorCode(tagId) : null;
      String numberSuffixStr = this.useNumberSuffix ? this.getNumberSuffix(tagId) : null;
      int size = arr.length;
      String tagType = "TAG_Long_Array";
      this.appendNumericArrayStart(tagName, tagType, size);
      this.setIndentationLevel(this.indentationLevel + 1);
      if (size <= 16) {
         for (int i = 0; i < size; i++) {
            String hex = String.format("0x%016X", arr[i]);
            String dec = String.format("%4d", arr[i]);
            hex = this.getFormattedPrimitiveString(hex, false, valueColorStr, numberSuffixStr);
            dec = this.getFormattedPrimitiveString(dec, false, valueColorStr, numberSuffixStr);
            this.addIndentedLine(String.format("%3d: %s (%s)", i, hex, dec));
         }
      } else {
         int pos = 0;

         while (pos < size) {
            StringBuilder sb = new StringBuilder(256);
            sb.append(String.format("%5d:", pos));

            for (int i = 0; i < 2 && pos < size; pos++) {
               String hex = String.format("0x%016X", arr[pos]);
               String dec = String.format("%4d", arr[pos]);
               hex = this.getFormattedPrimitiveString(hex, false, valueColorStr, numberSuffixStr);
               dec = this.getFormattedPrimitiveString(dec, false, valueColorStr, numberSuffixStr);
               if (i > 0) {
                  sb.append(",");
               }

               sb.append(String.format(" %s (%s)", hex, dec));
               i++;
            }

            this.addIndentedLine(sb.toString());
         }
      }

      this.setIndentationLevel(this.indentationLevel - 1);
      this.addIndentedLine("]");
   }
}
