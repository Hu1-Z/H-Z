package com.github.rinorsi.cadeditor.client.screen.view.entry;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.Button;
import com.github.franckyi.guapi.api.node.Node;

public class ActionEntryView extends EntryView {
   private Button button;

   @Override
   protected Node createContent() {
      return this.button = GuapiHelper.button();
   }

   public Button getButton() {
      return this.button;
   }
}
