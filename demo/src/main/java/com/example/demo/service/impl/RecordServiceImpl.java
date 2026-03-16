package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.entity.Record;
import com.example.demo.entity.RecordResult;
import com.example.demo.mapper.RecordMapper;
import com.example.demo.service.IRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author lys
 * @since 2026-03-14
 */
@Service
public class RecordServiceImpl extends ServiceImpl<RecordMapper, Record> implements IRecordService {
    @Resource
    private RecordMapper recordMapper;
    @Override
    public IPage<RecordResult> selectRecordWithUser(Page<Record> page, QueryWrapper<Record> queryWrapper) {
        return recordMapper.selectRecordWithUser(page, queryWrapper);
    }
}
