package top.cnpcplus.text;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.controllers.data.Dialog;
import noppes.npcs.controllers.data.Quest;
import noppes.npcs.controllers.data.QuestCategory;

public final class PreviewTextData {
   private PreviewTextData() {
   }

   public static Dialog dialog(Provider lookup, Dialog source, StyledText text) {
      Dialog copy = new Dialog(source.category);
      copy.readNBT(lookup, source.save(lookup, new CompoundTag()).copy());
      copy.sound = "";
      copy.text = text.text();
      TextStyles.put(copy, "CNPCPlusDialogTextSpans", text);
      return copy;
   }

   public static Quest quest(Provider lookup, Quest source, StyledText text, boolean log) {
      QuestCategory category = new QuestCategory();
      category.title = source.category == null ? "" : source.category.title;
      Quest copy = new Quest(category);
      copy.readNBT(lookup, source.save(lookup, new CompoundTag()).copy());
      copy.logText = log ? text.text() : source.logText;
      copy.completeText = log ? source.completeText : text.text();
      TextStyles.put(copy, "CNPCPlusQuestLogSpans", log ? text : TextStyles.get(source, "CNPCPlusQuestLogSpans", source.logText));
      TextStyles.put(copy, "CNPCPlusQuestCompleteSpans", log ? TextStyles.get(source, "CNPCPlusQuestCompleteSpans", source.completeText) : text);
      return copy;
   }
}
