package net.geforcemods.securitycraft.blockentities;

import com.google.common.collect.ImmutableList;
import it.unimi.dsi.fastutil.objects.Object2BooleanArrayMap;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.ILinkedAction;
import net.geforcemods.securitycraft.api.LinkableBlockEntity;
import net.geforcemods.securitycraft.api.LinkedBlock;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.blocks.LaserBlock;
import net.geforcemods.securitycraft.blocks.LaserFieldBlock;
import net.geforcemods.securitycraft.inventory.InsertOnlyInvWrapper;
import net.geforcemods.securitycraft.inventory.LaserBlockMenu;
import net.geforcemods.securitycraft.inventory.LensContainer;
import net.geforcemods.securitycraft.items.ModuleItem;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.network.client.UpdateLaserColors;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerListener;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.network.PacketDistributor;

public class LaserBlockBlockEntity extends LinkableBlockEntity implements MenuProvider, ContainerListener {
   protected List<LinkedBlock> linkedBlocks = new ArrayList<>();
   private Option.DisabledOption disabled = new Option.DisabledOption(false) {
      @Override
      public void toggle() {
         this.setValue(!this.get());
         LaserBlockBlockEntity.this.setLasersAccordingToDisabledOption();
      }
   };
   private Option.IgnoreOwnerOption ignoreOwner = new Option.IgnoreOwnerOption(true);
   private Option.IntOption signalLength = new Option.SignalLengthOption(50);
   private Option.RespectInvisibilityOption respectInvisibility = new Option.RespectInvisibilityOption();
   private Map<Direction, Boolean> sideConfig = (Map<Direction, Boolean>)Util.make(() -> {
      EnumMap<Direction, Boolean> map = new EnumMap<>(Direction.class);

      for (Direction dir : Direction.values()) {
         map.put(dir, true);
      }

      return map;
   });
   private LensContainer lenses = new LensContainer(6);
   private long lastToggleTime;

