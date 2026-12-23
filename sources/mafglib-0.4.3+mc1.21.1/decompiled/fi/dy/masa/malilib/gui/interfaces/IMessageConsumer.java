package fi.dy.masa.malilib.gui.interfaces;

import fi.dy.masa.malilib.gui.Message;

public interface IMessageConsumer {
   void addMessage(Message.MessageType var1, String var2, Object... var3);

   void addMessage(Message.MessageType var1, int var2, String var3, Object... var4);
}
