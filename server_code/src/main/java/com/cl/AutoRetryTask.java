package com.cl;

import com.cl.service.TongzhiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 通知重试定时任务
 * 定时执行失败通知的重试
 */
@Component
public class AutoRetryTask {
    
    @Autowired
    private TongzhiService tongzhiService;
    
    /**
     * 每5分钟执行一次重试
     */
    @Scheduled(fixedRate = 300000)
    public void retryFailedNotifications() {
        System.out.println("开始执行通知重试任务...");
        tongzhiService.retryFailedNotifications();
        System.out.println("通知重试任务执行完成");
    }
}
