package com.yes.imservice.proj.result;

import lombok.Data;

@Data
public class Result<T> {
     private int code;
     private String msg;
     private T data;

    public  static <T> Result<T> success(String msg){
        Result<T> result = new Result<>();
        result.setCode(0);
        result.setMsg(msg);
        return result;
    }

    public static  Result  success() {
        Result result = new Result<>();
        result.setCode(0);
        result.setMsg("success");
        return result;
    }
    public static <T> Result<T> success(T data){
        Result<T> result = new Result<>();
        result.setCode(0);
        result.setData(data);
        result.setMsg("success");
        return result;
    }
    public static <T> Result<T> error(int code,String msg){
        Result<T> result = new Result<>();
        result.setMsg(msg);
        result.setCode(code);
        return result;
    }
}
