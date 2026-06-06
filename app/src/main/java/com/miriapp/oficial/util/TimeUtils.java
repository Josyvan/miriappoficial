package com.miriapp.oficial.util;


import com.instacart.library.truetime.TrueTimeRx;

import java.util.Calendar;
import java.util.Date;

public class TimeUtils {

    public static Date agora() {

        if (TrueTimeRx.isInitialized()) {
            return TrueTimeRx.now();
        }

        return new Date();
    }

    public static Date adicionarDias(int dias){
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(agora());
        calendar.add(Calendar.DATE, dias);
        return calendar.getTime();
    }
}
