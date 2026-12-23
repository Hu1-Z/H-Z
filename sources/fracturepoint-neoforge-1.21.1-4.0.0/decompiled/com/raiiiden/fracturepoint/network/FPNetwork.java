package com.raiiiden.fracturepoint.network;

import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.client.ClientPackets;
import com.raiiiden.fracturepoint.config.FPConfig;
import com.raiiiden.fracturepoint.gear.GearMenu;
import com.raiiiden.fracturepoint.gear.GearMenus;
import com.raiiiden.fracturepoint.gear.HelmetAccessories;
import com.raiiiden.fracturepoint.init.FPRecipes;
import com.raiiiden.fracturepoint.item.FsbShieldItem;
import com.raiiiden.fracturepoint.item.PatchItem;
import com.raiiiden.fracturepoint.plate.PlateCarrier;
import com.raiiiden.fracturepoint.plate.PlateRemoval;
import com.raiiiden.fracturepoint.vision.VisionPower;
import com.raiiiden.fracturepoint.vision.VisorToggle;
import com.raiiiden.fracturepoint.workstation.WorkstationMenu;
import com.raiiiden.fracturepoint.workstation.WorkstationRecipe;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class FPNetwork {
   private static final String VERSION = "8";

   private FPNetwork() {
   }

   public static void register(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("8");
      toServer(registrar, FPNetwork.SetVision.TYPE, FPNetwork.SetVision.CODEC, (message, player) -> VisionPower.setActive(player, message.on()));
      toServer(registrar, FPNetwork.ToggleVisor.TYPE, FPNetwork.ToggleVisor.CODEC, (message, player) -> VisorToggle.request(player));
      toServer(registrar, FPNetwork.ToggleHelmetLight.TYPE, FPNetwork.ToggleHelmetLight.CODEC, (message, player) -> HelmetAccessories.toggleLight(player));
      toServer(registrar, FPNetwork.ToggleShieldLight.TYPE, FPNetwork.ToggleShieldLight.CODEC, (message, player) -> FsbShieldItem.toggleLight(player));
      toServer(registrar, FPNetwork.RemovePlate.TYPE, FPNetwork.RemovePlate.CODEC, (message, player) -> PlateRemoval.request(player, message.side()));
      toServer(registrar, FPNetwork.OpenStorage.TYPE, FPNetwork.OpenStorage.CODEC, (message, player) -> GearMenus.openWorn(player));
      toServer(registrar, FPNetwork.ScrollStorage.TYPE, FPNetwork.ScrollStorage.CODEC, (message, player) -> {
         if (player.containerMenu instanceof GearMenu menu) {
            menu.setScrollRow(message.row());
            menu.broadcastFullState();
         }
      });
      toServer(registrar, FPNetwork.PaintPatch.TYPE, FPNetwork.PaintPatch.CODEC, (message, player) -> {
         ItemStack stack = player.getItemInHand(message.hand());
         if (FPConfig.customPatches()) {
            if (stack.getItem() instanceof PatchItem patch && patch.definition().custom()) {
               PatchItem.setPixels(stack, message.pixels());
               PatchItem.setAuthor(stack, player.getGameProfile().getName(), player.getUUID());
            }
         }
      });
      toServer(
         registrar,
         FPNetwork.FillBench.TYPE,
         FPNetwork.FillBench.CODEC,
         (message, player) -> {
            if (player.containerMenu instanceof WorkstationMenu menu) {
               WorkstationRecipe var8 = null;
               if (!message.recipe().isEmpty()) {
                  ResourceLocation id = ResourceLocation.tryParse(message.recipe());
                  if (id == null) {
                     return;
                  }

                  Optional<RecipeHolder<?>> found = player.level().getRecipeManager().byKey(id);
                  if (found.isEmpty()
                     || !(found.get().value() instanceof WorkstationRecipe workstation)
                     || workstation.getType() != FPRecipes.BALLISTICS_BENCH_TYPE.get()) {
                     return;
                  }

                  var8 = workstation;
               }

               menu.fill(player, var8);
            }
         }
      );
      toServer(registrar, FPNetwork.MovePatch.TYPE, FPNetwork.MovePatch.CODEC, (message, player) -> {
         if (player.containerMenu instanceof WorkstationMenu menu) {
            menu.placeSelectedPatch(message.face(), message.x(), message.y());
         }
      });
      toClient(registrar, FPNetwork.BatteryLevel.TYPE, FPNetwork.BatteryLevel.CODEC);
      toClient(registrar, FPNetwork.VisionOff.TYPE, FPNetwork.VisionOff.CODEC);
      toClient(registrar, FPNetwork.VisorAnimation.TYPE, FPNetwork.VisorAnimation.CODEC);
      toClient(registrar, FPNetwork.Phantom.TYPE, FPNetwork.Phantom.CODEC);
      toClient(registrar, FPNetwork.PlateHit.TYPE, FPNetwork.PlateHit.CODEC);
      toClient(registrar, FPNetwork.VisionState.TYPE, FPNetwork.VisionState.CODEC);
      toServer(registrar, FPNetwork.WipeVisor.TYPE, FPNetwork.WipeVisor.CODEC, (message, player) -> sendVisorWiped(player));
      toClient(registrar, FPNetwork.VisorWiped.TYPE, FPNetwork.VisorWiped.CODEC);
   }

   private static <T extends CustomPacketPayload> void toServer(
      PayloadRegistrar registrar, Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, BiConsumer<T, ServerPlayer> handler
   ) {
      registrar.playToServer(type, codec, (message, context) -> {
         if (context.player() instanceof ServerPlayer player) {
            handler.accept((T)message, player);
         }
      });
   }

   private static <T extends CustomPacketPayload> void toClient(PayloadRegistrar registrar, Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
      registrar.playToClient(type, codec, (message, context) -> ClientPackets.handle(message));
   }

   private static <T extends CustomPacketPayload> Type<T> type(String name) {
      return new Type(FracturePoint.id(name));
   }

   public static void sendToServer(CustomPacketPayload message) {
      PacketDistributor.sendToServer(message, new CustomPacketPayload[0]);
   }

   public static void sendBatteryLevel(ServerPlayer player, int energy) {
      PacketDistributor.sendToPlayer(player, new FPNetwork.BatteryLevel(energy), new CustomPacketPayload[0]);
   }

   public static void sendVisionOff(ServerPlayer player) {
      PacketDistributor.sendToPlayer(player, new FPNetwork.VisionOff(), new CustomPacketPayload[0]);
   }

   public static void sendVisorAnimation(ServerPlayer player, boolean open, int toggleTick) {
      PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new FPNetwork.VisorAnimation(player.getId(), open, toggleTick), new CustomPacketPayload[0]);
   }

   public static void sendPhantom(ServerPlayer player, ItemStack stack, String animation, int duration) {
      PacketDistributor.sendToPlayersTrackingEntityAndSelf(
         player, new FPNetwork.Phantom(player.getId(), stack, animation, duration), new CustomPacketPayload[0]
      );
   }

   public static void sendVisorWiped(ServerPlayer player) {
      PacketDistributor.sendToPlayersTrackingEntity(player, new FPNetwork.VisorWiped(player.getId()), new CustomPacketPayload[0]);
   }

   public static void sendPlateHit(ServerPlayer player, boolean front, float strength, boolean broke) {
      PacketDistributor.sendToPlayer(player, new FPNetwork.PlateHit(front, strength, broke), new CustomPacketPayload[0]);
   }

   public static void sendVisionState(ServerPlayer player, boolean on) {
      PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new FPNetwork.VisionState(player.getId(), on), new CustomPacketPayload[0]);
   }

   public static void sendVisionState(ServerPlayer to, ServerPlayer about, boolean on) {
      PacketDistributor.sendToPlayer(to, new FPNetwork.VisionState(about.getId(), on), new CustomPacketPayload[0]);
   }

   public record BatteryLevel(int energy) implements CustomPacketPayload {
      public static final Type<FPNetwork.BatteryLevel> TYPE = FPNetwork.type("battery_level");
      public static final StreamCodec<FriendlyByteBuf, FPNetwork.BatteryLevel> CODEC = CustomPacketPayload.codec(
         FPNetwork.BatteryLevel::write, FPNetwork.BatteryLevel::read
      );

      public Type<FPNetwork.BatteryLevel> type() {
         return TYPE;
      }

      void write(FriendlyByteBuf buffer) {
         buffer.writeVarInt(this.energy);
      }

      static FPNetwork.BatteryLevel read(FriendlyByteBuf buffer) {
         return new FPNetwork.BatteryLevel(buffer.readVarInt());
      }
   }

   public record FillBench(String recipe) implements CustomPacketPayload {
      public static final Type<FPNetwork.FillBench> TYPE = FPNetwork.type("fill_bench");
      public static final StreamCodec<FriendlyByteBuf, FPNetwork.FillBench> CODEC = CustomPacketPayload.codec(
         FPNetwork.FillBench::write, FPNetwork.FillBench::read
      );

      public Type<FPNetwork.FillBench> type() {
         return TYPE;
      }

      void write(FriendlyByteBuf buffer) {
         buffer.writeUtf(this.recipe, 256);
      }

      static FPNetwork.FillBench read(FriendlyByteBuf buffer) {
         return new FPNetwork.FillBench(buffer.readUtf(256));
      }
   }

   public record MovePatch(int face, float x, float y) implements CustomPacketPayload {
      public static final Type<FPNetwork.MovePatch> TYPE = FPNetwork.type("move_patch");
      public static final StreamCodec<FriendlyByteBuf, FPNetwork.MovePatch> CODEC = CustomPacketPayload.codec(
         FPNetwork.MovePatch::write, FPNetwork.MovePatch::read
      );

      public Type<FPNetwork.MovePatch> type() {
         return TYPE;
      }

      void write(FriendlyByteBuf buffer) {
         buffer.writeByte(this.face);
         buffer.writeFloat(this.x);
         buffer.writeFloat(this.y);
      }

      static FPNetwork.MovePatch read(FriendlyByteBuf buffer) {
         return new FPNetwork.MovePatch(buffer.readByte(), buffer.readFloat(), buffer.readFloat());
      }
   }

   public record OpenStorage() implements CustomPacketPayload {
      public static final Type<FPNetwork.OpenStorage> TYPE = FPNetwork.type("open_storage");
      public static final StreamCodec<FriendlyByteBuf, FPNetwork.OpenStorage> CODEC = StreamCodec.unit(new FPNetwork.OpenStorage());

      public Type<FPNetwork.OpenStorage> type() {
         return TYPE;
      }
   }

   public record PaintPatch(InteractionHand hand, byte[] pixels) implements CustomPacketPayload {
      public static final Type<FPNetwork.PaintPatch> TYPE = FPNetwork.type("paint_patch");
      public static final StreamCodec<FriendlyByteBuf, FPNetwork.PaintPatch> CODEC = CustomPacketPayload.codec(
         FPNetwork.PaintPatch::write, FPNetwork.PaintPatch::read
      );

      public Type<FPNetwork.PaintPatch> type() {
         return TYPE;
      }

      void write(FriendlyByteBuf buffer) {
         buffer.writeEnum(this.hand);
         buffer.writeByteArray(this.pixels);
      }

      static FPNetwork.PaintPatch read(FriendlyByteBuf buffer) {
         return new FPNetwork.PaintPatch((InteractionHand)buffer.readEnum(InteractionHand.class), buffer.readByteArray(256));
      }
   }

   public record Phantom(int entityId, ItemStack stack, String animation, int duration) implements CustomPacketPayload {
      public static final Type<FPNetwork.Phantom> TYPE = FPNetwork.type("phantom");
      public static final StreamCodec<RegistryFriendlyByteBuf, FPNetwork.Phantom> CODEC = CustomPacketPayload.codec(
         FPNetwork.Phantom::write, FPNetwork.Phantom::read
      );

      public Type<FPNetwork.Phantom> type() {
         return TYPE;
      }

      void write(RegistryFriendlyByteBuf buffer) {
         buffer.writeVarInt(this.entityId);
         ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, this.stack);
         buffer.writeUtf(this.animation);
         buffer.writeVarInt(this.duration);
      }

      static FPNetwork.Phantom read(RegistryFriendlyByteBuf buffer) {
         return new FPNetwork.Phantom(buffer.readVarInt(), (ItemStack)ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer), buffer.readUtf(), buffer.readVarInt());
      }
   }

   public record PlateHit(boolean front, float strength, boolean broke) implements CustomPacketPayload {
      public static final Type<FPNetwork.PlateHit> TYPE = FPNetwork.type("plate_hit");
      public static final StreamCodec<FriendlyByteBuf, FPNetwork.PlateHit> CODEC = CustomPacketPayload.codec(
         FPNetwork.PlateHit::write, FPNetwork.PlateHit::read
      );

      public Type<FPNetwork.PlateHit> type() {
         return TYPE;
      }

      void write(FriendlyByteBuf buffer) {
         buffer.writeBoolean(this.front);
         buffer.writeFloat(this.strength);
         buffer.writeBoolean(this.broke);
      }

      static FPNetwork.PlateHit read(FriendlyByteBuf buffer) {
         return new FPNetwork.PlateHit(buffer.readBoolean(), buffer.readFloat(), buffer.readBoolean());
      }
   }

   public record RemovePlate(PlateCarrier.Side side) implements CustomPacketPayload {
      public static final Type<FPNetwork.RemovePlate> TYPE = FPNetwork.type("remove_plate");
      public static final StreamCodec<FriendlyByteBuf, FPNetwork.RemovePlate> CODEC = CustomPacketPayload.codec(
         FPNetwork.RemovePlate::write, FPNetwork.RemovePlate::read
      );

      public Type<FPNetwork.RemovePlate> type() {
         return TYPE;
      }

      void write(FriendlyByteBuf buffer) {
         buffer.writeEnum(this.side);
      }

      static FPNetwork.RemovePlate read(FriendlyByteBuf buffer) {
         return new FPNetwork.RemovePlate((PlateCarrier.Side)buffer.readEnum(PlateCarrier.Side.class));
      }
   }

   public record ScrollStorage(int row) implements CustomPacketPayload {
      public static final Type<FPNetwork.ScrollStorage> TYPE = FPNetwork.type("scroll_storage");
      public static final StreamCodec<FriendlyByteBuf, FPNetwork.ScrollStorage> CODEC = CustomPacketPayload.codec(
         FPNetwork.ScrollStorage::write, FPNetwork.ScrollStorage::read
      );

      public Type<FPNetwork.ScrollStorage> type() {
         return TYPE;
      }

      void write(FriendlyByteBuf buffer) {
         buffer.writeVarInt(this.row);
      }

      static FPNetwork.ScrollStorage read(FriendlyByteBuf buffer) {
         return new FPNetwork.ScrollStorage(buffer.readVarInt());
      }
   }

   public record SetVision(boolean on) implements CustomPacketPayload {
      public static final Type<FPNetwork.SetVision> TYPE = FPNetwork.type("set_vision");
      public static final StreamCodec<FriendlyByteBuf, FPNetwork.SetVision> CODEC = CustomPacketPayload.codec(
         FPNetwork.SetVision::write, FPNetwork.SetVision::read
      );

      public Type<FPNetwork.SetVision> type() {
         return TYPE;
      }

      void write(FriendlyByteBuf buffer) {
         buffer.writeBoolean(this.on);
      }

      static FPNetwork.SetVision read(FriendlyByteBuf buffer) {
         return new FPNetwork.SetVision(buffer.readBoolean());
      }
   }

   public record ToggleHelmetLight() implements CustomPacketPayload {
      public static final Type<FPNetwork.ToggleHelmetLight> TYPE = FPNetwork.type("toggle_helmet_light");
      public static final StreamCodec<FriendlyByteBuf, FPNetwork.ToggleHelmetLight> CODEC = StreamCodec.unit(new FPNetwork.ToggleHelmetLight());

      public Type<FPNetwork.ToggleHelmetLight> type() {
         return TYPE;
      }
   }

   public record ToggleShieldLight() implements CustomPacketPayload {
      public static final Type<FPNetwork.ToggleShieldLight> TYPE = FPNetwork.type("toggle_shield_light");
      public static final StreamCodec<FriendlyByteBuf, FPNetwork.ToggleShieldLight> CODEC = StreamCodec.unit(new FPNetwork.ToggleShieldLight());

      public Type<FPNetwork.ToggleShieldLight> type() {
         return TYPE;
      }
   }

   public record ToggleVisor() implements CustomPacketPayload {
      public static final Type<FPNetwork.ToggleVisor> TYPE = FPNetwork.type("toggle_visor");
      public static final StreamCodec<FriendlyByteBuf, FPNetwork.ToggleVisor> CODEC = StreamCodec.unit(new FPNetwork.ToggleVisor());

      public Type<FPNetwork.ToggleVisor> type() {
         return TYPE;
      }
   }

   public record VisionOff() implements CustomPacketPayload {
      public static final Type<FPNetwork.VisionOff> TYPE = FPNetwork.type("vision_off");
      public static final StreamCodec<FriendlyByteBuf, FPNetwork.VisionOff> CODEC = StreamCodec.unit(new FPNetwork.VisionOff());

      public Type<FPNetwork.VisionOff> type() {
         return TYPE;
      }
   }

   public record VisionState(int entityId, boolean on) implements CustomPacketPayload {
      public static final Type<FPNetwork.VisionState> TYPE = FPNetwork.type("vision_state");
      public static final StreamCodec<FriendlyByteBuf, FPNetwork.VisionState> CODEC = CustomPacketPayload.codec(
         FPNetwork.VisionState::write, FPNetwork.VisionState::read
      );

      public Type<FPNetwork.VisionState> type() {
         return TYPE;
      }

      void write(FriendlyByteBuf buffer) {
         buffer.writeVarInt(this.entityId);
         buffer.writeBoolean(this.on);
      }

      static FPNetwork.VisionState read(FriendlyByteBuf buffer) {
         return new FPNetwork.VisionState(buffer.readVarInt(), buffer.readBoolean());
      }
   }

   public record VisorAnimation(int entityId, boolean open, int toggleTick) implements CustomPacketPayload {
      public static final Type<FPNetwork.VisorAnimation> TYPE = FPNetwork.type("visor_animation");
      public static final StreamCodec<FriendlyByteBuf, FPNetwork.VisorAnimation> CODEC = CustomPacketPayload.codec(
         FPNetwork.VisorAnimation::write, FPNetwork.VisorAnimation::read
      );

      public Type<FPNetwork.VisorAnimation> type() {
         return TYPE;
      }

      void write(FriendlyByteBuf buffer) {
         buffer.writeVarInt(this.entityId);
         buffer.writeBoolean(this.open);
         buffer.writeVarInt(this.toggleTick);
      }

      static FPNetwork.VisorAnimation read(FriendlyByteBuf buffer) {
         return new FPNetwork.VisorAnimation(buffer.readVarInt(), buffer.readBoolean(), buffer.readVarInt());
      }
   }

   public record VisorWiped(int entityId) implements CustomPacketPayload {
      public static final Type<FPNetwork.VisorWiped> TYPE = FPNetwork.type("visor_wiped");
      public static final StreamCodec<FriendlyByteBuf, FPNetwork.VisorWiped> CODEC = CustomPacketPayload.codec(
         FPNetwork.VisorWiped::write, FPNetwork.VisorWiped::read
      );

      public Type<FPNetwork.VisorWiped> type() {
         return TYPE;
      }

      void write(FriendlyByteBuf buffer) {
         buffer.writeVarInt(this.entityId);
      }

      static FPNetwork.VisorWiped read(FriendlyByteBuf buffer) {
         return new FPNetwork.VisorWiped(buffer.readVarInt());
      }
   }

   public record WipeVisor() implements CustomPacketPayload {
      public static final Type<FPNetwork.WipeVisor> TYPE = FPNetwork.type("wipe_visor");
      public static final StreamCodec<FriendlyByteBuf, FPNetwork.WipeVisor> CODEC = StreamCodec.unit(new FPNetwork.WipeVisor());

      public Type<FPNetwork.WipeVisor> type() {
         return TYPE;
      }
   }
}
