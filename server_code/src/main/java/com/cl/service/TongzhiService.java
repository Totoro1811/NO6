package com.cl.service;

import com.cl.entity.YishengyuyueEntity;
import com.cl.entity.TongzhijiluEntity;
import java.util.List;

/**
 * 通知服务接口
 * 负责处理就诊通知的发送逻辑
 */
public interface TongzhiService {
    
    /**
     * 预约成功后创建所有通知记录并立即发送
     * @param yuyue 预约信息
     */
    void createAndSendNotifications(YishengyuyueEntity yuyue);
    
    /**
     * 发送单条通知
     * @param tongzhi 通知记录
     * @return 是否发送成功
     */
    boolean sendNotification(TongzhijiluEntity tongzhi);
    
    /**
     * 重试发送失败的通知
     */
    void retryFailedNotifications();
    
    /**
     * 更新用户接收状态
     * @param tongzhiId 通知ID
     * @param status 接收状态
     */
    void updateReceiveStatus(Long tongzhiId, Integer status);
    
    /**
     * 根据预约编号获取通知列表
     * @param yuyuebianhao 预约编号
     * @return 通知列表
     */
    List<TongzhijiluEntity> getNotificationsByYuyue(String yuyuebianhao);
}
