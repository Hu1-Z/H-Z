package org.admany.quantified.api.interfaces;

import java.time.Duration;
import java.time.Instant;

public interface ModStatistics {
   String getModId();

   String getModVersion();

   Instant getLastActivity();

   long getTotalTasksSubmitted();

   long getTasksCompleted();

   long getTasksFailed();

   int getCurrentQueueDepth();

   boolean isThrottled();

   double getThrottleFactor();

   Duration getAverageTaskTime();

   Duration getMaxTaskTime();

   double getTasksPerSecond();

   double getCacheHitRate();

   long getCacheSize();

   long getCacheMaxSize();

   long getCacheEvictions();

   long getCacheMemoryUsage();

   long getPacketsSent();

   long getPacketsReceived();

   long getNetworkErrors();

   long getNetworkBytesTransferred();

   Duration getTotalGPUTime();

   long getPeakVRAMUsage();

   double getGPUUtilization();

   double getCPUFallbackRate();
}
