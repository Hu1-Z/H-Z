package top.cnpcplus.transport.client;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import top.cnpcplus.transport.TransportKeys;
import top.cnpcplus.transport.TransportSpans;
import top.cnpcplus.transport.network.PacketTransportImageRequest;
import top.cnpcplus.transport.network.PacketTransportImageResponse;
import top.cnpcplus.transport.network.PacketTransportMetaRequest;

public final class TransportClientCache {
   private static final Map<String, CompoundTag> META = new ConcurrentHashMap<>();
   private static final Map<String, CompoundTag> EDIT_META = new ConcurrentHashMap<>();
   private static final Map<String, DynamicTexture> IMAGES = new ConcurrentHashMap<>();
   private static final Map<ResourceLocation, int[]> IMG_SIZE = new ConcurrentHashMap<>();
   private static final Map<String, Long> IMAGE_REQUESTED = new ConcurrentHashMap<>();
   private static volatile CompoundTag root;
   private static volatile CompoundTag playerRoot;
   private static volatile String currentName = "";
   private static volatile CompoundTag panel = new CompoundTag();
   private static volatile Runnable metaListener;
   private static volatile boolean savedAck;
   private static volatile boolean imageAckOk;

   private TransportClientCache() {
   }

   public static boolean consumeSavedAck() {
      boolean v = savedAck;
      savedAck = false;
      return v;
   }

   public static boolean consumeImageAck() {
      boolean v = imageAckOk;
      imageAckOk = false;
      return v;
   }

   public static void acceptMeta(CompoundTag data) {
      acceptMeta(data, false);
   }

   public static void acceptMeta(CompoundTag data, boolean editor) {
      if (data != null) {
         if (data.contains("Deleted")) {
            Set<Integer> ids = Arrays.stream(data.getIntArray("Deleted")).boxed().collect(Collectors.toSet());
            META.entrySet().removeIf(entry -> ids.contains(entry.getValue().getInt("Id")));
            EDIT_META.entrySet().removeIf(entry -> ids.contains(entry.getValue().getInt("Id")));
            if (root != null && ids.contains(root.getCompound("CurrentMeta").getInt("Id"))) {
               currentName = "";
            }

            if (Minecraft.getInstance().screen instanceof ITransportPanelUI ui) {
               ui.cnpcplus$removeLocations(ids);
            }

            if (metaListener != null) {
               metaListener.run();
            }
         } else if (data.contains("Saved")) {
            savedAck = true;
            Runnable l = metaListener;
            if (l != null) {
               l.run();
            }
         } else if (data.contains("ImageSaved")) {
            imageAckOk = data.getBoolean("ImageSaved");
            Runnable l = metaListener;
            if (l != null) {
               l.run();
            }
         } else {
            root = data;
            if (!editor) {
               playerRoot = data;
            }

            currentName = data.getString("Current");
            CompoundTag p = data.getCompound("Panel");
            panel = p == null ? new CompoundTag() : p;
            CompoundTag entries = data.getCompound("Entries");
            Map<String, CompoundTag> target = editor ? EDIT_META : META;
            target.clear();

            for (String key : entries.getAllKeys()) {
               CompoundTag m = entries.getCompound(key);
               if (!m.contains("Name")) {
                  m.putString("Name", key);
               }

               TransportSpans.cleanLegacy(m);
               target.put(editor ? String.valueOf(m.getInt("Id")) : key, m);
            }

            TransportSpans.cleanLegacy(panel);
            String img = data.getCompound("CurrentMeta").getString("Image");
            if (!img.isEmpty()) {
               requestImage(img);
            }

            for (CompoundTag m : target.values()) {
               String i = m.getString("Image");
               if (!i.isEmpty()) {
                  requestImage(i);
               }
            }

            Runnable l = metaListener;
            if (l != null) {
               l.run();
            }
         }
      }
   }

   public static void setMetaListener(Runnable r) {
      metaListener = r;
   }

   public static void acceptImage(String key, byte[] bytes) {
      String safe = TransportKeys.sanitize(key);
      if (!safe.isEmpty()) {
         IMAGE_REQUESTED.remove(safe);
         if (bytes != null && bytes.length != 0) {
            try {
               NativeImage img = NativeImage.read(new ByteArrayInputStream(bytes));
               if (img.getWidth() > 2048 || img.getHeight() > 2048) {
                  img.close();
                  return;
               }

               ResourceLocation id = imageId(safe);
               DynamicTexture tex = new DynamicTexture(img);
               DynamicTexture old = IMAGES.put(safe, tex);
               if (old != null) {
                  old.close();
               }

               IMG_SIZE.put(id, new int[]{img.getWidth(), img.getHeight()});
               Minecraft.getInstance().getTextureManager().register(id, tex);
            } catch (Throwable var7) {
            }
         }
      }
   }

   public static void requestImage(String key) {
      String safe = TransportKeys.sanitize(key);
      if (!safe.isEmpty()) {
         if (!IMAGES.containsKey(safe)) {
            long now = System.currentTimeMillis();
            long last = IMAGE_REQUESTED.getOrDefault(safe, 0L);
            if (now - last >= 3000L) {
               IMAGE_REQUESTED.put(safe, now);
               PacketDistributor.sendToServer(new PacketTransportImageRequest(safe), new CustomPacketPayload[0]);
            }
         }
      }
   }

   public static void requestMeta(int npcId) {
      requestMeta(npcId, false);
   }

   public static void requestMeta(int npcId, boolean editor) {
      PacketDistributor.sendToServer(new PacketTransportMetaRequest(npcId, editor), new CustomPacketPayload[0]);
   }

   public static CompoundTag root() {
      return root;
   }

   public static CompoundTag playerRoot() {
      return playerRoot;
   }

   public static String currentName() {
      return currentName;
   }

   public static CompoundTag panel() {
      return panel;
   }

   public static CompoundTag meta(String name) {
      return name == null ? null : META.get(name);
   }

   public static Map<String, CompoundTag> allMeta() {
      return META;
   }

   public static CompoundTag editMeta(String name) {
      return name == null ? null : EDIT_META.get(name);
   }

   public static Map<String, CompoundTag> allEditMeta() {
      return EDIT_META;
   }

   public static void beginEditor() {
      EDIT_META.clear();
      panel = new CompoundTag();
      metaListener = null;
      savedAck = false;
      imageAckOk = false;
   }

   public static boolean hasImage(String key) {
      String safe = TransportKeys.sanitize(key);
      return !safe.isEmpty() && IMAGES.containsKey(safe);
   }

   public static ResourceLocation imageId(String key) {
      String safe = TransportKeys.sanitize(key);
      return safe.isEmpty() ? null : ResourceLocation.fromNamespaceAndPath("cnpcplus", "transport/img_" + safe.hashCode());
   }

   public static int[] imageSize(String key) {
      return IMG_SIZE.get(imageId(key));
   }

   public static int[] imageSizeOf(ResourceLocation id) {
      return id == null ? null : IMG_SIZE.get(id);
   }

   public static void clear() {
      PacketTransportImageResponse.clear();
      META.clear();
      EDIT_META.clear();

      for (DynamicTexture t : IMAGES.values()) {
         try {
            t.close();
         } catch (Throwable var3) {
         }
      }

      IMAGES.clear();
      IMG_SIZE.clear();
      IMAGE_REQUESTED.clear();
      root = null;
      currentName = "";
      panel = new CompoundTag();
      metaListener = null;
      savedAck = false;
      imageAckOk = false;
   }
}
