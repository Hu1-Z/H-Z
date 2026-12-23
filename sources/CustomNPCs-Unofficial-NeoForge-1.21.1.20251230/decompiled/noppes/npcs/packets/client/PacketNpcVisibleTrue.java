package noppes.npcs.packets.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.NBTTags;
import noppes.npcs.shared.common.PacketBasic;

public class PacketNpcVisibleTrue extends PacketBasic {
   private final ClientboundAddEntityPacket pkt;
   private final int id;

   public PacketNpcVisibleTrue(Entity entity) {
      this.id = entity.getId();
      this.pkt = new ClientboundAddEntityPacket(entity, 0, entity.blockPosition());
   }

   public PacketNpcVisibleTrue(int id, ClientboundAddEntityPacket pkt) {
      this.id = id;
      this.pkt = pkt;
   }

   public static void encode(PacketNpcVisibleTrue msg, FriendlyByteBuf buf) {
      RegistryFriendlyByteBuf buff = new RegistryFriendlyByteBuf(buf, NBTTags.access.compositeAccess());
      buff.writeInt(msg.id);
      msg.pkt.write(buff);
   }

   public static PacketNpcVisibleTrue decode(FriendlyByteBuf buf) {
      RegistryFriendlyByteBuf buff = new RegistryFriendlyByteBuf(buf, NBTTags.access.compositeAccess());
      return new PacketNpcVisibleTrue(buf.readInt(), new ClientboundAddEntityPacket(buff));
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected void handle() {
      ClientLevel w = Minecraft.getInstance().level;
      Entity entity = w.getEntity(this.id);
      if (entity == null) {
         Minecraft.getInstance().getConnection().handleAddEntity(this.pkt);
      }
   }
}
