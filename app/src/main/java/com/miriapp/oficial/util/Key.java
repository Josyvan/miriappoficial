package com.miriapp.oficial.util;

public final class Key {

    private Key(){}

    public static class Constante {

        public static String CONTROL_APP_TABLE ="ControleAppUser";
        public static String CONTROL_PERMITIR ="permitir";
        public static String CONTROL_MSG ="msg";
        public static String CONTROL_VERSAO ="versao";
        public static String CONTROL_ERRO ="Aconteceu um erro";

        // ── Login com Google ──────────────────────────────
        // Web Client ID gerado no Google Cloud Console (tipo "Aplicativo da Web").
        // NÃO é o Client ID tipo Android — é o que o Back4App/Parse precisa
        // pra validar o idToken. Formato: 123456789-abc...apps.googleusercontent.com
        public static String GOOGLE_WEB_CLIENT_ID = "1038689461713-2399g8uk4krupp0ppipfjesvnmiu8c4h.apps.googleusercontent.com";
    }

    private static char[] A1 = {
            'F','Y','L','e','6','w','B','K','V'
    };

    private static char[] A2 = {
            'f','N','d','V','f','9','i','C','i'
    };

    private static char[] A3 = {
            'u','d','M','f','K','e','x','1','6'
    };

    private static char[] A4 = {
            'M','u','z','w','u','q','c','I','B','g','m','z','H'
    };

    public static String a() {

        return e(A1) + e(A2) + e(A3) + e(A4);
    }

    private static char[] B1 = {
            'H','I','N','Y','k','e','Y','s','x'
    };

    private static char[] B2 = {
            '6','P','K','R','M','U','M','b'
    };

    private static char[] B3 = {
            'x','E','r','v','U','f','c','S'
    };

    private static char[] B4 = {
            'f','t','1','s','i','V','Y','R','K','9','d','o','g','7','F'
    };

    public static String b() {

        return e(B1) + e(B2) + e(B3) + e(B4);
    }

    public static String c() {

        return "https://parseapi.back4app.com/";
    }

    private static String e(char[] c){

        return new String(c);
    }
}