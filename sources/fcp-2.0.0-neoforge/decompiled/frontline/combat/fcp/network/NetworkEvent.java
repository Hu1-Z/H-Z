package frontline.combat.fcp.network;

import java.util.concurrent.CompletableFuture;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

public final class NetworkEvent {
   private NetworkEvent() {
   }

   public static final class Context {
      private final IPayloadContext context;

      Context(IPayloadContext context) {
         this.context = context;
      }

      public CompletableFuture<Void> enqueueWork(Runnable work) {
         return this.context.enqueueWork(work);
      }

      @Nullable
      public ServerPlayer getSender() {
         return this.context.player() instanceof ServerPlayer player ? player : null;
      }

      public void setPacketHandled(boolean handled) {
      }
   }
}
