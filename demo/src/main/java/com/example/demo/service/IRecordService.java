package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.entity.Record;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.RecordResult;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author lys
 * @since 2026-03-14
 */
public interface IRecordService extends IService<Record> {
    IPage<RecordResult> selectRecordWithUser(Page<Record> page, QueryWrapper<Record> queryWrapper);
}
