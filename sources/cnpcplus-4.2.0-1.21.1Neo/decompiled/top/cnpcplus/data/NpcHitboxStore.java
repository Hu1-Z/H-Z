package top.cnpcplus.data;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.phys.AABB;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.entity.data.DataDisplay;

public final class NpcHitboxStore {
   public static final String KEY = "CNPCPlusHitbox";
   public static final float MAX = 100.0F;
   public static final NpcHitboxStore.Settings AUTO = new NpcHitboxStore.Settings(0.0F, 0.0F, 0.0F);
   private static final Map<DataDisplay, NpcHitboxStore.Settings> VALUES = new WeakHashMap<>();
   private static final Map<EntityNPCInterface, NpcHitboxStore.Rectangle> RECTANGLES = new WeakHashMap<>();

   private NpcHitboxStore() {
   }

   private static float clean(float value) {
      return Float.isFinite(value) ? Math.max(0.0F, Math.min(100.0F, value)) : 0.0F;
   }

   public static synchronized NpcHitboxStore.Settings get(DataDisplay display) {
      return VALUES.getOrDefault(display, AUTO);
   }

   public static synchronized void put(DataDisplay display, NpcHitboxStore.Settings settings) {
      if (settings != null && !settings.equals(AUTO)) {
         VALUES.put(display, settings);
      } else {
         VALUES.remove(display);
      }
   }

   public static void read(DataDisplay display, CompoundTag tag) {
      put(display, NpcHitboxStore.Settings.read(tag));
   }

   public static void write(DataDisplay display, CompoundTag tag) {
      get(display).write(tag);
   }

   public static synchronized EntityDimensions apply(EntityNPCInterface npc, EntityDimensions nativeSize) {
      NpcHitboxStore.Rectangle previous = RECTANGLES.get(npc);
      if (previous != null && nativeSize == previous.dimensions) {
         return nativeSize;
      } else {
         NpcHitboxStore.Settings settings = get(npc.display);
         if (npc.display != null
            && npc.display.getHitboxState() != 1
            && nativeSize != null
            && !(nativeSize.width() <= 1.0E-5F)
            && (settings.length != 0.0F || settings.width != 0.0F || settings.height != 0.0F)) {
            float modelSize = npc.display.getSize();
            float scale = Float.isFinite(modelSize) && modelSize > 0.0F ? modelSize / 5.0F : 1.0F;
            float x = settings.width == 0.0F ? nativeSize.width() : settings.width * scale;
            float z = settings.length == 0.0F ? nativeSize.width() : settings.length * scale;
            float height = settings.height == 0.0F ? nativeSize.height() : settings.height * scale;
            float width = Math.max(x, z);
            float vertical = nativeSize.height() > 0.0F ? height / nativeSize.height() : 1.0F;
            EntityDimensions dimensions = new EntityDimensions(
               width,
               height,
               nativeSize.eyeHeight() * vertical,
               nativeSize.attachments().scale(width / nativeSize.width(), vertical, width / nativeSize.width()),
               nativeSize.fixed()
            );
            RECTANGLES.put(npc, new NpcHitboxStore.Rectangle(dimensions, x / width, z / width));
            return dimensions;
         } else {
            RECTANGLES.remove(npc);
            return nativeSize;
         }
      }
   }

   public static synchronized AABB box(EntityNPCInterface npc, AABB nativeBox) {
      NpcHitboxStore.Rectangle rectangle = RECTANGLES.get(npc);
      if (rectangle != null && npc.display != null && npc.display.getHitboxState() != 1) {
         double width = nativeBox.getXsize();
         if (width <= 1.0E-5) {
            return nativeBox;
         }

         double x = (nativeBox.minX + nativeBox.maxX) / 2.0;
         double z = (nativeBox.minZ + nativeBox.maxZ) / 2.0;
         double halfX = width * rectangle.xRatio / 2.0;
         double halfZ = nativeBox.getZsize() * rectangle.zRatio / 2.0;
         return new AABB(x - halfX, nativeBox.minY, z - halfZ, x + halfX, nativeBox.maxY, z + halfZ);
      } else {
         return nativeBox;
      }
   }

   private record Rectangle(EntityDimensions dimensions, float xRatio, float zRatio) {
   }

   public record Settings(float length, float width, float height, float shadowScale) {
      public Settings(float length, float width, float height) {
         this(length, width, height, 1.0F);
      }

      public Settings {
         length = NpcHitboxStore.clean(length);
         width = NpcHitboxStore.clean(width);
         height = NpcHitboxStore.clean(height);
         shadowScale = Float.isFinite(shadowScale) ? Math.max(0.0F, Math.min(1.0F, shadowScale)) : 1.0F;
      }

      public static NpcHitboxStore.Settings read(CompoundTag tag) {
         CompoundTag box = tag.getCompound("CNPCPlusHitbox");
         return new NpcHitboxStore.Settings(
            box.getFloat("Length"), box.getFloat("Width"), box.getFloat("Height"), box.contains("ShadowScale", 99) ? box.getFloat("ShadowScale") : 1.0F
         );
      }

      public void write(CompoundTag tag) {
         if (this.equals(NpcHitboxStore.AUTO)) {
            tag.remove("CNPCPlusHitbox");
         } else {
            CompoundTag box = new CompoundTag();
            box.putFloat("Length", this.length);
            box.putFloat("Width", this.width);
            box.putFloat("Height", this.height);
            box.putFloat("ShadowScale", this.shadowScale);
            tag.put("CNPCPlusHitbox", box);
         }
      }
   }
}
