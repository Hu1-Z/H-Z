package com.moulberry.axiom.vanilla_structure_file;

import com.moulberry.axiom.clipboard.ClipboardObject;
import com.moulberry.axiom.hooks.StructureTemplateExt;
import net.minecraft.class_2487;
import net.minecraft.class_310;
import net.minecraft.class_3499;

public class VanillaStructureHelper {
   public static class_2487 toStructureNbt(ClipboardObject clipboardObject) {
      class_3499 structureTemplate = new class_3499();
      structureTemplate.method_15161(class_310.method_1551().field_1724.method_5477().getString());
      ((StructureTemplateExt)structureTemplate).axiom$fillFromClipboard(clipboardObject);
      return structureTemplate.method_15175(new class_2487());
   }
}
