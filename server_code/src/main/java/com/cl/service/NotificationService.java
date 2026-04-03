package com.cl.service;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.YishengyuyueEntity;

import java.util.List;

public interface NotificationService {
    
    void createNotificationsOnReservationSuccess(YishengyuyueEntity yuyue);
    
    boolean sendNotification(JiuzhentongzhiEntity notification);
    
    void retryFailedNotifications();
    
    List<JiuzhentongzhiEntity> getFailedNotifications();
    
    void manualRetry(Long id);
}
