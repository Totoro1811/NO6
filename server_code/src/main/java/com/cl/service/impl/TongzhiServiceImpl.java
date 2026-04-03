package com.cl.service.impl;

import com.cl.entity.YishengyuyueEntity;
import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YonghuEntity;
import com.cl.service.TongzhiService;
import com.cl.service.TongzhijiluService;
import com.cl.service.YonghuService;
import com.baomidou.mybatisplus.mapper.EntityWrapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 通知服务实现类
 */
@Service("tongzhiService")
public class TongzhiServiceImpl implements TongzhiService {
    
    @Autowired
    private TongzhijiluService tongzhijiluService;
    
    @Autowired
    private YonghuService yonghuService;
    
    private static final int MAX_RETRY_COUNT = 3;
    
    @Override
    @Transactional
    public void createAndSendNotifications(YishengyuyueEntity yuyue) {
        // 获取用户信息
        EntityWrapper<YonghuEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("zhanghao", yuyue.getZhanghao());
        YonghuEntity yonghu = yonghuService.selectOne(wrapper);
        
        if (yonghu == null) {
            throw new RuntimeException("用户不存在: " + yuyue.getZhanghao());
        }
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        String yuyueTimeStr = sdf.format(yuyue.getYuyueshijian());
        
        // 1. 创建预约成功通知
        TongzhijiluEntity tongzhi1 = new TongzhijiluEntity();
        tongzhi1.setTongzhibianhao(generateTongzhiBianhao());
        tongzhi1.setYuyuebianhao(yuyue.getYuyuebianhao());
        tongzhi1.setYishengzhanghao(yuyue.getYishengzhanghao());
        tongzhi1.setZhanghao(yuyue.getZhanghao());
        tongzhi1.setTongzhileixing(1); // 预约成功通知
        tongzhi1.setTongzhineirong(String.format("尊敬的%s，您已成功预约%s医生，就诊时间为%s，请准时前往。",
                yonghu.getXingming(), yuyue.getYishengzhanghao(), yuyueTimeStr));
        tongzhi1.setFasongzhuangtai(0); // 待发送
        tongzhi1.setJieshouzhuangtai(0); // 未接收
        tongzhi1.setChongshicishu(0);
        tongzhi1.setZuidachongshicishu(MAX_RETRY_COUNT);
        tongzhi1.setJihuafasongshijian(new Date());
        tongzhijiluService.insert(tongzhi1);
        
        // 2. 创建就诊前一天提醒
        TongzhijiluEntity tongzhi2 = new TongzhijiluEntity();
        tongzhi2.setTongzhibianhao(generateTongzhiBianhao());
        tongzhi2.setYuyuebianhao(yuyue.getYuyuebianhao());
        tongzhi2.setYishengzhanghao(yuyue.getYishengzhanghao());
        tongzhi2.setZhanghao(yuyue.getZhanghao());
        tongzhi2.setTongzhileixing(2); // 就诊前一天提醒
        tongzhi2.setTongzhineirong(String.format("尊敬的%s，提醒您明天(%s)有预约就诊，医生：%s，请做好准备。",
                yonghu.getXingming(), yuyueTimeStr, yuyue.getYishengzhanghao()));
        tongzhi2.setFasongzhuangtai(0); // 待发送
        tongzhi2.setJieshouzhuangtai(0); // 未接收
        tongzhi2.setChongshicishu(0);
        tongzhi2.setZuidachongshicishu(MAX_RETRY_COUNT);
        tongzhi2.setJihuafasongshijian(getDayBefore(yuyue.getYuyueshijian()));
        tongzhijiluService.insert(tongzhi2);
        
        // 3. 创建就诊当天提醒
        TongzhijiluEntity tongzhi3 = new TongzhijiluEntity();
        tongzhi3.setTongzhibianhao(generateTongzhiBianhao());
        tongzhi3.setYuyuebianhao(yuyue.getYuyuebianhao());
        tongzhi3.setYishengzhanghao(yuyue.getYishengzhanghao());
        tongzhi3.setZhanghao(yuyue.getZhanghao());
        tongzhi3.setTongzhileixing(3); // 就诊当天提醒
        tongzhi3.setTongzhineirong(String.format("尊敬的%s，您今天(%s)有预约就诊，医生：%s，请准时到达。",
                yonghu.getXingming(), yuyueTimeStr, yuyue.getYishengzhanghao()));
        tongzhi3.setFasongzhuangtai(0); // 待发送
        tongzhi3.setJieshouzhuangtai(0); // 未接收
        tongzhi3.setChongshicishu(0);
        tongzhi3.setZuidachongshicishu(MAX_RETRY_COUNT);
        tongzhi3.setJihuafasongshijian(yuyue.getYuyueshijian());
        tongzhijiluService.insert(tongzhi3);
        
        // 立即发送预约成功通知
        sendNotification(tongzhi1);
    }
    
