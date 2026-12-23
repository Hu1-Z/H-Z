package com.github.rinorsi.cadeditor.client.screen.model.entry.item;

import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.SelectionEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.ListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.LootTableListSelectionElementModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import com.github.rinorsi.cadeditor.common.loot.LootTableIndex;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

public class LootTableSelectionEntryModel extends SelectionEntryModel {
   public LootTableSelectionEntryModel(CategoryModel category, String value, Consumer<String> action) {
      super(category, ModTexts.LOOT_TABLE, value, action);
   }

   @Override
   public List<String> getSuggestions() {
      return List.of("minecraft:chests/", "minecraft:entities/", "minecraft:blocks/", "minecraft:gameplay/");
   }

   @Override
   public MutableComponent getSelectionScreenTitle() {
      return ModTexts.LOOT_TABLE;
   }

   @Override
   public List<? extends ListSelectionElementModel> getSelectionItems() {
      List<ListSelectionElementModel> out = new ArrayList<>();

      try {
         List<ResourceLocation> indexed = LootTableIndex.getAll();
         if (!indexed.isEmpty()) {
            for (ResourceLocation id : indexed) {
               out.add(new LootTableListSelectionElementModel(id));
            }
         }
      } catch (Throwable var57) {
      }

      if (out.isEmpty()) {
         try {
            Minecraft mc = Minecraft.getInstance();
            IntegratedServer srv = mc.getSingleplayerServer();
            if (srv != null) {
               ResourceManager rm = srv.getResourceManager();
               Map<ResourceLocation, Resource> map = rm.listResources("loot_tables", rl -> rl.getPath().endsWith(".json"));

               for (ResourceLocation entry : map.keySet()) {
                  String path = entry.getPath();
                  if (path.startsWith("loot_tables/")) {
                     String clean = path.substring("loot_tables/".length(), path.length() - ".json".length());
                     ResourceLocation id = ResourceLocation.fromNamespaceAndPath(entry.getNamespace(), clean);
                     out.add(new LootTableListSelectionElementModel(id));
                  }
               }
            }
         } catch (Throwable var56) {
         }
      }

      if (out.isEmpty()) {
         try {
            Class<?> helper = Class.forName("net.fabricmc.fabric.api.resource.ResourceManagerHelper");
            Class<?> rtype = Class.forName("net.fabricmc.api.EnvType");
            Class<?> resType = Class.forName("net.fabricmc.fabric.api.resource.ResourceType");
            Field serverDataField = resType.getField("SERVER_DATA");
            Object SERVER_DATA = serverDataField.get(null);
            Method getMethod = helper.getMethod("get", resType);
            Object helperInst = getMethod.invoke(null, SERVER_DATA);
            Method getRm = helperInst.getClass().getMethod("getResourceManager");
            Object rm = getRm.invoke(helperInst);
            Method listResources = rm.getClass().getMethod("listResources", String.class, Predicate.class);
            Map<ResourceLocation, Object> map = (Map<ResourceLocation, Object>)listResources.invoke(
               rm, "loot_tables", (Predicate<ResourceLocation>)rl -> rl.getPath().endsWith(".json")
            );

            for (ResourceLocation entry : map.keySet()) {
               String path = entry.getPath();
               if (path.startsWith("loot_tables/")) {
                  String clean = path.substring("loot_tables/".length(), path.length() - ".json".length());
                  ResourceLocation id = ResourceLocation.fromNamespaceAndPath(entry.getNamespace(), clean);
                  out.add(new LootTableListSelectionElementModel(id));
               }
            }
         } catch (Throwable var55) {
         }
      }

      if (out.isEmpty()) {
         try {
            Class<?> loader = Class.forName("net.fabricmc.loader.api.FabricLoader");
            Method getInstance = loader.getMethod("getInstance");
            Object fl = getInstance.invoke(null);
            Method getAllMods = fl.getClass().getMethod("getAllMods");

            for (Object mod : (Collection)getAllMods.invoke(fl)) {
               Method getOrigin = mod.getClass().getMethod("getOrigin");
               Object origin = getOrigin.invoke(mod);
               Method getPaths = origin.getClass().getMethod("getPaths");

               for (Path root : (List)getPaths.invoke(origin)) {
                  try {
                     FileSystem fs = null;
                     Path base = root;
                     if (Files.isRegularFile(root)) {
                        fs = FileSystems.newFileSystem(root, (ClassLoader)null);
                        base = fs.getPath("/");
                     }

                     Path dataDir = base.resolve("data");
                     if (Files.exists(dataDir)) {
                        try (Stream<Path> walk = Files.walk(dataDir)) {
                           walk.filter(p -> {
                              String s = p.toString().replace('\\', '/');
                              return p.getFileName().toString().endsWith(".json") && s.contains("/loot_tables/");
                           }).forEach(p -> {
                              try {
                                 int idx = p.toString().indexOf("/loot_tables/");
                                 if (idx <= 0) {
                                    return;
                                 }

                                 Path rel = dataDir.relativize(p);
                                 String namespace = rel.getName(0).toString();
                                 String sub = rel.subpath(1, rel.getNameCount()).toString().replace('\\', '/');
                                 if (!sub.startsWith("loot_tables/")) {
                                    return;
                                 }

                                 String clean = sub.substring("loot_tables/".length(), sub.length() - ".json".length());
                                 ResourceLocation id = ResourceLocation.fromNamespaceAndPath(namespace, clean);
                                 out.add(new LootTableListSelectionElementModel(id));
                              } catch (Throwable var9x) {
                              }
                           });
                        }
                     }

                     if (fs != null) {
                        fs.close();
                     }
                  } catch (Throwable var53) {
                  }
               }
            }
         } catch (Throwable var54) {
         }
      }

      if (out.isEmpty()) {
         try {
            Path runDir = Paths.get("fabric", "run");
            List<Path> candidates = new ArrayList<>();
            candidates.add(runDir.resolve(".fabric").resolve("processedMods"));
            candidates.add(runDir.resolve("mods"));

            for (Path dir : candidates) {
               if (Files.exists(dir)) {
                  try (Stream<Path> stream = Files.list(dir)) {
                     for (Path path : stream::iterator) {
                        try {
                           if (Files.isDirectory(path)) {
                              Path dataDir = path.resolve("data");
                              if (Files.exists(dataDir)) {
                                 try (Stream<Path> walk = Files.walk(dataDir)) {
                                    walk.filter(p -> {
                                       String s = p.toString().replace('\\', '/');
                                       return p.getFileName().toString().endsWith(".json") && s.contains("/loot_tables/");
                                    }).forEach(p -> {
                                       try {
                                          Path rel = dataDir.relativize(p);
                                          String namespace = rel.getName(0).toString();
                                          String sub = rel.subpath(1, rel.getNameCount()).toString().replace('\\', '/');
                                          if (!sub.startsWith("loot_tables/")) {
                                             return;
                                          }

                                          String clean = sub.substring("loot_tables/".length(), sub.length() - ".json".length());
                                          ResourceLocation id = ResourceLocation.fromNamespaceAndPath(namespace, clean);
                                          out.add(new LootTableListSelectionElementModel(id));
                                       } catch (Throwable var8x) {
                                       }
                                    });
                                 }
                              }
                           } else if (Files.isRegularFile(path) && path.getFileName().toString().endsWith(".jar")) {
                              FileSystem fs = null;

                              try {
                                 fs = FileSystems.newFileSystem(path, (ClassLoader)null);
                                 Path dataDir = fs.getPath("data");
                                 if (Files.exists(dataDir)) {
                                    try (Stream<Path> walk = Files.walk(dataDir)) {
                                       walk.filter(p -> {
                                          String s = p.toString().replace('\\', '/');
                                          return p.getFileName().toString().endsWith(".json") && s.contains("/loot_tables/");
                                       }).forEach(p -> {
                                          try {
                                             Path rel = dataDir.relativize(p);
                                             String namespace = rel.getName(0).toString();
                                             String sub = rel.subpath(1, rel.getNameCount()).toString().replace('\\', '/');
                                             if (!sub.startsWith("loot_tables/")) {
                                                return;
                                             }

                                             String clean = sub.substring("loot_tables/".length(), sub.length() - ".json".length());
                                             ResourceLocation id = ResourceLocation.fromNamespaceAndPath(namespace, clean);
                                             out.add(new LootTableListSelectionElementModel(id));
                                          } catch (Throwable var8x) {
                                          }
                                       });
                                    }
                                 }
                              } finally {
                                 if (fs != null) {
                                    try {
                                       fs.close();
                                    } catch (Throwable var42) {
                                    }
                                 }
                              }
                           }
                        } catch (Throwable var49) {
                        }
                     }
                  }
               }
            }
         } catch (Throwable var51) {
         }
      }

      out.sort(Comparator.naturalOrder());
      return out;
   }
}
