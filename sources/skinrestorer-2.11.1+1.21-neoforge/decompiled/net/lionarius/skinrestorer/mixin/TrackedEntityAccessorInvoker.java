package net.lionarius.skinrestorer.mixin;

import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerPlayerConnection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
public interface TrackedEntityAccessorInvoker {
   @Accessor
   Set<ServerPlayerConnection> getSeenBy();

   @Invoker
   void invokeRemovePlayer(ServerPlayer var1);

   @Invoker
   void invokeUpdatePlayer(ServerPlayer var1);
}
