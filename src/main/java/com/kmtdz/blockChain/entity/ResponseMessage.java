package com.kmtdz.blockChain.entity;
import lombok.Data;

import java.io.Serializable;

@Data
public class ResponseMessage implements Serializable {

    public static final boolean STATUS_OK = true;
    public static final boolean STATUS_ERROR = false;
    private static final long serialVersionUID = 2044031759702532090L;

    private boolean status;     // 状态
    private Object data;        // 返回值
    private Exception e;        // 异常类捕获
    private String msg;         // 自定义信息
    private String payer;       // 付款人id
    private String payee;       // 收款人id
    private String orderNumber; // 订单号

    public ResponseMessage() {
        super();
    }

    public ResponseMessage(boolean status, Object data, Exception e, String msg, String payer, String payee, String orderNumber) {
        super();
        this.status = status;
        this.data = data;
        this.e = e;
        this.msg = msg;
        this.payer = payer;
        this.payee = payee;
        this.orderNumber = orderNumber;
    }

    /**
     * 成功的结果
     *
     * @param msg 返回信息
     */
    public static ResponseMessage newOkInstance(String msg) {
        return new ResponseMessage(STATUS_OK, null, null, msg, "", "", "");
    }

    /**
     * 成功的结果
     *
     * @param data 返回结果
     * @param msg  返回信息
     */
    public static ResponseMessage newOkInstance(Object data, String msg) {
        return new ResponseMessage(STATUS_OK, data, null, msg, "", "", "");
    }

    /**
     * 成功的结果
     *
     * @param msg   返回信息
     * @param payer 付款人id
     * @return
     */
    public static ResponseMessage newOkInstance(String msg, String payer, String payee, String orderNumber) {
        return new ResponseMessage(STATUS_OK, null, null, msg, payer, payee, orderNumber);
    }

    /**
     * 失败的结果
     *
     * @param msg 返回信息
     */
    public static ResponseMessage newErrorInstance(String msg) {
        return new ResponseMessage(STATUS_ERROR, null, null, msg, "", "", "");
    }

    /**
     * 失败的结果
     *
     * @param e   异常对象
     * @param msg 返回信息
     */
    public static ResponseMessage newErrorInstance(String msg, Exception e) {
        return new ResponseMessage(STATUS_ERROR, null, e, msg, "", "", "");
    }

    /**
     * 失败的结果
     *
     * @param msg   返回信息
     * @param payer 付款人id
     * @param payee 收款人id
     * @return
     */
    public static ResponseMessage newErrorInstance(String msg, Exception e, String payer, String payee, String orderNumber) {
        return new ResponseMessage(STATUS_ERROR, null, e, msg, payer, payee, orderNumber);
    }

    /**
     * 失败的结果
     *
     * @param msg   返回信息
     * @param payer 付款人id
     * @param payee 收款人id
     * @return
     */
    public static ResponseMessage newErrorInstance(String msg, String payer, String payee, String orderNumber) {
        return new ResponseMessage(STATUS_ERROR, null, null, msg, payer, payee, orderNumber);
    }
}
