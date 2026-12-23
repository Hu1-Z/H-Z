package bincnpc.gun.compat.cnpcplus;

import bincnpc.gun.CNPCGun;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;

public final class LegacyGunStore {
   private LegacyGunStore() {
   }

   public static boolean materialize(CompoundTag tag, File worldDirectory) {
      if (!tag.contains("CNPCGunStoreId")) {
         return true;
      }

      if (!tag.contains("CNPCGunData", 10)) {
         try {
            String raw = tag.getString("CNPCGunStoreId");
            UUID id = UUID.fromString(raw);
            if (!id.toString().equalsIgnoreCase(raw)) {
               throw new IOException("invalid legacy store ID");
            }

            try (InputStream input = Files.newInputStream(new File(worldDirectory, "data/cnpcplus/cnpcgun/" + id + ".dat").toPath())) {
               CompoundTag root = NbtIo.readCompressed(input, NbtAccounter.create(8388608L));
               if (!root.getCompound("Data").contains("CNPCGunData", 10)) {
                  throw new IOException("missing gun data");
               }

               tag.put("CNPCGunData", root.getCompound("Data").getCompound("CNPCGunData").copy());
            }
         } catch (IOException | IllegalArgumentException e) {
            CNPCGun.LOGGER.error("CNPC Gun legacy store {} could not be imported; reference retained", tag.getString("CNPCGunStoreId"), e);
            return false;
         }
      }

      tag.remove("CNPCGunStoreId");
      tag.remove("CNPCGunStoreState");
      return true;
   }
}
