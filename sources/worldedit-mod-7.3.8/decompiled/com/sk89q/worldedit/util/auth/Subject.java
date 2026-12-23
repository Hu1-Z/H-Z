package com.sk89q.worldedit.util.auth;

public interface Subject {
   String[] getGroups();

   void checkPermission(String permission) throws AuthorizationException;

   boolean hasPermission(String permission);
}
