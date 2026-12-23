package net.geforcemods.securitycraft.api;

import java.util.UUID;
import java.util.function.Consumer;
import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.misc.CustomDamageSources;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.misc.SaltData;
import net.geforcemods.securitycraft.network.client.OpenScreen;
import net.geforcemods.securitycraft.util.PasscodeUtils;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

public interface IPasscodeProtected extends ICodebreakable {
   default void openPasscodeGUI(Level level, BlockPos pos, Player player) {
      if (!level.isClientSide && this.getPasscode() != null) {
         PacketDistributor.sendToPlayer((ServerPlayer)player, new OpenScreen(OpenScreen.DataType.CHECK_PASSCODE, pos), new CustomPacketPayload[0]);
      }
   }

   default boolean verifyPasscodeSet(Level level, BlockPos pos, IOwnable ownable, Player player) {
      if (!level.isClientSide) {
         if (this.getPasscode() != null) {
            return true;
         }

         if (ownable.isOwnedBy(player)) {
            this.openSetPasscodeScreen((ServerPlayer)player, pos);
         } else {
            PlayerUtils.sendMessageToPlayer(
               player, Component.literal("SecurityCraft"), Utils.localize("messages.securitycraft:passcodeProtected.notSetUp"), ChatFormatting.DARK_RED
            );
         }
      }

      return false;
   }

   default void openSetPasscodeScreen(ServerPlayer player, BlockPos pos) {
      PacketDistributor.sendToPlayer(player, new OpenScreen(OpenScreen.DataType.SET_PASSCODE, pos), new CustomPacketPayload[0]);
   }

   @Override
   default boolean shouldAttemptCodebreak(Player player) {
      if (this.getPasscode() == null) {
         PlayerUtils.sendMessageToPlayer(
            player, Component.literal("SecurityCraft"), Utils.localize("messages.securitycraft:passcodeProtected.notSetUp"), ChatFormatting.DARK_RED
         );
         return false;
      } else {
         return true;
      }
   }

   @Override
   default void useCodebreaker(Player player) {
      this.activate(player);
   }

   void activate(Player var1);

   byte[] getPasscode();

   default void hashAndSetPasscode(String passcode) {
      this.hashAndSetPasscode(passcode, b -> {});
   }

   default void hashAndSetPasscode(String passcode, Consumer<byte[]> afterSetting) {
      this.hashAndSetPasscode(passcode, PasscodeUtils.generateSalt(), afterSetting);
   }

   default void hashAndSetPasscode(String passcode, byte[] salt) {
      this.hashAndSetPasscode(passcode, salt, b -> {});
   }

   default void hashAndSetPasscode(String passcode, byte[] salt, Consumer<byte[]> afterSetting) {
      Consumer<byte[]> afterHashing = this::setPasscode;
      SaltData.removeSalt(this.getSaltKey());
      this.setSaltKey(SaltData.putSalt(salt));
      PasscodeUtils.hashPasscode(passcode, salt, afterHashing.andThen(afterSetting));
   }

   default void setPasscodeInAdjacentBlock(String codeToSet) {
   }

   void setPasscode(byte[] var1);

   default void savePasscodeAndSalt(CompoundTag tag) {
      if (this.getSaltKey() != null) {
         tag.putUUID("saltKey", this.getSaltKey());
         if (this.shouldSaveSalt()) {
            tag.putString("salt", PasscodeUtils.bytesToString(this.getSalt()));
            this.setSaveSalt(false);
         }
      }

      if (this.getPasscode() != null) {
         tag.putString("passcode", PasscodeUtils.bytesToString(this.getPasscode()));
      }
   }

   default void loadSaltKey(CompoundTag tag) {
      UUID saltKey = tag.contains("saltKey") ? tag.getUUID("saltKey") : null;
      String passcode = tag.getString(tag.contains("Passcode", 8) ? "Passcode" : "passcode");
      if (passcode.length() == 32) {
         if (!SaltData.containsKey(saltKey)) {
            if (!tag.contains("salt")) {
               PasscodeUtils.filterPasscodeAndSaltFromTag(tag);
               return;
            }

            saltKey = SaltData.putSalt(PasscodeUtils.stringToBytes(tag.getString("salt")));
         } else if (SaltData.isKeyInUse(saltKey)) {
            saltKey = SaltData.copySaltToNewKey(saltKey);
         }

         this.setSaltKey(saltKey);
         SaltData.setKeyInUse(saltKey);
      }
   }

   default void loadPasscode(CompoundTag tag) {
      String passcode = tag.getString(tag.contains("Passcode", 8) ? "Passcode" : "passcode");
      if (!passcode.isEmpty()) {
         if (passcode.length() <= 20) {
            this.hashAndSetPasscode(PasscodeUtils.hashPasscodeWithoutSalt(passcode));
         } else {
            this.setPasscode(PasscodeUtils.stringToBytes(passcode));
         }
      }
   }

   default byte[] getSalt() {
      return SaltData.getSalt(this.getSaltKey());
   }

   UUID getSaltKey();

   void setSaltKey(UUID var1);

   default void setSaveSalt(boolean saveSalt) {
   }

   default boolean shouldSaveSalt() {
      return false;
   }

   void startCooldown();

   boolean isOnCooldown();

   long getCooldownEnd();

   default void onIncorrectPasscodeEntered(Player player, String incorrectCode) {
      if (this instanceof IModuleInventory moduleInv) {
         if (moduleInv.isModuleEnabled(ModuleType.SMART)) {
            this.startCooldown();
         }

         if (moduleInv.isModuleEnabled(ModuleType.HARMING)
            && player.hurt(
               CustomDamageSources.incorrectPasscode(player.level().registryAccess()), ((Integer)ConfigHandler.SERVER.incorrectPasscodeDamage.get()).intValue()
            )) {
            player.closeContainer();
         }
      }
   }
}
