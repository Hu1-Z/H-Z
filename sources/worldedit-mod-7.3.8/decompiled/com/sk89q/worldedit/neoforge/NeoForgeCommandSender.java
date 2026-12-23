package com.sk89q.worldedit.neoforge;

import com.google.common.base.Preconditions;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.extension.platform.AbstractNonPlayerActor;
import com.sk89q.worldedit.session.SessionKey;
import com.sk89q.worldedit.util.formatting.WorldEditText;
import com.sk89q.worldedit.util.formatting.text.serializer.gson.GsonComponentSerializer;
import java.util.Locale;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component.Serializer;

public class NeoForgeCommandSender extends AbstractNonPlayerActor {
   private static final UUID DEFAULT_ID = UUID.fromString("a233eb4b-4cab-42cd-9fd9-7e7b9a3f74be");
   private final CommandSourceStack sender;

   public NeoForgeCommandSender(CommandSourceStack sender) {
      Preconditions.checkNotNull(sender);
      Preconditions.checkArgument(!sender.isPlayer(), "Cannot wrap a player");
      this.sender = sender;
   }

   @Override
   public UUID getUniqueId() {
      return DEFAULT_ID;
   }

   @Override
   public String getName() {
      return this.sender.getTextName();
   }

   @Deprecated
   @Override
   public void printRaw(String msg) {
      for (String part : msg.split("\n")) {
         this.sendMessage(Component.literal(part));
      }
   }

   @Deprecated
   @Override
   public void printDebug(String msg) {
      this.sendColorized(msg, ChatFormatting.GRAY);
   }

   @Deprecated
   @Override
   public void print(String msg) {
      this.sendColorized(msg, ChatFormatting.LIGHT_PURPLE);
   }

   @Deprecated
   @Override
   public void printError(String msg) {
      this.sendColorized(msg, ChatFormatting.RED);
   }

   @Override
   public void print(com.sk89q.worldedit.util.formatting.text.Component component) {
      this.sendMessage(
         Serializer.fromJson(GsonComponentSerializer.INSTANCE.serialize(WorldEditText.format(component, this.getLocale())), this.sender.registryAccess())
      );
   }

   private void sendColorized(String msg, ChatFormatting formatting) {
      for (String part : msg.split("\n")) {
         MutableComponent component = Component.literal(part);
         component.withStyle(formatting);
         this.sendMessage(component);
      }
   }

   private void sendMessage(Component textComponent) {
      this.sender.sendSystemMessage(textComponent);
   }

   @Override
   public String[] getGroups() {
      return new String[0];
   }

   @Override
   public boolean hasPermission(String perm) {
      return true;
   }

   @Override
   public void checkPermission(String permission) {
   }

   @Override
   public Locale getLocale() {
      return WorldEdit.getInstance().getConfiguration().defaultLocale;
   }

   public CommandSourceStack getSender() {
      return this.sender;
   }

   @Override
   public SessionKey getSessionKey() {
      return new SessionKey() {
         @Nullable
         @Override
         public String getName() {
            return NeoForgeCommandSender.this.sender.getTextName();
         }

         @Override
         public boolean isActive() {
            return true;
         }

         @Override
         public boolean isPersistent() {
            return true;
         }

         @Override
         public UUID getUniqueId() {
            return NeoForgeCommandSender.DEFAULT_ID;
         }
      };
   }
}
