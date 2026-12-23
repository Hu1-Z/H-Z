package noppes.npcs.packets;

import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import noppes.npcs.CustomNpcs;
import noppes.npcs.packets.client.PacketAchievement;
import noppes.npcs.packets.client.PacketChat;
import noppes.npcs.packets.client.PacketChatBubble;
import noppes.npcs.packets.client.PacketConfigFont;
import noppes.npcs.packets.client.PacketDialog;
import noppes.npcs.packets.client.PacketDialogDummy;
import noppes.npcs.packets.client.PacketEyeBlink;
import noppes.npcs.packets.client.PacketGuiCloneOpen;
import noppes.npcs.packets.client.PacketGuiClose;
import noppes.npcs.packets.client.PacketGuiComponentUpdate;
import noppes.npcs.packets.client.PacketGuiData;
import noppes.npcs.packets.client.PacketGuiError;
import noppes.npcs.packets.client.PacketGuiOpen;
import noppes.npcs.packets.client.PacketGuiParts;
import noppes.npcs.packets.client.PacketGuiScrollData;
import noppes.npcs.packets.client.PacketGuiScrollList;
import noppes.npcs.packets.client.PacketGuiScrollSelected;
import noppes.npcs.packets.client.PacketGuiUpdate;
import noppes.npcs.packets.client.PacketHideAllOverlays;
import noppes.npcs.packets.client.PacketItemUpdate;
import noppes.npcs.packets.client.PacketMarkData;
import noppes.npcs.packets.client.PacketNpcDelete;
import noppes.npcs.packets.client.PacketNpcEdit;
import noppes.npcs.packets.client.PacketNpcRole;
import noppes.npcs.packets.client.PacketNpcRotationUpdate;
import noppes.npcs.packets.client.PacketNpcUpdate;
import noppes.npcs.packets.client.PacketNpcVisibleFalse;
import noppes.npcs.packets.client.PacketNpcVisibleTrue;
import noppes.npcs.packets.client.PacketOverlayHide;
import noppes.npcs.packets.client.PacketOverlayShow;
import noppes.npcs.packets.client.PacketParticle;
import noppes.npcs.packets.client.PacketPlayMusic;
import noppes.npcs.packets.client.PacketPlaySound;
import noppes.npcs.packets.client.PacketQuestCompletion;
import noppes.npcs.packets.client.PacketSoundGUIOpen;
import noppes.npcs.packets.client.PacketSync;
import noppes.npcs.packets.client.PacketSyncRemove;
import noppes.npcs.packets.client.PacketSyncSkin;
import noppes.npcs.packets.client.PacketSyncUpdate;
import noppes.npcs.packets.client.PacketUpdatePhysics;
import noppes.npcs.packets.server.SPacketBankGet;
import noppes.npcs.packets.server.SPacketBankRemove;
import noppes.npcs.packets.server.SPacketBankSave;
import noppes.npcs.packets.server.SPacketBankUnlock;
import noppes.npcs.packets.server.SPacketBankUpgrade;
import noppes.npcs.packets.server.SPacketBanksGet;
import noppes.npcs.packets.server.SPacketBanksSlotOpen;
import noppes.npcs.packets.server.SPacketCloneList;
import noppes.npcs.packets.server.SPacketCloneNameCheck;
import noppes.npcs.packets.server.SPacketCloneRemove;
import noppes.npcs.packets.server.SPacketCloneSave;
import noppes.npcs.packets.server.SPacketCompanionOpenInv;
import noppes.npcs.packets.server.SPacketCompanionTalentExp;
import noppes.npcs.packets.server.SPacketCustomGuiButton;
import noppes.npcs.packets.server.SPacketCustomGuiButtonList;
import noppes.npcs.packets.server.SPacketCustomGuiFocusUpdate;
import noppes.npcs.packets.server.SPacketCustomGuiParts;
import noppes.npcs.packets.server.SPacketCustomGuiScrollClick;
import noppes.npcs.packets.server.SPacketCustomGuiSliderUpdate;
import noppes.npcs.packets.server.SPacketCustomGuiSubGuiClosed;
import noppes.npcs.packets.server.SPacketCustomGuiTextUpdate;
import noppes.npcs.packets.server.SPacketDialogCategoryRemove;
import noppes.npcs.packets.server.SPacketDialogCategorySave;
import noppes.npcs.packets.server.SPacketDialogRemove;
import noppes.npcs.packets.server.SPacketDialogSave;
import noppes.npcs.packets.server.SPacketDialogSelected;
import noppes.npcs.packets.server.SPacketDimensionTeleport;
import noppes.npcs.packets.server.SPacketDimensionsGet;
import noppes.npcs.packets.server.SPacketFactionGet;
import noppes.npcs.packets.server.SPacketFactionRemove;
import noppes.npcs.packets.server.SPacketFactionSave;
import noppes.npcs.packets.server.SPacketFactionsGet;
import noppes.npcs.packets.server.SPacketFollowerExtend;
import noppes.npcs.packets.server.SPacketFollowerHire;
import noppes.npcs.packets.server.SPacketFollowerState;
import noppes.npcs.packets.server.SPacketGuiOpen;
import noppes.npcs.packets.server.SPacketLinkedAdd;
import noppes.npcs.packets.server.SPacketLinkedGet;
import noppes.npcs.packets.server.SPacketLinkedRemove;
import noppes.npcs.packets.server.SPacketLinkedSet;
import noppes.npcs.packets.server.SPacketMailSetup;
import noppes.npcs.packets.server.SPacketMenuClose;
import noppes.npcs.packets.server.SPacketMenuGet;
import noppes.npcs.packets.server.SPacketMenuSave;
import noppes.npcs.packets.server.SPacketNaturalSpawnGet;
import noppes.npcs.packets.server.SPacketNaturalSpawnGetAll;
import noppes.npcs.packets.server.SPacketNaturalSpawnRemove;
import noppes.npcs.packets.server.SPacketNaturalSpawnSave;
import noppes.npcs.packets.server.SPacketNbtBookBlockSave;
import noppes.npcs.packets.server.SPacketNbtBookEntitySave;
import noppes.npcs.packets.server.SPacketNpRandomNameSet;
import noppes.npcs.packets.server.SPacketNpcDelete;
import noppes.npcs.packets.server.SPacketNpcDialogRemove;
import noppes.npcs.packets.server.SPacketNpcDialogSet;
import noppes.npcs.packets.server.SPacketNpcDialogsGet;
import noppes.npcs.packets.server.SPacketNpcFactionSet;
import noppes.npcs.packets.server.SPacketNpcJobGet;
import noppes.npcs.packets.server.SPacketNpcJobSave;
import noppes.npcs.packets.server.SPacketNpcJobSpawnerSet;
import noppes.npcs.packets.server.SPacketNpcMarketSet;
import noppes.npcs.packets.server.SPacketNpcRoleCompanionUpdate;
import noppes.npcs.packets.server.SPacketNpcRoleGet;
import noppes.npcs.packets.server.SPacketNpcRoleSave;
import noppes.npcs.packets.server.SPacketNpcTransform;
import noppes.npcs.packets.server.SPacketNpcTransportGet;
import noppes.npcs.packets.server.SPacketOpenParts;
import noppes.npcs.packets.server.SPacketPlayerCloseContainer;
import noppes.npcs.packets.server.SPacketPlayerDataGet;
import noppes.npcs.packets.server.SPacketPlayerDataRemove;
import noppes.npcs.packets.server.SPacketPlayerKeyPressed;
import noppes.npcs.packets.server.SPacketPlayerLeftClicked;
import noppes.npcs.packets.server.SPacketPlayerMailDelete;
import noppes.npcs.packets.server.SPacketPlayerMailGet;
import noppes.npcs.packets.server.SPacketPlayerMailOpen;
import noppes.npcs.packets.server.SPacketPlayerMailRead;
import noppes.npcs.packets.server.SPacketPlayerMailSend;
import noppes.npcs.packets.server.SPacketPlayerSoundPlays;
import noppes.npcs.packets.server.SPacketPlayerTransport;
import noppes.npcs.packets.server.SPacketQuestCategoryRemove;
import noppes.npcs.packets.server.SPacketQuestCategorySave;
import noppes.npcs.packets.server.SPacketQuestCompletionCheck;
import noppes.npcs.packets.server.SPacketQuestCompletionCheckAll;
import noppes.npcs.packets.server.SPacketQuestDialogTitles;
import noppes.npcs.packets.server.SPacketQuestOpen;
import noppes.npcs.packets.server.SPacketQuestRemove;
import noppes.npcs.packets.server.SPacketQuestSave;
import noppes.npcs.packets.server.SPacketRecipeGet;
import noppes.npcs.packets.server.SPacketRecipeRemove;
import noppes.npcs.packets.server.SPacketRecipeSave;
import noppes.npcs.packets.server.SPacketRecipesGet;
import noppes.npcs.packets.server.SPacketRemoteFreeze;
import noppes.npcs.packets.server.SPacketRemoteMenuOpen;
import noppes.npcs.packets.server.SPacketRemoteNpcDelete;
import noppes.npcs.packets.server.SPacketRemoteNpcReset;
import noppes.npcs.packets.server.SPacketRemoteNpcTp;
import noppes.npcs.packets.server.SPacketRemoteNpcsGet;
import noppes.npcs.packets.server.SPacketSceneReset;
import noppes.npcs.packets.server.SPacketSceneStart;
import noppes.npcs.packets.server.SPacketSchematicsStore;
import noppes.npcs.packets.server.SPacketSchematicsTileBuild;
import noppes.npcs.packets.server.SPacketSchematicsTileGet;
import noppes.npcs.packets.server.SPacketSchematicsTileSave;
import noppes.npcs.packets.server.SPacketSchematicsTileSet;
import noppes.npcs.packets.server.SPacketScriptGet;
import noppes.npcs.packets.server.SPacketScriptSave;
import noppes.npcs.packets.server.SPacketTileEntityGet;
import noppes.npcs.packets.server.SPacketTileEntitySave;
import noppes.npcs.packets.server.SPacketToolMobSpawner;
import noppes.npcs.packets.server.SPacketToolMounter;
import noppes.npcs.packets.server.SPacketTransportCategoriesGet;
import noppes.npcs.packets.server.SPacketTransportCategoryRemove;
import noppes.npcs.packets.server.SPacketTransportCategorySave;
import noppes.npcs.packets.server.SPacketTransportGet;
import noppes.npcs.packets.server.SPacketTransportRemove;
import noppes.npcs.packets.server.SPacketTransportSave;
import noppes.npcs.shared.common.PacketBasic;
import org.apache.logging.log4j.util.TriConsumer;

