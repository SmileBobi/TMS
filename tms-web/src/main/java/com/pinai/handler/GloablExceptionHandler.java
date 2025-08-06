package com.pinai.handler;

import com.google.common.collect.Maps;
import com.pinai.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

/**
 * @author jinbin
 * @date 2018-07-08 22:37
 */
@ControllerAdvice
@Slf4j
public class GloablExceptionHandler {
    @ExceptionHandler(Exception.class)
    @ResponseBody
    public Result<Map<String,String>> handleException(Exception e) {
        Result<Map<String,String>> result =new Result<>();
        String msg = e.getMessage();
        if (msg == null || msg.equals("")) {
            msg = "服务器出错";
        }
        Map<String,String> map = Maps.newHashMap();
        map.put("message", msg);
        result.setResult(map);
        return result;
    }
    /**
     * @author zhxk
     * @date 2020/7/7 11:52
     * 运行时异常
     */
    @ExceptionHandler(value = RuntimeException.class)
    @ResponseBody
    public Result<String> runTimeErrorHandler(RuntimeException runtimeException){
        Result<String> responseResult =new Result<String>();
        log.error("runtime exception:{}", (Object) runtimeException.getStackTrace());
        return responseResult.error(runtimeException.getMessage());
    }
    /**
     * 接口请求字段校验错误统一处理
     * @date 2020/07/09 15:48
     */
    @ExceptionHandler(value= {MethodArgumentNotValidException.class})
    @ResponseBody
    public Result<Object> validateException(MethodArgumentNotValidException exception){
        Result<Object> responseResult =new Result<Object>();
        List<FieldError> errorList=exception.getBindingResult().getFieldErrors();
        StringBuilder stringBuilder =new StringBuilder();
        for(FieldError fieldError:errorList){
            stringBuilder.append(fieldError.getField());
            stringBuilder.append(":");
            stringBuilder.append(fieldError.getDefaultMessage());
            stringBuilder.append(",");
        }
        return responseResult.error(stringBuilder.deleteCharAt(stringBuilder.length()-1).toString());
    }
}
