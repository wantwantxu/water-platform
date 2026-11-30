package com.bixww.weixin.config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class TaskExcutor {
   private TaskExcutor() {
   }

   public static Future<?> submit(Runnable task) {
      return TaskExcutor.ExcutorHolder.EXCUTOR.submit(task);
   }

   public static ScheduledFuture<?> schedule(Runnable task, long delay, TimeUnit unit) {
      return TaskExcutor.SchedulerHolder.SCHEDULER.schedule(task, delay, unit);
   }

   private static class SchedulerHolder {
      private static final ScheduledExecutorService SCHEDULER = Executors.newScheduledThreadPool(5);
   }

   private static class ExcutorHolder {
      private static final ExecutorService EXCUTOR;

      static {
         EXCUTOR = new ThreadPoolExecutor(5, 30, 60L, TimeUnit.SECONDS, new SynchronousQueue(), new ThreadPoolExecutor.CallerRunsPolicy());
      }
   }
}
