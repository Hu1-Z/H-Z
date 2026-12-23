package bin.cnpcplus.mixin.util;

import java.io.File;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import noppes.npcs.CustomNpcs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CustomNpcs.class, remap = false)
public class MixinCustomNpcsDirCache {
   @Shadow(remap = false)
   public static MinecraftServer Server;
   @Unique
   private static volatile File cnpcplus$cachedWorldDir;

   @Inject(method = "getLevelSaveDirectory(Ljava/lang/String;)Ljava/io/File;", at = @At("HEAD"), remap = false, cancellable = true)
   private static void cnpcplus$useCachedDir(String s, CallbackInfoReturnable<File> cir) {
      if (Server != null) {
         try {
            cnpcplus$cachedWorldDir = Server.getWorldPath(new LevelResource("customnpcs")).toFile();
         } catch (Exception var4) {
         }
      } else {
         File base = cnpcplus$cachedWorldDir;
         if (base != null) {
            File dir = s != null ? new File(base, s) : base;
            if (!dir.exists()) {
               dir.mkdirs();
            }

            cir.setReturnValue(dir);
         }
      }
   }
}
