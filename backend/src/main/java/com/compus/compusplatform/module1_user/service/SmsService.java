package com.compus.compusplatform.module1_user.service;

import org.springframework.stereotype.Service;

import java.nio.charset.CoderResult;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SmsService {
    //内部类：只用一次
    private static class CodeRecord {
        String code;
        long time;

        CodeRecord(String code, long time) {
            this.code = code;
            this.time = time;
        }
    }

    private final Map<String, CodeRecord> codeMap = new ConcurrentHashMap<>();

    public String sendCode(String phone) {
        String code = String.format("%06d", new Random().nextInt(999999));
        codeMap.put(phone, new CodeRecord(code, System.currentTimeMillis()));

        System.out.println("验证码已发送至: " + phone);
        System.out.println("验证码: " + code + "（5分钟内有效）");
        return code;
    }

    public boolean verifyCode(String phone, String code) {
        CodeRecord record = codeMap.get(phone);
        if (record == null) return false;
        if (System.currentTimeMillis() - record.time > 5 * 60 * 1000) {
            codeMap.remove(phone);
            return false;
        }
        if (record.code.equals(code)) {
            codeMap.remove(phone);
            return true;
        }
        return false;
    }


}
