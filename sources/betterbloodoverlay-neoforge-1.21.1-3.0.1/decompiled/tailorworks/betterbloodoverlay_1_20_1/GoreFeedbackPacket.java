package tailorworks.betterbloodoverlay_1_20_1;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class GoreFeedbackPacket implements CustomPacketPayload {
   public static final Type<GoreFeedbackPacket> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("betterbloodoverlay_1_20_1", "gorefeedbackpacket"));
   public static final StreamCodec<FriendlyByteBuf, GoreFeedbackPacket> STREAM_CODEC = StreamCodec.of((buf, m) -> encode(m, buf), GoreFeedbackPacket::decode);
   final float strength;

   public Type<GoreFeedbackPacket> type() {
      return TYPE;
   }

   public GoreFeedbackPacket(float strength) {
      this.strength = strength;
   }

   public static void encode(GoreFeedbackPacket m, FriendlyByteBuf buf) {
      buf.writeFloat(m.strength);
   }

   public static GoreFeedbackPacket decode(FriendlyByteBuf buf) {
      return new GoreFeedbackPacket(buf.readFloat());
   }

   public static void handle(GoreFeedbackPacket m, IPayloadContext ctx) {
      ctx.enqueueWork(() -> {
         if (BloodVisuals.meleeKillFeedback()) {
            HudBloodOverlay.triggerBloodyHands(m.strength);
            LocalPlayer p = Minecraft.getInstance().player;
            if (p != null) {
               boolean left = p.getMainArm() == HumanoidArm.LEFT;
               WoundStore.addHandSmear(left, m.strength);
            }
         }
      });
   }
}
