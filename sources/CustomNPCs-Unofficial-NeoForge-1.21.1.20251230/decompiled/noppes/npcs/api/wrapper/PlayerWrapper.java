package noppes.npcs.api.wrapper;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import noppes.npcs.EventHooks;
import noppes.npcs.NoppesUtilServer;
import noppes.npcs.api.CustomNPCsException;
import noppes.npcs.api.IContainer;
import noppes.npcs.api.IPlayerSkin;
import noppes.npcs.api.IPos;
import noppes.npcs.api.ITimers;
import noppes.npcs.api.NpcAPI;
import noppes.npcs.api.block.IBlock;
import noppes.npcs.api.entity.IPlayer;
import noppes.npcs.api.entity.data.IData;
import noppes.npcs.api.entity.data.IPixelmonPlayerData;
import noppes.npcs.api.entity.data.IPlayerMail;
import noppes.npcs.api.gui.ICustomGui;
import noppes.npcs.api.handler.data.IQuest;
import noppes.npcs.api.item.IItemStack;
import noppes.npcs.api.overlay.IOverlay;
import noppes.npcs.api.wrapper.gui.CustomGuiWrapper;
import noppes.npcs.client.EntityUtil;
import noppes.npcs.constants.EnumGuiType;
import noppes.npcs.containers.ContainerCustomGui;
import noppes.npcs.controllers.DialogController;
import noppes.npcs.controllers.FactionController;
import noppes.npcs.controllers.PixelmonHelper;
import noppes.npcs.controllers.PlayerQuestController;
import noppes.npcs.controllers.QuestController;
import noppes.npcs.controllers.data.Dialog;
import noppes.npcs.controllers.data.DialogOption;
import noppes.npcs.controllers.data.Faction;
import noppes.npcs.controllers.data.PlayerData;
import noppes.npcs.controllers.data.PlayerDialogData;
import noppes.npcs.controllers.data.PlayerMail;
import noppes.npcs.controllers.data.PlayerQuestData;
import noppes.npcs.controllers.data.Quest;
import noppes.npcs.controllers.data.QuestData;
import noppes.npcs.entity.EntityDialogNpc;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.client.PacketAchievement;
import noppes.npcs.packets.client.PacketChat;
import noppes.npcs.packets.client.PacketGuiClose;
import noppes.npcs.packets.client.PacketHideAllOverlays;
import noppes.npcs.packets.client.PacketOverlayHide;
import noppes.npcs.packets.client.PacketOverlayShow;
import noppes.npcs.packets.client.PacketPlayMusic;
import noppes.npcs.packets.client.PacketPlaySound;
import noppes.npcs.packets.client.PacketSoundGUIOpen;
import noppes.npcs.packets.server.SPacketDimensionTeleport;
import noppes.npcs.shared.client.util.NoppesStringUtils;
import noppes.npcs.util.ValueUtil;

public class PlayerWrapper<T extends ServerPlayer> extends EntityLivingBaseWrapper<T> implements IPlayer {
   private IContainer inventory;
   private Object pixelmonPartyStorage;
   private Object pixelmonPCStorage;
   private final IData storeddata = new IData() {
      @Override
      public void put(String key, Object value) {
         CompoundTag compound = this.getStoredCompound();
         if (value instanceof Number) {
            compound.putDouble(key, ((Number)value).doubleValue());
         } else if (value instanceof String) {
            compound.putString(key, (String)value);
         }
      }

      @Override
      public Object get(String key) {
         CompoundTag compound = this.getStoredCompound();
         if (!compound.contains(key)) {
            return null;
         }

         Tag base = compound.get(key);
         return base instanceof NumericTag ? ((NumericTag)base).getAsDouble() : base.getAsString();
      }

      @Override
      public void remove(String key) {
         CompoundTag compound = this.getStoredCompound();
         compound.remove(key);
      }

      @Override
      public boolean has(String key) {
         return this.getStoredCompound().contains(key);
      }

      @Override
      public void clear() {
         PlayerData data = PlayerData.get((Player)PlayerWrapper.this.entity);
         data.scriptStoreddata = new CompoundTag();
      }

      private CompoundTag getStoredCompound() {
         PlayerData data = PlayerData.get((Player)PlayerWrapper.this.entity);
         return data.scriptStoreddata;
      }

      @Override
      public String[] getKeys() {
         CompoundTag compound = this.getStoredCompound();
         return compound.getAllKeys().toArray(new String[compound.getAllKeys().size()]);
      }
   };
   private PlayerData data;

