package com.railwayteam.railways.registry;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.schedule.RedstoneLinkInstruction;
import com.railwayteam.railways.content.schedule.StationLoadedCondition;
import com.railwayteam.railways.content.schedule.WaypointDestinationInstruction;
import com.simibubi.create.content.trains.schedule.Schedule;
import com.simibubi.create.content.trains.schedule.condition.ScheduleWaitCondition;
import com.simibubi.create.content.trains.schedule.destination.ScheduleInstruction;
import java.util.function.Supplier;
import net.createmod.catnip.data.Pair;

public class CRSchedule {
   private static void registerInstruction(String name, Supplier<? extends ScheduleInstruction> factory) {
      Schedule.INSTRUCTION_TYPES.add(Pair.of(Railways.asResource(name), factory));
   }

   private static void registerCondition(String name, Supplier<? extends ScheduleWaitCondition> factory) {
      Schedule.CONDITION_TYPES.add(Pair.of(Railways.asResource(name), factory));
   }

   public static void register() {
   }

   static {
      registerInstruction("redstone_link", RedstoneLinkInstruction::new);
      registerInstruction("waypoint_destination", WaypointDestinationInstruction::new);
      registerCondition("loaded", StationLoadedCondition::new);
   }
}
