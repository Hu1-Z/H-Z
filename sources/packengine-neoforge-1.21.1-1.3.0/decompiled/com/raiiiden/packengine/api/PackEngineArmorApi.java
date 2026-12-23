package com.raiiiden.packengine.api;

import com.raiiiden.packengine.common.armor.ArmorBehavior;
import com.raiiiden.packengine.common.armor.PackEngineArmorItem;
import com.raiiiden.packengine.pack.definition.ArmorDefinition;
import com.raiiiden.packengine.pack.loader.PackJson;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class PackEngineArmorApi {
   private static final Map<String, PackEngineArmorApi.ExtensionReader> EXTENSIONS = new LinkedHashMap<>();
   private static final Map<String, PackEngineArmorApi.SectionReader> SECTIONS = new LinkedHashMap<>();
   private static final Map<String, PackEngineArmorApi.PackExtensionReader> PACK_EXTENSIONS = new LinkedHashMap<>();
   private static final List<ArmorBehavior> BEHAVIORS = new ArrayList<>();

   private PackEngineArmorApi() {
   }

   public static synchronized void registerExtension(String key, PackEngineArmorApi.ExtensionReader reader) {
      if (EXTENSIONS.putIfAbsent(key, reader) != null) {
         throw new IllegalStateException("Armor extension '" + key + "' is already registered");
      }
   }

   public static synchronized void registerSection(String folder, PackEngineArmorApi.SectionReader reader) {
      if (folder.equals("items") || folder.equals("armor")) {
         throw new IllegalArgumentException("'" + folder + "' is a PackEngine folder");
      }

      if (SECTIONS.putIfAbsent(folder, reader) != null) {
         throw new IllegalStateException("Pack section '" + folder + "' is already registered");
      }
   }

   public static synchronized void registerPackExtension(String key, PackEngineArmorApi.PackExtensionReader reader) {
      if (PACK_EXTENSIONS.putIfAbsent(key, reader) != null) {
         throw new IllegalStateException("Pack extension '" + key + "' is already registered");
      }
   }

   public static synchronized void addBehavior(ArmorBehavior behavior) {
      BEHAVIORS.add(behavior);
   }

   public static Map<String, PackEngineArmorApi.ExtensionReader> extensions() {
      return Collections.unmodifiableMap(EXTENSIONS);
   }

   public static Map<String, PackEngineArmorApi.SectionReader> sections() {
      return Collections.unmodifiableMap(SECTIONS);
   }

   public static Map<String, PackEngineArmorApi.PackExtensionReader> packExtensions() {
      return Collections.unmodifiableMap(PACK_EXTENSIONS);
   }

   public static List<ArmorBehavior> behaviors() {
      return BEHAVIORS;
   }

   public static boolean isPackArmor(ItemStack stack) {
      return stack.getItem() instanceof PackEngineArmorItem;
   }

   @Nullable
   public static ArmorDefinition definitionOf(ItemStack stack) {
      return stack.getItem() instanceof PackEngineArmorItem armor ? armor.definition() : null;
   }

   @FunctionalInterface
   public interface ExtensionReader {
      Object read(String var1, String var2, PackJson.Element var3);
   }

   @FunctionalInterface
   public interface PackExtensionReader {
      void read(String var1, PackJson.Element var2);
   }

   @FunctionalInterface
   public interface SectionReader {
      void read(String var1, PackJson var2, Path var3) throws Exception;
   }
}
