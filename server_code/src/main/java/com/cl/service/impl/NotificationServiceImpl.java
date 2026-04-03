package com.cl.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class NotificationServiceImpl implements NotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationServiceImpl.class);
    
    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;
    
    @Override
    public void createNotificationsOnReservationSuccess(YishengyuyueEntity yuyue) {
        logger.info("开始为预约 {} 创建通知", yuyue.getYuyuebianhao());
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date jiuzhenTime = yuyue.getYuyueshijian();
        
        Calendar calendar = Calendar.getInstance();
        
        try {
            for (int type = 1; type <= 3; type++) {
                JiuzhentongzhiEntity notification = new JiuzhentongzhiEntity();
                notification.setTongzhibianhao(UUID.randomUUID().toString().replace("-", ""));
                notification.setYishengzhanghao(yuyue.getYishengzhanghao());
                notification.setDianhua(yuyue.getDianhua());
                notification.setJiuzhenshijian(jiuzhenTime);
                notification.setZhanghao(yuyue.getZhanghao());
                notification.setShouji(yuyue.getShouji());
                notification.setSendstatus(0);
                notification.setRetrycount(0);
                notification.setMaxretrycount(3);
                notification.setTongzhitype(type);
                notification.setAddtime(new Date());
                
                String tongzhibeizhu = "";
                switch (type) {
                    case 1:
                        tongzhibeizhu = "【预约成功通知】您已成功预约医生就诊，就诊时间：" + sdf.format(jiuzhenTime);
                        break;
                    case 2:
                        tongzhibeizhu = "【就诊前一天提醒】您预约的就诊将于明天进行，请提前做好准备，就诊时间：" + sdf.format(jiuzhenTime);
                        break;
                    case 3:
                        tongzhibeizhu = "【就诊前2小时提醒】您预约的就诊将在2小时后开始，请准时到达，就诊时间：" + sdf.format(jiuzhenTime);
                        break;
                }
                notification.setTongzhibeizhu(tongzhibeizhu);
                notification.setTongzhishijian(new Date());
                
                jiuzhentongzhiService.insert(notification);
                logger.info("创建通知成功，类型：{}，通知编号：{}", type, notification.getTongzhibianhao());
                
                sendNotificationAsync(notification);
            }
        } catch (Exception e) {
            logger.error("创建通知失败", e);
        }
    }
    
    @Async
    public void sendNotificationAsync(JiuzhentongzhiEntity notification) {
        sendNotification(notification);
    }
    
    @Override
    public boolean sendNotification(JiuzhentongzhiEntity notification) {
        logger.info("开始发送通知，通知编号：{}", notification.getTongzhibianhao());
        
        try {
            notification.setSendstatus(1);
            notification.setLastsendtime(new Date());
            jiuzhentongzhiService.updateById(notification);
            
            boolean sendResult = doSendNotification(notification);
            
            if (sendResult) {
                notification.setSendstatus(2);
                notification.setTongzhishijian(new Date());
                logger.info("通知发送成功，通知编号：{}", notification.getTongzhibianhao());
            } else {
                handleSendFailure(notification, "发送失败");
            }
            
            jiuzhentongzhiService.updateById(notification);
            return sendResult;
            
        } catch (Exception e) {
            logger.error("发送通知异常，通知编号：{}", notification.getTongzhibianhao(), e);
            handleSendFailure(notification, e.getMessage());
            jiuzhentongzhiService.updateById(notification);
            return false;
        }
    }
    
    private boolean doSendNotification(JiuzhentongzhiEntity notification) {
        logger.info("执行通知发送逻辑，通知类型：{}，接收手机：{}", 
                notification.getTongzhitype(), notification.getShouji());
        
        try {
            Thread.sleep(100);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
    
    private void handleSendFailure(JiuzhentongzhiEntity notification, String errorMsg) {
        int retryCount = notification.getRetrycount() != null ? notification.getRetrycount() : 0;
        int maxRetry = notification.getMaxretrycount() != null ? notification.getMaxretrycount() : 3;
        
        retryCount++;
        notification.setRetrycount(retryCount);
        notification.setErrormessage(errorMsg);
        
        if (retryCount >= maxRetry) {
            notification.setSendstatus(3);
            logger.error("通知发送失败且已达最大重试次数，通知编号：{}", notification.getTongzhibianhao());
        } else {
            notification.setSendstatus(0);
            logger.warn("通知发送失败，将进行重试，通知编号：{}，当前重试次数：{}", 
                    notification.getTongzhibianhao(), retryCount);
        }
    }
    
    @Override
    public void retryFailedNotifications() {
        logger.info("开始重试失败的通知");
        
        EntityWrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("sendstatus", 0);
        wrapper.or().eq("sendstatus", 3);
        
        List<JiuzhentongzhiEntity> failedList = jiuzhentongzhiService.selectList(wrapper);
        
        for (JiuzhentongzhiEntity notification : failedList) {
            if (notification.getRetrycount() == null || notification.getRetrycount() < 
                (notification.getMaxretrycount() != null ? notification.getMaxretrycount() : 3)) {
                sendNotification(notification);
            }
        }
        
        logger.info("失败通知重试完成，共处理 {} 条", failedList.size());
    }
    
    @Override
    public List<JiuzhentongzhiEntity> getFailedNotifications() {
        EntityWrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("sendstatus", 3);
        wrapper.or().eq("sendstatus", 0);
        return jiuzhentongzhiService.selectList(wrapper);
    }
    
    @Override
    public void manualRetry(Long id) {
        JiuzhentongzhiEntity notification = jiuzhentongzhiService.selectById(id);
        if (notification != null) {
            sendNotification(notification);
        }
    }
}
