package com.cookiecraftmods.mdm;

import com.cookiecraftmods.mdm.block.LightSwitch;
import com.cookiecraftmods.mdm.block.SeatBlock;
import com.cookiecraftmods.mdm.block.SingleBedBlock;
import com.cookiecraftmods.mdm.init.MdmModBlockEntities;
import com.cookiecraftmods.mdm.init.MdmModBlocks;
import com.cookiecraftmods.mdm.init.MdmModItems;
import com.cookiecraftmods.mdm.init.MdmModTabs;
import com.cookiecraftmods.mdm.placement.PrecisePlacement;
import it.unimi.dsi.fastutil.ints.IntObjectImmutablePair;
import it.unimi.dsi.fastutil.ints.IntObjectPair;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.util.thread.SidedThreadGroups;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("mdm")
public class MdmMod {
   public static final Logger LOGGER = LogManager.getLogger(MdmMod.class);
   public static final String MODID = "mdm";
   private static boolean networkingRegistered = false;
   private static final Map<Type<?>, MdmMod.NetworkMessage<?>> MESSAGES = new HashMap<>();
   private static final Queue<IntObjectPair<Runnable>> workToBeScheduled = new ConcurrentLinkedQueue<>();
   private static final PriorityQueue<TickTask> workQueue = new PriorityQueue<>(Comparator.comparingInt(TickTask::getTick));

   public MdmMod(IEventBus modEventBus) {
      NeoForge.EVENT_BUS.register(this);
      DeferredRegister<SoundEvent> sounds = DeferredRegister.create(Registries.SOUND_EVENT, "mdm");
      sounds.register("light_on", () -> LightSwitch.ON);
      sounds.register("light_off", () -> LightSwitch.OFF);
      sounds.register(modEventBus);
      modEventBus.addListener(this::registerNetworking);
      MdmModBlocks.REGISTRY.register(modEventBus);
      MdmModBlockEntities.REGISTRY.register(modEventBus);
      MdmModItems.REGISTRY.register(modEventBus);
      MdmModTabs.REGISTRY.register(modEventBus);
   }

   public static <T extends CustomPacketPayload> void addNetworkMessage(
      Type<T> id, StreamCodec<? extends FriendlyByteBuf, T> reader, IPayloadHandler<T> handler
   ) {
      if (networkingRegistered) {
         throw new IllegalStateException("Cannot register new network messages after networking has been registered");
      }

      MESSAGES.put(id, new MdmMod.NetworkMessage(reader, handler));
   }

   private void registerNetworking(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("mdm");
      MESSAGES.forEach((id, networkMessage) -> registrar.playBidirectional(id, networkMessage.reader(), networkMessage.handler()));
      networkingRegistered = true;
   }

   public static void queueServerWork(int delay, Runnable action) {
      if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER) {
         workToBeScheduled.add(new IntObjectImmutablePair(delay, action));
      }
   }

   @SubscribeEvent
   public void tick(Post event) {
      int currentTick = event.getServer().getTickCount();

      IntObjectPair<Runnable> work;
      while ((work = workToBeScheduled.poll()) != null) {
         workQueue.add(new TickTask(currentTick + work.leftInt(), (Runnable)work.right()));
      }

      while (!workQueue.isEmpty() && currentTick >= workQueue.peek().getTick()) {
         workQueue.poll().run();
      }
   }

   @SubscribeEvent
   public void onRightClickBlock(RightClickBlock event) {
      if (!event.getEntity().isShiftKeyDown()
         || !(event.getEntity().getItemInHand(event.getHand()).getItem() instanceof BlockItem held && PrecisePlacement.supported(held.getBlock()))) {
         BlockState state = event.getLevel().getBlockState(event.getPos());
         InteractionResult bedResult = SingleBedBlock.tryUse(state, event.getLevel(), event.getPos(), event.getEntity());
         if (bedResult.consumesAction()) {
            event.setCancellationResult(bedResult);
            event.setCanceled(true);
         } else {
            InteractionResult result = LightSwitch.use(state, event.getLevel(), event.getPos(), event.getEntity());
            if (result.consumesAction()) {
               event.setCancellationResult(result);
               event.setCanceled(true);
            } else {
               if (SeatBlock.use(state, event.getLevel(), event.getPos(), event.getEntity()).consumesAction()) {
                  event.setCanceled(true);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void removeEmptySeats(Post event) {
      for (ServerLevel level : event.getServer().getAllLevels()) {
         SeatBlock.removeEmptySeats(level);
      }
   }

   private record NetworkMessage<T extends CustomPacketPayload>(StreamCodec<? extends FriendlyByteBuf, T> reader, IPayloadHandler<T> handler) {
   }
}
