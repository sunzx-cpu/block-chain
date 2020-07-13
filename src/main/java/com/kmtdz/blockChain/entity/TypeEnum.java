package com.kmtdz.blockChain.entity;

/**
 * 枚举类
 *
 * @Author sunzx
 * @Date 2020/5/26 10:04
 * @Version 1.0
 */
public enum TypeEnum {
    TRANSFERETH(1),            //以特币交易
    TRANSFERBALANCE(2),        //余额交易
    APPROVEBALANCE(3),         //授信额度
    TRANSFERAPPROVE(4),        //授信交易
    DISTRIBUTIONTRANSFER(5),   //分销交易
    WORKSHOPTRANSFER(6),       //修理厂交易
    CREATEACCWALLET(7),        //创建用户钱包
    CREATESYSWALLET(8),        //创建系统钱包
    WXTRANSFER(9),             //微信交易
    WITHDRAWREANSFER(10);           //提现交易

    private int code;

    TypeEnum(int _code) {
        this.code = _code;
    }

    public int getCode() {
        return code;
    }

    public static TypeEnum getByValue(Integer value) {
        for (TypeEnum transactType : values()) {
            if (transactType.getCode() == value) {
                return transactType;
            }
        }
        return null;
    }
}
