package com.example.demo.common;

import com.example.demo.entity.User;
import lombok.Data;

import java.util.List;

@Data
public class Result {
    private int code;          //编码: 200  400
    private String msg;       //信息: 成功  失败
    private long total;    //总记录数
    private Object data;    //数据

    private static Result result(int code, String msg, long total, Object data){
        Result res = new Result();
        res.setCode(code);
        res.setMsg(msg);
        res.setTotal(total);
        res.setData(data);
        return res;
    }

    public static Result fail(){
        return result(400, "失败", 0L, null);
    }

    public static Result success(Object data){
        return result(200, "成功",0L,data);
    }

    public static Result success1(long total, Object data){
        return result(200, "成功",total,data);
    }

    public static Result success2(){return result(200, "成功", 0L, null);}
}
