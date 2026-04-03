package com.cl.config;

import com.cl.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class NotificationScheduleTask {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationScheduleTask.class);
    
    @Autowired
    private NotificationService notificationService;
    
    @Scheduled(cron = "0 0/30 * * * ?")
    public void retryFailedNotifications() {
        logger.info("定时任务开始：重试失败的通知");
        try {
            notificationService.retryFailedNotifications();
        } catch (Exception e) {
            logger.error("定时任务执行异常", e);
        }
        logger.info("定时任务结束：重试失败的通知");
    }
}
