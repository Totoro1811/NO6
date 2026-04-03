package com.cl.entity.view;

import com.cl.entity.TongzhijiluEntity;
import com.baomidou.mybatisplus.annotations.TableName;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;


/**
 * 通知记录
 * 后端返回视图实体辅助类
 * （通常后端关联的表或者自定义的字段需要返回使用）
 */
@TableName("tongzhijilu")
public class TongzhijiluView extends TongzhijiluEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 通知类型的值
	 */
	private String tongzhileixingValue;
	
	/**
	 * 发送状态的值
	 */
	private String fasongzhuangtaiValue;
	
	/**
	 * 接收状态的值
	 */
	private String jieshouzhuangtaiValue;

	public String getTongzhileixingValue() {
		if(tongzhileixingValue == null) {
			if(getTongzhileixing() == null) {
				return "";
			}
			switch(getTongzhileixing()) {
				case 1: return "预约成功通知";
				case 2: return "就诊前一天提醒";
				case 3: return "就诊当天提醒";
				default: return "";
			}
		}
		return tongzhileixingValue;
	}
	
	public String getFasongzhuangtaiValue() {
		if(fasongzhuangtaiValue == null) {
			if(getFasongzhuangtai() == null) {
				return "";
			}
			switch(getFasongzhuangtai()) {
				case 0: return "待发送";
				case 1: return "发送成功";
				case 2: return "发送失败";
				default: return "";
			}
		}
		return fasongzhuangtaiValue;
	}
	
	public String getJieshouzhuangtaiValue() {
		if(jieshouzhuangtaiValue == null) {
			if(getJieshouzhuangtai() == null) {
				return "";
			}
			switch(getJieshouzhuangtai()) {
				case 0: return "未接收";
				case 1: return "已接收";
				case 2: return "接收失败";
				default: return "";
			}
		}
		return jieshouzhuangtaiValue;
	}

}
