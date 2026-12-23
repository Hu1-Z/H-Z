package bin.cnpcplus.craftingview.network;

import bin.cnpcplus.follower.network.PacketFollowerDismiss;
import bin.cnpcplus.invpage.network.PacketNpcInvPage;
import bin.cnpcplus.linked.network.PacketLinkedScriptSync;
import bin.cnpcplus.linked.network.PacketLinkedScriptSyncQuery;
import bin.cnpcplus.linked.network.PacketLinkedScriptSyncState;
import bin.cnpcplus.smelting.network.PacketSmeltingAction;
import bin.cnpcplus.smelting.network.PacketSmeltingSync;
import bin.cnpcplus.trader.network.PacketTraderPage;
import bin.cnpcplus.trader.network.PacketTraderPageSync;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import top.cnpcplus.anvil.network.PacketAnvilRemove;
import top.cnpcplus.anvil.network.PacketAnvilRequestList;
import top.cnpcplus.anvil.network.PacketAnvilSave;
import top.cnpcplus.anvil.network.PacketAnvilSelect;
import top.cnpcplus.anvil.network.PacketAnvilSync;
import top.cnpcplus.anvil.network.PacketOpenAnvilGui;
import top.cnpcplus.bossbar.BossBarPacket;
import top.cnpcplus.clone.ClonePreviewPacket;
import top.cnpcplus.craftingview.RecipeDeltaPacket;
import top.cnpcplus.drop.network.PacketDropRemove;
import top.cnpcplus.drop.network.PacketDropRequestList;
import top.cnpcplus.drop.network.PacketDropSave;
import top.cnpcplus.drop.network.PacketDropSelect;
import top.cnpcplus.drop.network.PacketDropSync;
import top.cnpcplus.drop.network.PacketOpenDropGui;
import top.cnpcplus.questtrigger.network.PacketOpenTriggerGui;
import top.cnpcplus.questtrigger.network.PacketSaveTriggerData;
import top.cnpcplus.shader.ShaderCatalogPacket;
import top.cnpcplus.shader.ShaderPacket;
import top.cnpcplus.smithing.network.PacketOpenSmithingGui;
import top.cnpcplus.smithing.network.PacketSmithingRemove;
import top.cnpcplus.smithing.network.PacketSmithingRequestList;
import top.cnpcplus.smithing.network.PacketSmithingSave;
import top.cnpcplus.smithing.network.PacketSmithingSelect;
import top.cnpcplus.smithing.network.PacketSmithingSync;
import top.cnpcplus.station.StationPacket;
import top.cnpcplus.transport.network.PacketTransportImageChunk;
import top.cnpcplus.transport.network.PacketTransportImageRequest;
import top.cnpcplus.transport.network.PacketTransportImageResponse;
import top.cnpcplus.transport.network.PacketTransportImageUpload;
import top.cnpcplus.transport.network.PacketTransportMetaRequest;
import top.cnpcplus.transport.network.PacketTransportMetaResponse;
import top.cnpcplus.transport.network.PacketTransportMetaSave;
import top.cnpcplus.transport.network.PacketTransportTravel;
import top.cnpcplus.villagertrade.network.PacketEditInventoryCommit;
import top.cnpcplus.wand.network.WandNpcPacket;

public final class CraftingViewNetwork {
   private CraftingViewNetwork() {
   }

   public static void register(IEventBus modBus) {
      modBus.addListener(CraftingViewNetwork::onRegister);
   }

