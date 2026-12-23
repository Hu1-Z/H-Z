package top.cnpcplus.mixin;

import java.util.Map;
import noppes.npcs.api.entity.IPlayer;
import noppes.npcs.api.wrapper.ItemScriptedWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import top.cnpcplus.shader.ShaderController;
import top.cnpcplus.shader.ShaderInstance;
import top.cnpcplus.shader.ShaderManager;
import top.cnpcplus.shader.ShaderRuntime;

@Mixin(value = ItemScriptedWrapper.class, remap = false)
public class MixinItemShaderApi {
   @Unique
   public ShaderManager getShaderManager() {
      return ShaderRuntime.manager();
   }

   @Unique
   public ShaderController getShaderController(IPlayer player) {
      return ShaderController.player(player.getMCEntity());
   }

   @Unique
   public ShaderInstance playShader(IPlayer player, String id, Map<?, ?> options) {
      return this.getShaderController(player).play(id, options);
   }

   @Unique
   public boolean stopShader(IPlayer player, String id) {
      return this.getShaderController(player).stop(id);
   }

   @Unique
   public ShaderInstance setRenderShader(IPlayer player, String id, Map<?, ?> options) {
      return ShaderController.item(((ItemScriptedWrapper)this).getMCItemStack(), player.getMCEntity()).play(id, options);
   }

   @Unique
   public void removeRenderShader(IPlayer player) {
      ShaderController.item(((ItemScriptedWrapper)this).getMCItemStack(), player.getMCEntity()).clear();
   }
}
