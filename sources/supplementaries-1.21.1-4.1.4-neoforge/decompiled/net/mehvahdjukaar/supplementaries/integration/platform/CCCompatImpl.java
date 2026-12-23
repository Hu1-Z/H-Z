package net.mehvahdjukaar.supplementaries.integration.platform;

import dan200.computercraft.api.ForgeComputerCraftAPI;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.shared.media.items.PrintoutData;
import dan200.computercraft.shared.media.items.PrintoutItem;
import dan200.computercraft.shared.media.items.PrintoutData.Line;
import java.util.Objects;
import net.mehvahdjukaar.moonlight.api.util.math.EntityAngles;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SpeakerBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

public class CCCompatImpl {
   protected static BlockCapability<CCCompatImpl.SpeakerPeripheral, Direction> SPEAKER_CAP = BlockCapability.createSided(
      Supplementaries.res("speaker_block"), CCCompatImpl.SpeakerPeripheral.class
   );
   protected static BlockCapability<CCCompatImpl.CannonPeripheral, Direction> CANNON_CAP = BlockCapability.createSided(
      Supplementaries.res("cannon"), CCCompatImpl.CannonPeripheral.class
   );

   public static void init() {
      IEventBus currentBus = ModLoadingContext.get().getActiveContainer().getEventBus();
      currentBus.addListener(CCCompatImpl::registerCap);
   }

   public static void setup() {
      ForgeComputerCraftAPI.registerGenericCapability(SPEAKER_CAP);
      ForgeComputerCraftAPI.registerGenericCapability(CANNON_CAP);
   }

   public static void registerCap(RegisterCapabilitiesEvent event) {
      event.registerBlockEntity(SPEAKER_CAP, ModRegistry.SPEAKER_BLOCK_TILE.get(), (tile, object2) -> new CCCompatImpl.SpeakerPeripheral(tile));
      event.registerBlockEntity(CANNON_CAP, ModRegistry.CANNON_TILE.get(), (tile, object2) -> new CCCompatImpl.CannonPeripheral(tile));
   }

   public static int getPages(ItemStack itemstack) {
      return PrintoutData.getOrEmpty(itemstack).pages();
   }

   public static String[] getText(ItemStack itemstack) {
      return PrintoutData.getOrEmpty(itemstack).lines().stream().map(Line::text).toArray(String[]::new);
   }

   public static boolean isPrintedBook(Item item) {
      return item instanceof PrintoutItem;
   }

   public static final class CannonPeripheral implements IPeripheral {
      private final CannonBlockTile tile;

      public CannonPeripheral(CannonBlockTile tile) {
         this.tile = tile;
      }

      @LuaFunction
      public float getYaw() {
         Quaternionf orientation = this.tile.getLocalOrientation(1.0F);
         EntityAngles angles = EntityAngles.fromQuaternion(orientation);
         return angles.yaw();
      }

      @LuaFunction
      public void setYaw(double value) {
         Quaternionf orientation = this.tile.getLocalOrientation(1.0F);
         EntityAngles angles = EntityAngles.fromQuaternion(orientation);
         angles = EntityAngles.of(angles.pitch(), (float)value);
         this.tile.setLocalOrientation(angles.toQuaternion());
         this.tile.syncToClients(false);
      }

      @LuaFunction
      public float getPitch() {
         Quaternionf orientation = this.tile.getLocalOrientation(1.0F);
         EntityAngles angles = EntityAngles.fromQuaternion(orientation);
         return angles.pitch();
      }

      @LuaFunction
      public void setPitch(double value) {
         Quaternionf orientation = this.tile.getLocalOrientation(1.0F);
         EntityAngles angles = EntityAngles.fromQuaternion(orientation);
         angles = EntityAngles.of((float)value, angles.yaw());
         this.tile.setLocalOrientation(angles.toQuaternion());
         this.tile.syncToClients(false);
      }

      @LuaFunction
      public byte getPower() {
         return this.tile.getPowerLevel();
      }

      @LuaFunction
      public void setPower(int inPower) {
         byte power = (byte)Math.clamp(inPower, 1, 4);
         this.tile.setFirePower(power);
         this.tile.syncToClients(false);
      }

      @LuaFunction
      public void ignite() {
         this.tile.ignite(null);
      }

      public String getType() {
         return "cannon";
      }

      public boolean equals(@Nullable IPeripheral obj) {
         if (obj == this) {
            return true;
         } else if (obj != null && obj.getClass() == this.getClass()) {
            CCCompatImpl.CannonPeripheral that = (CCCompatImpl.CannonPeripheral)obj;
            return this.tile == that.tile;
         } else {
            return false;
         }
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.tile);
      }

      @Override
      public String toString() {
         return "CannonPeripheral[tile=" + this.tile + "]";
      }
   }

   public static final class SpeakerPeripheral implements IPeripheral {
      private final SpeakerBlockTile tile;

      public SpeakerPeripheral(SpeakerBlockTile tile) {
         this.tile = tile;
      }

      @LuaFunction
      public void setNarrator(SpeakerBlockTile.Mode mode) {
         this.tile.setMode(mode);
         this.tile.setChanged();
      }

      @LuaFunction
      public SpeakerBlockTile.Mode getMode() {
         return this.tile.getMode();
      }

      @LuaFunction
      public String getMessage() {
         return this.tile.getMessage(false).getString();
      }

      @LuaFunction
      public void setMessage(String message) {
         this.tile.setMessage(Component.literal(message));
         this.tile.setChanged();
      }

      @LuaFunction
      public String getName() {
         return this.tile.getName().getString();
      }

      @LuaFunction
      public void setName(String name) {
         this.tile.setCustomName(Component.literal(name));
         this.tile.setChanged();
      }

      @LuaFunction
      public double getVolume() {
         return this.tile.getVolume();
      }

      @LuaFunction
      public void setVolume(double volume) {
         this.tile.setVolume(volume);
         this.tile.setChanged();
      }

      @LuaFunction
      public void activate() {
         this.tile.sendMessage();
      }

      @NotNull
      public String getType() {
         return "speaker_block";
      }

      public boolean equals(@Nullable IPeripheral other) {
         return Objects.equals(this, other);
      }

      public SpeakerBlockTile tile() {
         return this.tile;
      }

      @Override
      public boolean equals(Object obj) {
         if (obj == this) {
            return true;
         } else if (obj != null && obj.getClass() == this.getClass()) {
            CCCompatImpl.SpeakerPeripheral that = (CCCompatImpl.SpeakerPeripheral)obj;
            return this.tile == that.tile;
         } else {
            return false;
         }
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.tile);
      }

      @Override
      public String toString() {
         return "SpeakerPeripheral[tile=" + this.tile + "]";
      }
   }
}
