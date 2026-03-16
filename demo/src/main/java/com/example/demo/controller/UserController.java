package com.example.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.QueryPageParam;
import com.example.demo.common.Result;
import com.example.demo.entity.Menu;
import com.example.demo.entity.User;
import com.example.demo.service.IMenuService;
import com.example.demo.service.UserService;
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
 * @since 2026-03-04
 */
@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private IMenuService menuService;

    //账号唯一检验
    @GetMapping("/findByNo")
    public Result findByNo(@RequestParam String no){
        List<User> list = userService.lambdaQuery().eq(User::getNo, no).list();
        return list.isEmpty() ? Result.success2() : Result.fail();
    }

    @PostMapping("/login")
    public Result login(@RequestBody User user) {
        List<User> list = userService.lambdaQuery()
                .eq(User::getNo, user.getNo())
                .eq(User::getPassword, user.getPassword()).list();
        if (list.size()>0) {
            User user1 = (User) list.get(0);
            List<Menu> menuList = menuService.lambdaQuery().like(Menu::getMenuRight, user1.getRoleId()).list();
            HashMap res = new HashMap<>();
            res.put("user",user1);
            res.put("menu",menuList);
            return Result.success(res);
        }
        return Result.fail();
    }

    //查询
    @GetMapping("/list")
    public List<User> list(){
        return userService.list();
    }
    //修改
    @PostMapping("/update")
    public Result update(@RequestBody User user){
        return userService.updateById(user) ? Result.success2() : Result.fail();
    }
    //删除
    @GetMapping("/del")
    public Result del(@RequestParam String id){
        return userService.removeById(id) ? Result.success2() : Result.fail();
    }
    //新增
    @PostMapping("/save")
    public Result save(@RequestBody User user){
        return userService.save(user) ? Result.success2() : Result.fail();
    }
    //修改
    @PostMapping("/mod")
    public boolean mod(@RequestBody User user){
        return userService.updateById(user);
    }
    //新增或修改
    @PostMapping("/saveOrMod")
    public boolean saveOrMod(@RequestBody User user){
        return userService.saveOrUpdate(user);
    }
    //删除
    @GetMapping("/delete")
    public boolean delete(Integer id){
        return userService.removeById(id);
    }
    //查询(模糊、匹配)
    @PostMapping("/listP")
    public Result listP(@RequestBody User user){
        LambdaQueryWrapper<User> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        if(StringUtils.isNotBlank(user.getName())){
            lambdaQueryWrapper.like(User::getName,user.getName()); //模糊查询
            //lambdaQueryWrapper.eq(User::getName,user.getName()); //匹配查询
        }
        return Result.success(userService.list(lambdaQueryWrapper));
    }
    //分页
    @PostMapping("/listPage")
    public Result listPage(@RequestBody QueryPageParam query){
        LambdaQueryWrapper<User> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        System.out.println(query);
        System.out.println("size-->" + query.getPageSize());
        System.out.println("num-->" + query.getPageNum());
        HashMap param = query.getParam();
        String sex = (String) param.get("sex");
        String roleId = (String) param.get("roleId");
        if(param != null){
            String name = (String) param.get("name");
            System.out.println("name-->" + (String) param.get("name"));
            if(name != null && !name.isEmpty()){
                lambdaQueryWrapper.like(User::getName,name);
            }
        }
        if(StringUtils.isNotBlank(sex)){
            lambdaQueryWrapper.eq(User::getSex,sex);
        }
        if(StringUtils.isNotBlank(roleId)){
            lambdaQueryWrapper.eq(User::getRoleId,roleId);
        }
        Page<User> page = new Page();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());
        IPage<User> result = userService.page(page,lambdaQueryWrapper);
        System.out.println("total-->" + result.getTotal());
        return Result.success1(result.getTotal(), result.getRecords()); //返回当前页的数据列表
    }
    //自定义的分页方法
    @PostMapping("/listPageC")
    public IPage<User> listPageC(@RequestBody QueryPageParam query) {
        Page<User> page = new Page();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());
        IPage<User> result = userService.pageC(page);
        System.out.println("total-->" + result.getTotal());
        return result;
    }
    //用自己的Result方法
    @PostMapping("/listPageCC")
    public Result listPageCC(@RequestBody QueryPageParam query) {
        Page<User> page = new Page<>();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());
        IPage<User> result = userService.pageC(page);
        System.out.println("total-->" + result.getTotal());
        return Result.success1(result.getTotal(), result.getRecords());
    }
}
