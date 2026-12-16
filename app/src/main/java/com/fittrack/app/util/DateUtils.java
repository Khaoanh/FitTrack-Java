package com.fittrack.app.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class DateUtils {

    private static final String PATTERN = "yyyy-MM-dd";

    private DateUtils() {
        // utility class
    }

    public static String today() {
        return format(new Date());
    }

    public static String format(Date date) {
        return new SimpleDateFormat(PATTERN, Locale.getDefault()).format(date);
    }

    /** Trả về ngày (yyyy-MM-dd) sau khi cộng thêm offsetDays so với ngày hiện tại. */
    public static String offsetFromToday(int offsetDays) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, offsetDays);
        return format(cal.getTime());
    }

    /** Trả về ngày (yyyy-MM-dd) sau khi cộng thêm offsetDays so với ngày isoDate truyền vào. */
    public static String offsetDate(String isoDate, int offsetDays) {
        try {
            SimpleDateFormat parser = new SimpleDateFormat(PATTERN, Locale.getDefault());
            Calendar cal = Calendar.getInstance();
            cal.setTime(parser.parse(isoDate));
            cal.add(Calendar.DAY_OF_YEAR, offsetDays);
            return format(cal.getTime());
        } catch (Exception e) {
            return isoDate;
        }
    }

    /** 定 dạng "yyyy-MM-dd" -> "dd/MM/yyyy" để hiển thị cho người dùng. */
    public static String toDisplayFormat(String isoDate) {
        try {
            SimpleDateFormat parser = new SimpleDateFormat(PATTERN, Locale.getDefault());
            SimpleDateFormat display = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            return display.format(parser.parse(isoDate));
        } catch (Exception e) {
            return isoDate;
        }
    }
}
