package bin.cnpcplus.mixin.font;

import noppes.npcs.shared.client.util.TrueTypeFont;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = TrueTypeFont.class, remap = false)
public class MixinTrueTypeFontAtlas {
   @Redirect(method = "getOrCreateGlyph", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glTexParameteri(III)V"), require = 1)
   private void cnpcplus$fixGlyphTextureWrap(int target, int pname, int param) {
      GL11.glTexParameteri(target, pname, param);
      if (target == 3553 && pname == 10240) {
         GL11.glTexParameteri(3553, 10242, 33071);
         GL11.glTexParameteri(3553, 10243, 33071);
      }
   }
}
