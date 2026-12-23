package com.duffopuffo.weatherglass.client;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;

public final class DustBrush {
   private static final int WINDOWS = 4;
   public static final int SLOTS = 64;
   private static final int MOST = 64;
   private static final float NONE = 0.015625F;
   private static final List<DustBrush.Window> WINDOWS_NOW = new ArrayList<>();
   private static final Map<DustBrush.Key, Integer> SLOT_OF = new ConcurrentHashMap<>();
   private static final Set<DustBrush.Key> BARE = ConcurrentHashMap.newKeySet();
   private static final DustBrush.Window[] OWNER = new DustBrush.Window[64];
   private static final int[] MASK_OF_SLOT = new int[64];
   private static final boolean[] STALE = new boolean[64];
   private static ClientLevel lastLevel;
   public static volatile boolean devBrushing;

   private DustBrush() {
   }

   public static boolean bare(BlockPos pos, Direction side) {
      return !BARE.isEmpty() && BARE.contains(new DustBrush.Key(pos, side));
   }

   public static int slot(BlockPos pos, Direction side) {
      if (SLOT_OF.isEmpty()) {
         return -1;
      }

      Integer slot = SLOT_OF.get(new DustBrush.Key(pos, side));
      return slot == null ? -1 : slot;
   }

   public static String describe() {
      StringBuilder b = new StringBuilder();

      for (DustBrush.Window w : WINDOWS_NOW) {
         b.append(String.format(Locale.ROOT, "[%d blocks, dust %.3f%s] ", w.blocks.size(), w.dust, w.shown ? "" : ", bare"));
      }

      return b.toString().trim();
   }

   public static int windows() {
      return WINDOWS_NOW.size();
   }

   public static void tick(Minecraft mc) {
      ClientLevel level = mc.level;
      if (level != lastLevel) {
         for (DustBrush.Window w : new ArrayList<>(WINDOWS_NOW)) {
            drop(w, null);
         }

         lastLevel = level;
      }

      if (level != null && !mc.isPaused()) {
         BlockHitResult hit = brushing(mc);
         DustBrush.Window brushed = hit == null ? null : window(mc, level, new DustBrush.Key(hit.getBlockPos().immutable(), hit.getDirection()));
         float everywhere = FilmSprites.dust();
         float target = FilmSprites.dustTarget();

         for (DustBrush.Window w : new ArrayList<>(WINDOWS_NOW)) {
            if (w == brushed) {
               boolean wasDusty = w.dust > 0.0F;
               w.dust = Math.max(0.0F, w.dust - Math.max(everywhere, 0.25F) / w.ticks);
               if (wasDusty && w.dust <= 0.0F) {
                  sparkles(level, w);
               }
            } else {
               w.dust = w.dust < target ? Math.min(target, w.dust + 8.3333335E-4F) : Math.max(target, w.dust - 2.7777778E-4F);
            }

            if (w != brushed && (w.dust >= everywhere - 0.001F || everywhere <= 0.015625F && w.dust <= 0.015625F)) {
               drop(w, mc);
            } else {
               boolean shown = w.dust > 0.015625F;
               if (shown != w.shown) {
                  w.shown = shown;

                  for (BlockPos pos : w.blocks) {
                     DustBrush.Key key = new DustBrush.Key(pos, w.side);
                     if (shown) {
                        BARE.remove(key);
                     } else {
                        BARE.add(key);
                     }

                     dirty(mc, pos);
                  }
               }

               if (Math.abs(w.dust - w.drawn) >= (w == brushed ? 0.020833334F : 0.015625F)) {
                  w.drawn = w.dust;

                  for (int slot : w.slotOfMask) {
                     if (slot >= 0) {
                        STALE[slot] = true;
                     }
                  }
               }
            }
         }
      }
   }

