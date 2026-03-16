package com.example.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.QueryPageParam;
import com.example.demo.common.Result;
import com.example.demo.entity.Goods;
import com.example.demo.entity.Record;
import com.example.demo.entity.RecordResult;
import com.example.demo.service.IGoodsService;
import com.example.demo.service.IRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author lys
 * @since 2026-03-14
 */
@RestController
@RequestMapping("/record")
public class RecordController {
    @Autowired
    private IRecordService recordService;
    @Autowired
    private IGoodsService goodsService;
    //查找+分页
    @PostMapping("/listPage")
    public Result listPage(@RequestBody QueryPageParam query){
        QueryWrapper<Record> queryWrapper = new QueryWrapper<>();
        queryWrapper.apply(" a.goods=b.id and b.storage=c.id and b.goodsType=d.id ");
        System.out.println(query);
        System.out.println("size-->" + query.getPageSize());
        System.out.println("num-->" + query.getPageNum());
        HashMap param = query.getParam();
        String storage = (String) param.get("storage");
        String goodstype = (String) param.get("goodstype");
        String roleId = (String) param.get("roleId");
        String userId = (String) param.get("userId");
        if(param != null){
            String name = (String) param.get("name");
            System.out.println("name-->" + (String) param.get("name"));
            if(name != null && !name.isEmpty()){
                queryWrapper.like("b.name",name);
            }
        }
        if("2".equals(roleId)){
            queryWrapper.apply(" a.userId= " + userId);
        }
        if(StringUtils.isNotBlank(storage)){
           queryWrapper.eq("c.id",storage);
        }
        if(StringUtils.isNotBlank(goodstype)){
            queryWrapper.eq("d.id",goodstype);
        }
        Page<Record> page = new Page();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());
        IPage<RecordResult> result = recordService.selectRecordWithUser(page,queryWrapper);
        return Result.success1(result.getTotal(), result.getRecords()); //返回当前页的数据列表
    }

    //新增记录
    @PostMapping("/save")
    public Result save(@RequestBody Record record){
        Goods goods = goodsService.getById(record.getGoods());
        int n = record.getCount();
        //出库
        if ("2".equals(record.getAction())) {
            n = -n;
            record.setCount(n);
        }
        int num = goods.getCount() + n;
        goods.setCount(num);
        goodsService.updateById(goods);
        LocalDateTime localDateTime = LocalDateTime.now();
        record.setCreatetime(localDateTime);
        return recordService.save(record) ? Result.success2() : Result.fail();
    }
}
