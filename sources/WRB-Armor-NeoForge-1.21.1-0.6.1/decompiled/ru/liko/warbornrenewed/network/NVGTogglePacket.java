package ru.liko.warbornrenewed.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import ru.liko.warbornrenewed.Warbornrenewed;
import ru.liko.warbornrenewed.content.armorset.WarbornArmorItem;
import ru.liko.warbornrenewed.sound.WarbornSoundPlayer;

public record NVGTogglePacket(boolean nvgDown) implements CustomPacketPayload {
   public static final Type<NVGTogglePacket> TYPE = new Type(Warbornrenewed.id("nvg_toggle"));
   public static final StreamCodec<RegistryFriendlyByteBuf, NVGTogglePacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.BOOL, NVGTogglePacket::nvgDown, NVGTogglePacket::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(NVGTogglePacket packet, IPayloadContext context) {
      context.enqueueWork(() -> {
         if (context.player() instanceof ServerPlayer player) {
            ItemStack helmet = player.getInventory().getArmor(3);
            if (!helmet.isEmpty() && helmet.getItem() instanceof WarbornArmorItem armorItem) {
               boolean supportsNVG = armorItem.hasVisionCapability("nvg");
               boolean supportsThermal = armorItem.hasVisionCapability("thermal");
               if (supportsNVG || supportsThermal) {
                  WarbornArmorItem.setNVGDown(helmet, packet.nvgDown());
                  player.getInventory().setChanged();
                  player.setItemSlot(EquipmentSlot.HEAD, helmet);
                  WarbornSoundPlayer.playVisionToggle(player, helmet, packet.nvgDown());
               }
            }
         }
      });
   }
}
