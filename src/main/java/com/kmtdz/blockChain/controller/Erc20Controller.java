package com.kmtdz.blockChain.controller;

import com.kmtdz.blockChain.service.Erc20Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.BigInteger;

@RestController
@RequestMapping("/erc")
public class Erc20Controller {

    @Autowired
    private Erc20Service erc20Service;

    @PostMapping("/balance")
    @ResponseBody
    public BigInteger getBalanceOf(String address) {
        return erc20Service.getBalanceOf(address);
    }

    @PostMapping("/balanceBitCoin")
    @ResponseBody
    public BigInteger getBalanceOfBitCoin(String address) {
        return erc20Service.getBalanceOfBitCoin(address);
    }

    @PostMapping("/transferAccount")
    @ResponseBody
    public String transferAccount(String fromAddress, String toAddress, BigInteger amount, String password) {
        return erc20Service.transferAccount(fromAddress, toAddress, amount, password);
    }

    @PostMapping("/createWallet")
    @ResponseBody
    public String createWallet(String password) {
        return erc20Service.createETHWallet(password);
    }

    @PostMapping("/transferETHWallet")
    @ResponseBody
    public String transferETHWallet(String fromAddress, BigDecimal amount, String toAddress, String privateKey) {
        return erc20Service.transferETHWallet(amount, toAddress, privateKey);
    }

    @PostMapping("/transferTokenWallet")
    @ResponseBody
    public String transferTokenWallet(String fromAddress, BigInteger amount, String toAddress, String privateKey) {
        return erc20Service.transferTokenWallet(amount, toAddress, privateKey);
    }

    @PostMapping("/approveBalance")
    @ResponseBody
    public String approveBalance(String toAddress, BigInteger amount, String privateKey) {
        return erc20Service.approveBalance(toAddress, amount, privateKey);
    }

    @PostMapping("/allowanceBalance")
    @ResponseBody
    public String allowanceBalance(String originalAddress, String ownerAddress, String privateKey) {
        return erc20Service.allowanceBalance(originalAddress, ownerAddress, privateKey);
    }

    @PostMapping("/transferFromAllowance")
    @ResponseBody
    public String transferFromAllowance(BigInteger amount, String fromAddress, String toAddress, String privateKey) {
        return erc20Service.transferFromAllowance(amount, fromAddress, toAddress, privateKey);
    }

}
