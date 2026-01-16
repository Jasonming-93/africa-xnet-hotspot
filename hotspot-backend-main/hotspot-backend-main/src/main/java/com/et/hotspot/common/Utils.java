package com.et.hotspot.common;

import com.mysql.cj.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Utils {

    private static final Logger log = LoggerFactory.getLogger(Utils.class);

    public static int convertBoolStringToInt(String boolString) {
        return "true".equalsIgnoreCase(boolString) ? 1 : 0;
    }

    public static Date convertDateString(String dateString, String format) throws HotspotException {
        SimpleDateFormat formatter = new SimpleDateFormat(format);
        Date date = null;
        try {
            date = formatter.parse(dateString);
        } catch (ParseException e) {
            throw new HotspotException(ErrorCode.DATE_FORMAT_FAILED, e);
        }
        return date;
    }

    public static String subString(String content, Integer maxSize) {
        if (!StringUtils.isNullOrEmpty(content) && content.length() > maxSize) {
            content = content.substring(0, maxSize);
        }
        return content;
    }

}