   public PlayerWrapper(T player) {
      super(player);
   }

   @Override
   public IData getStoreddata() {
      return this.storeddata;
   }

   @Override
   public String getName() {
      return this.entity.getName().getString();
   }

   @Override
   public String getDisplayName() {
      return this.entity.getDisplayName().getString();
   }

   @Override
   public int getHunger() {
      return this.entity.getFoodData().getFoodLevel();
   }

   @Override
   public void setHunger(int level) {
      this.entity.getFoodData().setFoodLevel(level);
   }

   @Override
   public boolean hasFinishedQuest(int id) {
      PlayerQuestData data = this.getData().questData;
      return data.finishedQuests.containsKey(id);
   }

   @Override
   public boolean hasActiveQuest(int id) {
      PlayerQuestData data = this.getData().questData;
      return data.activeQuests.containsKey(id);
   }

   @Override
   public IQuest[] getActiveQuests() {
      PlayerQuestData data = this.getData().questData;
      List<IQuest> quests = new ArrayList<>();

      for (int id : data.activeQuests.keySet()) {
         IQuest quest = QuestController.instance.quests.get(id);
         if (quest != null) {
            quests.add(quest);
         }
      }

      return quests.toArray(new IQuest[quests.size()]);
   }

   @Override
   public IQuest[] getFinishedQuests() {
      PlayerQuestData data = this.getData().questData;
      List<IQuest> quests = new ArrayList<>();

      for (int id : data.finishedQuests.keySet()) {
         IQuest quest = QuestController.instance.quests.get(id);
         if (quest != null) {
            quests.add(quest);
         }
      }

      return quests.toArray(new IQuest[quests.size()]);
   }

   @Override
   public void startQuest(int id) {
      Quest quest = QuestController.instance.quests.get(id);
      if (quest != null) {
         QuestData questdata = new QuestData(quest);
         PlayerData data = this.getData();
         data.questData.activeQuests.put(id, questdata);
         Packets.send(this.entity, new PacketAchievement(Component.translatable("quest.newquest"), Component.translatable(quest.title), 2));
         Component text = Component.translatable("quest.newquest").append(":").append(Component.translatable(quest.title));
         Packets.send(this.entity, new PacketChat(text));
         data.updateClient = true;
      }
   }

   @Override
   public void sendNotification(String title, String msg, int type) {
      if (type >= 0 && type <= 3) {
         Packets.send(this.entity, new PacketAchievement(Component.translatable(title), Component.translatable(msg), type));
      } else {
         throw new CustomNPCsException("Wrong type value given " + type);
      }
   }

   @Override
   public void finishQuest(int id) {
      Quest quest = QuestController.instance.quests.get(id);
      if (quest != null) {
         PlayerData data = this.getData();
         data.questData.finishedQuests.put(id, System.currentTimeMillis());
         data.updateClient = true;
      }
   }

   @Override
   public void stopQuest(int id) {
      Quest quest = QuestController.instance.quests.get(id);
      if (quest != null) {
         PlayerData data = this.getData();
         data.questData.activeQuests.remove(id);
         data.updateClient = true;
      }
   }

   @Override
   public void removeQuest(int id) {
      Quest quest = QuestController.instance.quests.get(id);
      if (quest != null) {
         PlayerData data = this.getData();
         data.questData.activeQuests.remove(id);
         data.questData.finishedQuests.remove(id);
         data.updateClient = true;
      }
   }

   @Override
   public boolean hasReadDialog(int id) {
      PlayerDialogData data = this.getData().dialogData;
      return data.dialogsRead.contains(id);
   }

