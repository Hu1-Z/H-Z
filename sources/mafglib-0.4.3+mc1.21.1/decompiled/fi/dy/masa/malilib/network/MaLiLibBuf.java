package fi.dy.masa.malilib.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;

public class MaLiLibBuf extends FriendlyByteBuf {
   public MaLiLibBuf(ByteBuf parent) {
      super(parent);
   }
}
