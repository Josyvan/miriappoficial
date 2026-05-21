package com.miriapp.oficial.util;


import com.instacart.library.truetime.TrueTimeRx;

import java.util.Date;

public class TimeUtils {

    public static Date agora() {

        if (TrueTimeRx.isInitialized()) {
            return TrueTimeRx.now();
        }

        return new Date();
    }
}