   private static BlockHitResult brushing(Minecraft mc) {
      LocalPlayer player = mc.player;
      if (player != null && !player.isSpectator() && mc.level != null) {
         boolean brush = player.isUsingItem() && player.getUseItem().is(Items.BRUSH)
            || (mc.options.keyUse.isDown() || devBrushing)
               && (player.getItemInHand(InteractionHand.MAIN_HAND).is(Items.BRUSH) || player.getItemInHand(InteractionHand.OFF_HAND).is(Items.BRUSH));
         if (!brush || !(mc.hitResult instanceof BlockHitResult hit && hit.getType() == Type.BLOCK)) {
            return null;
         } else if (hit.getDirection().getAxis().isHorizontal() && GlassBlocks.is(mc.level.getBlockState(hit.getBlockPos()))) {
            return dusty(mc.level, hit.getBlockPos(), hit.getDirection()) && FilmSprites.dust() > 0.015625F ? hit : null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static boolean dusty(ClientLevel level, BlockPos pos, Direction side) {
      int weather = RainExposure.check(level, pos, side);
      return (weather & 16) != 0 && (weather & 2) != 0;
   }

   private static DustBrush.Window window(Minecraft mc, ClientLevel level, DustBrush.Key key) {
      for (DustBrush.Window w : WINDOWS_NOW) {
         if (w.side == key.side() && w.blocks.contains(key.pos())) {
            return w;
         }
      }

      Direction right = key.side().getCounterClockWise();
      Set<BlockPos> blocks = new HashSet<>();
      Deque<BlockPos> todo = new ArrayDeque<>();
      todo.add(key.pos());
      blocks.add(key.pos());

      while (!todo.isEmpty() && blocks.size() < 64) {
         BlockPos at = todo.poll();

         for (BlockPos next : new BlockPos[]{at.above(), at.below(), at.relative(right), at.relative(right.getOpposite())}) {
            if (!blocks.contains(next) && GlassBlocks.is(level.getBlockState(next)) && dusty(level, next, key.side())) {
               blocks.add(next);
               todo.add(next);
            }
         }
      }

      boolean red = (RainExposure.check(level, key.pos(), key.side()) & 32) != 0;
      DustBrush.Window w = new DustBrush.Window(key.side(), red, blocks, FilmSprites.dust());
      Set<Integer> masks = new HashSet<>();

      for (BlockPos pos : blocks) {
         masks.add(RainExposure.windowEdges(level, pos, key.side()));
      }

      for (int mask : masks) {
         int slot = freeSlot(mc);
         if (slot < 0) {
            return null;
         }

         w.slotOfMask[mask] = slot;
         OWNER[slot] = w;
         MASK_OF_SLOT[slot] = mask;
         STALE[slot] = true;
      }

      for (BlockPos pos : blocks) {
         SLOT_OF.put(new DustBrush.Key(pos, key.side()), w.slotOfMask[RainExposure.windowEdges(level, pos, key.side())]);
         dirty(mc, pos);
      }

      WINDOWS_NOW.add(w);
      return w;
   }

   private static int freeSlot(Minecraft mc) {
      for (int slot = 0; slot < 64; slot++) {
         if (OWNER[slot] == null) {
            return slot;
         }
      }

      DustBrush.Window dustiest = null;

      for (DustBrush.Window w : WINDOWS_NOW) {
         if (dustiest == null || w.dust > dustiest.dust) {
            dustiest = w;
         }
      }

      if (dustiest == null) {
         return -1;
      }

      drop(dustiest, mc);
      return freeSlot(mc);
   }

   private static void sparkles(ClientLevel level, DustBrush.Window w) {
      RandomSource random = level.getRandom();
      Direction right = w.side.getCounterClockWise();

      for (BlockPos pos : w.blocks) {
         for (int i = 0; i < 5; i++) {
            double along = random.nextDouble() - 0.5;
            double x = pos.getX() + 0.5 + w.side.getStepX() * 0.6 + right.getStepX() * along;
            double y = pos.getY() + 0.1 + random.nextDouble() * 0.8;
            double z = pos.getZ() + 0.5 + w.side.getStepZ() * 0.6 + right.getStepZ() * along;
            level.addParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, 0.0, 0.0, 0.0);
         }
      }
   }

   private static void drop(DustBrush.Window w, Minecraft mc) {
      for (int i = 0; i < w.slotOfMask.length; i++) {
         int slot = w.slotOfMask[i];
         if (slot >= 0) {
            OWNER[slot] = null;
            MASK_OF_SLOT[slot] = -1;
         }
      }

      for (BlockPos pos : w.blocks) {
         DustBrush.Key key = new DustBrush.Key(pos, w.side);
         SLOT_OF.remove(key);
         BARE.remove(key);
         if (mc != null) {
            dirty(mc, pos);
         }
      }

      WINDOWS_NOW.remove(w);
   }

   private static void dirty(Minecraft mc, BlockPos pos) {
      mc.levelRenderer.setBlocksDirty(pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ());
   }

   static boolean takeStale(int slot) {
      boolean stale = STALE[slot];
      STALE[slot] = false;
      return stale;
   }

   public static void markAllStale() {
      Arrays.fill(STALE, true);
   }

   static void draw(int slot, int size, byte[] out) {
      DustBrush.Window w = OWNER[slot];
      if (w != null && MASK_OF_SLOT[slot] >= 0) {
         float amount = w.dust * WindSource.dustShare(w.side);
         DustPattern.draw(out, size, MASK_OF_SLOT[slot], amount, w.red ? DustPattern.RED_SAND : DustPattern.SAND);
      } else {
         Arrays.fill(out, 0, size * size * 4, (byte)0);
      }
   }

   static {
      Arrays.fill(MASK_OF_SLOT, -1);
   }

   private record Key(BlockPos pos, Direction side) {
   }

   private static final class Window {
      final Direction side;
      final boolean red;
      final Set<BlockPos> blocks;
      final int ticks;
      final int[] slotOfMask = new int[16];
      float dust;
      float drawn = -1.0F;
      boolean shown = true;

      Window(Direction side, boolean red, Set<BlockPos> blocks, float dust) {
         this.side = side;
         this.red = red;
         this.blocks = blocks;
         this.ticks = 40 + 3 * blocks.size();
         this.dust = dust;
         Arrays.fill(this.slotOfMask, -1);
      }
   }
}
