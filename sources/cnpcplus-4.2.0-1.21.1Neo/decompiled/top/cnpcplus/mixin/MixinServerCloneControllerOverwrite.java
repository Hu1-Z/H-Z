package top.cnpcplus.mixin;

import java.io.File;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.controllers.ServerCloneController;
import noppes.npcs.util.NBTJsonUtil;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.clone.ClonePreviewData;

@Mixin(value = ServerCloneController.class, remap = false)
public abstract class MixinServerCloneControllerOverwrite {
   @Shadow
   public long lastLoaded;

   @Shadow
   public abstract File getDir();

   @Shadow
   public abstract void saveClone(int var1, String var2, CompoundTag var3);

   @Shadow
   private Map<Integer, Map<String, CompoundTag>> loadOldClones(File file) throws Exception {
      throw new AssertionError();
   }

   @Inject(method = "loadClones", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$migrateWithoutDeletingSource(CallbackInfo ci) {
      ci.cancel();
      File source = new File(this.getDir(), "../clonednpcs.dat");
      if (source.isFile()) {
         try {
            Map<Integer, Map<String, CompoundTag>> clones = this.loadOldClones(source);

            for (Entry<Integer, Map<String, CompoundTag>> tab : clones.entrySet()) {
               for (Entry<String, CompoundTag> entry : tab.getValue().entrySet()) {
                  if (!new File(new File(this.getDir(), tab.getKey().toString()), entry.getKey() + ".json").isFile()) {
                     long before = this.lastLoaded;
                     this.saveClone(tab.getKey(), entry.getKey(), entry.getValue());
                     if (this.lastLoaded == before) {
                        return;
                     }
                  }
               }
            }

            File archive = new File(source.getParentFile(), "clonednpcs.dat_old");
            if (archive.exists()) {
               archive = new File(source.getParentFile(), "clonednpcs-" + UUID.randomUUID() + ".dat_old");
            }

            Files.move(source.toPath(), archive.toPath());
         } catch (Exception e) {
            LoggerFactory.getLogger("cnpcplus").error("[clone] 旧克隆迁移未完成；原文件保留", e);
         }
      }
   }

   @Inject(method = "saveClone", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$verifiedSave(int tab, String name, CompoundTag compound, CallbackInfo ci) {
      ci.cancel();

      try {
         if (!ClonePreviewData.validSelection(tab, name) || compound == null) {
            throw new IllegalArgumentException("invalid clone name/tab/data");
         }

         Path root = this.getDir().toPath().toRealPath();
         Path directory = Files.createDirectories(root.resolve(Integer.toString(tab))).toRealPath();
         if (!directory.getParent().equals(root)) {
            throw new IOException("clone tab outside directory");
         }

         Path file = directory.resolve(name + ".json");
         Path temp = Files.createTempFile(directory, "cnpcplus-clone-", ".tmp");
         CompoundTag saved = compound.copy();

         try {
            NBTJsonUtil.SaveFile(temp.toFile(), saved);
            if (!ClonePreviewData.readSaved(temp.toFile()).equals(saved)) {
               throw new IOException("clone verification failed");
            }

            try {
               Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException unsupported) {
               Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
         } finally {
            Files.deleteIfExists(temp);
         }

         this.lastLoaded = Math.max(System.currentTimeMillis(), this.lastLoaded + 1L);
      } catch (Exception e) {
         LoggerFactory.getLogger("cnpcplus").error("[clone] 克隆保存失败；旧文件和更新时间保留", e);
      }
   }

   @Redirect(
      method = "getCloneData",
      at = @At(value = "INVOKE", target = "Lnoppes/npcs/util/NBTJsonUtil;LoadFile(Ljava/io/File;)Lnet/minecraft/nbt/CompoundTag;"),
      require = 1
   )
   private CompoundTag cnpcplus$readWithoutTruncation(File file) throws IOException {
      return ClonePreviewData.readSaved(file);
   }
}
