package com.kmtdz.blockChain.entity;

import lombok.Data;

import java.io.Serializable;

@Data
public class ResponseMessage implements Serializable {
    public static final boolean STATUS_OK = true;
    public static final boolean STATUS_ERROR = true;

    private boolean status;     // 状态
    private Object data;   // 返回值
    private Exception e;   // 异常类捕获
    private String msg;    // 自定义信息

    public ResponseMessage() {
        super();
    }

    public ResponseMessage(boolean status, Object data, Exception e, String msg) {
        super();
        this.status = status;
        this.data = data;
        this.e = e;
        this.msg = msg;
    }

    /**
     * 成功的结果
     *
     * @param data 返回结果
     * @param msg  返回信息
     */
    public static ResponseMessage newOkInstance(boolean status, Object data, String msg) {
        return new ResponseMessage(status, data, null, msg);
    }

    /**
     * 成功的结果
     *
     * @param data 返回结果
     */
    public ResponseMessage newOkInstance(boolean status, Object data) {
        return new ResponseMessage(status, data, null, null);
    }

    /**
     * 成功的结果
     *
     * @param msg 返回信息
     */
    public static ResponseMessage newOkInstance(boolean status, String msg) {
        return new ResponseMessage(status, null, null, msg);
    }

    /**
     * 失败的结果
     *
     * @param msg 返回信息
     */
    public static ResponseMessage newErrorInstance(boolean status, String msg) {
        return new ResponseMessage(status, null, null, msg);
    }

    /**
     * 失败的结果
     *
     * @param e   异常对象
     * @param msg 返回信息
     */
    public static ResponseMessage newErrorInstance(boolean status, String msg, Exception e) {
        return new ResponseMessage(status, null, e, msg);
    }
}
