package top.cnpcplus.shader.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

final class ScriptShaderResources implements ResourceManager {
   private static final String BLIT = "cnpcplus:script_blit";
   private static final ResourceLocation BLIT_JSON = ResourceLocation.fromNamespaceAndPath("cnpcplus", "shaders/program/script_blit.json");
   private final ResourceManager delegate;

   ScriptShaderResources(ResourceManager delegate) {
      this.delegate = delegate;
   }

   private static ResourceLocation resolve(ResourceLocation id) {
      return id.getNamespace().equals("minecraft") && id.getPath().equals("shaders/program/blit.json") ? BLIT_JSON : id;
   }

   private static Resource adapt(ResourceLocation id, Resource resource) {
      return id.getPath().startsWith("shaders/program/") && id.getPath().endsWith(".json") ? new Resource(resource.source(), () -> {
         JsonObject json;
         try (Reader reader = resource.openAsReader()) {
            json = JsonParser.parseReader(reader).getAsJsonObject();
         }

         for (String stage : new String[]{"vertex", "fragment"}) {
            if (json.has(stage)) {
               String name = json.get(stage).getAsString();
               if (name.equals("blit") || name.equals("minecraft:blit")) {
                  json.addProperty(stage, "cnpcplus:script_blit");
               }
            }
         }

         return new ByteArrayInputStream(json.toString().getBytes(StandardCharsets.UTF_8));
      }, resource::metadata) : resource;
   }

   public Optional<Resource> getResource(ResourceLocation id) {
      ResourceLocation resolved = resolve(id);
      return this.delegate.getResource(resolved).map(resource -> adapt(resolved, resource));
   }

   public List<Resource> getResourceStack(ResourceLocation id) {
      ResourceLocation resolved = resolve(id);
      return this.delegate.getResourceStack(resolved).stream().map(resource -> adapt(resolved, resource)).toList();
   }

   public Set<String> getNamespaces() {
      return this.delegate.getNamespaces();
   }

   public Stream<PackResources> listPacks() {
      return this.delegate.listPacks();
   }

   public Map<ResourceLocation, Resource> listResources(String path, Predicate<ResourceLocation> filter) {
      return this.delegate.listResources(path, filter);
   }

   public Map<ResourceLocation, List<Resource>> listResourceStacks(String path, Predicate<ResourceLocation> filter) {
      return this.delegate.listResourceStacks(path, filter);
   }
}
