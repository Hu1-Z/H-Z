package org.admany.quantified.api.interfaces;

public interface ModConnectionListener {
   void onModConnected(ConnectedMod var1);

   void onModDisconnected(ConnectedMod var1);

   ConnectedMod onModConnecting(String var1, String var2, String var3);
}