   @Override
   public void showDialog(int id, String name) {
      Dialog dialog = DialogController.instance.dialogs.get(id);
      if (dialog == null) {
         throw new CustomNPCsException("Unknown Dialog id: " + id);
      }

      if (dialog.availability.isAvailable((Player)this.entity)) {
         EntityDialogNpc npc = new EntityDialogNpc(this.getWorld().getMCLevel());
         npc.display.setName(name);
         EntityUtil.Copy((LivingEntity)this.entity, npc);
         DialogOption option = new DialogOption();
         option.dialogId = id;
         option.title = dialog.title;
         npc.dialogs.put(0, option);
         NoppesUtilServer.openDialog((Player)this.entity, npc, dialog);
      }
   }

   @Override
   public void addFactionPoints(int faction, int points) {
      PlayerData data = this.getData();
      data.factionData.increasePoints((Player)this.entity, faction, points);
      data.updateClient = true;
   }

   @Override
   public int getFactionPoints(int faction) {
      Player var10001 = (Player)this.entity;
      return this.getData().factionData.getFactionPoints(var10001, faction);
   }

   @Override
   public float getRotation() {
      return this.entity.getYRot();
   }

   @Override
   public void setRotation(float rotation) {
      this.entity.setYRot(rotation);
   }

   @Override
   public void message(String message) {
      this.entity.sendSystemMessage(Component.translatable(NoppesStringUtils.formatText(message, this.entity)));
   }

   @Override
   public int getGamemode() {
      return this.entity.gameMode.getGameModeForPlayer().getId();
   }

   @Override
   public void setGamemode(int type) {
      this.entity.setGameMode(GameType.byId(type));
   }

   @Override
   public int inventoryItemCount(IItemStack item) {
      int count = 0;

      for (int i = 0; i < this.entity.getInventory().getContainerSize(); i++) {
         ItemStack is = this.entity.getInventory().getItem(i);
         if (is != null && this.isItemEqual(item.getMCItemStack(), is)) {
            count += is.getCount();
         }
      }

      return count;
   }

   private boolean isItemEqual(ItemStack stack, ItemStack other) {
      return other.isEmpty() ? false : stack.getItem() == other.getItem();
   }

   @Override
   public int inventoryItemCount(String id) {
      Item item = (Item)BuiltInRegistries.ITEM.get(ResourceLocation.tryParse(id));
      if (item == null) {
         throw new CustomNPCsException("Unknown item id: " + id);
      } else {
         return this.inventoryItemCount(NpcAPI.Instance().getIItemStack(new ItemStack(item, 1)));
      }
   }

   @Override
   public IContainer getInventory() {
      if (this.inventory == null) {
         this.inventory = new ContainerWrapper(this.entity.getInventory());
      }

      return this.inventory;
   }

   @Override
   public IItemStack getInventoryHeldItem() {
      return NpcAPI.Instance().getIItemStack(this.entity.containerMenu.getCarried());
   }

   @Override
   public boolean removeItem(IItemStack item, int amount) {
      int count = this.inventoryItemCount(item);
      if (amount > count) {
         return false;
      }

      if (count == amount) {
         this.removeAllItems(item);
      } else {
         for (int i = 0; i < this.entity.getInventory().getContainerSize(); i++) {
            ItemStack is = this.entity.getInventory().getItem(i);
            if (is != null && this.isItemEqual(item.getMCItemStack(), is)) {
               if (amount < is.getCount()) {
                  is.split(amount);
                  break;
               }

               this.entity.getInventory().setItem(i, ItemStack.EMPTY);
               amount -= is.getCount();
            }
         }
      }

      this.updatePlayerInventory();
      return true;
   }

   @Override
   public boolean removeItem(String id, int amount) {
      Item item = (Item)BuiltInRegistries.ITEM.get(ResourceLocation.tryParse(id));
      if (item == null) {
         throw new CustomNPCsException("Unknown item id: " + id);
      } else {
         return this.removeItem(NpcAPI.Instance().getIItemStack(new ItemStack(item, 1)), amount);
      }
   }

