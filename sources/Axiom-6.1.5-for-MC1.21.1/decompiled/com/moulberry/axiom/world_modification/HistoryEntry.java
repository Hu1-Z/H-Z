package com.moulberry.axiom.world_modification;

import com.moulberry.axiom.exceptions.FaultyImplementationError;
import com.moulberry.axiom.utils.DFUHelper;
import com.moulberry.axiom.world_modification.undo.AdditionalUndoOperation;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2540;
import net.minecraft.class_2680;

public record HistoryEntry<T>(
   T forwards, T backwards, class_2338 origin, String description, int bytes, int modifiers, AdditionalUndoOperation additionalUndoOperation
) {
   public static int MODIFIER_PASTE = 1;
   public static int MODIFIER_CUT = 2;
   public static int MODIFIER_SELECT_ON_BACKSTEP = 4;
   public static int MODIFIER_CAN_BE_UNDONE_INGAME = 8;
   private static int MODIFIER_SAVE_WITH_VOID_AIR_AS_EMPTY = 16;
   public static int MODIFIER_KEEP_EXISTING = 65536;

   public HistoryEntry(T forwards, T backwards, class_2338 origin, String description, int modifiers) {
      this(forwards, backwards, origin, description, calculateBytes(forwards, backwards), modifiers, null);
   }

   public HistoryEntry(T forwards, T backwards, class_2338 origin, String description, int modifiers, AdditionalUndoOperation additionalUndoOperation) {
      this(forwards, backwards, origin, description, calculateBytes(forwards, backwards), modifiers, additionalUndoOperation);
   }

   public void save(class_2540 out) {
      out.method_10807(this.origin);
      out.method_10814(this.description);
      out.method_52997(this.modifiers | MODIFIER_SAVE_WITH_VOID_AIR_AS_EMPTY);
      out.method_53002(DFUHelper.DATA_VERSION);
      if (this.forwards instanceof BlockBuffer blockBuffer) {
         out.method_52997(0);
         blockBuffer.saveNBT(out, class_2246.field_10243.method_9564());
         ((BlockBuffer)this.backwards).saveNBT(out, class_2246.field_10243.method_9564());
      } else {
         if (!(this.forwards instanceof BiomeBuffer biomeBuffer)) {
            throw new FaultyImplementationError("Unknown buffer type: " + this.forwards.getClass());
         }

         out.method_52997(1);
         biomeBuffer.save(out);
         ((BiomeBuffer)this.backwards).save(out);
      }
   }

   public static HistoryEntry<BlockOrBiomeBuffer> load(class_2540 friendlyByteBuf) {
      class_2338 origin = friendlyByteBuf.method_10811();
      String description = friendlyByteBuf.method_19772();
      int modifiers = friendlyByteBuf.readByte();
      int dataVersion = friendlyByteBuf.readInt();
      class_2680 emptyState = class_2246.field_10369.method_9564();
      if ((modifiers & MODIFIER_SAVE_WITH_VOID_AIR_AS_EMPTY) != 0) {
         modifiers &= ~MODIFIER_SAVE_WITH_VOID_AIR_AS_EMPTY;
         emptyState = class_2246.field_10243.method_9564();
      }

      int bufferType = friendlyByteBuf.readByte();
      switch (bufferType) {
         case 0: {
            BlockBuffer forwards = BlockBuffer.loadNBT(friendlyByteBuf, dataVersion, emptyState);
            BlockBuffer backwards = BlockBuffer.loadNBT(friendlyByteBuf, dataVersion, emptyState);
            return new HistoryEntry<>(forwards, backwards, origin, description, modifiers);
         }
         case 1: {
            BiomeBuffer forwards = BiomeBuffer.load(friendlyByteBuf);
            BiomeBuffer backwards = BiomeBuffer.load(friendlyByteBuf);
            return new HistoryEntry<>(forwards, backwards, origin, description, modifiers);
         }
         default:
            throw new FaultyImplementationError("Unknown buffer type: " + bufferType);
      }
   }

   public boolean hasModifier(int modifier) {
      return (this.modifiers & modifier) != 0;
   }

   private static <T> int calculateBytes(T forwards, T backwards) {
      return forwards instanceof BlockBuffer blockBuffer ? blockBuffer.estimateSizeInRAM() + ((BlockBuffer)backwards).estimateSizeInRAM() : 0;
   }
}
