package top.cnpcplus.mixin;

import noppes.npcs.api.wrapper.WrapperNpcAPI;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import top.cnpcplus.shader.ShaderController;
import top.cnpcplus.shader.ShaderManager;
import top.cnpcplus.shader.ShaderRuntime;

@Mixin(value = WrapperNpcAPI.class, remap = false)
public class MixinShaderApi {
   @Unique
   public ShaderManager getShaderManager() {
      return ShaderRuntime.manager();
   }

   @Unique
   public ShaderController getShaderController() {
      if (!ShaderRuntime.client()) {
         throw new IllegalStateException("Use player.getShaderController() on the server");
      } else {
         return ShaderController.local();
      }
   }
}
