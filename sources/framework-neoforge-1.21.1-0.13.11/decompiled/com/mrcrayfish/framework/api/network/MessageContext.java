package com.mrcrayfish.framework.api.network;

import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

public abstract class MessageContext {
   private final PacketFlow flow;
   @Nullable
   private final Player player;
   private Object reply;

   public MessageContext(PacketFlow flow, @Nullable Player player) {
      this.flow = flow;
      this.player = player;
   }

   @Nullable
   public PacketFlow getFlow() {
      return this.flow;
   }

   public void reply(Object reply) {
      this.reply = reply;
   }

   public Optional<Object> getReply() {
      return Optional.ofNullable(this.reply);
   }

   public Optional<Player> getPlayer() {
      return Optional.ofNullable(this.player);
   }

   public abstract void setHandled(boolean var1);

   public abstract void execute(Runnable var1);

   public abstract void disconnect(Component var1);
}
