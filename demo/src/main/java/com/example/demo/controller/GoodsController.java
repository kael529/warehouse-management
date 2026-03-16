package com.example.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.QueryPageParam;
import com.example.demo.common.Result;
import com.example.demo.entity.Goods;
import com.example.demo.service.IGoodsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
@RequestMapping("/goods")
public class GoodsController {
    @Autowired
    private IGoodsService goodsService;
    //新增
    @PostMapping("/save")
    public Result save(@RequestBody Goods goods){
        return goodsService.save(goods) ? Result.success2() : Result.fail();
    }
    //删除
    @GetMapping("/del")
    public Result del(@RequestParam String id){
        return goodsService.removeById(id) ? Result.success2() : Result.fail();
    }
    //修改
    @PostMapping("/update")
    public Result update(@RequestBody Goods goods){
        return goodsService.updateById(goods) ? Result.success2() : Result.fail();
    }

    //查找+分页
    @PostMapping("/listPage")
    public Result listPage(@RequestBody QueryPageParam query){
        LambdaQueryWrapper<Goods> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        System.out.println(query);
        System.out.println("size-->" + query.getPageSize());
        System.out.println("num-->" + query.getPageNum());
        HashMap param = query.getParam();
        String storage = (String) param.get("storage");
        String goodstype = (String) param.get("goodstype");
        if(param != null){
            String name = (String) param.get("name");
            System.out.println("name-->" + (String) param.get("name"));
            if(name != null && !name.isEmpty()){
                lambdaQueryWrapper.like(Goods::getName,name);
            }
        }
        if(StringUtils.isNotBlank(storage)){
            lambdaQueryWrapper.eq(Goods::getStorage,storage);
        }
        if(StringUtils.isNotBlank(goodstype)){
            lambdaQueryWrapper.eq(Goods::getGoodsType,goodstype);
        }
        Page<Goods> page = new Page();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());
        IPage<Goods> result = goodsService.page(page,lambdaQueryWrapper);
        return Result.success1(result.getTotal(), result.getRecords()); //返回当前页的数据列表
    }
}