@EventBusSubscriber(bus = Bus.MOD, modid = "customnpcs")
public class Packets {
   @SubscribeEvent
   public static void register(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("1");
      registerPacket(registrar, PacketAchievement.class, PacketAchievement::encode, PacketAchievement::decode, PacketBasic::handle);
      registerPacket(registrar, PacketChat.class, PacketChat::encode, PacketChat::decode, PacketBasic::handle);
      registerPacket(registrar, PacketChatBubble.class, PacketChatBubble::encode, PacketChatBubble::decode, PacketBasic::handle);
      registerPacket(registrar, PacketConfigFont.class, PacketConfigFont::encode, PacketConfigFont::decode, PacketBasic::handle);
      registerPacket(registrar, PacketDialog.class, PacketDialog::encode, PacketDialog::decode, PacketBasic::handle);
      registerPacket(registrar, PacketDialogDummy.class, PacketDialogDummy::encode, PacketDialogDummy::decode, PacketBasic::handle);
      registerPacket(registrar, PacketEyeBlink.class, PacketEyeBlink::encode, PacketEyeBlink::decode, PacketBasic::handle);
      registerPacket(registrar, PacketGuiCloneOpen.class, PacketGuiCloneOpen::encode, PacketGuiCloneOpen::decode, PacketBasic::handle);
      registerPacket(registrar, PacketGuiClose.class, PacketGuiClose::encode, PacketGuiClose::decode, PacketBasic::handle);
      registerPacket(registrar, PacketGuiData.class, PacketGuiData::encode, PacketGuiData::decode, PacketBasic::handle);
      registerPacket(registrar, PacketGuiComponentUpdate.class, PacketGuiComponentUpdate::encode, PacketGuiComponentUpdate::decode, PacketBasic::handle);
      registerPacket(registrar, PacketGuiError.class, PacketGuiError::encode, PacketGuiError::decode, PacketBasic::handle);
      registerPacket(registrar, PacketGuiOpen.class, PacketGuiOpen::encode, PacketGuiOpen::decode, PacketBasic::handle);
      registerPacket(registrar, PacketGuiScrollData.class, PacketGuiScrollData::encode, PacketGuiScrollData::decode, PacketBasic::handle);
      registerPacket(registrar, PacketGuiScrollList.class, PacketGuiScrollList::encode, PacketGuiScrollList::decode, PacketBasic::handle);
      registerPacket(registrar, PacketGuiScrollSelected.class, PacketGuiScrollSelected::encode, PacketGuiScrollSelected::decode, PacketBasic::handle);
      registerPacket(registrar, PacketGuiUpdate.class, PacketGuiUpdate::encode, PacketGuiUpdate::decode, PacketBasic::handle);
      registerPacket(registrar, PacketItemUpdate.class, PacketItemUpdate::encode, PacketItemUpdate::decode, PacketBasic::handle);
      registerPacket(registrar, PacketMarkData.class, PacketMarkData::encode, PacketMarkData::decode, PacketBasic::handle);
      registerPacket(registrar, PacketNpcDelete.class, PacketNpcDelete::encode, PacketNpcDelete::decode, PacketBasic::handle);
      registerPacket(registrar, PacketNpcEdit.class, PacketNpcEdit::encode, PacketNpcEdit::decode, PacketBasic::handle);
      registerPacket(registrar, PacketNpcRole.class, PacketNpcRole::encode, PacketNpcRole::decode, PacketBasic::handle);
      registerPacket(registrar, PacketNpcUpdate.class, PacketNpcUpdate::encode, PacketNpcUpdate::decode, PacketBasic::handle);
      registerPacket(registrar, PacketParticle.class, PacketParticle::encode, PacketParticle::decode, PacketBasic::handle);
      registerPacket(registrar, PacketPlayMusic.class, PacketPlayMusic::encode, PacketPlayMusic::decode, PacketBasic::handle);
      registerPacket(registrar, PacketPlaySound.class, PacketPlaySound::encode, PacketPlaySound::decode, PacketBasic::handle);
      registerPacket(registrar, PacketQuestCompletion.class, PacketQuestCompletion::encode, PacketQuestCompletion::decode, PacketBasic::handle);
      registerPacket(registrar, PacketSync.class, PacketSync::encode, PacketSync::decode, PacketBasic::handle);
      registerPacket(registrar, PacketSyncRemove.class, PacketSyncRemove::encode, PacketSyncRemove::decode, PacketBasic::handle);
      registerPacket(registrar, PacketSyncUpdate.class, PacketSyncUpdate::encode, PacketSyncUpdate::decode, PacketBasic::handle);
      registerPacket(registrar, PacketNpcVisibleFalse.class, PacketNpcVisibleFalse::encode, PacketNpcVisibleFalse::decode, PacketBasic::handle);
      registerPacket(registrar, PacketNpcVisibleTrue.class, PacketNpcVisibleTrue::encode, PacketNpcVisibleTrue::decode, PacketBasic::handle);
      registerPacket(registrar, PacketUpdatePhysics.class, PacketUpdatePhysics::encode, PacketUpdatePhysics::decode, PacketBasic::handle);
      registerPacket(registrar, PacketGuiParts.class, PacketGuiParts::encode, PacketGuiParts::decode, PacketBasic::handle);
      registerPacket(registrar, PacketOverlayShow.class, PacketOverlayShow::encode, PacketOverlayShow::decode, PacketBasic::handle);
      registerPacket(registrar, PacketOverlayHide.class, PacketOverlayHide::encode, PacketOverlayHide::decode, PacketBasic::handle);
      registerPacket(registrar, PacketHideAllOverlays.class, PacketHideAllOverlays::encode, PacketHideAllOverlays::decode, PacketBasic::handle);
      registerPacket(registrar, PacketSoundGUIOpen.class, PacketSoundGUIOpen::encode, PacketSoundGUIOpen::decode, PacketBasic::handle);
      registerPacket(registrar, PacketNpcRotationUpdate.class, PacketNpcRotationUpdate::encode, PacketNpcRotationUpdate::decode, PacketBasic::handle);
      registerPacket(registrar, PacketSyncSkin.class, PacketSyncSkin::encode, PacketSyncSkin::decode, PacketBasic::handle);
      registerPacket(registrar, SPacketBankGet.class, SPacketBankGet::encode, SPacketBankGet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketBankRemove.class, SPacketBankRemove::encode, SPacketBankRemove::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketBankSave.class, SPacketBankSave::encode, SPacketBankSave::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketBanksGet.class, SPacketBanksGet::encode, SPacketBanksGet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketBanksSlotOpen.class, SPacketBanksSlotOpen::encode, SPacketBanksSlotOpen::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketBankUnlock.class, SPacketBankUnlock::encode, SPacketBankUnlock::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketBankUpgrade.class, SPacketBankUpgrade::encode, SPacketBankUpgrade::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketCloneList.class, SPacketCloneList::encode, SPacketCloneList::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketCloneNameCheck.class, SPacketCloneNameCheck::encode, SPacketCloneNameCheck::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketCloneRemove.class, SPacketCloneRemove::encode, SPacketCloneRemove::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketCloneSave.class, SPacketCloneSave::encode, SPacketCloneSave::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketCompanionOpenInv.class, SPacketCompanionOpenInv::encode, SPacketCompanionOpenInv::decode, PacketServerBasic::handle);
      registerPacket(
         registrar, SPacketCompanionTalentExp.class, SPacketCompanionTalentExp::encode, SPacketCompanionTalentExp::decode, PacketServerBasic::handle
      );
      registerPacket(
         registrar, SPacketDialogCategoryRemove.class, SPacketDialogCategoryRemove::encode, SPacketDialogCategoryRemove::decode, PacketServerBasic::handle
      );
      registerPacket(registrar, SPacketDialogRemove.class, SPacketDialogRemove::encode, SPacketDialogRemove::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketDialogSelected.class, SPacketDialogSelected::encode, SPacketDialogSelected::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketDimensionsGet.class, SPacketDimensionsGet::encode, SPacketDimensionsGet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketDimensionTeleport.class, SPacketDimensionTeleport::encode, SPacketDimensionTeleport::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketFactionGet.class, SPacketFactionGet::encode, SPacketFactionGet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketFactionRemove.class, SPacketFactionRemove::encode, SPacketFactionRemove::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketFactionSave.class, SPacketFactionSave::encode, SPacketFactionSave::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketFactionsGet.class, SPacketFactionsGet::encode, SPacketFactionsGet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketFollowerExtend.class, SPacketFollowerExtend::encode, SPacketFollowerExtend::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketFollowerHire.class, SPacketFollowerHire::encode, SPacketFollowerHire::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketFollowerState.class, SPacketFollowerState::encode, SPacketFollowerState::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketGuiOpen.class, SPacketGuiOpen::encode, SPacketGuiOpen::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketLinkedAdd.class, SPacketLinkedAdd::encode, SPacketLinkedAdd::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketLinkedGet.class, SPacketLinkedGet::encode, SPacketLinkedGet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketLinkedRemove.class, SPacketLinkedRemove::encode, SPacketLinkedRemove::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketLinkedSet.class, SPacketLinkedSet::encode, SPacketLinkedSet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketMailSetup.class, SPacketMailSetup::encode, SPacketMailSetup::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketMenuClose.class, SPacketMenuClose::encode, SPacketMenuClose::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketMenuGet.class, SPacketMenuGet::encode, SPacketMenuGet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketMenuSave.class, SPacketMenuSave::encode, SPacketMenuSave::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketNaturalSpawnGet.class, SPacketNaturalSpawnGet::encode, SPacketNaturalSpawnGet::decode, PacketServerBasic::handle);
      registerPacket(
         registrar, SPacketNaturalSpawnGetAll.class, SPacketNaturalSpawnGetAll::encode, SPacketNaturalSpawnGetAll::decode, PacketServerBasic::handle
      );
      registerPacket(
         registrar, SPacketNaturalSpawnRemove.class, SPacketNaturalSpawnRemove::encode, SPacketNaturalSpawnRemove::decode, PacketServerBasic::handle
      );
      registerPacket(registrar, SPacketNaturalSpawnSave.class, SPacketNaturalSpawnSave::encode, SPacketNaturalSpawnSave::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketNbtBookBlockSave.class, SPacketNbtBookBlockSave::encode, SPacketNbtBookBlockSave::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketNbtBookEntitySave.class, SPacketNbtBookEntitySave::encode, SPacketNbtBookEntitySave::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketNpcDelete.class, SPacketNpcDelete::encode, SPacketNpcDelete::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketNpcDialogRemove.class, SPacketNpcDialogRemove::encode, SPacketNpcDialogRemove::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketNpcDialogSet.class, SPacketNpcDialogSet::encode, SPacketNpcDialogSet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketNpcDialogsGet.class, SPacketNpcDialogsGet::encode, SPacketNpcDialogsGet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketNpcFactionSet.class, SPacketNpcFactionSet::encode, SPacketNpcFactionSet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketNpcJobGet.class, SPacketNpcJobGet::encode, SPacketNpcJobGet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketNpcJobSave.class, SPacketNpcJobSave::encode, SPacketNpcJobSave::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketNpcJobSpawnerSet.class, SPacketNpcJobSpawnerSet::encode, SPacketNpcJobSpawnerSet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketNpcMarketSet.class, SPacketNpcMarketSet::encode, SPacketNpcMarketSet::decode, PacketServerBasic::handle);
      registerPacket(
         registrar,
         SPacketNpcRoleCompanionUpdate.class,
         SPacketNpcRoleCompanionUpdate::encode,
         SPacketNpcRoleCompanionUpdate::decode,
         PacketServerBasic::handle
      );
      registerPacket(registrar, SPacketNpcRoleGet.class, SPacketNpcRoleGet::encode, SPacketNpcRoleGet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketNpcRoleSave.class, SPacketNpcRoleSave::encode, SPacketNpcRoleSave::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketNpcTransform.class, SPacketNpcTransform::encode, SPacketNpcTransform::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketNpcTransportGet.class, SPacketNpcTransportGet::encode, SPacketNpcTransportGet::decode, PacketServerBasic::handle);
      registerPacket(
         registrar, SPacketPlayerCloseContainer.class, SPacketPlayerCloseContainer::encode, SPacketPlayerCloseContainer::decode, PacketServerBasic::handle
      );
      registerPacket(registrar, SPacketPlayerDataGet.class, SPacketPlayerDataGet::encode, SPacketPlayerDataGet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketPlayerDataRemove.class, SPacketPlayerDataRemove::encode, SPacketPlayerDataRemove::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketPlayerKeyPressed.class, SPacketPlayerKeyPressed::encode, SPacketPlayerKeyPressed::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketPlayerLeftClicked.class, SPacketPlayerLeftClicked::encode, SPacketPlayerLeftClicked::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketPlayerMailDelete.class, SPacketPlayerMailDelete::encode, SPacketPlayerMailDelete::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketPlayerMailGet.class, SPacketPlayerMailGet::encode, SPacketPlayerMailGet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketPlayerMailOpen.class, SPacketPlayerMailOpen::encode, SPacketPlayerMailOpen::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketPlayerMailRead.class, SPacketPlayerMailRead::encode, SPacketPlayerMailRead::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketPlayerMailSend.class, SPacketPlayerMailSend::encode, SPacketPlayerMailSend::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketPlayerTransport.class, SPacketPlayerTransport::encode, SPacketPlayerTransport::decode, PacketServerBasic::handle);
      registerPacket(
         registrar, SPacketQuestCategoryRemove.class, SPacketQuestCategoryRemove::encode, SPacketQuestCategoryRemove::decode, PacketServerBasic::handle
      );
      registerPacket(
         registrar, SPacketQuestCompletionCheck.class, SPacketQuestCompletionCheck::encode, SPacketQuestCompletionCheck::decode, PacketServerBasic::handle
      );
      registerPacket(
         registrar,
         SPacketQuestCompletionCheckAll.class,
         SPacketQuestCompletionCheckAll::encode,
         SPacketQuestCompletionCheckAll::decode,
         PacketServerBasic::handle
      );
      registerPacket(registrar, SPacketQuestDialogTitles.class, SPacketQuestDialogTitles::encode, SPacketQuestDialogTitles::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketQuestOpen.class, SPacketQuestOpen::encode, SPacketQuestOpen::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketQuestRemove.class, SPacketQuestRemove::encode, SPacketQuestRemove::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketRecipeGet.class, SPacketRecipeGet::encode, SPacketRecipeGet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketRecipeRemove.class, SPacketRecipeRemove::encode, SPacketRecipeRemove::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketRecipeSave.class, SPacketRecipeSave::encode, SPacketRecipeSave::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketRecipesGet.class, SPacketRecipesGet::encode, SPacketRecipesGet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketRemoteFreeze.class, SPacketRemoteFreeze::encode, SPacketRemoteFreeze::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketRemoteMenuOpen.class, SPacketRemoteMenuOpen::encode, SPacketRemoteMenuOpen::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketRemoteNpcDelete.class, SPacketRemoteNpcDelete::encode, SPacketRemoteNpcDelete::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketRemoteNpcReset.class, SPacketRemoteNpcReset::encode, SPacketRemoteNpcReset::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketRemoteNpcsGet.class, SPacketRemoteNpcsGet::encode, SPacketRemoteNpcsGet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketRemoteNpcTp.class, SPacketRemoteNpcTp::encode, SPacketRemoteNpcTp::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketSceneReset.class, SPacketSceneReset::encode, SPacketSceneReset::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketSceneStart.class, SPacketSceneStart::encode, SPacketSceneStart::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketSchematicsStore.class, SPacketSchematicsStore::encode, SPacketSchematicsStore::decode, PacketServerBasic::handle);
      registerPacket(
         registrar, SPacketSchematicsTileBuild.class, SPacketSchematicsTileBuild::encode, SPacketSchematicsTileBuild::decode, PacketServerBasic::handle
      );
      registerPacket(registrar, SPacketSchematicsTileGet.class, SPacketSchematicsTileGet::encode, SPacketSchematicsTileGet::decode, PacketServerBasic::handle);
      registerPacket(
         registrar, SPacketSchematicsTileSave.class, SPacketSchematicsTileSave::encode, SPacketSchematicsTileSave::decode, PacketServerBasic::handle
      );
      registerPacket(registrar, SPacketSchematicsTileSet.class, SPacketSchematicsTileSet::encode, SPacketSchematicsTileSet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketScriptGet.class, SPacketScriptGet::encode, SPacketScriptGet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketTileEntityGet.class, SPacketTileEntityGet::encode, SPacketTileEntityGet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketTileEntitySave.class, SPacketTileEntitySave::encode, SPacketTileEntitySave::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketToolMounter.class, SPacketToolMounter::encode, SPacketToolMounter::decode, PacketServerBasic::handle);
      registerPacket(
         registrar,
         SPacketTransportCategoriesGet.class,
         SPacketTransportCategoriesGet::encode,
         SPacketTransportCategoriesGet::decode,
         PacketServerBasic::handle
      );
      registerPacket(
         registrar,
         SPacketTransportCategoryRemove.class,
         SPacketTransportCategoryRemove::encode,
         SPacketTransportCategoryRemove::decode,
         PacketServerBasic::handle
      );
      registerPacket(
         registrar, SPacketTransportCategorySave.class, SPacketTransportCategorySave::encode, SPacketTransportCategorySave::decode, PacketServerBasic::handle
      );
      registerPacket(registrar, SPacketTransportGet.class, SPacketTransportGet::encode, SPacketTransportGet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketTransportRemove.class, SPacketTransportRemove::encode, SPacketTransportRemove::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketTransportSave.class, SPacketTransportSave::encode, SPacketTransportSave::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketCustomGuiButton.class, SPacketCustomGuiButton::encode, SPacketCustomGuiButton::decode, PacketServerBasic::handle);
      registerPacket(
         registrar, SPacketCustomGuiButtonList.class, SPacketCustomGuiButtonList::encode, SPacketCustomGuiButtonList::decode, PacketServerBasic::handle
      );
      registerPacket(
         registrar, SPacketCustomGuiTextUpdate.class, SPacketCustomGuiTextUpdate::encode, SPacketCustomGuiTextUpdate::decode, PacketServerBasic::handle
      );
      registerPacket(
         registrar, SPacketCustomGuiSliderUpdate.class, SPacketCustomGuiSliderUpdate::encode, SPacketCustomGuiSliderUpdate::decode, PacketServerBasic::handle
      );
      registerPacket(
         registrar, SPacketCustomGuiFocusUpdate.class, SPacketCustomGuiFocusUpdate::encode, SPacketCustomGuiFocusUpdate::decode, PacketServerBasic::handle
      );
      registerPacket(
         registrar, SPacketCustomGuiScrollClick.class, SPacketCustomGuiScrollClick::encode, SPacketCustomGuiScrollClick::decode, PacketServerBasic::handle
      );
      registerPacket(
         registrar, SPacketCustomGuiSubGuiClosed.class, SPacketCustomGuiSubGuiClosed::encode, SPacketCustomGuiSubGuiClosed::decode, PacketServerBasic::handle
      );
      registerPacket(registrar, SPacketCustomGuiParts.class, SPacketCustomGuiParts::encode, SPacketCustomGuiParts::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketNpRandomNameSet.class, SPacketNpRandomNameSet::encode, SPacketNpRandomNameSet::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketPlayerSoundPlays.class, SPacketPlayerSoundPlays::encode, SPacketPlayerSoundPlays::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketScriptSave.class, SPacketScriptSave::encode, SPacketScriptSave::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketToolMobSpawner.class, SPacketToolMobSpawner::encode, SPacketToolMobSpawner::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketQuestSave.class, SPacketQuestSave::encode, SPacketQuestSave::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketQuestCategorySave.class, SPacketQuestCategorySave::encode, SPacketQuestCategorySave::decode, PacketServerBasic::handle);
      registerPacket(registrar, SPacketDialogSave.class, SPacketDialogSave::encode, SPacketDialogSave::decode, PacketServerBasic::handle);
      registerPacket(
         registrar, SPacketDialogCategorySave.class, SPacketDialogCategorySave::encode, SPacketDialogCategorySave::decode, PacketServerBasic::handle
      );
      registerPacket(registrar, SPacketOpenParts.class, SPacketOpenParts::encode, SPacketOpenParts::decode, PacketServerBasic::handle);
   }

