package com.miriapp.oficial.util;

public class UtilSubstituirCaractere {

    public static  String Subst(String s){
        if(!s.isEmpty()){
            char[]  str = s.toCharArray();
            str[0] ='*';
            str[1] ='*';
            str[2] ='*';
            str[3] ='*';
            str[4] ='*';
            str[5] ='*';
            str[6] ='*';
            str[7] ='*';
            str[8] ='*';
            str[9] ='*';
            s = new String(str);
        }
        return s;
    }
}
