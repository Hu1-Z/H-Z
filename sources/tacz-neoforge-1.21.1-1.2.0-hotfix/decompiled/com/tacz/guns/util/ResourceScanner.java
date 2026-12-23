package com.tacz.guns.util;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.tacz.guns.GunMod;
import java.io.IOException;
import java.io.Reader;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;

public class ResourceScanner {
   public static Map<ResourceLocation, JsonElement> scanDirectory(ResourceManager pResourceManager, String pName, Gson pGson) {
      return scanDirectory(pResourceManager, FileToIdConverter.json(pName), pGson);
   }

   public static Map<ResourceLocation, JsonElement> scanDirectory(ResourceManager pResourceManager, FileToIdConverter filetoidconverter, Gson pGson) {
      Map<ResourceLocation, JsonElement> output = Maps.newHashMap();

      for (Entry<ResourceLocation, Resource> entry : filetoidconverter.listMatchingResources(pResourceManager).entrySet()) {
         ResourceLocation resourcelocation = entry.getKey();
         ResourceLocation resourcelocation1 = filetoidconverter.fileToId(resourcelocation);

         try (Reader reader = entry.getValue().openAsReader()) {
            JsonElement jsonelement = (JsonElement)GsonHelper.fromJson(pGson, reader, JsonElement.class, true);
            JsonElement jsonelement1 = output.put(resourcelocation1, jsonelement);
            if (jsonelement1 != null) {
               throw new IllegalStateException("Duplicate data file ignored with ID " + resourcelocation1);
            }
         } catch (IllegalArgumentException | IOException | JsonParseException jsonparseexception) {
            GunMod.LOGGER.error("Couldn't parse data file {} from {}", resourcelocation1, resourcelocation, jsonparseexception);
         }
      }

      return output;
   }

   public static Map<ResourceLocation, ResourceLocation> scanDirectoryResources(ResourceManager pResourceManager, FileToIdConverter filetoidconverter) {
      Map<ResourceLocation, ResourceLocation> output = Maps.newHashMap();

      for (Entry<ResourceLocation, Resource> entry : filetoidconverter.listMatchingResources(pResourceManager).entrySet()) {
         ResourceLocation rawLocation = entry.getKey();
         ResourceLocation id = filetoidconverter.fileToId(rawLocation);
         ResourceLocation old = output.put(id, rawLocation);
         if (old != null) {
            throw new IllegalStateException("Duplicate data file ignored with ID " + id);
         }
      }

      return output;
   }

   public static Map<ResourceLocation, List<JsonElement>> scanDirectoryAll(ResourceManager pResourceManager, FileToIdConverter filetoidconverter, Gson pGson) {
      Map<ResourceLocation, List<JsonElement>> output = Maps.newHashMap();

      for (Entry<ResourceLocation, List<Resource>> entry : filetoidconverter.listMatchingResourceStacks(pResourceManager).entrySet()) {
         ResourceLocation resourcelocation = entry.getKey();
         ResourceLocation resourcelocation1 = filetoidconverter.fileToId(resourcelocation);

         for (Resource resource : entry.getValue()) {
            try (Reader reader = resource.openAsReader()) {
               JsonElement jsonelement = (JsonElement)GsonHelper.fromJson(pGson, reader, JsonElement.class, true);
               List<JsonElement> list = output.computeIfAbsent(resourcelocation1, k -> Lists.newArrayList());
               list.add(jsonelement);
            } catch (IllegalArgumentException | IOException | JsonParseException jsonparseexception) {
               GunMod.LOGGER.error("Couldn't parse data file {} from {}", resourcelocation1, resourcelocation, jsonparseexception);
            }
         }
      }

      return output;
   }
}
