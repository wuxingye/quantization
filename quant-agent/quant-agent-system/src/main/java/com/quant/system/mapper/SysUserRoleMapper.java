package com.quant.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysUserRoleMapper extends BaseMapper<com.quant.system.entity.SysUserRole> {

    void deleteByUserId(@Param("userId") Long userId);

    void batchInsert(@Param("list") List<com.quant.system.entity.SysUserRole> list);

    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);
}
