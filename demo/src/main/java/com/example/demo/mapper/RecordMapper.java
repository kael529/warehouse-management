package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.entity.Record;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.RecordResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;


/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author lys
 * @since 2026-03-14
 */
@Mapper
public interface RecordMapper extends BaseMapper<Record> {
    IPage<RecordResult> selectRecordWithUser(Page<Record> page, @Param(Constants.WRAPPER) QueryWrapper<Record> queryWrapper);
}