   @Override
   public boolean giveItem(IItemStack item) {
      ItemStack mcItem = item.getMCItemStack();
      if (mcItem.isEmpty()) {
         return false;
      }

      boolean bo = this.entity.getInventory().add(mcItem.copy());
      if (bo) {
         NoppesUtilServer.playSound(
            (LivingEntity)this.entity,
            SoundEvents.ITEM_PICKUP,
            0.2F,
            ((this.entity.getRandom().nextFloat() - this.entity.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F
         );
         this.updatePlayerInventory();
      }

      return bo;
   }

   @Override
   public boolean giveItem(String id, int amount) {
      Item item = (Item)BuiltInRegistries.ITEM.get(ResourceLocation.tryParse(id));
      if (item == null) {
         return false;
      }

      ItemStack mcStack = new ItemStack(item);
      IItemStack itemStack = NpcAPI.Instance().getIItemStack(mcStack);
      itemStack.setStackSize(amount);
      return this.giveItem(itemStack);
   }

   @Override
   public void updatePlayerInventory() {
      this.entity.inventoryMenu.broadcastChanges();
      this.entity
         .connection
         .send(
            new ClientboundContainerSetSlotPacket(
               -2, 0, this.entity.getInventory().selected, this.entity.getInventory().getItem(this.entity.getInventory().selected)
            )
         );
      PlayerQuestData playerdata = this.getData().questData;
      playerdata.checkQuestCompletion((Player)this.entity, 0);
   }

   @Override
   public IBlock getSpawnPoint() {
      BlockPos pos = (BlockPos)this.entity.getSleepingPos().orElse(null);
      return pos == null ? this.getWorld().getSpawnPoint() : NpcAPI.Instance().getIBlock(this.entity.level(), pos);
   }

   @Override
   public void setSpawnPoint(IBlock block) {
      this.setSpawnpoint(block.getX(), block.getY(), block.getZ());
   }

   @Override
   public void setSpawnpoint(int x, int y, int z) {
      x = ValueUtil.CorrectInt(x, -30000000, 30000000);
      z = ValueUtil.CorrectInt(z, -30000000, 30000000);
      y = ValueUtil.CorrectInt(y, 0, 256);
      this.entity.setRespawnPosition(this.getWorld().getMCLevel().dimension(), new BlockPos(x, y, z), 0.0F, true, false);
   }

   @Override
   public void resetSpawnpoint() {
      this.entity.setRespawnPosition(this.getWorld().getMCLevel().dimension(), null, 0.0F, true, false);
   }

   @Override
   public void removeAllItems(IItemStack item) {
      for (int i = 0; i < this.entity.getInventory().getContainerSize(); i++) {
         ItemStack is = this.entity.getInventory().getItem(i);
         if (is != null && ItemStack.isSameItem(is, item.getMCItemStack())) {
            this.entity.getInventory().setItem(i, ItemStack.EMPTY);
         }
      }
   }

   @Override
   public boolean hasAdvancement(String achievement) {
      AdvancementHolder advancement = this.entity.getServer().getAdvancements().get(ResourceLocation.tryParse(achievement));
      if (advancement == null) {
         throw new CustomNPCsException("Advancement doesnt exist");
      }

      AdvancementProgress progress = this.entity.getServer().getPlayerList().getPlayerAdvancements(this.entity).getOrStartProgress(advancement);
      return progress.isDone();
   }

   @Override
   public int getExpLevel() {
      return this.entity.experienceLevel;
   }

   @Override
   public void setExpLevel(int level) {
      this.entity.giveExperienceLevels(level - this.entity.experienceLevel);
   }

   @Override
   public void setPosition(double x, double y, double z) {
      SPacketDimensionTeleport.teleportPlayer(this.entity, x, y, z, this.entity.level().dimension());
   }

   @Override
   public void setPos(IPos pos) {
      SPacketDimensionTeleport.teleportPlayer(this.entity, pos.getX(), pos.getY(), pos.getZ(), this.entity.level().dimension());
   }

   @Override
   public int getType() {
      return 1;
   }

   @Override
   public boolean typeOf(int type) {
      return type == 1 ? true : super.typeOf(type);
   }

   @Override
   public boolean hasPermission(String permission) {
      return false;
   }

   public IPixelmonPlayerData getPixelmonData() {
      if (!PixelmonHelper.Enabled) {
         throw new CustomNPCsException("Pixelmon isnt installed");
      } else {
         return new IPixelmonPlayerData() {
            @Override
            public Object getParty() {
               if (PlayerWrapper.this.pixelmonPartyStorage == null) {
                  PlayerWrapper.this.pixelmonPartyStorage = PixelmonHelper.getParty((Player)PlayerWrapper.this.entity);
               }

               return PlayerWrapper.this.pixelmonPartyStorage;
            }

            @Override
            public Object getPC() {
               if (PlayerWrapper.this.pixelmonPCStorage == null) {
                  PlayerWrapper.this.pixelmonPCStorage = PixelmonHelper.getPc((Player)PlayerWrapper.this.entity);
               }

               return PlayerWrapper.this.pixelmonPCStorage;
            }
         };
      }
   }

   private PlayerData getData() {
      if (this.data == null) {
         this.data = PlayerData.get((Player)this.entity);
      }

      return this.data;
   }

   @Override
   public ITimers getTimers() {
      return this.getData().timers;
   }

   @Override
   public void removeDialog(int id) {
      PlayerData data = this.getData();
      data.dialogData.dialogsRead.remove(id);
      data.updateClient = true;
   }

   @Override
   public void addDialog(int id) {
      PlayerData data = this.getData();
      data.dialogData.dialogsRead.add(id);
      data.updateClient = true;
   }

   @Override
   public void closeGui() {
      this.entity.closeContainer();
      Packets.send(this.entity, new PacketGuiClose(new CompoundTag()));
   }

   @Override
   public int factionStatus(int factionId) {
      Faction faction = FactionController.instance.getFaction(factionId);
      if (faction == null) {
         throw new CustomNPCsException("Unknown faction: " + factionId);
      } else {
         return faction.playerStatus(this);
      }
   }

   @Override
   public void kick(String message) {
      this.entity.connection.disconnect(Component.translatable(message));
   }

   @Override
   public boolean canQuestBeAccepted(int questId) {
      return PlayerQuestController.canQuestBeAccepted((Player)this.entity, questId);
   }

   @Override
   public void showCustomGui(ICustomGui gui) {
      NoppesUtilServer.openContainerGui(this.getMCEntity(), EnumGuiType.CustomGui, buf -> buf.writeNbt(((CustomGuiWrapper)gui).toNBT()));
      ((ContainerCustomGui)this.getMCEntity().containerMenu).setGui((CustomGuiWrapper)gui, (Player)this.entity);
   }

   @Override
   public ICustomGui getCustomGui() {
      return this.entity.containerMenu instanceof ContainerCustomGui ? ((ContainerCustomGui)this.entity.containerMenu).customGui : null;
   }

   @Override
   public void clearData() {
      PlayerData data = this.getData();
      data.setNBT(this.entity.registryAccess(), new CompoundTag());
      data.save(true);
   }

   @Override
   public IContainer getOpenContainer() {
      return NpcAPI.Instance().getIContainer(this.entity.containerMenu);
   }

   @Override
   public void playSound(String sound, float volume, float pitch) {
      BlockPos pos = this.entity.blockPosition();
      Packets.send(this.entity, new PacketPlaySound(sound, pos, volume, pitch));
   }

   @Override
   public void playMusic(String sound, boolean background, boolean loops) {
      Packets.send(this.entity, new PacketPlayMusic(sound, !background, loops));
   }

   @Override
   public void sendMail(IPlayerMail mail) {
      PlayerData data = this.getData();
      data.mailData.playermail.add(((PlayerMail)mail).copy());
      data.save(false);
   }

   @Override
   public void trigger(int id, Object... arguments) {
      EventHooks.onScriptTriggerEvent(PlayerData.get((Player)this.entity).scriptData, id, this.getWorld(), this.getPos(), null, arguments);
   }

   @Override
   public void showOverlay(IOverlay overlay) {
      Packets.send(this.entity, new PacketOverlayShow(overlay.toNbt()));
   }

   @Override
   public void showSoundSelectionGUI() {
      Packets.send(this.entity, new PacketSoundGUIOpen());
   }

   @Override
   public void hideOverlay(int id) {
      Packets.send(this.entity, new PacketOverlayHide(id));
   }

   @Override
   public void hideAllOverlays() {
      Packets.send(this.entity, new PacketHideAllOverlays(true));
   }

   @Override
   public IPlayerSkin getSkin() {
      return PlayerData.get((Player)this.entity).skinData;
   }
}
