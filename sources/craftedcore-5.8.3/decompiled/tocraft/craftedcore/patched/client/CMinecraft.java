package tocraft.craftedcore.patched.client;

import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CMinecraft {
   public static UUID getLocalPlayerUUID() {
      return Minecraft.getInstance().getUser().getProfileId();
   }

   public static boolean isLocalPlayer(UUID playerId) {
      return playerId == getLocalPlayerUUID();
   }
}
