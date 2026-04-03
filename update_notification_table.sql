-- 就诊通知表结构更新
-- 添加通知发送状态、重试机制等字段

ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN `sendstatus` INT(11) NULL DEFAULT 0 COMMENT '发送状态：0-待发送，1-发送中，2-发送成功，3-发送失败' AFTER `tongzhibeizhu`,
ADD COLUMN `retrycount` INT(11) NULL DEFAULT 0 COMMENT '重试次数' AFTER `sendstatus`,
ADD COLUMN `maxretrycount` INT(11) NULL DEFAULT 3 COMMENT '最大重试次数' AFTER `retrycount`,
ADD COLUMN `lastsendtime` DATETIME NULL COMMENT '最后发送时间' AFTER `maxretrycount`,
ADD COLUMN `errormessage` VARCHAR(200) NULL COMMENT '错误信息' AFTER `lastsendtime`,
ADD COLUMN `tongzhitype` INT(11) NULL COMMENT '通知类型：1-预约成功通知，2-就诊前一天提醒，3-就诊前2小时提醒' AFTER `errormessage`;

-- 更新现有数据的默认值
UPDATE `jiuzhentongzhi` SET `sendstatus` = 2 WHERE `sendstatus` IS NULL;
UPDATE `jiuzhentongzhi` SET `retrycount` = 0 WHERE `retrycount` IS NULL;
UPDATE `jiuzhentongzhi` SET `maxretrycount` = 3 WHERE `maxretrycount` IS NULL;
