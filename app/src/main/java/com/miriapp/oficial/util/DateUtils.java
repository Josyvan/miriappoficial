package com.miriapp.oficial.util;

import java.util.Date;

public class DateUtils {

    public static String tempoRelativo(Date data) {
        if (data == null) return "";

        long agora    = System.currentTimeMillis();
        long diff     = agora - data.getTime();

        long segundos = diff / 1000;
        long minutos  = segundos / 60;
        long horas    = minutos  / 60;
        long dias     = horas    / 24;
        long semanas  = dias     / 7;
        long meses    = dias     / 30;
        long anos     = dias     / 365;

        // ── Segundos ──────────────────────────────────
        if (segundos < 5)   return "Agora mesmo";
        if (segundos < 15)  return "Há poucos segundos";
        if (segundos < 30)  return "Há menos de 30 segundos";
        if (segundos < 60)  return "Há menos de 1 minuto";

        // ── Minutos ───────────────────────────────────
        if (minutos == 1)   return "Há 1 minuto";
        if (minutos < 5)    return "Há " + minutos + " minutos";
        if (minutos < 10)   return "Há " + minutos + " minutos";
        if (minutos < 20)   return "Há " + minutos + " minutos";
        if (minutos < 30)   return "Há " + minutos + " minutos";
        if (minutos < 45)   return "Há " + minutos + " minutos";
        if (minutos < 60)   return "Há menos de 1 hora";

        // ── Horas ─────────────────────────────────────
        if (horas == 1)     return "Há 1 hora";
        if (horas == 2)     return "Há 2 horas";
        if (horas == 3)     return "Há 3 horas";
        if (horas < 6)      return "Há " + horas + " horas";
        if (horas < 12)     return "Há " + horas + " horas";
        if (horas < 24)     return "Há " + horas + " horas";

        // ── Dias ──────────────────────────────────────
        if (dias == 1)      return "Ontem";
        if (dias == 2)      return "Há 2 dias";
        if (dias == 3)      return "Há 3 dias";
        if (dias < 7)       return "Há " + dias + " dias";

        // ── Semanas ───────────────────────────────────
        if (semanas == 1)   return "Há 1 semana";
        if (semanas == 2)   return "Há 2 semanas";
        if (semanas == 3)   return "Há 3 semanas";
        // 🐛 CORREÇÃO: dias 28-29 caem em semanas==4, e "semanas < 4" era
        // falso pra esse caso — o código pulava o bucket de semanas sem
        // retornar nada e caía no fallback de meses (meses=0, que também
        // satisfazia "meses < 12"), mostrando "Há quase 1 ano" pra um
        // anúncio de só 4 semanas. Agora cobrimos tudo que ainda não
        // completou 30 dias aqui mesmo, sem lacuna.
        if (dias < 30)       return "Há " + semanas + " semanas";

        // ── Meses ─────────────────────────────────────
        if (meses == 1)     return "Há 1 mês";
        if (meses == 2)     return "Há 2 meses";
        if (meses == 3)     return "Há 3 meses";
        if (meses == 4)     return "Há 4 meses";
        if (meses == 5)     return "Há 5 meses";
        if (meses == 6)     return "Há 6 meses";
        if (meses == 7)     return "Há 7 meses";
        if (meses == 8)     return "Há 8 meses";
        if (meses == 9)     return "Há 9 meses";
        if (meses == 10)    return "Há 10 meses";
        if (meses == 11)    return "Há 11 meses";
        // 🐛 CORREÇÃO: como meses=0 agora nunca chega até aqui (já
        // retornou no bloco de semanas acima), esse "meses < 12" só
        // sobraria pra valores 1-11 — mas esses já são tratados nas
        // linhas acima, então na prática esse branch nunca deveria
        // disparar "quase 1 ano" incorretamente de novo.
        if (meses < 12)     return "Há " + meses + " meses";

        // ── Anos ──────────────────────────────────────
        if (anos == 1)      return "Há 1 ano";
        if (anos == 2)      return "Há 2 anos";
        if (anos == 3)      return "Há 3 anos";
        if (anos == 4)      return "Há 4 anos";
        if (anos == 5)      return "Há 5 anos";
        if (anos < 10)      return "Há " + anos + " anos";
        if (anos < 20)      return "Há mais de 10 anos";
        if (anos < 50)      return "Há mais de 20 anos";

        return "Há muito tempo atrás";
    }
}