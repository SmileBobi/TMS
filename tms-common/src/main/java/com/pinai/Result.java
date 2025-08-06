package com.pinai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *  接口返回数据格式
 * @author zhxk
 */
@Data
@ApiModel(value="接口返回对象", description="接口返回对象")
public class Result<T>  {
	/**
	 * 成功标志
	 */
	@ApiModelProperty(value = "成功标志")
	private boolean success = true;

	/**
	 * 返回处理消息
	 */
	@ApiModelProperty(value = "返回处理消息")
	private String message = "操作成功！";

	/**
	 /**
	 * 结果编码。
	 * 10000 失败 <br/>
	 * 20000 成功 <br/>
	 * 40000 权限不足/资源不存在(客户端问题) <br/>
	 * 40301  用户不存在/密码错误
	 * 40302  越权访问
	 * 40303  token验证失败
	 * 40304  账号冻结
	 * 40305  账户锁定 <br/>
	 * 50000 执行错误（服务端问题） <br/>
	 */
	@ApiModelProperty(value = "返回代码")
	private Integer code = 0;

	/**
	 * 返回数据对象 data
	 */
	@ApiModelProperty(value = "返回数据对象")
	private T result;

	/**
	 * 时间戳
	 */
	@ApiModelProperty(value = "时间戳")
	private long timestamp = System.currentTimeMillis();

	public Result() {}

	public Result<T> success(String message) {
		this.message = message;
		this.code = CommonConstant.STATUS_20000;
		this.success = true;
		return this;
	}
	public Result<T> success(String message, T data) {
		this.message = message;
		this.code = CommonConstant.STATUS_20000;
		this.success = true;
		this.setResult(data);
		return this;
	}
	public Result<T> successObj(T data) {
		this.code = CommonConstant.STATUS_20000;
		this.setMessage("成功");
		this.success = true;
		this.setResult(data);
		return this;
	}

	public Result<T> error(String msg) {
		return error(CommonConstant.STATUS_10000, msg);
	}

	public Result<T> error(int code, String msg) {
		this.code=code;
		this.message=msg;
		this.success=false;
		return this;
	}

	public static Result<Object> ok() {
		Result<Object> r = new Result<Object>();
		r.setSuccess(true);
		r.setCode(CommonConstant.STATUS_20000);
		r.setMessage("成功");
		return r;
	}

	public static Result<Object> ok(String msg) {
		Result<Object> r = new Result<Object>();
		r.setSuccess(true);
		r.setCode(CommonConstant.STATUS_20000);
		r.setMessage(msg);
		return r;
	}

	public static Result<Object> ok(Object data) {
		Result<Object> r = new Result<Object>();
		r.setSuccess(true);
		r.setCode(CommonConstant.STATUS_20000);
		r.setResult(data);
		return r;
	}


}