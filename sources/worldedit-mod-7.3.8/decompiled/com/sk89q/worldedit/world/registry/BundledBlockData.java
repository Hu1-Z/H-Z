package com.sk89q.worldedit.world.registry;

import com.google.common.io.Resources;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.sk89q.worldedit.internal.util.LogManagerCompat;
import com.sk89q.worldedit.math.Vector3;
import com.sk89q.worldedit.util.gson.VectorAdapter;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import org.apache.logging.log4j.Logger;

public final class BundledBlockData {
   private static final Logger LOGGER = LogManagerCompat.getLogger();
   private static BundledBlockData INSTANCE;
   private final Map<String, BundledBlockData.BlockEntry> idMap = new HashMap<>();

   private BundledBlockData() {
      try {
         this.loadFromResource();
      } catch (Throwable e) {
         LOGGER.warn("Failed to load the built-in block registry", e);
      }
   }

   private void loadFromResource() throws IOException {
      GsonBuilder gsonBuilder = new GsonBuilder();
      gsonBuilder.registerTypeAdapter(Vector3.class, new VectorAdapter());
      Gson gson = gsonBuilder.create();
      URL url = BundledRegistries.loadRegistry("blocks");
      LOGGER.debug("Using {} for bundled block data.", url);
      String data = Resources.toString(url, Charset.defaultCharset());

      for (BundledBlockData.BlockEntry entry : (List)gson.fromJson(data, (new TypeToken<List<BundledBlockData.BlockEntry>>() {}).getType())) {
         this.idMap.put(entry.id, entry);
      }
   }

   @Nullable
   public BundledBlockData.BlockEntry findById(String id) {
      if (!id.contains(":")) {
         id = "minecraft:" + id;
      }

      return this.idMap.get(id);
   }

   @Nullable
   public BlockMaterial getMaterialById(String id) {
      BundledBlockData.BlockEntry entry = this.findById(id);
      return entry != null ? entry.material : null;
   }

   public static BundledBlockData getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new BundledBlockData();
      }

      return INSTANCE;
   }

   public static class BlockEntry {
      private String id;
      public String localizedName;
      private final SimpleBlockMaterial material = new SimpleBlockMaterial();
   }
}
