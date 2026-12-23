package dev.lootchest.admin;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent;
import net.neoforged.neoforge.event.level.ChunkEvent.Load;
import net.neoforged.neoforge.event.level.ChunkEvent.Unload;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Post;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;
import org.slf4j.Logger;

@Mod("lootchestadmin")
public final class LootChestAdmin {
   public static final String MOD_ID = "lootchestadmin";
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int ADMIN_LEVEL = 2;
   private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(Keys.ATTACHMENT_TYPES, "lootchestadmin");
   private static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, "lootchestadmin");
   private static final Supplier<AttachmentType<LootRule>> RULE = ATTACHMENTS.register(
      "loot_rule", () -> AttachmentType.builder(LootRule::defaults).serialize(new IAttachmentSerializer<CompoundTag, LootRule>() {
         public LootRule read(IAttachmentHolder var1, CompoundTag var2, Provider var3) {
            return LootRule.read(var2, var3).orElseGet(LootRule::defaults);
         }

         public CompoundTag write(LootRule var1, Provider var2) {
            return var1.write(var2);
         }
      }).build()
   );
   private static final Map<ServerLevel, LootChestAdmin.LoadedChests> WORLDS = new HashMap<>();
   private static final Map<ServerPlayer, LootChestAdmin.Editor> EDITORS = new WeakHashMap<>();
   private static final String COPY = "lootchestadmin:rule";
   private static final boolean CONCORD = ModList.get().isLoaded("concord_deco");
   public static Function<BlockEntity, CompoundTag> zoneTemplate = var0 -> null;

   public LootChestAdmin(IEventBus var1) {
      ATTACHMENTS.register(var1);
      SOUND_EVENTS.register("detstvo_ili", () -> SoundEvent.createVariableRangeEvent(SoundPadCatalog.DETSTVO));
      SOUND_EVENTS.register(var1);
      var1.addListener(LootPackets::register);
      SoundPadCatalog.initialize();
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, LootChestAdmin::rightClick);
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, LootChestAdmin::placed);
      NeoForge.EVENT_BUS.addListener(LootChestAdmin::chunkLoad);
      NeoForge.EVENT_BUS.addListener(LootChestAdmin::chunkUnload);
      NeoForge.EVENT_BUS.addListener(LootChestAdmin::levelUnload);
      NeoForge.EVENT_BUS.addListener(LootChestAdmin::tick);
      NeoForge.EVENT_BUS.addListener(SoundPad::tick);
      NeoForge.EVENT_BUS.addListener(SoundPad::onLogin);
      NeoForge.EVENT_BUS.addListener(SoundPad::registerCommands);
   }

   static void handleRequest(ServerPlayer var0, CompoundTag var1) {
      String var2 = var1.getString("action");
      boolean var3 = var2.equals("loot_presets") && var0.server.isSingleplayerOwner(var0.getGameProfile());
      if (!var0.hasPermissions(2) && !var3) {
         status(var0, "no_permission");
      } else {
         switch (var2) {
            case "loot_presets":
               LootPresets.handle(var0, var1);
               break;
            case "copy":
               copySettings(var0, var1);
               break;
            case "open_panel":
               sendPanel(var0);
               break;
            case "set_tool":
               ResourceLocation var6 = ResourceLocation.tryParse(var1.getString("item"));
               if (var6 == null || !BuiltInRegistries.ITEM.containsKey(var6) || BuiltInRegistries.ITEM.get(var6) == Items.AIR) {
                  status(var0, "invalid_item");
                  return;
               }

               ToolData.get(var0.server).choose(var6);
               SoundPad.syncTools(var0.server);
               status(var0, "tool_saved");
               sendPanel(var0);
               break;
            case "clear_tool":
               ToolData.get(var0.server).choose(null);
               SoundPad.syncTools(var0.server);
               status(var0, "tool_removed");
               sendPanel(var0);
               break;
            case "save":
            case "remove":
               editRule(var0, var1);
               break;
            case "sound_open":
            case "sound_save":
            case "sound_arm":
            case "sound_arm_loop":
            case "sound_remove_arm":
            case "sound_stop":
            case "sound_disarm":
            case "sound_target":
               SoundPad.handle(var0, var1);
         }
      }
   }

   private static void sendPanel(ServerPlayer var0) {
      CompoundTag var1 = new CompoundTag();
      var1.putString("screen", "panel");
      ResourceLocation var2 = ToolData.get(var0.server).item;
      if (var2 != null) {
         var1.putString("item", var2.toString());
      }

      PacketDistributor.sendToPlayer(var0, new LootPackets.Reply(var1), new CustomPacketPayload[0]);
   }

   private static void rightClick(RightClickBlock var0) {
      if (var0.getEntity() instanceof ServerPlayer var1
         && var0.getHand() == InteractionHand.MAIN_HAND
         && var1.hasPermissions(2)
         && !var1.isShiftKeyDown()
         && var0.getUseBlock() != TriState.FALSE
         && holdsTool(var1)) {
         ServerLevel var9 = var1.serverLevel();
         BlockPos var3 = var0.getPos().immutable();
         if (SoundPad.useArmed(var1, var3)) {
            var0.setCanceled(true);
            var0.setCancellationResult(InteractionResult.SUCCESS);
         } else {
            BlockEntity var4 = resolveOwner(var9, var3);
            if (var4 != null && inventory(var9, var4) != null) {
               var0.setCanceled(true);
               var0.setCancellationResult(InteractionResult.SUCCESS);
               LootRule var5 = (LootRule)var4.getExistingData(RULE).orElse(null);
               LootChestAdmin.Editor var6 = new LootChestAdmin.Editor(UUID.randomUUID(), var9, var3, var4, var5);
               EDITORS.put(var1, var6);
               LootRule var7 = var5 == null ? LootRule.defaults() : var5;
               CompoundTag var8 = var7.write(var9.registryAccess());
               var8.putString("screen", "chest");
               var8.putUUID("token", var6.token());
               var8.putString("block", var4.getBlockState().getBlock().getDescriptionId());
               var8.putString("pos", var3.toShortString());
               PacketDistributor.sendToPlayer(var1, new LootPackets.Reply(var8), new CustomPacketPayload[0]);
            }
         }
      }
   }

   static boolean holdsTool(ServerPlayer var0) {
      ItemStack var1 = var0.getMainHandItem();
      ResourceLocation var2 = ToolData.get(var0.server).item;
      return !var1.isEmpty() && BuiltInRegistries.ITEM.getKey(var1.getItem()).equals(var2);
   }

   private static void editRule(ServerPlayer var0, CompoundTag var1) {
      LootChestAdmin.Editor var2 = EDITORS.get(var0);
      if (var2 != null
         && var1.hasUUID("token")
         && var2.token().equals(var1.getUUID("token"))
         && var0.serverLevel() == var2.level()
         && var0.canInteractWithBlock(var2.clicked(), 0.0)) {
         BlockEntity var3 = resolveOwner(var2.level(), var2.clicked());
         if (var3 == null || var3 != var2.owner() || inventory(var2.level(), var3) == null) {
            status(var0, "invalid_target");
         } else if (var3.getExistingData(RULE).orElse(null) != var2.original()) {
            status(var0, "conflict");
         } else if (var1.getString("action").equals("remove")) {
            clearRule(var3);
            clearRule(otherHalf(var2.level(), var3));
            EDITORS.remove(var0);
            finishEdit(var0, "rule_removed", var2.token());
         } else {
            LootRule var4 = LootRule.read(var1, var2.level().registryAccess()).orElse(null);
            if (var4 == null) {
               status(var0, "invalid_rule");
            } else {
               var4.resetClock(var2.level().getGameTime());
               clearRule(otherHalf(var2.level(), var3));
               var3.setData(RULE, var4);
               var3.setChanged();
               if (var4.enabled) {
                  loaded(var2.level()).add(var3.getBlockPos());
               }

               EDITORS.remove(var0);
               finishEdit(var0, "rule_saved", var2.token());
            }
         }
      } else {
         status(var0, "invalid_target");
      }
   }

   public static Map<BlockPos, BlockState> structure(Block var0, BlockPos var1, Direction var2) {
      return CONCORD ? Concord.cells(var0, var1, var2) : Map.of();
   }

   public static boolean storage(Block var0) {
      if (CONCORD && var0 instanceof EntityBlock var1) {
         BlockEntity var2 = var1.newBlockEntity(BlockPos.ZERO, var0.defaultBlockState());
         return var2 != null && Concord.isStorage(var2);
      } else {
         return false;
      }
   }

   private static void copySettings(ServerPlayer var0, CompoundTag var1) {
      BlockPos var2 = BlockPos.of(var1.getLong("pos"));
      if (var0.isCreative() && var0.canInteractWithBlock(var2, 0.0)) {
         ServerLevel var3 = var0.serverLevel();
         BlockEntity var4 = resolveOwner(var3, var2);
         if (var4 != null) {
            int var5 = var1.getInt("slot");
            if (var5 >= 0 && var5 < 9 && var0.getInventory().getItem(var5).is(var4.getBlockState().getBlock().asItem())) {
               CompoundTag var6 = var4.getExistingData(RULE).map(var1x -> var1x.write(var3.registryAccess())).orElseGet(() -> zoneTemplate.apply(var4));
               if (var6 != null) {
                  var6.remove("nextTick");
                  ItemStack var7 = new ItemStack(var4.getBlockState().getBlock());
                  CustomData.update(DataComponents.CUSTOM_DATA, var7, var1x -> var1x.put("lootchestadmin:rule", var6));
                  var7.set(DataComponents.LORE, new ItemLore(List.of(Component.literal("§6LootChest • настройки лута"))));
                  var0.getInventory().setItem(var5, var7);
                  var0.inventoryMenu.broadcastChanges();
               }
            }
         }
      }
   }

   private static void placed(EntityPlaceEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1 && var1.hasPermissions(2)) {
         ServerLevel var7 = var1.serverLevel();
         ItemStack var3 = var1.getMainHandItem();
         if (!var3.is(var7.getBlockState(var0.getPos()).getBlock().asItem())) {
            var3 = var1.getOffhandItem();
         }

         if (var3.is(var7.getBlockState(var0.getPos()).getBlock().asItem())) {
            CustomData var4 = (CustomData)var3.get(DataComponents.CUSTOM_DATA);
            if (var4 != null && var4.contains("lootchestadmin:rule")) {
               LootRule var5 = LootRule.read(var4.copyTag().getCompound("lootchestadmin:rule"), var7.registryAccess()).orElse(null);
               BlockEntity var6 = resolveOwner(var7, var0.getPos());
               if (var5 != null && var6 != null && inventory(var7, var6) != null) {
                  var5.resetClock(var7.getGameTime());
                  clearRule(otherHalf(var7, var6));
                  var6.setData(RULE, var5);
                  var6.setChanged();
                  if (var5.enabled) {
                     loaded(var7).add(var6.getBlockPos());
                  }
               }
            }
         }
      }
   }

   private static BlockEntity resolveOwner(ServerLevel var0, BlockPos var1) {
      if (!var0.hasChunkAt(var1)) {
         return null;
      }

      if (CONCORD) {
         var1 = Concord.anchor(var0.getBlockState(var1), var1);
      }

      if (!var0.hasChunkAt(var1)) {
         return null;
      }

      BlockEntity var2 = var0.getBlockEntity(var1);
      if (var2 != null && var2.getBlockState().getBlock() instanceof ChestBlock && var2.getBlockState().getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
         BlockEntity var3 = otherHalf(var0, var2);
         if (var3 == null) {
            return null;
         }

         BlockEntity var4 = var2.getBlockState().getValue(ChestBlock.TYPE) == ChestType.LEFT ? var2 : var3;
         BlockEntity var5 = var4 == var2 ? var3 : var2;
         return !var4.hasData(RULE) && var5.hasData(RULE) ? var5 : var4;
      } else {
         return var2;
      }
   }

   private static BlockEntity otherHalf(ServerLevel var0, BlockEntity var1) {
      BlockState var2 = var1.getBlockState();
      if (var2.getBlock() instanceof ChestBlock && var2.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
         BlockPos var3 = var1.getBlockPos().relative(ChestBlock.getConnectedDirection(var2));
         if (!var0.hasChunkAt(var3)) {
            return null;
         }

         BlockEntity var4 = var0.getBlockEntity(var3);
         return var4 != null && var4.getBlockState().getBlock() == var2.getBlock() && var4.getBlockState().getValue(ChestBlock.TYPE) != ChestType.SINGLE
            ? var4
            : null;
      } else {
         return null;
      }
   }

   private static void clearRule(BlockEntity var0) {
      if (var0 != null && var0.removeData(RULE) != null) {
         var0.setChanged();
      }
   }

   public static IItemHandler inventory(ServerLevel var0, BlockEntity var1) {
      if (CONCORD) {
         IItemHandler var2 = Concord.weapons(var1);
         if (var2 != null) {
            return var2;
         }
      }

      BlockPos var9 = var1.getBlockPos();
      BlockState var3 = var1.getBlockState();
      if (var3.getBlock() instanceof ChestBlock var11) {
         Container var14 = ChestBlock.getContainer(var11, var3, var0, var9, true);
         return var14 == null ? null : new InvWrapper(var14);
      } else {
         IItemHandler var4 = (IItemHandler)var0.getCapability(ItemHandler.BLOCK, var9, var3, var1, null);
         if (var4 != null && var4.getSlots() > 0) {
            return var4;
         }

         for (Direction var8 : Direction.values()) {
            var4 = (IItemHandler)var0.getCapability(ItemHandler.BLOCK, var9, var3, var1, var8);
            if (var4 != null && var4.getSlots() > 0) {
               return var4;
            }
         }

         return var1 instanceof Container var13 && var13.getContainerSize() > 0 ? new InvWrapper(var13) : null;
      }
   }

   private static LootChestAdmin.LoadedChests loaded(ServerLevel var0) {
      return WORLDS.computeIfAbsent(var0, var0x -> new LootChestAdmin.LoadedChests());
   }

   private static void chunkLoad(Load var0) {
      if (var0.getLevel() instanceof ServerLevel var1) {
         loaded(var1).pending.add(var0.getChunk().getPos());
      }
   }

   private static void chunkUnload(Unload var0) {
      if (var0.getLevel() instanceof ServerLevel var1) {
         LootChestAdmin.LoadedChests var4 = WORLDS.get(var1);
         if (var4 != null) {
            ChunkPos var3 = var0.getChunk().getPos();
            var4.pending.remove(var3);
            var4.active.remove(var3);
         }
      }
   }

   private static void levelUnload(net.neoforged.neoforge.event.level.LevelEvent.Unload var0) {
      if (var0.getLevel() instanceof ServerLevel var1) {
         WORLDS.remove(var1);
         EDITORS.values().removeIf(var1x -> var1x.level() == var1);
      }
   }

   private static void tick(Post var0) {
      if (var0.getLevel() instanceof ServerLevel var1 && var1.getGameTime() % 20L == 0L) {
         LootChestAdmin.LoadedChests var9 = WORLDS.get(var1);
         if (var9 != null) {
            for (ChunkPos var4 : new ArrayList<>(var9.pending)) {
               LevelChunk var5 = var1.getChunkSource().getChunkNow(var4.x, var4.z);
               if (var5 != null) {
                  var9.pending.remove(var4);

                  for (BlockPos var7 : new ArrayList(var5.getBlockEntitiesPos())) {
                     BlockEntity var8 = var1.getBlockEntity(var7);
                     if (var8 != null && var8.getExistingData(RULE).filter(var0x -> var0x.enabled).isPresent()) {
                        var9.add(var7);
                     }
                  }
               }
            }

            Iterator var10 = var9.active.entrySet().iterator();

            while (var10.hasNext()) {
               Entry var11 = (Entry)var10.next();
               ChunkPos var12 = (ChunkPos)var11.getKey();
               if (var1.getChunkSource().getChunkNow(var12.x, var12.z) != null) {
                  ((Set)var11.getValue()).removeIf(var1x -> !keepActive(var1, var1x));
                  if (((Set)var11.getValue()).isEmpty()) {
                     var10.remove();
                  }
               }
            }
         }
      }
   }

   private static boolean keepActive(ServerLevel var0, BlockPos var1) {
      BlockEntity var2 = var0.getBlockEntity(var1);
      LootRule var3 = var2 == null ? null : (LootRule)var2.getExistingData(RULE).orElse(null);
      if (var3 != null && var3.enabled) {
         if (var3.nextTick <= var0.getGameTime() && resolveOwner(var0, var1) == var2) {
            var3.resetClock(var0.getGameTime());
            var2.setChanged();

            try {
               IItemHandler var4 = inventory(var0, var2);
               if (var4 != null) {
                  var3.generate(var4, var0.getRandom());
               }
            } catch (RuntimeException var5) {
               LOGGER.warn("Could not fill loot inventory at {} in {}", new Object[]{var1, var0.dimension().location(), var5});
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static void finishEdit(ServerPlayer var0, String var1, UUID var2) {
      status(var0, var1);
      CompoundTag var3 = new CompoundTag();
      var3.putString("screen", "saved");
      var3.putUUID("token", var2);
      PacketDistributor.sendToPlayer(var0, new LootPackets.Reply(var3), new CustomPacketPayload[0]);
   }

   private static void status(ServerPlayer var0, String var1) {
      var0.displayClientMessage(Component.translatable("lootchestadmin.status." + var1), false);
   }

   private record Editor(UUID token, ServerLevel level, BlockPos clicked, BlockEntity owner, LootRule original) {
   }

   private static final class LoadedChests {
      final Set<ChunkPos> pending = new HashSet<>();
      final Map<ChunkPos, Set<BlockPos>> active = new HashMap<>();

      void add(BlockPos var1) {
         this.active.computeIfAbsent(new ChunkPos(var1), var0 -> new HashSet<>()).add(var1.immutable());
      }
   }
}
