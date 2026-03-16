package com.example.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.QueryPageParam;
import com.example.demo.common.Result;
import com.example.demo.entity.Goodstype;
import com.example.demo.service.IGoodstypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author lys
 * @since 2026-03-14
 */
@RestController
@RequestMapping("/goodstype")
public class GoodstypeController {
    @Autowired
    private IGoodstypeService goodstypeService;
    //新增
    @PostMapping("/save")
    public Result save(@RequestBody Goodstype goodstype){
        return goodstypeService.save(goodstype) ? Result.success2() : Result.fail();
    }
    //删除
    @GetMapping("/del")
    public Result del(@RequestParam String id){
        return goodstypeService.removeById(id) ? Result.success2() : Result.fail();
    }
    //修改
    @PostMapping("/update")
    public Result update(@RequestBody Goodstype goodstype){
        return goodstypeService.updateById(goodstype) ? Result.success2() : Result.fail();
    }

    //查找+分页
    @PostMapping("/listPage")
    public Result listPage(@RequestBody QueryPageParam query){
        LambdaQueryWrapper<Goodstype> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        System.out.println(query);
        System.out.println("size-->" + query.getPageSize());
        System.out.println("num-->" + query.getPageNum());
        HashMap param = query.getParam();
        if(param != null){
            String name = (String) param.get("name");
            System.out.println("name-->" + (String) param.get("name"));
            if(name != null && !name.isEmpty()){
                lambdaQueryWrapper.like(Goodstype::getName,name);
            }
        }
        Page<Goodstype> page = new Page();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());
        IPage<Goodstype> result = goodstypeService.page(page,lambdaQueryWrapper);
        return Result.success1(result.getTotal(), result.getRecords()); //返回当前页的数据列表
    }

    //把物品分类的值传过去
    @GetMapping("/list")
    public Result list(){
        List<Goodstype> list = goodstypeService.list();
        return Result.success(list);
    }
}
