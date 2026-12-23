package com.corosus.zombieawareness;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public abstract class WatutNetworking {
   public static String NBTDataPlayerUUID = "playerUuid";
   public static String NBTDataPlayerGuiStatus = "playerGuiStatus";
   public static String NBTDataPlayerChatStatus = "playerChatStatus";
   public static String NBTDataPlayerTypingAmp = "playerTypingAmp";
   public static String NBTDataPlayerScreenRenderCalls = "screenRenderCalls";
   public static String NBTDataPlayerIdleTicks = "playerIdleTicks";
   public static String NBTDataPlayerTicksToGoIdle = "playerTicksToGoIdle";
   public static String NBTDataPlayerMouseX = "playerMouseX";
   public static String NBTDataPlayerMouseY = "playerMouseY";
   public static String NBTDataPlayerMousePressed = "playerMousePressed";
   private static WatutNetworking instance;

   public static WatutNetworking instance() {
      return instance;
   }

   public WatutNetworking() {
      instance = this;
   }

   public abstract void clientSendToServer(CompoundTag var1);

   public abstract void serverSendToClientAll(CompoundTag var1);

   public abstract void serverSendToClientPlayer(CompoundTag var1, Player var2);

   public abstract void serverSendToClientNear(CompoundTag var1, Vec3 var2, double var3, Level var5);
}
