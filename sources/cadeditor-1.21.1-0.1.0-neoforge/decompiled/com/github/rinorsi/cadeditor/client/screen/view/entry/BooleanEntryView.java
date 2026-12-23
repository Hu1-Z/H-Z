package com.github.rinorsi.cadeditor.client.screen.view.entry;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.CheckBox;
import com.github.franckyi.guapi.api.node.Node;

public class BooleanEntryView extends LabeledEntryView {
   private CheckBox checkBox;

   @Override
   protected Node createLabeledContent() {
      return GuapiHelper.hBox(this.checkBox = GuapiHelper.checkBox());
   }

   public CheckBox getCheckBox() {
      return this.checkBox;
   }
}
