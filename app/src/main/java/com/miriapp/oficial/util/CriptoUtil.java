package com.miriapp.oficial.util;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class CriptoUtil {
    public static String criptarUtilMD5(String msg) throws NoSuchAlgorithmException {
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        md5.reset();
        md5.update(msg.getBytes());
        byte[] digest = md5.digest();
        BigInteger bigInteger = new BigInteger(1,digest);
        String text = bigInteger.toString();

        while(text.length() < 32){
            text +="0";
        }
        return  text;
    }

}
