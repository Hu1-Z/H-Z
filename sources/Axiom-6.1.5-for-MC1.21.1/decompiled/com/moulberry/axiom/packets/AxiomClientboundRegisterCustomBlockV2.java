package com.moulberry.axiom.packets;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.custom_blocks.ServerCustomBlocks;
import com.moulberry.axiom.utils.NetworkHelper;
import java.util.List;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1799;
import net.minecraft.class_2540;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5455;
import org.jetbrains.annotations.Nullable;

public class AxiomClientboundRegisterCustomBlockV2 implements AxiomClientboundPacket {
   private static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:register_custom_block_v2");
   private final class_2960 id;
   private final String translationKey;
   private final List<class_2769<?>> properties;
   private final List<class_2680> blockStates;
   @Nullable
   private final class_1799 pickBlockItemStack;
   private final boolean sendServerPickBlockIfPossible;
   private final boolean preventRightClickInteraction;
   private final boolean preventShapeUpdates;
   private final List<class_2960> placementLogics;
   private final boolean automaticRotationAndMirroring;
   private final Map<class_2680, class_2680> rotateYMappings;
   private final Map<class_2680, class_2680> flipXMappings;
   private final Map<class_2680, class_2680> flipYMappings;
   private final Map<class_2680, class_2680> flipZMappings;

   public AxiomClientboundRegisterCustomBlockV2(
      class_2960 id,
      String translationKey,
      List<class_2769<?>> properties,
      List<class_2680> blockStates,
      @Nullable class_1799 pickBlockItemStack,
      boolean sendServerPickBlockIfPossible,
      boolean preventRightClickInteraction,
      boolean preventShapeUpdates,
      List<class_2960> placementLogics,
      boolean automaticRotationAndMirroring,
      Map<class_2680, class_2680> rotateYMappings,
      Map<class_2680, class_2680> flipXMappings,
      Map<class_2680, class_2680> flipYMappings,
      Map<class_2680, class_2680> flipZMappings
   ) {
      this.id = id;
      this.translationKey = translationKey;
      this.properties = properties;
      this.blockStates = blockStates;
      this.pickBlockItemStack = pickBlockItemStack;
      this.sendServerPickBlockIfPossible = sendServerPickBlockIfPossible;
      this.preventRightClickInteraction = preventRightClickInteraction;
      this.preventShapeUpdates = preventShapeUpdates;
      this.placementLogics = placementLogics;
      this.automaticRotationAndMirroring = automaticRotationAndMirroring;
      this.rotateYMappings = rotateYMappings;
      this.flipXMappings = flipXMappings;
      this.flipYMappings = flipYMappings;
      this.flipZMappings = flipZMappings;
   }

   public AxiomClientboundRegisterCustomBlockV2(class_2540 friendlyByteBuf) {
      this.id = friendlyByteBuf.method_10810();
      this.translationKey = friendlyByteBuf.method_19772();
      this.properties = NetworkHelper.readList(friendlyByteBuf, AxiomClientboundCustomBlocks::readProperty);
      this.blockStates = NetworkHelper.readList(friendlyByteBuf, NetworkHelper::readBlockStateByIdOrString);
      if (friendlyByteBuf.readBoolean()) {
         this.pickBlockItemStack = NetworkHelper.readItemStack(friendlyByteBuf);
      } else {
         this.pickBlockItemStack = null;
      }

      this.sendServerPickBlockIfPossible = friendlyByteBuf.readBoolean();
      this.preventRightClickInteraction = friendlyByteBuf.readBoolean();
      this.preventShapeUpdates = friendlyByteBuf.readBoolean();
      this.placementLogics = NetworkHelper.readList(friendlyByteBuf, class_2540::method_10810);
      this.automaticRotationAndMirroring = friendlyByteBuf.readBoolean();
      this.rotateYMappings = NetworkHelper.readLinkedHashMap(
         friendlyByteBuf, NetworkHelper::readBlockStateByIdOrString, NetworkHelper::readBlockStateByIdOrString
      );
      this.flipXMappings = NetworkHelper.readLinkedHashMap(
         friendlyByteBuf, NetworkHelper::readBlockStateByIdOrString, NetworkHelper::readBlockStateByIdOrString
      );
      this.flipYMappings = NetworkHelper.readLinkedHashMap(
         friendlyByteBuf, NetworkHelper::readBlockStateByIdOrString, NetworkHelper::readBlockStateByIdOrString
      );
      this.flipZMappings = NetworkHelper.readLinkedHashMap(
         friendlyByteBuf, NetworkHelper::readBlockStateByIdOrString, NetworkHelper::readBlockStateByIdOrString
      );
      int version = friendlyByteBuf.method_10816();
      if (version > 0) {
         friendlyByteBuf.method_52988(friendlyByteBuf.writerIndex());
      }
   }

   @Override
   public class_2960 packetIdentifier() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_10812(this.id);
      friendlyByteBuf.method_10814(this.translationKey);
      NetworkHelper.writeCollection(friendlyByteBuf, this.properties, AxiomClientboundCustomBlocks::writeProperty);
      NetworkHelper.writeCollection(friendlyByteBuf, this.blockStates, NetworkHelper::writeBlockState);
      if (this.pickBlockItemStack != null) {
         friendlyByteBuf.method_52964(true);
         NetworkHelper.writeItemStack(friendlyByteBuf, this.pickBlockItemStack);
      } else {
         friendlyByteBuf.method_52964(false);
      }

      friendlyByteBuf.method_52964(this.sendServerPickBlockIfPossible);
      friendlyByteBuf.method_52964(this.preventRightClickInteraction);
      friendlyByteBuf.method_52964(this.preventShapeUpdates);
      NetworkHelper.writeCollection(friendlyByteBuf, this.placementLogics, class_2540::method_10812);
      friendlyByteBuf.method_52964(this.automaticRotationAndMirroring);
      NetworkHelper.writeMap(friendlyByteBuf, this.rotateYMappings, NetworkHelper::writeBlockState, NetworkHelper::writeBlockState);
      NetworkHelper.writeMap(friendlyByteBuf, this.flipXMappings, NetworkHelper::writeBlockState, NetworkHelper::writeBlockState);
      NetworkHelper.writeMap(friendlyByteBuf, this.flipYMappings, NetworkHelper::writeBlockState, NetworkHelper::writeBlockState);
      NetworkHelper.writeMap(friendlyByteBuf, this.flipZMappings, NetworkHelper::writeBlockState, NetworkHelper::writeBlockState);
      friendlyByteBuf.method_10804(0);
   }

   @Override
   public void handle(class_310 client, class_5455 registryAccess) {
      try {
         ServerCustomBlocks.registerCustomBlock(
            this.id,
            this.translationKey,
            this.properties,
            this.blockStates,
            this.pickBlockItemStack,
            this.sendServerPickBlockIfPossible,
            this.preventRightClickInteraction,
            this.preventShapeUpdates,
            this.placementLogics,
            this.automaticRotationAndMirroring,
            this.rotateYMappings,
            this.flipXMappings,
            this.flipYMappings,
            this.flipZMappings
         );
      } catch (Exception e) {
         if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
            throw e;
         }

         Axiom.LOGGER.error("Failed to register custom block", e);
      }
   }

   public static void register() {
      AxiomClientboundPacket.register(IDENTIFIER, AxiomClientboundRegisterCustomBlockV2::new);
   }
}
