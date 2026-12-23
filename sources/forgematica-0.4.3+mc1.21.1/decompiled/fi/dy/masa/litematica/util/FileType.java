package fi.dy.masa.litematica.util;

import com.google.common.collect.ImmutableList;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.StringRepresentable.EnumCodec;

public enum FileType implements StringRepresentable {
   INVALID,
   UNKNOWN,
   JSON,
   LITEMATICA_SCHEMATIC,
   SCHEMATICA_SCHEMATIC,
   SPONGE_SCHEMATIC,
   VANILLA_STRUCTURE;

   public static final EnumCodec<FileType> CODEC = StringRepresentable.fromEnum(FileType::values);
   public static final ImmutableList<FileType> VALUES = ImmutableList.copyOf(values());

   public static FileType fromName(String fileName) {
      if (fileName.endsWith(".litematic")) {
         return LITEMATICA_SCHEMATIC;
      } else if (fileName.endsWith(".schematic")) {
         return SCHEMATICA_SCHEMATIC;
      } else if (fileName.endsWith(".nbt")) {
         return VANILLA_STRUCTURE;
      } else if (fileName.endsWith(".schem")) {
         return SPONGE_SCHEMATIC;
      } else {
         return fileName.endsWith(".json") ? JSON : UNKNOWN;
      }
   }

   @Deprecated
   public static FileType fromFile(File file) {
      return file.isFile() && file.canRead() ? fromName(file.getName()) : INVALID;
   }

   public static FileType fromFile(Path file) {
      return Files.exists(file) && Files.isReadable(file) ? fromName(file.getFileName().toString()) : INVALID;
   }

   public static String getFileExt(FileType type) {
      return switch (type) {
         case INVALID -> ".invalid";
         case UNKNOWN -> ".unknown";
         case JSON -> ".json";
         case LITEMATICA_SCHEMATIC -> ".litematic";
         case SCHEMATICA_SCHEMATIC -> ".schematic";
         case SPONGE_SCHEMATIC -> ".schem";
         case VANILLA_STRUCTURE -> ".nbt";
      };
   }

   public static String getString(FileType type) {
      return switch (type) {
         case INVALID -> "invalid";
         case UNKNOWN -> "unknown";
         case JSON -> "JSON";
         case LITEMATICA_SCHEMATIC -> "litematic";
         case SCHEMATICA_SCHEMATIC -> "schematic";
         case SPONGE_SCHEMATIC -> "sponge";
         case VANILLA_STRUCTURE -> "vanilla_nbt";
      };
   }

   public String getSerializedName() {
      return getString(this);
   }
}
