package com.easy.etl.task.service;

import com.easy.system.taskSchedule.entity.TaskSchedule;

public interface ITaskService {
   
   void handleRunTaskJob();

   void addRunTaskJob();

   void handleTaskJob();

   void  run(TaskSchedule taskSchedule);
}

