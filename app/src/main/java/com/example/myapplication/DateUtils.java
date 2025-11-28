package com.example.myapplication;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DateUtils {
    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    public static String formatDate(Date d) {
        if (d == null) return "-";
        return SDF.format(d);
    }
}