   private static void onRegister(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("cnpcplus").versioned("1").optional();
      registrar.playToServer(PacketCarpentryRequestList.TYPE, PacketCarpentryRequestList.STREAM_CODEC, PacketCarpentryRequestList::handle);
      registrar.playToClient(PacketCarpentryRecipe.TYPE, PacketCarpentryRecipe.STREAM_CODEC, PacketCarpentryRecipe::handle);
      registrar.playToServer(PacketSaveTriggerData.TYPE, PacketSaveTriggerData.STREAM_CODEC, PacketSaveTriggerData::handle);
      registrar.playToClient(PacketOpenTriggerGui.TYPE, PacketOpenTriggerGui.STREAM_CODEC, PacketOpenTriggerGui::handle);
      registrar.playToClient(RecipeDeltaPacket.TYPE, RecipeDeltaPacket.STREAM_CODEC, RecipeDeltaPacket::handle);
      registrar.playToClient(ShaderPacket.TYPE, ShaderPacket.STREAM_CODEC, ShaderPacket::handle);
      registrar.playToServer(ShaderCatalogPacket.TYPE, ShaderCatalogPacket.STREAM_CODEC, ShaderCatalogPacket::handle);
      registrar.playToServer(StationPacket.TYPE, StationPacket.STREAM_CODEC, StationPacket::handle);
      registrar.playToClient(StationPacket.Sync.TYPE, StationPacket.Sync.STREAM_CODEC, StationPacket.Sync::handle);
      registrar.playToServer(WandNpcPacket.TYPE, WandNpcPacket.STREAM_CODEC, WandNpcPacket::handle);
      registrar.playToClient(WandNpcPacket.Snapshot.TYPE, WandNpcPacket.Snapshot.STREAM_CODEC, WandNpcPacket.Snapshot::handle);
      registrar.playToClient(WandNpcPacket.FreezeState.TYPE, WandNpcPacket.FreezeState.STREAM_CODEC, WandNpcPacket.FreezeState::handle);
      registrar.playToServer(ClonePreviewPacket.TYPE, ClonePreviewPacket.STREAM_CODEC, ClonePreviewPacket::handle);
      registrar.playToClient(ClonePreviewPacket.Snapshot.TYPE, ClonePreviewPacket.Snapshot.STREAM_CODEC, ClonePreviewPacket.Snapshot::handle);
      registrar.playToClient(BossBarPacket.TYPE, BossBarPacket.STREAM_CODEC, BossBarPacket::handle);
      registrar.playToServer(PacketFillCraftingGrid.TYPE, PacketFillCraftingGrid.STREAM_CODEC, PacketFillCraftingGrid::handle);
      registrar.playToServer(PacketTraderPage.TYPE, PacketTraderPage.STREAM_CODEC, PacketTraderPage::handle);
      registrar.playToServer(PacketNpcInvPage.TYPE, PacketNpcInvPage.STREAM_CODEC, PacketNpcInvPage::handle);
      registrar.playToServer(PacketFollowerDismiss.TYPE, PacketFollowerDismiss.STREAM_CODEC, PacketFollowerDismiss::handle);
      registrar.playToClient(PacketTraderPageSync.TYPE, PacketTraderPageSync.STREAM_CODEC, PacketTraderPageSync::handle);
      registrar.playToServer(PacketSmeltingAction.TYPE, PacketSmeltingAction.STREAM_CODEC, PacketSmeltingAction::handle);
      registrar.playToClient(PacketSmeltingSync.TYPE, PacketSmeltingSync.STREAM_CODEC, PacketSmeltingSync::handle);
      registrar.playToServer(PacketOpenAnvilGui.TYPE, PacketOpenAnvilGui.STREAM_CODEC, PacketOpenAnvilGui::handle);
      registrar.playToServer(PacketAnvilSave.TYPE, PacketAnvilSave.STREAM_CODEC, PacketAnvilSave::handle);
      registrar.playToServer(PacketAnvilRemove.TYPE, PacketAnvilRemove.STREAM_CODEC, PacketAnvilRemove::handle);
      registrar.playToClient(PacketAnvilSync.TYPE, PacketAnvilSync.STREAM_CODEC, PacketAnvilSync::handle);
      registrar.playToServer(PacketAnvilRequestList.TYPE, PacketAnvilRequestList.STREAM_CODEC, PacketAnvilRequestList::handle);
      registrar.playToServer(PacketAnvilSelect.TYPE, PacketAnvilSelect.STREAM_CODEC, PacketAnvilSelect::handle);
      registrar.playToServer(PacketOpenSmithingGui.TYPE, PacketOpenSmithingGui.STREAM_CODEC, PacketOpenSmithingGui::handle);
      registrar.playToServer(PacketSmithingSave.TYPE, PacketSmithingSave.STREAM_CODEC, PacketSmithingSave::handle);
      registrar.playToServer(PacketSmithingRemove.TYPE, PacketSmithingRemove.STREAM_CODEC, PacketSmithingRemove::handle);
      registrar.playToClient(PacketSmithingSync.TYPE, PacketSmithingSync.STREAM_CODEC, PacketSmithingSync::handle);
      registrar.playToServer(PacketSmithingRequestList.TYPE, PacketSmithingRequestList.STREAM_CODEC, PacketSmithingRequestList::handle);
      registrar.playToServer(PacketSmithingSelect.TYPE, PacketSmithingSelect.STREAM_CODEC, PacketSmithingSelect::handle);
      registrar.playToServer(PacketOpenDropGui.TYPE, PacketOpenDropGui.STREAM_CODEC, PacketOpenDropGui::handle);
      registrar.playToServer(PacketDropSave.TYPE, PacketDropSave.STREAM_CODEC, PacketDropSave::handle);
      registrar.playToServer(PacketDropRemove.TYPE, PacketDropRemove.STREAM_CODEC, PacketDropRemove::handle);
      registrar.playToClient(PacketDropSync.TYPE, PacketDropSync.STREAM_CODEC, PacketDropSync::handle);
      registrar.playToServer(PacketDropRequestList.TYPE, PacketDropRequestList.STREAM_CODEC, PacketDropRequestList::handle);
      registrar.playToServer(PacketDropSelect.TYPE, PacketDropSelect.STREAM_CODEC, PacketDropSelect::handle);
      registrar.playToServer(PacketTransportMetaRequest.TYPE, PacketTransportMetaRequest.STREAM_CODEC, (packet, context) -> packet.handle(context));
      registrar.playToClient(PacketTransportMetaResponse.TYPE, PacketTransportMetaResponse.STREAM_CODEC, (packet, context) -> packet.handle(context));
      registrar.playToServer(PacketTransportMetaSave.TYPE, PacketTransportMetaSave.STREAM_CODEC, (packet, context) -> packet.handle(context));
      registrar.playToServer(PacketTransportTravel.TYPE, PacketTransportTravel.STREAM_CODEC, PacketTransportTravel::handle);
      registrar.playToServer(PacketTransportImageRequest.TYPE, PacketTransportImageRequest.STREAM_CODEC, (packet, context) -> packet.handle(context));
      registrar.playToClient(PacketTransportImageResponse.TYPE, PacketTransportImageResponse.STREAM_CODEC, (packet, context) -> packet.handle(context));
      registrar.playToServer(PacketTransportImageUpload.TYPE, PacketTransportImageUpload.STREAM_CODEC, (packet, context) -> packet.handle(context));
      registrar.playToServer(PacketTransportImageChunk.TYPE, PacketTransportImageChunk.STREAM_CODEC, (packet, context) -> packet.handle(context));
      registrar.playToServer(PacketEditInventoryCommit.TYPE, PacketEditInventoryCommit.STREAM_CODEC, PacketEditInventoryCommit::handle);
      registrar.playToServer(PacketLinkedScriptSync.TYPE, PacketLinkedScriptSync.STREAM_CODEC, PacketLinkedScriptSync::handle);
      registrar.playToServer(PacketLinkedScriptSyncQuery.TYPE, PacketLinkedScriptSyncQuery.STREAM_CODEC, PacketLinkedScriptSyncQuery::handle);
      registrar.playToClient(PacketLinkedScriptSyncState.TYPE, PacketLinkedScriptSyncState.STREAM_CODEC, PacketLinkedScriptSyncState::handle);
   }
}
