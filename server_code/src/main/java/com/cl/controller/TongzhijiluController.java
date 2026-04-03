package com.cl.controller;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.*;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

import com.cl.utils.ValidatorUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.cl.annotation.IgnoreAuth;
import com.cl.annotation.SysLog;

import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.view.TongzhijiluView;

import com.cl.service.TongzhijiluService;
import com.cl.service.TongzhiService;
import com.cl.service.TokenService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;
import com.cl.utils.MapUtils;
import com.cl.utils.CommonUtil;

/**
 * 通知记录
 * 后端接口
 * @author 
 * @email 
 * @date 2025-04-03 10:00:00
 */
@RestController
@RequestMapping("/tongzhijilu")
public class TongzhijiluController {
    @Autowired
    private TongzhijiluService tongzhijiluService;
    
    @Autowired
    private TongzhiService tongzhiService;

    /**
     * 后台列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, TongzhijiluEntity tongzhijilu,
                  HttpServletRequest request) {
        String tableName = request.getSession().getAttribute("tableName").toString();
        if (tableName.equals("yonghu")) {
            tongzhijilu.setZhanghao((String) request.getSession().getAttribute("username"));
        }
        
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        PageUtils page = tongzhijiluService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhijilu), params), params));
        return R.ok().put("data", page);
    }

    /**
     * 前端列表
     */
    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, TongzhijiluEntity tongzhijilu,
                  HttpServletRequest request) {
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        PageUtils page = tongzhijiluService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhijilu), params), params));
        return R.ok().put("data", page);
    }

    /**
     * 列表
     */
    @RequestMapping("/lists")
    public R list(TongzhijiluEntity tongzhijilu) {
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        ew.allEq(MPUtil.allEQMapPre(tongzhijilu, "tongzhijilu"));
        return R.ok().put("data", tongzhijiluService.selectListView(ew));
    }

    /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(TongzhijiluEntity tongzhijilu) {
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        ew.allEq(MPUtil.allEQMapPre(tongzhijilu, "tongzhijilu"));
        TongzhijiluView tongzhijiluView = tongzhijiluService.selectView(ew);
        return R.ok("查询通知记录成功").put("data", tongzhijiluView);
    }

    /**
     * 后端详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id) {
        TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(id);
        tongzhijilu = tongzhijiluService.selectView(new EntityWrapper<TongzhijiluEntity>().eq("id", id));
        return R.ok().put("data", tongzhijilu);
    }

    /**
     * 前端详情
     */
    @IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id) {
        TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(id);
        tongzhijilu = tongzhijiluService.selectView(new EntityWrapper<TongzhijiluEntity>().eq("id", id));
        return R.ok().put("data", tongzhijilu);
    }

    /**
     * 后端保存
     */
    @RequestMapping("/save")
    @SysLog("新增通知记录")
    public R save(@RequestBody TongzhijiluEntity tongzhijilu, HttpServletRequest request) {
        tongzhijiluService.insert(tongzhijilu);
        return R.ok();
    }

    /**
     * 前端保存
     */
    @SysLog("新增通知记录")
    @RequestMapping("/add")
    public R add(@RequestBody TongzhijiluEntity tongzhijilu, HttpServletRequest request) {
        tongzhijiluService.insert(tongzhijilu);
        return R.ok();
    }

    /**
     * 修改
     */
    @RequestMapping("/update")
    @Transactional
    @SysLog("修改通知记录")
    public R update(@RequestBody TongzhijiluEntity tongzhijilu, HttpServletRequest request) {
        tongzhijiluService.updateById(tongzhijilu);
        return R.ok();
    }

    /**
     * 删除
     */
    @RequestMapping("/delete")
    @SysLog("删除通知记录")
    public R delete(@RequestBody Long[] ids) {
        tongzhijiluService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }

    /**
     * 根据预约编号查询通知记录
     */
    @RequestMapping("/byYuyue/{yuyuebianhao}")
    public R getByYuyuebianhao(@PathVariable("yuyuebianhao") String yuyuebianhao) {
        List<TongzhijiluEntity> list = tongzhiService.getNotificationsByYuyue(yuyuebianhao);
        return R.ok().put("data", list);
    }

    /**
     * 手动重试发送失败的通知
     */
    @RequestMapping("/retry/{id}")
    @SysLog("重试发送通知")
    public R retrySend(@PathVariable("id") Long id) {
        TongzhijiluEntity tongzhi = tongzhijiluService.selectById(id);
        if (tongzhi == null) {
            return R.error("通知记录不存在");
        }
        
        boolean success = tongzhiService.sendNotification(tongzhi);
        if (success) {
            return R.ok("重试发送成功");
        } else {
            return R.error("重试发送失败，请查看失败原因");
        }
    }

    /**
     * 批量重试发送
     */
    @RequestMapping("/retryBatch")
    @SysLog("批量重试发送通知")
    public R retryBatch(@RequestBody Long[] ids) {
        int successCount = 0;
        int failCount = 0;
        
        for (Long id : ids) {
            TongzhijiluEntity tongzhi = tongzhijiluService.selectById(id);
            if (tongzhi != null) {
                boolean success = tongzhiService.sendNotification(tongzhi);
                if (success) {
                    successCount++;
                } else {
                    failCount++;
                }
            }
        }
        
        return R.ok("重试完成：成功 " + successCount + " 条，失败 " + failCount + " 条");
    }

    /**
     * 更新接收状态
     */
    @RequestMapping("/updateReceiveStatus")
    public R updateReceiveStatus(@RequestParam Long id, @RequestParam Integer status) {
        tongzhiService.updateReceiveStatus(id, status);
        return R.ok("更新成功");
    }

    /**
     * 获取发送失败的通知列表
     */
    @RequestMapping("/failedList")
    public R failedList(@RequestParam Map<String, Object> params) {
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        ew.eq("fasongzhuangtai", 2); // 发送失败
        ew.orderBy("addtime", false);
        
        PageUtils page = tongzhijiluService.queryPage(params, ew);
        return R.ok().put("data", page);
    }

    /**
     * 获取需要重试的通知列表
     */
    @RequestMapping("/retryList")
    public R retryList() {
        List<TongzhijiluEntity> list = tongzhijiluService.selectRetryList();
        return R.ok().put("data", list);
    }

    /**
     * 统计通知发送情况
     */
    @RequestMapping("/statistics")
    public R statistics() {
        Map<String, Object> result = new HashMap<>();
        
        // 统计各状态数量
        EntityWrapper<TongzhijiluEntity> ew1 = new EntityWrapper<>();
        ew1.eq("fasongzhuangtai", 0);
        int pendingCount = tongzhijiluService.selectCount(ew1);
        
        EntityWrapper<TongzhijiluEntity> ew2 = new EntityWrapper<>();
        ew2.eq("fasongzhuangtai", 1);
        int successCount = tongzhijiluService.selectCount(ew2);
        
        EntityWrapper<TongzhijiluEntity> ew3 = new EntityWrapper<>();
        ew3.eq("fasongzhuangtai", 2);
        int failedCount = tongzhijiluService.selectCount(ew3);
        
        result.put("pendingCount", pendingCount);
        result.put("successCount", successCount);
        result.put("failedCount", failedCount);
        result.put("totalCount", pendingCount + successCount + failedCount);
        
        return R.ok().put("data", result);
    }
}