    @Override
    public boolean sendNotification(TongzhijiluEntity tongzhi) {
        try {
            // 模拟发送通知（实际项目中这里调用短信/邮件/推送接口）
            boolean success = doSend(tongzhi);
            
            if (success) {
                tongzhi.setFasongzhuangtai(1); // 发送成功
                tongzhi.setShijifasongshijian(new Date());
                tongzhi.setShibaiyuanyin(null);
            } else {
                tongzhi.setFasongzhuangtai(2); // 发送失败
                tongzhi.setShibaiyuanyin("发送接口返回失败");
            }
            
            tongzhijiluService.updateById(tongzhi);
            return success;
            
        } catch (Exception e) {
            tongzhi.setFasongzhuangtai(2); // 发送失败
            tongzhi.setShibaiyuanyin(e.getMessage());
            tongzhi.setChongshicishu(tongzhi.getChongshicishu() + 1);
            tongzhijiluService.updateById(tongzhi);
            return false;
        }
    }
    
    /**
     * 实际发送通知的方法
     * 实际项目中这里调用短信网关、邮件服务或推送服务
     */
    private boolean doSend(TongzhijiluEntity tongzhi) {
        // TODO: 实际项目中替换为真实的发送逻辑
        // 例如：调用短信API、邮件服务、App推送等
        
        // 模拟发送成功率90%
        double random = Math.random();
        if (random > 0.1) {
            System.out.println("通知发送成功: " + tongzhi.getTongzhibianhao() + " - " + tongzhi.getTongzhineirong());
            return true;
        } else {
            System.out.println("通知发送失败: " + tongzhi.getTongzhibianhao());
            return false;
        }
    }
    
    @Override
    public void retryFailedNotifications() {
        List<TongzhijiluEntity> failedList = tongzhijiluService.selectRetryList();
        
        for (TongzhijiluEntity tongzhi : failedList) {
            if (tongzhi.getChongshicishu() < tongzhi.getZuidachongshicishu()) {
                sendNotification(tongzhi);
            }
        }
    }
    
    @Override
    public void updateReceiveStatus(Long tongzhiId, Integer status) {
        TongzhijiluEntity tongzhi = tongzhijiluService.selectById(tongzhiId);
        if (tongzhi != null) {
            tongzhi.setJieshouzhuangtai(status);
            tongzhijiluService.updateById(tongzhi);
        }
    }
    
    @Override
    public List<TongzhijiluEntity> getNotificationsByYuyue(String yuyuebianhao) {
        return tongzhijiluService.selectByYuyuebianhao(yuyuebianhao);
    }
    
    /**
     * 生成通知编号
     */
    private String generateTongzhiBianhao() {
        return "TZ" + System.currentTimeMillis();
    }
    
    /**
     * 获取指定日期的前一天
     */
    private Date getDayBefore(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, -1);
        return calendar.getTime();
    }
}
