package com.sk89q.worldedit.util.task;

import java.util.Comparator;

public class TaskStateComparator implements Comparator<Task<?>> {
   public int compare(Task<?> o1, Task<?> o2) {
      return Integer.compare(o1.getState().ordinal(), o2.getState().ordinal());
   }
}
