package com.moulberry.axiom;

import com.mojang.serialization.Dynamic;
import com.moulberry.axiom.utils.DFUHelper;
import com.moulberry.axiom.utils.ItemStackDataHelper;
import com.moulberry.axiom.utils.StringUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntRBTreeSet;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;
import net.minecraft.class_1132;
import net.minecraft.class_1208;
import net.minecraft.class_1799;
import net.minecraft.class_2487;
import net.minecraft.class_2505;
import net.minecraft.class_2507;
import net.minecraft.class_2509;
import net.minecraft.class_2520;
import net.minecraft.class_310;
import net.minecraft.class_3551;
import net.minecraft.class_5455;
import net.minecraft.class_634;
import net.minecraft.class_636;
import net.minecraft.class_746;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class HotbarManager {
   private static int activeHotbarIndex = 0;
   private static Int2ObjectMap<class_1799> items = new Int2ObjectOpenHashMap();
   private static String location = null;
   private static String altLocation = null;
   private static int saveTimer = 0;
   private static ReentrantLock lock = new ReentrantLock();

   public static void clearPage() {
      lock.lock();

      try {
         int page = activeHotbarIndex / 9;
         int itemIndexOffset = page * 81;

         for (int i = 0; i < 81; i++) {
            items.remove(i + itemIndexOffset);
         }

         activeHotbarIndex = page * 9;
         if (saveTimer <= 0) {
            saveTimer = 200;
         }
      } finally {
         lock.unlock();
      }
   }

   public static void clearAll() {
      lock.lock();

      try {
         activeHotbarIndex = 0;
         items.clear();
         saveTimer = 0;
      } finally {
         lock.unlock();
      }
   }

   public static void tickSaving() {
      lock.lock();

      try {
         if (Objects.equals(location, "__global__") != Axiom.configuration.contextMenu.globalHotbars) {
            updateLocation();
            return;
         }

         class_746 player = class_310.method_1551().field_1724;
         if (location == null || player == null) {
            saveTimer = 0;
            return;
         }

         if (saveTimer > 0) {
            saveTimer--;
            if (saveTimer == 0) {
               trySave(player, player.method_56673(), true);
            }
         }
      } finally {
         lock.unlock();
      }
   }

   public static void trySave(@Nullable class_746 player, @NotNull class_5455 registryAccess, boolean force) {
      lock.lock();

      try {
         boolean isGlobal = Objects.equals(location, "__global__");
         if (!force) {
            boolean hasChanges = saveTimer > 0;
            if (player != null && isGlobal) {
               for (int i = 0; i < 9; i++) {
                  class_1799 itemStack = player.method_31548().method_5438(i);
                  class_1799 current = (class_1799)items.get(activeHotbarIndex * 9 + i);
                  boolean sameItem;
                  if (itemStack.method_7960()) {
                     sameItem = current == null || current.method_7960();
                  } else {
                     sameItem = current != null && class_1799.method_7973(itemStack, current);
                  }

                  if (!sameItem) {
                     hasChanges = true;
                     if (itemStack.method_7960()) {
                        items.remove(activeHotbarIndex * 9 + i);
                     } else {
                        items.put(activeHotbarIndex * 9 + i, itemStack);
                     }
                  }
               }
            }

            if (!hasChanges) {
               return;
            }
         }

         saveTimer = 0;
         if (location == null) {
            return;
         }

         try {
            Path hotbarDataPath = Axiom.getInstance().getConfigDirectory().resolve("hotbars").resolve(location);
            Path altPath = altLocation == null ? null : Axiom.getInstance().getConfigDirectory().resolve("hotbars").resolve(altLocation);
            if (altPath != null && !Files.exists(hotbarDataPath) && Files.exists(altPath)) {
               hotbarDataPath = altPath;
            }

            if (activeHotbarIndex != 0 || !items.isEmpty()) {
               class_2487 compoundTag = new class_2487();
               if (isGlobal) {
                  compoundTag.method_10556("AutomaticHotbarIndex", true);
               } else {
                  compoundTag.method_10569("ActiveHotbarIndex", activeHotbarIndex);
               }

               compoundTag.method_10569("DataVersion", DFUHelper.DATA_VERSION);
               class_2487 itemsTag = new class_2487();
               ObjectIterator var23 = items.int2ObjectEntrySet().iterator();

               while (var23.hasNext()) {
                  Entry<class_1799> entry = (Entry<class_1799>)var23.next();
                  int key = entry.getIntKey();
                  class_1799 itemStack = (class_1799)entry.getValue();
                  if (!itemStack.method_7960()) {
                     itemsTag.method_10566(key + "", ItemStackDataHelper.save(itemStack, registryAccess));
                  }
               }

               compoundTag.method_10566("Items", itemsTag);
               Files.createDirectories(hotbarDataPath.getParent());
               class_2507.method_30614(compoundTag, hotbarDataPath);
               if (altPath != null && altPath != hotbarDataPath && !Files.exists(altPath)) {
                  try {
                     Files.createLink(altPath, hotbarDataPath);
                  } catch (Exception var16) {
                  }

                  return;
               }

               return;
            }

            Files.deleteIfExists(hotbarDataPath);
            if (altPath != null) {
               Files.deleteIfExists(altPath);
            }
         } catch (Exception e) {
            Axiom.LOGGER.error("Error saving hotbars", e);
            return;
         }
      } finally {
         lock.unlock();
      }
   }

   public static void unload(class_5455 registryAccess) {
      lock.lock();

      try {
         class_746 player = class_310.method_1551().field_1724;
         if (location != null) {
            trySave(player, registryAccess, true);
         }

         location = null;
         altLocation = null;
         clearAll();
      } finally {
         lock.unlock();
      }
   }

   public static void updateLocation() {
      lock.lock();

      try {
         class_746 player = class_310.method_1551().field_1724;
         if (location != null && player != null) {
            trySave(player, player.method_56673(), false);
         }

         String oldLocation = location;
         location = null;
         altLocation = null;
         if (player == null) {
            clearAll();
         } else {
            class_1132 integratedServer = class_310.method_1551().method_1576();
            class_634 connection = class_310.method_1551().method_1562();
            if (Axiom.configuration.contextMenu.globalHotbars) {
               location = "__global__";
            } else if (integratedServer != null) {
               location = integratedServer.field_23784.method_27005();
            } else {
               if (connection == null) {
                  clearAll();
                  return;
               }

               SocketAddress address = connection.method_48296().method_10755();
               if (address instanceof InetSocketAddress inetSocketAddress) {
                  location = inetSocketAddress.getAddress().getHostAddress();
               } else {
                  location = address.toString();
               }

               if (ClientEvents.lastServerAddress != null) {
                  altLocation = ClientEvents.lastServerAddress.method_2952();
                  altLocation = StringUtils.sanitizePath(altLocation);
               }
            }

            location = StringUtils.sanitizePath(location);
            if (!Objects.equals(oldLocation, location)) {
               loadFromDisk(player);
            }
         }
      } finally {
         lock.unlock();
      }
   }

   private static void loadFromDisk(class_746 player) {
      clearAll();
      if (location != null) {
         Path hotbarDataPath = Axiom.getInstance().getConfigDirectory().resolve("hotbars").resolve(location);
         if (!Files.exists(hotbarDataPath)) {
            if (altLocation == null) {
               return;
            }

            hotbarDataPath = Axiom.getInstance().getConfigDirectory().resolve("hotbars").resolve(altLocation);
            if (!Files.exists(hotbarDataPath)) {
               return;
            }
         }

         try {
            class_2487 compoundTag = class_2507.method_30613(hotbarDataPath, class_2505.method_53898());
            int currentDataVersion = DFUHelper.DATA_VERSION;
            boolean automaticHotbarIndex = VersionUtilsNbt.helperCompoundTagGetBooleanOr(compoundTag, "AutomaticHotbarIndex", false);
            activeHotbarIndex = Math.max(0, VersionUtilsNbt.helperCompoundTagGetIntOr(compoundTag, "ActiveHotbarIndex", 0));
            int dataVersion = VersionUtilsNbt.helperCompoundTagGetIntOr(compoundTag, "DataVersion", currentDataVersion);
            if (dataVersion > currentDataVersion) {
               Axiom.LOGGER.info("Refusing to load hotbars since dataVersion (" + dataVersion + ") > currentDataVersion (" + currentDataVersion + ")");
            } else {
               class_2487 itemsTag = compoundTag.method_10562("Items");

               for (String key : itemsTag.method_10541()) {
                  int keyInt = -1;

                  try {
                     keyInt = Integer.parseInt(key);
                  } catch (Exception var15) {
                  }

                  if (keyInt >= 0) {
                     class_2487 itemCompound = itemsTag.method_10562(key);
                     if (dataVersion != currentDataVersion) {
                        try {
                           Dynamic<class_2520> dynamic = new Dynamic(class_2509.field_11560, itemCompound);
                           Dynamic<class_2520> output = class_3551.method_15450().update(class_1208.field_5712, dynamic, dataVersion, currentDataVersion);
                           itemCompound = (class_2487)output.getValue();
                        } catch (Exception e) {
                           Axiom.LOGGER.error("Failed to data fix item stack for hotbar", e);
                        }
                     }

                     class_1799 itemStack = ItemStackDataHelper.loadOrEmpty(itemCompound, player.method_56673());
                     if (!itemStack.method_7960()) {
                        items.put(keyInt, itemStack);
                     }
                  }
               }

               if (dataVersion != currentDataVersion) {
                  trySave(player, player.method_56673(), true);
               }

               if (automaticHotbarIndex) {
                  class_1799[] hotbarItems = new class_1799[9];

                  for (int i = 0; i < 9; i++) {
                     hotbarItems[i] = player.method_31548().method_5438(i);
                  }

                  IntRBTreeSet hotbarIndexes = new IntRBTreeSet();
                  IntIterator intIterator = items.keySet().intIterator();

                  while (intIterator.hasNext()) {
                     hotbarIndexes.add(intIterator.nextInt() / 9);
                  }

                  intIterator = hotbarIndexes.intIterator();

                  while (intIterator.hasNext()) {
                     int candidateHotbarIndex = intIterator.nextInt();
                     boolean matches = true;

                     for (int i = 0; i < 9; i++) {
                        class_1799 storedItemStack = (class_1799)items.get(candidateHotbarIndex * 9 + i);
                        if (hotbarItems[i].method_7960()) {
                           if (storedItemStack != null && !storedItemStack.method_7960()) {
                              matches = false;
                              break;
                           }
                        } else if (storedItemStack == null || !class_1799.method_7973(hotbarItems[i], storedItemStack)) {
                           matches = false;
                           break;
                        }
                     }

                     if (matches) {
                        activeHotbarIndex = candidateHotbarIndex;
                        break;
                     }
                  }
               }
            }
         } catch (Exception e) {
            Axiom.LOGGER.error("Failed to load hotbars", e);
         }
      }
   }

   public static int findHotbarWithMatchingItem(class_1799 matching) {
      lock.lock();

      try {
         ObjectIterator var1 = items.int2ObjectEntrySet().iterator();

         while (var1.hasNext()) {
            Entry<class_1799> entry = (Entry<class_1799>)var1.next();
            class_1799 itemStack = (class_1799)entry.getValue();
            if (itemStack != null && !itemStack.method_7960()) {
               int hotbarIndex = entry.getIntKey() / 9;
               if (hotbarIndex != activeHotbarIndex && class_1799.method_31577(matching, itemStack)) {
                  return hotbarIndex;
               }
            }
         }

         return -1;
      } finally {
         lock.unlock();
      }
   }

   public static int getActiveHotbarIndex() {
      return activeHotbarIndex;
   }

   public static void setActiveHotbarIndex(int activeHotbarIndex) {
      lock.lock();

      try {
         if (activeHotbarIndex == HotbarManager.activeHotbarIndex) {
            return;
         }

         class_636 gameMode = class_310.method_1551().field_1761;
         if (gameMode == null) {
            return;
         }

         if (!class_310.method_1551().field_1724.method_56992()) {
            return;
         }

         class_746 player = class_310.method_1551().field_1724;
         if (player != null) {
            for (int i = 0; i < 9; i++) {
               class_1799 oldStack = player.method_31548().method_5438(i);
               if (oldStack.method_7960()) {
                  items.remove(HotbarManager.activeHotbarIndex * 9 + i);
               } else {
                  items.put(HotbarManager.activeHotbarIndex * 9 + i, oldStack);
               }

               class_1799 itemStack = getItemStack(activeHotbarIndex, i);
               player.method_31548().method_5447(i, itemStack);
               gameMode.method_2909(itemStack, 36 + i);
            }

            HotbarManager.activeHotbarIndex = activeHotbarIndex;
            player.field_7498.method_7623();
            if (saveTimer <= 0) {
               saveTimer = 200;
            }

            return;
         }
      } finally {
         lock.unlock();
      }
   }

   public static void setItemStack(int hotbarIndex, int itemIndex, class_1799 itemStack) {
      lock.lock();

      try {
         if (hotbarIndex != activeHotbarIndex) {
            if (itemStack.method_7960()) {
               items.remove(hotbarIndex * 9 + itemIndex);
            } else {
               items.put(hotbarIndex * 9 + itemIndex, itemStack.method_7972());
            }

            if (saveTimer <= 0) {
               saveTimer = 200;
            }

            return;
         }

         class_636 gameMode = class_310.method_1551().field_1761;
         if (gameMode == null) {
            return;
         }

         if (!class_310.method_1551().field_1724.method_56992()) {
            return;
         }

         class_746 player = class_310.method_1551().field_1724;
         if (player != null) {
            player.method_31548().method_5447(itemIndex, itemStack);
            gameMode.method_2909(itemStack, 36 + itemIndex);
            player.field_7498.method_7623();
            return;
         }
      } finally {
         lock.unlock();
      }
   }

   public static class_1799 getItemStack(int hotbarIndex, int itemIndex) {
      lock.lock();

      try {
         return hotbarIndex == activeHotbarIndex
            ? class_310.method_1551().field_1724.method_31548().method_5438(itemIndex).method_7972()
            : ((class_1799)Objects.requireNonNullElse((class_1799)items.get(hotbarIndex * 9 + itemIndex), class_1799.field_8037)).method_7972();
      } finally {
         lock.unlock();
      }
   }
}
