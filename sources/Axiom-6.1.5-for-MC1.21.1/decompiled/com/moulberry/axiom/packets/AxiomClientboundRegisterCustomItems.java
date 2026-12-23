package com.moulberry.axiom.packets;

import com.moulberry.axiom.displayentity.ItemList;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1799;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4590;
import net.minecraft.class_5455;
import net.minecraft.class_8104;
import net.minecraft.class_9129;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class AxiomClientboundRegisterCustomItems implements AxiomClientboundPacket {
   private static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:register_custom_items");
   private final List<ItemList.Entry> entries;

   public AxiomClientboundRegisterCustomItems(class_2540 friendlyByteBuf) {
      List<ItemList.Entry> entries = new ArrayList<>();
      int count = friendlyByteBuf.method_10816();

      for (int i = 0; i < count; i++) {
         class_1799 itemStack = (class_1799)class_1799.field_48349.decode((class_9129)friendlyByteBuf);
         class_2960 location = friendlyByteBuf.method_10810();
         String searchKey = friendlyByteBuf.method_19772();
         class_4590 defaultTransformation = null;
         if (friendlyByteBuf.readBoolean()) {
            Vector3f translation = friendlyByteBuf.method_49069();
            Quaternionf leftRotation = friendlyByteBuf.method_49070();
            Vector3f scale = friendlyByteBuf.method_49069();
            Quaternionf rightRotation = friendlyByteBuf.method_49070();
            defaultTransformation = new class_4590(
               new Vector3f(translation), new Quaternionf(leftRotation), new Vector3f(scale), new Quaternionf(rightRotation)
            );
         }

         class_8104 defaultBrightness = null;
         if (friendlyByteBuf.readBoolean()) {
            defaultBrightness = new class_8104(friendlyByteBuf.readByte(), friendlyByteBuf.readByte());
         }

         entries.add(new ItemList.Entry(itemStack, location, searchKey, defaultTransformation, defaultBrightness));
      }

      this.entries = entries;
   }

   @Override
   public class_2960 packetIdentifier() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_10804(this.entries.size());

      for (ItemList.Entry entry : this.entries) {
         class_1799.field_48349.encode((class_9129)friendlyByteBuf, entry.itemStack());
         friendlyByteBuf.method_10812(entry.location());
         friendlyByteBuf.method_10814(entry.searchKey());
         if (entry.defaultItemDisplayTransformation() != null) {
            friendlyByteBuf.method_52964(true);
            class_4590 transformation = entry.defaultItemDisplayTransformation();
            friendlyByteBuf.method_49068(new Vector3f(transformation.method_35865()));
            friendlyByteBuf.method_49067(new Quaternionf(transformation.method_22937()));
            friendlyByteBuf.method_49068(new Vector3f(transformation.method_35866()));
            friendlyByteBuf.method_49067(new Quaternionf(transformation.method_35867()));
         } else {
            friendlyByteBuf.method_52964(false);
         }

         if (entry.defaultItemDisplayBrightness() != null) {
            friendlyByteBuf.method_52964(true);
            friendlyByteBuf.method_52997(entry.defaultItemDisplayBrightness().comp_1240());
            friendlyByteBuf.method_52997(entry.defaultItemDisplayBrightness().comp_1241());
         } else {
            friendlyByteBuf.method_52964(false);
         }
      }
   }

   @Override
   public void handle(class_310 client, class_5455 registryAccess) {
      ItemList.INSTANCE.customEntriesDefinedByPacket = new ArrayList<>(this.entries);
      ItemList.INSTANCE.markDirty();
   }

   public static void register() {
      AxiomClientboundPacket.register(IDENTIFIER, AxiomClientboundRegisterCustomItems::new);
   }
}
