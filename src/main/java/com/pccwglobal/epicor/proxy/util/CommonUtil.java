package com.pccwglobal.epicor.proxy.util;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import org.apache.commons.codec.binary.Base64;

public class CommonUtil {
  private CommonUtil() {
    // prevent calling
  }

  public static String getDateTag(Date dt) {
    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
    sdf.setTimeZone(TimeZone.getTimeZone("Asia/Hong_Kong"));
    return sdf.format(dt);
  }

  public static boolean isEmpty(String p_strValue) {
    return p_strValue == null || p_strValue.length() == 0;
  }

  public static boolean isNegative(Number number) {
    return (Double.doubleToLongBits(number.doubleValue()) & Long.MIN_VALUE) == Long.MIN_VALUE;
  }

  public static boolean isNumber(String xx) {
    try {
      Long.parseLong(xx);
    } catch (NumberFormatException e) {
      return false;
    }
    return true;
  }

  public static String concat(Object... objs) {
    StringBuilder sb = new StringBuilder();
    for (Object o : objs) {
      String s = null;
      if (null != o) {
        if (o.getClass() == int.class) {
          s = Integer.toString((int) o);
        } else if (o.getClass() == Integer.class) {
          s = Integer.toString((int) o);
        } else if (o.getClass() == Long.class) {
          s = Long.toString(((Long) o).longValue());
        } else if (o.getClass() == long.class) {
          s = Long.toString((long) o);
        } else if (o.getClass() == String.class) {
          s = (String) o;
        }
      }
      if (null != s) {
        sb.append(s);
      }
    }
    return sb.toString();
  }

  public static String concat(String... strings) {
    StringBuilder sb = new StringBuilder();
    for (String s : strings) {
      sb.append(s);
    }
    return sb.toString();
  }

  public static Long str2Long(String x) {
    if (x == null) return null;
    try {
      return Long.parseLong(x);
    } catch (Exception e) {
      return null;
    }
  }

  public static String stripAuthorizationToken(String authorization) {
    if (CommonUtil.isEmpty(authorization)) {
      return null;
    }
    String token = authorization.replaceFirst("(.*)(?i)Bearer ", "");
    return token;
  }

  public static String getClassNameShort(Object object) {
    String className = object.getClass().getName();
    String[] paths = className.split("\\.");
    return paths[paths.length - 1];
  }

  public static String defaultIfEmpty(String str, String defaultValue) {
    if (CommonUtil.isEmpty(str)) {
      return defaultValue;
    }

    return str;
  }

  public static String boolean2IntegerString(boolean bl) {
    if (bl) {
      return "1";
    }

    return "0";
  }

  public static String booleanString2IntegerString(String blStr) {
    if ("true".equalsIgnoreCase(blStr)) {
      return "1";
    }

    return "0";
  }

  public static boolean toBoolean(int i) {
    if (i > 0) {
      return true;
    }

    return false;
  }

  public static List<String> emptyStringArray() {
    String[] items = {};
    return Arrays.asList(items);
  }

  public static String convertStringArray2String(List<String> array) {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < array.size(); i++) {
      sb.append(array.get(i));
      if (i < array.size() - 1) {
        sb.append(",");
      }
    }
    return sb.toString();
  }

  public static boolean isEmptyList(List<?> list) {
    if (list == null || list.size() <= 0) return true;
    else return false;
  }

  public static String base64hex(byte[] message) {
    return Base64.encodeBase64String(message);
  }

  public static String base64decode(String base64String) {
    return new String(Base64.decodeBase64(base64String));
  }
}
