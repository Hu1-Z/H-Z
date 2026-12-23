package com.moulberry.axiom.utils;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.VersionUtils;
import com.moulberry.axiom.world_modification.BlockBuffer;
import net.minecraft.class_1208;
import net.minecraft.class_155;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2359;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2509;
import net.minecraft.class_2519;
import net.minecraft.class_2520;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2841;
import net.minecraft.class_2960;
import net.minecraft.class_3551;
import net.minecraft.class_2841.class_6563;

public class DFUHelper {
   private static final String blockNameKey = "Name";
   private static final String blockPropertiesKey = "Properties";
   public static final int DATA_VERSION = class_155.method_16673().method_37912().method_38494();

   public static class_2841<class_2680> createPalettedContainer(class_2359<class_2680> registry, class_2680 defaultBlockState) {
      return new class_2841(registry, defaultBlockState, class_6563.field_34569);
   }

   public static void checkContainerFormat() {
      class_2841<class_2680> container = createPalettedContainer(class_2248.field_10651, class_2246.field_10560.method_9564());
      container.method_35321(5, 5, 5, (class_2680)class_2246.field_10615.method_9564().method_11657(class_2741.field_12552, true));
      class_2520 encoded = VersionUtils.getOrThrow(
         BlockBuffer.getCodecForEmptyBlockState(BlockBuffer.EMPTY_STATE).encodeStart(class_2509.field_11560, container)
      );
      if (encoded instanceof class_2487 compoundTag) {
         if (!hasExpectedPaletteTag(compoundTag)) {
            throw new RuntimeException("Encoded PalettedContainer doesn't have palette");
         }

         class_2499 paletteList = compoundTag.method_10554("palette", 10);
         if (paletteList.isEmpty()) {
            throw new RuntimeException("Encoded PalettedContainer's palette is empty");
         }

         for (class_2520 entry : paletteList) {
            if (entry instanceof class_2487 entryCompound) {
               if (!entryCompound.method_10545("Name")) {
                  throw new RuntimeException("Encoded PalettedContainer's palette element doesn't contain 'Name'");
               }

               if (!entryCompound.method_10545("Properties")) {
                  throw new RuntimeException("Encoded PalettedContainer's palette element doesn't contain 'Properties'");
               }
            } else if (!(entry instanceof class_2519)) {
               throw new RuntimeException("Encoded PalettedContainer's palette element isn't a CompoundTag or StringTag");
            }
         }
      } else {
         throw new RuntimeException("Encoded PalettedContainer isn't a CompoundTag");
      }
   }

   public static class_2487 updatePalettedContainer(class_2487 tag, int fromVersion) {
      if (!hasExpectedPaletteTag(tag)) {
         Axiom.LOGGER.warn("'palette' tag missing from PalettedContainer NBT, unable to upgrade...");
         return tag;
      }

      if (fromVersion == DATA_VERSION) {
         return tag;
      }

      tag = tag.method_10553();
      class_2499 newPalette = new class_2499();

      for (class_2520 entry : tag.method_10554("palette", 10)) {
         if (DATA_VERSION < 5006 && fromVersion >= 5006) {
            if (entry instanceof class_2487 compoundTag) {
               class_2487 newTag = new class_2487();
               newTag.method_10566("Name", compoundTag.method_10580("id"));
               newTag.method_10566("Properties", compoundTag.method_10580("properties"));
               entry = newTag;
            } else if (entry instanceof class_2519 stringTag) {
               class_2487 newTag = new class_2487();
               newTag.method_10582("Name", stringTag.method_10714());
               newTag.method_10566("Properties", new class_2487());
               entry = newTag;
            }
         }

         Dynamic<class_2520> dynamic = new Dynamic(class_2509.field_11560, entry);
         Dynamic<class_2520> output = class_3551.method_15450().update(class_1208.field_5720, dynamic, fromVersion, DATA_VERSION);
         newPalette.add((class_2520)output.getValue());
      }

      tag.method_10566("palette", newPalette);
      return tag;
   }

   public static DataResult<class_2680> updateBlockState(class_2487 tag, int fromVersion) {
      Dynamic<class_2520> dynamic = new Dynamic(class_2509.field_11560, tag);
      Dynamic<class_2520> output = class_3551.method_15450().update(class_1208.field_5720, dynamic, fromVersion, DATA_VERSION);
      return class_2680.field_24734.parse(output);
   }

   public static class_2487 createBlockTag(String input) throws CommandSyntaxException {
      class_2487 blockTag = new class_2487();
      StringReader reader = new StringReader(input);
      class_2960 blockIdentifier = class_2960.method_12835(reader);
      blockTag.method_10582("Name", blockIdentifier.toString());
      class_2487 properties = new class_2487();
      if (reader.canRead() && reader.peek() == '[') {
         reader.skip();
         reader.skipWhitespace();

         while (reader.canRead() && reader.peek() != ']') {
            reader.skipWhitespace();
            String property = reader.readString();
            if (!reader.canRead() || reader.peek() != '=') {
               throw new RuntimeException("Expected =");
            }

            reader.skip();
            reader.skipWhitespace();
            String value = reader.readString();
            properties.method_10582(property, value);
            reader.skipWhitespace();
            if (!reader.canRead()) {
               break;
            }

            if (reader.peek() == ',') {
               reader.skip();
            } else if (reader.peek() == ']') {
               break;
            }
         }
      }

      blockTag.method_10566("Properties", properties);
      return blockTag;
   }

   private static boolean hasExpectedPaletteTag(class_2487 tag) {
      if (!tag.method_10545("palette")) {
         Axiom.LOGGER.warn("Tag doesn't contain 'palette'");
         return false;
      } else {
         class_2499 listTag = (class_2499)tag.method_10580("palette");
         if (listTag == null) {
            Axiom.LOGGER.warn("Tag doesn't contain 'palette'");
            return false;
         } else if (listTag.isEmpty()) {
            return true;
         } else if (listTag.method_10534(0).method_10711() != 10) {
            Axiom.LOGGER.warn("List tag contains elements of type {}", listTag.method_10534(0).method_23258());
            return false;
         } else {
            return true;
         }
      }
   }
}
