package net.geforcemods.securitycraft.network.server;

import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.blockentities.SonicSecuritySystemBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class SyncSSSSettingsOnServer implements CustomPacketPayload {
   public static final Type<SyncSSSSettingsOnServer> TYPE = new Type(SecurityCraft.resLoc("sync_sss_settings_on_server"));
   public static final StreamCodec<RegistryFriendlyByteBuf, SyncSSSSettingsOnServer> STREAM_CODEC = new StreamCodec<RegistryFriendlyByteBuf, SyncSSSSettingsOnServer>() {
      public SyncSSSSettingsOnServer decode(RegistryFriendlyByteBuf buf) {
         BlockPos pos = buf.readBlockPos();
         SyncSSSSettingsOnServer.DataType dataType = (SyncSSSSettingsOnServer.DataType)buf.readEnum(SyncSSSSettingsOnServer.DataType.class);
         return dataType == SyncSSSSettingsOnServer.DataType.REMOVE_POS
            ? new SyncSSSSettingsOnServer(pos, dataType, buf.readGlobalPos())
            : new SyncSSSSettingsOnServer(pos, dataType);
      }

      public void encode(RegistryFriendlyByteBuf buf, SyncSSSSettingsOnServer packet) {
         buf.writeBlockPos(packet.pos);
         buf.writeEnum(packet.dataType);
         if (packet.dataType == SyncSSSSettingsOnServer.DataType.REMOVE_POS) {
            buf.writeGlobalPos(packet.posToRemove);
         }
      }
   };
   private BlockPos pos;
   private SyncSSSSettingsOnServer.DataType dataType;
   private GlobalPos posToRemove;

   public SyncSSSSettingsOnServer() {
   }

   public SyncSSSSettingsOnServer(BlockPos pos, SyncSSSSettingsOnServer.DataType dataType) {
      this(pos, dataType, null);
   }

   public SyncSSSSettingsOnServer(BlockPos pos, SyncSSSSettingsOnServer.DataType dataType, GlobalPos posToRemove) {
      this.pos = pos;
      this.dataType = dataType;
      this.posToRemove = posToRemove;
   }

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public void handle(IPayloadContext ctx) {
      Player player = ctx.player();
      Level level = player.level();
      if (!player.isSpectator() && level.getBlockEntity(this.pos) instanceof SonicSecuritySystemBlockEntity sss && sss.isOwnedBy(player)) {
         switch (this.dataType) {
            case POWER_ON:
               sss.setActive(true);
               break;
            case POWER_OFF:
               sss.setActive(false);
               if (sss.isRecording()) {
                  sss.setRecording(false);
               }
               break;
            case SOUND_ON:
               sss.setPings(true);
               break;
            case SOUND_OFF:
               sss.setPings(false);
               break;
            case RECORDING_ON:
               sss.setRecording(true);
               break;
            case RECORDING_OFF:
               sss.setRecording(false);
               break;
            case CLEAR_NOTES:
               sss.clearNotes();
               break;
            case REMOVE_POS:
               sss.delink(this.posToRemove, false);
               break;
            case INVERT_FUNCTIONALITY:
               sss.setDisableBlocksWhenTuneIsPlayed(!sss.disablesBlocksWhenTuneIsPlayed());
         }

         sss.setChanged();
      }
   }

   public enum DataType {
      POWER_ON,
      POWER_OFF,
      SOUND_ON,
      SOUND_OFF,
      RECORDING_ON,
      RECORDING_OFF,
      CLEAR_NOTES,
      REMOVE_POS,
      INVERT_FUNCTIONALITY;
   }
}
