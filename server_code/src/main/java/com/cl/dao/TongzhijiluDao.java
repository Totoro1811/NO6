package com.cl.dao;

import com.cl.entity.TongzhijiluEntity;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.pagination.Pagination;

import org.apache.ibatis.annotations.Param;
import com.cl.entity.view.TongzhijiluView;

/**
 * 通知记录Dao接口
 *
 * @author 
 * @email 
 * @date 2025-04-03 10:00:00
 */
public interface TongzhijiluDao extends BaseMapper<TongzhijiluEntity> {
	
	List<TongzhijiluEntity> selectListView(@Param("ew") Wrapper<TongzhijiluEntity> wrapper);

	List<TongzhijiluView> selectListView(Pagination page,@Param("ew") Wrapper<TongzhijiluEntity> wrapper);
	
	TongzhijiluView selectView(@Param("ew") Wrapper<TongzhijiluEntity> wrapper);
	
	List<Map<String, Object>> selectValue(@Param("params") Map<String, Object> params,@Param("ew") Wrapper<TongzhijiluEntity> wrapper);

}
