package com.moulberry.axiom.packets;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.custom_blocks.ServerCustomBlocks;
import com.moulberry.axiom.custom_blocks.StringProperty;
import com.moulberry.axiom.utils.NetworkHelper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1799;
import net.minecraft.class_2248;
import net.minecraft.class_2540;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2746;
import net.minecraft.class_2754;
import net.minecraft.class_2758;
import net.minecraft.class_2769;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3542;
import net.minecraft.class_5455;
import net.minecraft.class_7923;

public class AxiomClientboundCustomBlocks implements AxiomClientboundPacket {
   private static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:custom_blocks");
   private final List<AxiomClientboundCustomBlocks.CustomBlockEntry> customBlockEntries;
   private static Map<String, Map<List<String>, class_2754<?>>> allEnumProperties = null;

   public AxiomClientboundCustomBlocks(List<AxiomClientboundCustomBlocks.CustomBlockEntry> customBlockEntries) {
      this.customBlockEntries = List.copyOf(customBlockEntries);
   }

   public AxiomClientboundCustomBlocks(class_2540 friendlyByteBuf) {
      this.customBlockEntries = NetworkHelper.readList(friendlyByteBuf, AxiomClientboundCustomBlocks.CustomBlockEntry::read);
   }

   @Override
   public class_2960 packetIdentifier() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      NetworkHelper.writeCollection(friendlyByteBuf, this.customBlockEntries, AxiomClientboundCustomBlocks.CustomBlockEntry::write);
   }

   @Override
   public void handle(class_310 client, class_5455 registryAccess) {
      ServerCustomBlocks.clearRegisteredCustomBlocks();

      for (AxiomClientboundCustomBlocks.CustomBlockEntry customBlockEntry : this.customBlockEntries) {
         try {
            ServerCustomBlocks.registerCustomBlock(
               customBlockEntry.id,
               customBlockEntry.translationKey,
               customBlockEntry.properties,
               customBlockEntry.blockStates,
               customBlockEntry.pickBlockStack,
               false,
               !customBlockEntry.doNormalInteractions,
               true,
               customBlockEntry.updaters,
               true,
               Map.of(),
               Map.of(),
               Map.of(),
               Map.of()
            );
         } catch (Exception e) {
            if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
               throw e;
            }

            Axiom.LOGGER.error("Failed to register custom block", e);
         }
      }

      ServerCustomBlocks.update();
   }

   public static void register() {
      AxiomClientboundPacket.register(IDENTIFIER, AxiomClientboundCustomBlocks::new);
   }

   private static class_2754<?> findEnumProperty(String name, List<String> values) {
      if (allEnumProperties == null) {
         allEnumProperties = new LinkedHashMap<>();

         for (class_2248 block : class_7923.field_41175) {
            label48:
            for (class_2769<?> property : block.method_9595().method_11659()) {
               try {
                  if (property instanceof class_2754<?> enumProperty) {
                     Map<List<String>, class_2754<?>> map = allEnumProperties.computeIfAbsent(enumProperty.method_11899(), k -> new HashMap<>());
                     Collection possibleValues = enumProperty.method_11898();
                     List<String> allKeys = new ArrayList<>(possibleValues.size());

                     for (Enum<?> possibleValue : possibleValues) {
                        if (!(possibleValue instanceof class_3542 stringRepresentable)) {
                           continue label48;
                        }

                        allKeys.add(stringRepresentable.method_15434());
                     }

                     map.put(allKeys, enumProperty);
                  }
               } catch (Exception var13) {
               }
            }
         }
      }

      Map<List<String>, class_2754<?>> properties = allEnumProperties.get(name);
      return properties == null ? null : properties.get(values);
   }

   public static class_2769<?> readProperty(class_2540 friendlyByteBuf) {
      byte type = friendlyByteBuf.readByte();

      return (class_2769<?>)(switch (type) {
         case 0 -> {
            String name = friendlyByteBuf.method_19772();
            yield class_2746.method_11825(name);
         }
         case 1 -> {
            String name = friendlyByteBuf.method_19772();
            int min = friendlyByteBuf.readInt();
            int max = friendlyByteBuf.readInt();
            yield class_2758.method_11867(name, min, max);
         }
         case 2 -> {
            String name = friendlyByteBuf.method_19772();
            List<String> values = NetworkHelper.readList(friendlyByteBuf, class_2540::method_19772);
            if (values.size() < 2) {
               throw new IllegalArgumentException("Size of list must be greater than 1");
            }

            Set<String> seenValues = new HashSet<>();

            for (int i = 0; i < values.size(); i++) {
               String value = values.get(i).toLowerCase(Locale.ROOT);
               values.set(i, value);
               if (seenValues.contains(value)) {
                  throw new IllegalArgumentException("Duplicate property name: " + value);
               }

               seenValues.add(value);
            }

            class_2754<?> namedProperty = findEnumProperty(name, values);
            yield namedProperty != null ? namedProperty : new StringProperty(name, values);
         }
         case 3 -> class_2741.field_12496;
         case 4 -> class_2741.field_12529;
         case 5 -> class_2741.field_12525;
         case 6 -> class_2741.field_12481;
         case 7 -> class_2741.field_12519;
         case 8 -> class_2741.field_12546;
         case 9 -> class_2741.field_12489;
         case 10 -> class_2741.field_12487;
         case 11 -> class_2741.field_12540;
         case 12 -> class_2741.field_12527;
         case 13 -> class_2741.field_12508;
         case 14 -> class_2741.field_12518;
         case 15 -> class_2741.field_28062;
         default -> throw new RuntimeException("Unknown property type: " + type);
      });
   }

   public static void writeProperty(class_2540 friendlyByteBuf, class_2769<?> property) {
      if (property == class_2741.field_12496) {
         friendlyByteBuf.method_52997(3);
      } else if (property == class_2741.field_12529) {
         friendlyByteBuf.method_52997(4);
      } else if (property == class_2741.field_12525) {
         friendlyByteBuf.method_52997(5);
      } else if (property == class_2741.field_12481) {
         friendlyByteBuf.method_52997(6);
      } else if (property == class_2741.field_12519) {
         friendlyByteBuf.method_52997(7);
      } else if (property == class_2741.field_12546) {
         friendlyByteBuf.method_52997(8);
      } else if (property == class_2741.field_12489) {
         friendlyByteBuf.method_52997(9);
      } else if (property == class_2741.field_12487) {
         friendlyByteBuf.method_52997(10);
      } else if (property == class_2741.field_12540) {
         friendlyByteBuf.method_52997(11);
      } else if (property == class_2741.field_12527) {
         friendlyByteBuf.method_52997(12);
      } else if (property == class_2741.field_12508) {
         friendlyByteBuf.method_52997(13);
      } else if (property == class_2741.field_12518) {
         friendlyByteBuf.method_52997(14);
      } else if (property == class_2741.field_28062) {
         friendlyByteBuf.method_52997(15);
      } else if (property instanceof class_2746) {
         friendlyByteBuf.method_52997(0);
         friendlyByteBuf.method_10814(property.method_11899());
      } else if (property instanceof class_2758 integerProperty) {
         friendlyByteBuf.method_52997(1);
         friendlyByteBuf.method_10814(property.method_11899());
         friendlyByteBuf.method_53002(integerProperty.field_37655);
         friendlyByteBuf.method_53002(integerProperty.field_37656);
      } else if (property instanceof StringProperty stringProperty) {
         friendlyByteBuf.method_52997(2);
         friendlyByteBuf.method_10814(property.method_11899());
         NetworkHelper.writeCollection(friendlyByteBuf, stringProperty.method_11898(), class_2540::method_10814);
      } else {
         if (!(property instanceof class_2754<?> enumProperty)) {
            throw new UnsupportedOperationException("Unknown property type: " + property.getClass());
         }

         friendlyByteBuf.method_52997(2);
         friendlyByteBuf.method_10814(property.method_11899());
         NetworkHelper.writeCollection(friendlyByteBuf, enumProperty.method_11898(), (buf, e) -> buf.method_10814(((class_3542)e).method_15434()));
      }
   }

   public record CustomBlockEntry(
      class_2960 id,
      String translationKey,
      class_1799 pickBlockStack,
      boolean doNormalInteractions,
      List<class_2769<?>> properties,
      List<class_2960> updaters,
      List<class_2680> blockStates
   ) {
      public static AxiomClientboundCustomBlocks.CustomBlockEntry read(class_2540 friendlyByteBuf) {
         class_2960 id = friendlyByteBuf.method_10810();
         String translationKey = friendlyByteBuf.method_19772();
         class_1799 pickBlockStack = NetworkHelper.readItemStack(friendlyByteBuf);
         boolean doNormalInteractions = friendlyByteBuf.readBoolean();
         List<class_2769<?>> properties = NetworkHelper.readList(friendlyByteBuf, AxiomClientboundCustomBlocks::readProperty);
         List<class_2960> updaters = NetworkHelper.readList(friendlyByteBuf, class_2540::method_10810);
         List<class_2680> blockStates = NetworkHelper.readList(friendlyByteBuf, NetworkHelper::readBlockState);
         return new AxiomClientboundCustomBlocks.CustomBlockEntry(id, translationKey, pickBlockStack, doNormalInteractions, properties, updaters, blockStates);
      }

      public static void write(class_2540 friendlyByteBuf, AxiomClientboundCustomBlocks.CustomBlockEntry entry) {
         friendlyByteBuf.method_10812(entry.id);
         friendlyByteBuf.method_10814(entry.translationKey);
         NetworkHelper.writeItemStack(friendlyByteBuf, entry.pickBlockStack);
         friendlyByteBuf.method_52964(entry.doNormalInteractions);
         NetworkHelper.writeCollection(friendlyByteBuf, entry.properties, AxiomClientboundCustomBlocks::writeProperty);
         NetworkHelper.writeCollection(friendlyByteBuf, entry.updaters, class_2540::method_10812);
         NetworkHelper.writeCollection(friendlyByteBuf, entry.blockStates, NetworkHelper::writeBlockState);
      }
   }
}
