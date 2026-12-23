package top.cnpcplus.mixin;

import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import noppes.npcs.api.entity.IPlayer;
import noppes.npcs.api.wrapper.EntityWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import top.cnpcplus.shader.ShaderController;
import top.cnpcplus.shader.ShaderInstance;
import top.cnpcplus.shader.ShaderManager;
import top.cnpcplus.shader.ShaderRuntime;

@Mixin(value = EntityWrapper.class, remap = false)
public class MixinEntityShaderApi {
   @Shadow
   protected Entity entity;

   @Unique
   public ShaderManager getShaderManager() {
      return ShaderRuntime.manager();
   }

   @Unique
   public ShaderController getShaderController() {
      return this.entity instanceof ServerPlayer player
         ? ShaderController.player(player)
         : (this.entity instanceof Player ? ShaderController.local() : ShaderController.entity(this.entity));
   }

   @Unique
   public ShaderInstance playShader(String id) {
      return this.getShaderController().play(id);
   }

   @Unique
   public ShaderInstance playShader(String id, Map<?, ?> options) {
      return this.getShaderController().play(id, options);
   }

   @Unique
   public ShaderInstance playShader(IPlayer player, String id, Map<?, ?> options) {
      return ShaderController.player(player.getMCEntity()).play(id, options);
   }

   @Unique
   public boolean stopShader(String id) {
      return this.getShaderController().stop(id);
   }

   @Unique
   public void stopAllShaders() {
      this.getShaderController().stopAll();
   }

   @Unique
   public ShaderInstance setRenderShader(String id, Map<?, ?> options) {
      return ShaderController.entity(this.entity).play(id, options);
   }

   @Unique
   public ShaderInstance setRenderShader(String id) {
      return this.setRenderShader(id, Map.of());
   }

   @Unique
   public void removeRenderShader() {
      ShaderController.entity(this.entity).clear();
   }
}
