package com.kmtdz.blockChain.util;

import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;
import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Repository
public class ToolsUtil {

    /**
     * 字符串Base64位加密
     *
     * @param string
     * @return
     */
    public static Map<String, Object> base64Encode(String string) {
        Map<String, Object> data = new HashMap<String, Object>();
        // 生成6位随机数
        String salt = getSalt();
        // 重新封装
        String str = string + salt;
        // base64加密
        BASE64Encoder encoder = new BASE64Encoder();
        String result = null;
        try {
            result = encoder.encode(str.getBytes("UTF-8"));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        data.put("result", result);
        data.put("salt", salt);
        return data;
    }

    /**
     * 字符串Base64位解密
     *
     * @param str
     * @param salt
     * @return
     */
    public static String base64Decode(String str, String salt) {
        try {
            if (!StringUtils.isEmpty(str)) {
                BASE64Decoder decoder = new BASE64Decoder();
                byte[] b = decoder.decodeBuffer(str);
                String result = new String(b, "UTF-8").replaceAll(salt, "");
                return result;
            } else {
                return null;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return "";
    }

    /**
     * 加盐算法
     *
     * @return
     */
    public static String getSalt() {
        String[] validStr = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "a", "b", "c", "d", "e", "f", "g", "h"
                , "i", "j", "k", "l", "m", "n", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z"};
        int number = validStr.length;
        String salt = "";
        Random random = new Random();
        for (int i = 0; i < 6; i++) {
            String rand = String.valueOf(validStr[random.nextInt(number)]);
            salt += rand;
        }
        return salt;
    }
}
