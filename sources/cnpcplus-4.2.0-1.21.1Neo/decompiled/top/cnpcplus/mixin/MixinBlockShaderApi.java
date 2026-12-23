package top.cnpcplus.mixin;

import java.util.Map;
import net.minecraft.core.BlockPos;
import noppes.npcs.api.IWorld;
import noppes.npcs.api.entity.IPlayer;
import noppes.npcs.api.wrapper.BlockWrapper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import top.cnpcplus.shader.ShaderController;
import top.cnpcplus.shader.ShaderInstance;
import top.cnpcplus.shader.ShaderManager;
import top.cnpcplus.shader.ShaderRuntime;

@Mixin(value = BlockWrapper.class, remap = false)
public class MixinBlockShaderApi {
   @Shadow
   @Final
   protected IWorld level;
   @Shadow
   @Final
   protected BlockPos pos;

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
   public ShaderInstance setRenderShader(String id, Map<?, ?> options) {
      return ShaderController.block(this.level.getMCLevel(), this.pos).play(id, options);
   }

   @Unique
   public ShaderInstance setRenderShader(String id) {
      return this.setRenderShader(id, Map.of());
   }

   @Unique
   public void removeRenderShader() {
      ShaderController.block(this.level.getMCLevel(), this.pos).clear();
   }
}