   public static <MSG extends CustomPacketPayload> void registerPacket(
      PayloadRegistrar registrar,
      Class<MSG> messageType,
      BiConsumer<MSG, FriendlyByteBuf> encoder,
      Function<FriendlyByteBuf, MSG> decoder,
      TriConsumer<MSG, MinecraftServer, ServerPlayer> handle
   ) {
      registrar.commonToServer(
         new Type(ResourceLocation.parse("customnpcs:" + messageType.getSimpleName().toLowerCase(Locale.ROOT))),
         CustomPacketPayload.codec(encoder::accept, decoder::apply),
         (packet, context) -> handle.accept(packet, context.player().getServer(), (ServerPlayer)context.player())
      );
   }

   public static <MSG extends CustomPacketPayload> void registerPacket(
      PayloadRegistrar registrar,
      Class<MSG> messageType,
      BiConsumer<MSG, FriendlyByteBuf> encoder,
      Function<FriendlyByteBuf, MSG> decoder,
      Consumer<MSG> handle
   ) {
      registrar.commonToClient(
         new Type(ResourceLocation.parse("customnpcs:" + messageType.getSimpleName().toLowerCase(Locale.ROOT))),
         CustomPacketPayload.codec(encoder::accept, decoder::apply),
         (packet, context) -> handle.accept((MSG)packet)
      );
   }

   public static <MSG extends CustomPacketPayload> void send(ServerPlayer player, MSG msg) {
      PacketDistributor.sendToPlayer(player, msg, new CustomPacketPayload[0]);
   }

   public static <MSG extends CustomPacketPayload> void sendNearby(Level level, BlockPos pos, int range, MSG msg) {
      PacketDistributor.sendToPlayersNear((ServerLevel)level, null, pos.getX(), pos.getY(), pos.getZ(), range, msg, new CustomPacketPayload[0]);
   }

   public static <MSG extends CustomPacketPayload> void sendNearby(Entity entity, MSG msg) {
      PacketDistributor.sendToPlayersTrackingEntity(entity, msg, new CustomPacketPayload[0]);
   }

   public static <MSG extends CustomPacketPayload> void sendAll(MSG msg) {
      for (ServerPlayer player : CustomNpcs.Server.getPlayerList().getPlayers()) {
         send(player, msg);
      }
   }

   public static <MSG extends CustomPacketPayload> void sendServer(MSG msg) {
      if (msg instanceof Packet) {
         Minecraft.getInstance().getConnection().getConnection().send((Packet)msg);
      } else {
         PacketDistributor.sendToServer(msg, new CustomPacketPayload[0]);
      }
   }
}
