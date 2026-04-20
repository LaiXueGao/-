package com.gk.erandrunning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gk.erandrunning.entity.Orders;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<Orders> {
}
