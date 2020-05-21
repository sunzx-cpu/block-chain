package com.kmtdz.blockChain.entity;

import lombok.Data;

import java.io.Serializable;

@Data
public class ResponseMessage implements Serializable {
    private final static boolean STATUS_OK = true;
    private final static boolean STATUS_ERROR = false;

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
    public static ResponseMessage newOkInstance(Object data, String msg) {
        return new ResponseMessage(STATUS_OK, data, null, msg);
    }

    /**
     * 成功的结果
     *
     * @param data 返回结果
     */
    public ResponseMessage newOkInstance(Object data) {
        return new ResponseMessage(STATUS_OK, data, null, null);
    }

    /**
     * 成功的结果
     *
     * @param msg 返回信息
     */
    public static ResponseMessage newOkInstance(String msg) {
        return new ResponseMessage(STATUS_OK, null, null, msg);
    }

    /**
     * 失败的结果
     *
     * @param msg 返回信息
     */
    public static ResponseMessage newErrorInstance(String msg) {
        return new ResponseMessage(STATUS_ERROR, null, null, msg);
    }

    /**
     * 失败的结果
     *
     * @param e   异常对象
     * @param msg 返回信息
     */
    public static ResponseMessage newErrorInstance(String msg, Exception e) {
        return new ResponseMessage(STATUS_ERROR, null, e, msg);
    }
}
