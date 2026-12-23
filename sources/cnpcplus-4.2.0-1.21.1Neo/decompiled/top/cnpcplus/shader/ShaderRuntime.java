package top.cnpcplus.shader;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.util.thread.SidedThreadGroups;
import top.cnpcplus.shader.client.ClientShaders;

public final class ShaderRuntime {
   private ShaderRuntime() {
   }

   public static boolean client() {
      return Thread.currentThread().getThreadGroup() != SidedThreadGroups.SERVER && FMLEnvironment.dist == Dist.CLIENT;
   }

   public static ShaderManager manager() {
      return client() ? ClientShaders.MANAGER : ShaderManager.SERVER;
   }

   public static boolean isLoaded(String id) {
      return client() && ClientShaders.isLoaded(id);
   }

   public static boolean load(String id) {
      return client() && ClientShaders.load(id);
   }

   public static boolean unload(String id) {
      return client() && ClientShaders.unload(id);
   }

   public static boolean reload(String id) {
      return client() && ClientShaders.reload(id);
   }

   public static void reloadAll() {
      if (client()) {
         ClientShaders.reloadAll();
      }
   }

   public static String[] loaded() {
      return client() ? ClientShaders.loaded() : new String[0];
   }
}
