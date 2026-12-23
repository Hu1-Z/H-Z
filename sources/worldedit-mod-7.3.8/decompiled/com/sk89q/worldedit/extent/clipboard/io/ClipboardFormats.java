package com.sk89q.worldedit.extent.clipboard.io;

import com.google.common.base.Preconditions;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Multimaps;
import com.sk89q.worldedit.WorldEdit;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import javax.annotation.Nullable;

public class ClipboardFormats {
   private static final Map<String, ClipboardFormat> aliasMap = new HashMap<>();
   private static final Multimap<String, ClipboardFormat> fileExtensionMap = HashMultimap.create();
   private static final List<ClipboardFormat> registeredFormats = new ArrayList<>();

   public static void registerClipboardFormat(ClipboardFormat format) {
      Preconditions.checkNotNull(format);

      for (String key : format.getAliases()) {
         String lowKey = key.toLowerCase(Locale.ROOT);
         ClipboardFormat old = aliasMap.put(lowKey, format);
         if (old != null) {
            aliasMap.put(lowKey, old);
            WorldEdit.logger.warn(format.getClass().getName() + " cannot override existing alias '" + lowKey + "' used by " + old.getClass().getName());
         }
      }

      for (String ext : format.getFileExtensions()) {
         String lowExt = ext.toLowerCase(Locale.ROOT);
         fileExtensionMap.put(lowExt, format);
      }

      registeredFormats.add(format);
   }

   @Nullable
   public static ClipboardFormat findByAlias(String alias) {
      Preconditions.checkNotNull(alias);
      return aliasMap.get(alias.toLowerCase(Locale.ROOT).trim());
   }

   @Nullable
   public static ClipboardFormat findByFile(File file) {
      Preconditions.checkNotNull(file);

      for (ClipboardFormat format : registeredFormats) {
         if (format.isFormat(file)) {
            return format;
         }
      }

      return null;
   }

   @Nullable
   public static ClipboardFormat findByInputStream(Supplier<InputStream> inputStreamSupplier) {
      Preconditions.checkNotNull(inputStreamSupplier);

      for (ClipboardFormat format : registeredFormats) {
         try (InputStream stream = inputStreamSupplier.get()) {
            if (format.isFormat(stream)) {
               return format;
            }
         } catch (IOException var8) {
         }
      }

      return null;
   }

   public static Multimap<String, ClipboardFormat> getFileExtensionMap() {
      return Multimaps.unmodifiableMultimap(fileExtensionMap);
   }

   public static Collection<ClipboardFormat> getAll() {
      return Collections.unmodifiableCollection(registeredFormats);
   }

   public static String[] getFileExtensionArray() {
      return fileExtensionMap.keySet().toArray(new String[fileExtensionMap.keySet().size()]);
   }

   private ClipboardFormats() {
   }

   static {
      for (BuiltInClipboardFormat format : BuiltInClipboardFormat.values()) {
         registerClipboardFormat(format);
      }
   }
}
