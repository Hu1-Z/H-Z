package com.tacz.guns.util;

import com.tacz.guns.resource.CommonAssetsManager;
import com.tacz.guns.resource.ICommonResourceProvider;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.lang3.tuple.Pair;

public final class AllowAttachmentTagMatcher {
   private static final String TAG_PREFIX = "#";
   private static volatile AllowAttachmentTagMatcher.Cache cache = new AllowAttachmentTagMatcher.Cache();

   public static boolean match(ResourceLocation gunId, ResourceLocation attachmentId) {
      return cache.allowAttachmentCache().computeIfAbsent(gunId, AllowAttachmentTagMatcher::resolveAllowed).contains(attachmentId);
   }

   public static boolean match0(Pair<ResourceLocation, ResourceLocation> record) {
      return resolveAllowed((ResourceLocation)record.getLeft()).contains(record.getRight());
   }

   private static Set<ResourceLocation> resolveAllowed(ResourceLocation gunId) {
      ICommonResourceProvider provider = CommonAssetsManager.get();
      return expand(provider.getAllowAttachmentTags(gunId), null, provider::getAttachmentTags);
   }

   public static boolean matchTag(ResourceLocation tag, ResourceLocation attachmentId) {
      return cache.tagMatchCache().computeIfAbsent(tag, AllowAttachmentTagMatcher::resolveTag).contains(attachmentId);
   }

   public static boolean matchTag0(Pair<ResourceLocation, ResourceLocation> record) {
      return resolveTag((ResourceLocation)record.getLeft()).contains(record.getRight());
   }

   private static Set<ResourceLocation> resolveTag(ResourceLocation tag) {
      ICommonResourceProvider provider = CommonAssetsManager.get();
      return expand(provider.getAttachmentTags(tag), tag, provider::getAttachmentTags);
   }

   static Set<ResourceLocation> expand(Set<String> content, ResourceLocation rootTag, Function<ResourceLocation, Set<String>> getTag) {
      if (content != null && !content.isEmpty()) {
         Set<ResourceLocation> attachments = new HashSet<>();
         Set<ResourceLocation> visited = new HashSet<>();
         if (rootTag != null) {
            visited.add(rootTag);
         }

         ArrayDeque<Iterator<String>> pending = new ArrayDeque<>();
         pending.push(content.iterator());

         while (!pending.isEmpty()) {
            Iterator<String> entries = pending.peek();
            if (!entries.hasNext()) {
               pending.pop();
            } else {
               String entry = entries.next();
               if (entry.startsWith("#")) {
                  ResourceLocation tagId = ResourceLocation.tryParse(entry.substring("#".length()));
                  if (tagId != null && visited.add(tagId)) {
                     Set<String> child = getTag.apply(tagId);
                     if (child != null && !child.isEmpty()) {
                        pending.push(child.iterator());
                     }
                  }
               } else {
                  ResourceLocation id = ResourceLocation.tryParse(entry);
                  if (id != null) {
                     attachments.add(id);
                  }
               }
            }
         }

         return Set.copyOf(attachments);
      } else {
         return Set.of();
      }
   }

   public static void resetCache() {
      cache = new AllowAttachmentTagMatcher.Cache();
   }

   public record Cache(Map<ResourceLocation, Set<ResourceLocation>> allowAttachmentCache, Map<ResourceLocation, Set<ResourceLocation>> tagMatchCache) {
      public Cache() {
         this(new ConcurrentHashMap<>(), new ConcurrentHashMap<>());
      }
   }
}
