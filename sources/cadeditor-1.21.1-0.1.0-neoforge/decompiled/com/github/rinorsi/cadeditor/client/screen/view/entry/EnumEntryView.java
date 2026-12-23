package com.github.rinorsi.cadeditor.client.screen.view.entry;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.EnumButton;
import com.github.franckyi.guapi.api.node.Node;

public class EnumEntryView<E> extends LabeledEntryView {
   private EnumButton<E> button;

   @Override
   protected Node createLabeledContent() {
      return this.button = GuapiHelper.enumButton();
   }

   public EnumButton<E> getButton() {
      return this.button;
   }
}