   public LaserBlockBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)SCContent.LASER_BLOCK_BLOCK_ENTITY.get(), pos, state);
      this.lenses.addListener(this);
   }

   @Override
   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      super.saveAdditional(tag, lookupProvider);
      tag.put("sideConfig", saveSideConfig(this.sideConfig));

      for (int i = 0; i < this.lenses.getContainerSize(); i++) {
         ItemStack lens = this.lenses.getItem(i);
         if (!lens.isEmpty()) {
            tag.put("lens" + i, lens.saveOptional(lookupProvider));
         }
      }
   }

   public static CompoundTag saveSideConfig(Map<Direction, Boolean> sideConfig) {
      CompoundTag sideConfigTag = new CompoundTag();
      sideConfig.forEach((dir, enabled) -> sideConfigTag.putBoolean(dir.getName(), enabled));
      return sideConfigTag;
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      super.loadAdditional(tag, lookupProvider);
      this.sideConfig = loadSideConfig(tag.getCompound("sideConfig"));

      for (int i = 0; i < this.lenses.getContainerSize(); i++) {
         this.lenses.setItemExclusively(i, Utils.parseOptional(lookupProvider, tag.getCompound("lens" + i)));
      }

      this.lenses.setChanged();
   }

   public static Map<Direction, Boolean> loadSideConfig(CompoundTag sideConfigTag) {
      EnumMap<Direction, Boolean> sideConfig = new EnumMap<>(Direction.class);

      for (Direction dir : Direction.values()) {
         if (sideConfigTag.contains(dir.getName(), 1)) {
            sideConfig.put(dir, sideConfigTag.getBoolean(dir.getName()));
         } else {
            sideConfig.put(dir, true);
         }
      }

      return sideConfig;
   }

   public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
      super.writeClientSideData(menu, buffer);
      buffer.writeBlockPos(this.worldPosition);
      buffer.writeNbt(saveSideConfig(this.sideConfig));
   }

   @Override
   protected ImmutableList<LinkedBlock> getLinkedBlocks() {
      return ImmutableList.copyOf(this.linkedBlocks);
   }

   @Override
   protected void addLinkedBlock(LinkedBlock block) {
      this.linkedBlocks.add(block);
   }

   @Override
   protected void removeLinkedBlock(LinkedBlock block) {
      this.linkedBlocks.remove(block);
   }

   @Override
   protected void onLinkedBlockAction(ILinkedAction param1, List<LinkableBlockEntity> param2) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.IllegalStateException: Could not find destination nodes for stat id {Block}:48 from source 118_tail
      //   at org.jetbrains.java.decompiler.modules.decompiler.flow.FlattenStatementsHelper.setEdges(FlattenStatementsHelper.java:563)
      //   at org.jetbrains.java.decompiler.modules.decompiler.flow.FlattenStatementsHelper.buildDirectGraph(FlattenStatementsHelper.java:50)
      //   at org.jetbrains.java.decompiler.modules.decompiler.sforms.SFormsConstructor.splitVariables(SFormsConstructor.java:74)
      //   at org.jetbrains.java.decompiler.modules.decompiler.StackVarsProcessor.simplifyStackVars(StackVarsProcessor.java:54)
      //   at org.jetbrains.java.decompiler.modules.decompiler.StackVarsProcessor.simplifyStackVars(StackVarsProcessor.java:43)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:317)
      //
      // Bytecode:
      // 000: aload 1
      // 001: dup
      // 002: invokestatic java/util/Objects.requireNonNull (Ljava/lang/Object;)Ljava/lang/Object;
      // 005: pop
      // 006: astore 3
      // 007: bipush 0
      // 008: istore 4
      // 00a: aload 3
      // 00b: iload 4
      // 00d: invokedynamic typeSwitch (Ljava/lang/Object;I)I bsm=java/lang/runtime/SwitchBootstraps.typeSwitch (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ net/geforcemods/securitycraft/api/ILinkedAction$OptionChanged, net/geforcemods/securitycraft/api/ILinkedAction$OptionChanged, net/geforcemods/securitycraft/api/ILinkedAction$ModuleInserted, net/geforcemods/securitycraft/api/ILinkedAction$ModuleRemoved, net/geforcemods/securitycraft/api/ILinkedAction$OwnerChanged, net/geforcemods/securitycraft/api/ILinkedAction$StateChanged ]
      // 012: tableswitch 642 0 5 38 284 319 369 408 442
      // 038: aload 3
      // 039: checkcast net/geforcemods/securitycraft/api/ILinkedAction$OptionChanged
      // 03c: astore 5
      // 03e: aload 5
      // 040: invokevirtual net/geforcemods/securitycraft/api/ILinkedAction$OptionChanged.option ()Lnet/geforcemods/securitycraft/api/Option;
      // 043: astore 10
      // 045: bipush 0
      // 046: istore 11
      // 048: aload 10
      // 04a: iload 11
      // 04c: invokedynamic typeSwitch (Ljava/lang/Object;I)I bsm=java/lang/runtime/SwitchBootstraps.typeSwitch (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ net/geforcemods/securitycraft/api/Option$BooleanOption, net/geforcemods/securitycraft/api/Option$BooleanOption, net/geforcemods/securitycraft/api/Option$BooleanOption, net/geforcemods/securitycraft/api/Option$IntOption ]
      // 051: tableswitch 215 -1 3 215 35 82 125 168
      // 074: aload 10
      // 076: checkcast net/geforcemods/securitycraft/api/Option$BooleanOption
      // 079: astore 6
      // 07b: aload 6
      // 07d: invokevirtual net/geforcemods/securitycraft/api/Option$BooleanOption.getName ()Ljava/lang/String;
      // 080: aload 0
      // 081: getfield net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.disabled Lnet/geforcemods/securitycraft/api/Option$DisabledOption;
      // 084: invokevirtual net/geforcemods/securitycraft/api/Option$DisabledOption.getName ()Ljava/lang/String;
      // 087: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 08a: ifne 093
      // 08d: bipush 1
      // 08e: istore 11
      // 090: goto 048
      // 093: aload 0
      // 094: getfield net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.disabled Lnet/geforcemods/securitycraft/api/Option$DisabledOption;
      // 097: aload 6
      // 099: invokevirtual net/geforcemods/securitycraft/api/Option$DisabledOption.copy (Lnet/geforcemods/securitycraft/api/Option;)V
      // 09c: aload 0
      // 09d: invokevirtual net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.setLasersAccordingToDisabledOption ()V
      // 0a0: goto 297
      // 0a3: aload 10
      // 0a5: checkcast net/geforcemods/securitycraft/api/Option$BooleanOption
      // 0a8: astore 7
      // 0aa: aload 7
      // 0ac: invokevirtual net/geforcemods/securitycraft/api/Option$BooleanOption.getName ()Ljava/lang/String;
      // 0af: aload 0
      // 0b0: getfield net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.ignoreOwner Lnet/geforcemods/securitycraft/api/Option$IgnoreOwnerOption;
      // 0b3: invokevirtual net/geforcemods/securitycraft/api/Option$IgnoreOwnerOption.getName ()Ljava/lang/String;
      // 0b6: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 0b9: ifne 0c2
      // 0bc: bipush 2
      // 0bd: istore 11
      // 0bf: goto 048
      // 0c2: aload 0
      // 0c3: getfield net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.ignoreOwner Lnet/geforcemods/securitycraft/api/Option$IgnoreOwnerOption;
      // 0c6: aload 7
      // 0c8: invokevirtual net/geforcemods/securitycraft/api/Option$IgnoreOwnerOption.copy (Lnet/geforcemods/securitycraft/api/Option;)V
      // 0cb: goto 297
      // 0ce: aload 10
      // 0d0: checkcast net/geforcemods/securitycraft/api/Option$BooleanOption
      // 0d3: astore 8
      // 0d5: aload 8
      // 0d7: invokevirtual net/geforcemods/securitycraft/api/Option$BooleanOption.getName ()Ljava/lang/String;
      // 0da: aload 0
      // 0db: getfield net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.respectInvisibility Lnet/geforcemods/securitycraft/api/Option$RespectInvisibilityOption;
      // 0de: invokevirtual net/geforcemods/securitycraft/api/Option$RespectInvisibilityOption.getName ()Ljava/lang/String;
      // 0e1: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 0e4: ifne 0ed
      // 0e7: bipush 3
      // 0e8: istore 11
      // 0ea: goto 048
      // 0ed: aload 0
      // 0ee: getfield net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.respectInvisibility Lnet/geforcemods/securitycraft/api/Option$RespectInvisibilityOption;
      // 0f1: aload 8
      // 0f3: invokevirtual net/geforcemods/securitycraft/api/Option$RespectInvisibilityOption.copy (Lnet/geforcemods/securitycraft/api/Option;)V
      // 0f6: goto 297
      // 0f9: aload 10
      // 0fb: checkcast net/geforcemods/securitycraft/api/Option$IntOption
      // 0fe: astore 9
      // 100: aload 9
      // 102: invokevirtual net/geforcemods/securitycraft/api/Option$IntOption.getName ()Ljava/lang/String;
      // 105: aload 0
      // 106: getfield net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.signalLength Lnet/geforcemods/securitycraft/api/Option$IntOption;
      // 109: invokevirtual net/geforcemods/securitycraft/api/Option$IntOption.getName ()Ljava/lang/String;
      // 10c: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 10f: ifne 118
      // 112: bipush 4
      // 113: istore 11
      // 115: goto 048
      // 118: aload 0
      // 119: getfield net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.signalLength Lnet/geforcemods/securitycraft/api/Option$IntOption;
      // 11c: aload 9
      // 11e: invokevirtual net/geforcemods/securitycraft/api/Option$IntOption.copy (Lnet/geforcemods/securitycraft/api/Option;)V
      // 121: aload 0
      // 122: invokevirtual net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.turnOffRedstoneOutput ()V
      // 125: goto 297
      // 128: bipush 1
      // 129: istore 4
      // 12b: goto 00a
      // 12e: aload 3
      // 12f: checkcast net/geforcemods/securitycraft/api/ILinkedAction$OptionChanged
      // 132: astore 10
      // 134: aload 10
      // 136: invokevirtual net/geforcemods/securitycraft/api/ILinkedAction$OptionChanged.option ()Lnet/geforcemods/securitycraft/api/Option;
      // 139: astore 12
      // 13b: aload 12
      // 13d: astore 11
      // 13f: new java/lang/UnsupportedOperationException
      // 142: dup
      // 143: aload 11
      // 145: invokevirtual net/geforcemods/securitycraft/api/Option.getName ()Ljava/lang/String;
      // 148: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Unhandled option synchronization in laser block! \u0001" ]
      // 14d: invokespecial java/lang/UnsupportedOperationException.<init> (Ljava/lang/String;)V
      // 150: athrow
      // 151: aload 3
      // 152: checkcast net/geforcemods/securitycraft/api/ILinkedAction$ModuleInserted
      // 155: astore 12
      // 157: aload 12
      // 159: invokevirtual net/geforcemods/securitycraft/api/ILinkedAction$ModuleInserted.stack ()Lnet/minecraft/world/item/ItemStack;
      // 15c: astore 16
      // 15e: aload 16
      // 160: astore 13
      // 162: aload 12
      // 164: invokevirtual net/geforcemods/securitycraft/api/ILinkedAction$ModuleInserted.module ()Lnet/geforcemods/securitycraft/items/ModuleItem;
      // 167: astore 16
      // 169: aload 16
      // 16b: astore 14
      // 16d: aload 12
      // 16f: invokevirtual net/geforcemods/securitycraft/api/ILinkedAction$ModuleInserted.wasModuleToggled ()Z
      // 172: istore 16
      // 174: iload 16
      // 176: istore 15
      // 178: aload 0
      // 179: aload 13
      // 17b: iload 15
      // 17d: invokevirtual net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.insertModule (Lnet/minecraft/world/item/ItemStack;Z)V
      // 180: goto 297
      // 183: aload 3
      // 184: checkcast net/geforcemods/securitycraft/api/ILinkedAction$ModuleRemoved
      // 187: astore 16
      // 189: aload 16
      // 18b: invokevirtual net/geforcemods/securitycraft/api/ILinkedAction$ModuleRemoved.moduleType ()Lnet/geforcemods/securitycraft/misc/ModuleType;
      // 18e: astore 19
      // 190: aload 19
      // 192: astore 17
      // 194: aload 16
      // 196: invokevirtual net/geforcemods/securitycraft/api/ILinkedAction$ModuleRemoved.wasModuleToggled ()Z
      // 199: istore 19
      // 19b: iload 19
      // 19d: istore 18
      // 19f: aload 0
      // 1a0: aload 17
      // 1a2: iload 18
      // 1a4: invokevirtual net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.removeModule (Lnet/geforcemods/securitycraft/misc/ModuleType;Z)V
      // 1a7: goto 297
      // 1aa: aload 3
      // 1ab: checkcast net/geforcemods/securitycraft/api/ILinkedAction$OwnerChanged
      // 1ae: astore 19
      // 1b0: aload 19
      // 1b2: invokevirtual net/geforcemods/securitycraft/api/ILinkedAction$OwnerChanged.newOwner ()Lnet/geforcemods/securitycraft/api/Owner;
      // 1b5: astore 21
      // 1b7: aload 21
      // 1b9: astore 20
      // 1bb: aload 0
      // 1bc: aload 20
      // 1be: invokevirtual net/geforcemods/securitycraft/api/Owner.getUUID ()Ljava/lang/String;
      // 1c1: aload 20
      // 1c3: invokevirtual net/geforcemods/securitycraft/api/Owner.getName ()Ljava/lang/String;
      // 1c6: invokevirtual net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.setOwner (Ljava/lang/String;Ljava/lang/String;)V
      // 1c9: goto 297
      // 1cc: aload 3
      // 1cd: checkcast net/geforcemods/securitycraft/api/ILinkedAction$StateChanged
      // 1d0: astore 21
      // 1d2: aload 21
      // 1d4: invokevirtual net/geforcemods/securitycraft/api/ILinkedAction$StateChanged.property ()Lnet/minecraft/world/level/block/state/properties/Property;
      // 1d7: astore 25
      // 1d9: aload 25
      // 1db: instanceof net/minecraft/world/level/block/state/properties/BooleanProperty
      // 1de: ifeq 21c
      // 1e1: aload 25
      // 1e3: checkcast net/minecraft/world/level/block/state/properties/BooleanProperty
      // 1e6: astore 22
      // 1e8: aload 21
      // 1ea: invokevirtual net/geforcemods/securitycraft/api/ILinkedAction$StateChanged.oldValue ()Ljava/lang/Comparable;
      // 1ed: astore 25
      // 1ef: aload 25
      // 1f1: instanceof java/lang/Boolean
      // 1f4: ifeq 21c
      // 1f7: aload 25
      // 1f9: checkcast java/lang/Boolean
      // 1fc: astore 23
      // 1fe: aload 21
      // 200: invokevirtual net/geforcemods/securitycraft/api/ILinkedAction$StateChanged.newValue ()Ljava/lang/Comparable;
      // 203: astore 25
      // 205: aload 25
      // 207: instanceof java/lang/Boolean
      // 20a: ifeq 21c
      // 20d: aload 25
      // 20f: checkcast java/lang/Boolean
      // 212: astore 24
      // 214: aload 22
      // 216: getstatic net/geforcemods/securitycraft/blocks/LaserBlock.POWERED Lnet/minecraft/world/level/block/state/properties/BooleanProperty;
      // 219: if_acmpeq 223
      // 21c: bipush 6
      // 21e: istore 4
      // 220: goto 00a
      // 223: aload 0
      // 224: invokevirtual net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.timeSinceLastToggle ()J
      // 227: ldc2_w 500
      // 22a: lcmp
      // 22b: ifge 238
      // 22e: aload 0
      // 22f: invokestatic java/lang/System.currentTimeMillis ()J
      // 232: invokevirtual net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.setLastToggleTime (J)V
      // 235: goto 297
      // 238: aload 0
      // 239: invokevirtual net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.getBlockState ()Lnet/minecraft/world/level/block/state/BlockState;
      // 23c: astore 25
      // 23e: aload 0
      // 23f: invokevirtual net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.getSignalLength ()I
      // 242: istore 26
      // 244: aload 0
      // 245: invokestatic java/lang/System.currentTimeMillis ()J
      // 248: invokevirtual net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.setLastToggleTime (J)V
      // 24b: aload 0
      // 24c: getfield net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.level Lnet/minecraft/world/level/Level;
      // 24f: aload 0
      // 250: getfield net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.worldPosition Lnet/minecraft/core/BlockPos;
      // 253: aload 25
      // 255: getstatic net/geforcemods/securitycraft/blocks/LaserBlock.POWERED Lnet/minecraft/world/level/block/state/properties/BooleanProperty;
      // 258: invokevirtual net/minecraft/world/level/block/state/BlockState.cycle (Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Object;
      // 25b: checkcast net/minecraft/world/level/block/state/BlockState
      // 25e: invokevirtual net/minecraft/world/level/Level.setBlockAndUpdate (Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z
      // 261: pop
      // 262: aload 0
      // 263: getfield net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.level Lnet/minecraft/world/level/Level;
      // 266: aload 0
      // 267: getfield net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.worldPosition Lnet/minecraft/core/BlockPos;
      // 26a: getstatic net/geforcemods/securitycraft/SCContent.LASER_BLOCK Lnet/neoforged/neoforge/registries/DeferredBlock;
      // 26d: invokevirtual net/neoforged/neoforge/registries/DeferredBlock.get ()Ljava/lang/Object;
      // 270: checkcast net/minecraft/world/level/block/Block
      // 273: invokestatic net/geforcemods/securitycraft/util/BlockUtils.updateIndirectNeighbors (Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;)V
      // 276: iload 26
      // 278: ifle 291
      // 27b: aload 0
      // 27c: getfield net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.level Lnet/minecraft/world/level/Level;
      // 27f: aload 0
      // 280: getfield net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.worldPosition Lnet/minecraft/core/BlockPos;
      // 283: getstatic net/geforcemods/securitycraft/SCContent.LASER_BLOCK Lnet/neoforged/neoforge/registries/DeferredBlock;
      // 286: invokevirtual net/neoforged/neoforge/registries/DeferredBlock.get ()Ljava/lang/Object;
      // 289: checkcast net/minecraft/world/level/block/Block
      // 28c: iload 26
      // 28e: invokevirtual net/minecraft/world/level/Level.scheduleTick (Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;I)V
      // 291: goto 297
      // 294: goto 297
      // 297: aload 2
      // 298: aload 0
      // 299: invokeinterface java/util/List.add (Ljava/lang/Object;)Z 2
      // 29e: pop
      // 29f: aload 0
      // 2a0: aload 1
      // 2a1: aload 2
      // 2a2: invokevirtual net/geforcemods/securitycraft/blockentities/LaserBlockBlockEntity.propagate (Lnet/geforcemods/securitycraft/api/ILinkedAction;Ljava/util/List;)V
      // 2a5: goto 2b6
      // 2a8: astore 3
      // 2a9: new java/lang/MatchException
      // 2ac: dup
      // 2ad: aload 3
      // 2ae: invokevirtual java/lang/Throwable.toString ()Ljava/lang/String;
      // 2b1: aload 3
      // 2b2: invokespecial java/lang/MatchException.<init> (Ljava/lang/String;Ljava/lang/Throwable;)V
      // 2b5: athrow
      // 2b6: return
      // try (15 -> 16): 267 java/lang/Throwable
      // try (106 -> 107): 267 java/lang/Throwable
      // try (121 -> 122): 267 java/lang/Throwable
      // try (126 -> 127): 267 java/lang/Throwable
      // try (131 -> 132): 267 java/lang/Throwable
      // try (144 -> 145): 267 java/lang/Throwable
      // try (149 -> 150): 267 java/lang/Throwable
      // try (162 -> 163): 267 java/lang/Throwable
      // try (177 -> 178): 267 java/lang/Throwable
      // try (186 -> 187): 267 java/lang/Throwable
      // try (195 -> 196): 267 java/lang/Throwable
   }

   @Override
   public <T> void onOptionChanged(Option<T> option) {
      if (option == this.signalLength) {
         this.turnOffRedstoneOutput();
      }

      super.onOptionChanged(option);
   }

   private void turnOffRedstoneOutput() {
      this.level.setBlockAndUpdate(this.worldPosition, (BlockState)this.getBlockState().setValue(LaserBlock.POWERED, false));
      BlockUtils.updateIndirectNeighbors(this.level, this.worldPosition, this.getBlockState().getBlock());
   }

   @Override
   public void onModuleInserted(ItemStack stack, ModuleType module, boolean toggled) {
      super.onModuleInserted(stack, module, toggled);
      if (module == ModuleType.DISGUISE) {
         DisguisableBlockEntity.onDisguiseModuleInserted(this, stack, toggled);
      } else if (module == ModuleType.SMART) {
         this.applyExistingSideConfig();
      }
   }

   @Override
   public void onModuleRemoved(ItemStack stack, ModuleType module, boolean toggled) {
      super.onModuleRemoved(stack, module, toggled);
      if (module == ModuleType.DISGUISE) {
         DisguisableBlockEntity.onDisguiseModuleRemoved(this, stack, toggled);
      } else if (module == ModuleType.REDSTONE) {
         if ((Boolean)this.getBlockState().getValue(LaserBlock.POWERED)) {
            this.turnOffRedstoneOutput();
         }
      } else if (module == ModuleType.SMART) {
         this.applyExistingSideConfig();
      }
   }

   public void containerChanged(Container container) {
      if (this.level != null) {
         for (Direction direction : Direction.values()) {
            int i = 1;
            BlockPos pos = this.getBlockPos();
            BlockPos modifiedPos = pos.relative(direction, i);
            BlockState stateAtModifiedPos = this.level.getBlockState(modifiedPos);
            List<BlockPos> positionsToUpdate = new ArrayList<>();

            while (i < ConfigHandler.SERVER.laserBlockRange.get() && stateAtModifiedPos.getBlock() != SCContent.LASER_BLOCK.get()) {
               modifiedPos = pos.relative(direction, ++i);
               stateAtModifiedPos = this.level.getBlockState(modifiedPos);
               positionsToUpdate.add(modifiedPos);
            }

            if (this.level.getBlockEntity(modifiedPos) instanceof LaserBlockBlockEntity otherLaser) {
               otherLaser.getLensContainer().setItemExclusively(direction.getOpposite().ordinal(), this.lenses.getItem(direction.ordinal()));
               if (!this.level.isClientSide) {
                  PacketDistributor.sendToPlayersInDimension((ServerLevel)this.level, new UpdateLaserColors(positionsToUpdate), new CustomPacketPayload[0]);
               }

               this.level.sendBlockUpdated(modifiedPos, stateAtModifiedPos, stateAtModifiedPos, 2);
            }
         }

         this.setChanged();
      }
   }

   public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket packet, Provider lookupProvider) {
      super.onDataPacket(net, packet, lookupProvider);
      DisguisableBlockEntity.onHandleUpdateTag(this);
   }

   public void onLoad() {
      super.onLoad();
      DisguisableBlockEntity.onHandleUpdateTag(this);
   }

   @Override
   public void readOptions(CompoundTag tag) {
      if (tag.contains("enabled")) {
         tag.putBoolean("disabled", !tag.getBoolean("enabled"));
      }

      for (Option<?> option : this.customOptions()) {
         option.load(tag);
      }
   }

   public static IItemHandler getCapability(LaserBlockBlockEntity be, Direction side) {
      return BlockUtils.isAllowedToExtractFromProtectedObject(side, be) ? new InvWrapper(be.lenses) : new InsertOnlyInvWrapper(be.lenses);
   }

   public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
      return new LaserBlockMenu(id, this.level, this.worldPosition, this.sideConfig, inventory);
   }

   public Component getDisplayName() {
      return super.getDisplayName();
   }

   public LensContainer getLensContainer() {
      return this.lenses;
   }

   public void setRemoved() {
      super.setRemoved();
      DisguisableBlockEntity.onSetRemoved(this);
   }

   @Override
   public ModuleType[] acceptedModules() {
      return new ModuleType[]{ModuleType.HARMING, ModuleType.ALLOWLIST, ModuleType.DISGUISE, ModuleType.REDSTONE, ModuleType.SMART};
   }

   @Override
   public Option<?>[] customOptions() {
      return new Option[]{this.disabled, this.ignoreOwner, this.signalLength, this.respectInvisibility};
   }

   public ModelData getModelData() {
      return DisguisableBlockEntity.getModelData(this);
   }

   public boolean isEnabled() {
      return !(Boolean)this.disabled.get();
   }

   @Override
   public boolean ignoresOwner() {
      return (Boolean)this.ignoreOwner.get();
   }

   public int getSignalLength() {
      return (Integer)this.signalLength.get();
   }

   public boolean isConsideredInvisible(LivingEntity entity) {
      return this.respectInvisibility.isConsideredInvisible(entity);
   }

   public void setLastToggleTime(long lastToggleTime) {
      this.lastToggleTime = lastToggleTime;
   }

   public long getLastToggleTime() {
      return this.lastToggleTime;
   }

   public long timeSinceLastToggle() {
      return System.currentTimeMillis() - this.getLastToggleTime();
   }

   public void applyNewSideConfig(Map<Direction, Boolean> sideConfig, Player player) {
      sideConfig.forEach((direction, enabled) -> this.setSideEnabled(direction, enabled, player));
   }

   public void applyExistingSideConfig() {
      for (Direction direction : Direction.values()) {
         this.toggleLaserOnSide(direction, this.isSideEnabled(direction), null, false);
      }
   }

   public void setSideEnabled(Direction direction, boolean enabled, Player player) {
      this.sideConfig.put(direction, enabled);
      if (this.isModuleEnabled(ModuleType.SMART)) {
         this.toggleLaserOnSide(direction, enabled, player, true);
      }
   }

   public void toggleLaserOnSide(Direction direction, boolean enabled, Player player, boolean modifyOtherLaser) {
      int i = 1;
      BlockPos pos = this.getBlockPos();
      BlockPos modifiedPos = pos.relative(direction, i);

      for (BlockState stateAtModifiedPos = this.level.getBlockState(modifiedPos);
         i < ConfigHandler.SERVER.laserBlockRange.get() && stateAtModifiedPos.getBlock() != SCContent.LASER_BLOCK.get();
         stateAtModifiedPos = this.level.getBlockState(modifiedPos)
      ) {
         modifiedPos = pos.relative(direction, ++i);
      }

      if (modifyOtherLaser && this.level.getBlockEntity(modifiedPos) instanceof LaserBlockBlockEntity otherLaser) {
         otherLaser.sideConfig.put(direction.getOpposite(), enabled);
      }

      if (enabled && this.getBlockState().getBlock() instanceof LaserBlock block) {
         block.setLaser(this.level, pos, direction, player);
      } else if (!enabled) {
         int boundType = LaserFieldBlock.getBoundType(direction);
         BlockUtils.removeInSequence(
            (directionToCheck, stateToCheck) -> stateToCheck.is((Block)SCContent.LASER_FIELD.get())
               && (Integer)stateToCheck.getValue(LaserFieldBlock.BOUNDTYPE) == boundType,
            this.level,
            this.worldPosition,
            direction
         );
      }
   }

   public Map<Direction, Boolean> getSideConfig() {
      return this.sideConfig;
   }

   public boolean isSideEnabled(Direction dir) {
      return !this.isModuleEnabled(ModuleType.SMART) || this.sideConfig.getOrDefault(dir, true);
   }

   private void setLasersAccordingToDisabledOption() {
      if (this.isEnabled()) {
         ((LaserBlock)this.getBlockState().getBlock()).setLaser(this.level, this.worldPosition, null);
      } else {
         LaserBlock.destroyAdjacentLasers(this.level, this.worldPosition);
      }
   }

   public ModuleType synchronizeWith(LaserBlockBlockEntity that) {
      if (!LinkableBlockEntity.isLinkedWith(this, that)) {
         Map<ItemStack, Boolean> bothInsertedModules = new Object2BooleanArrayMap();
         List<ModuleType> thisInsertedModules = this.getInsertedModules();
         List<ModuleType> thatInsertedModules = that.getInsertedModules();

         for (ModuleType type : thisInsertedModules) {
            if (thatInsertedModules.contains(type) && !ItemStack.isSameItemSameComponents(this.getModule(type), that.getModule(type))) {
               return type;
            }
         }

         LinkableBlockEntity.link(this, that);

         for (ModuleType type : thisInsertedModules) {
            bothInsertedModules.put(this.getModule(type).copy(), this.isModuleEnabled(type));
            this.removeModule(type, false);
         }

         for (ModuleType type : thatInsertedModules) {
            bothInsertedModules.put(that.getModule(type).copy(), that.isModuleEnabled(type));
            that.removeModule(type, false);
            this.propagate(new ILinkedAction.ModuleRemoved(type, false), that);
         }

         this.readOptions(that.writeOptions(new CompoundTag()));

         for (Entry<ItemStack, Boolean> entry : bothInsertedModules.entrySet()) {
            ItemStack module = entry.getKey();
            ModuleItem item = (ModuleItem)module.getItem();
            ModuleType type = item.getModuleType();
            this.insertModule(entry.getKey(), false);
            this.propagate(new ILinkedAction.ModuleInserted(module, item, false), this);
            this.toggleModuleState(type, entry.getValue());
            this.propagate(new ILinkedAction.ModuleInserted(module, item, true), this);
         }
      }

      return null;
   }
}
