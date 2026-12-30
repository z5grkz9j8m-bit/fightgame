package com.lml.service;

import com.lml.domain.*;
import com.lml.util.GameConfig;
import java.util.Random;

import java.util.ArrayList;

/** 账号校验和验证码生成，不依赖窗口或控制台。 */
public final class LoginService {
    private LoginService() {}

    // 每次进入登录流程单独计数，达到上限后锁定当前用户。
    public static boolean verifyPassword(User user, String password, int attempt) {
        if (!user.isStatus()) return false;
        if (user.getPassword().equals(password)) return true;
        if (attempt >= GameConfig.PASSWORD_ATTEMPTS) user.setStatus(false);
        return false;
    }

    //取用户位置
    public static int index(ArrayList<User> users, String username) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUsername().equals(username)) {
                return i;
            }
        }
        return -1;
    }

    //判断长度
    public static boolean checkLen(String str, int minlen, int maxlen) {
        return (str.length() >= minlen && str.length() <= maxlen);
    }

    //字符统计
    public static int[] count(String userInfo) {
        int numcount = 0;
        int charcount = 0;
        int othercount = 0;
        for (int i = 0; i < userInfo.length(); i++) {
            char c = userInfo.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                charcount++;
            } else if (c >= '0' && c <= '9') {
                numcount++;
            } else {
                othercount++;
            }
        }
        return new int[]{numcount, charcount, othercount};
        //0：数字个数；1：字母个数；2：其他字符
    }

    //判断用户名符合
    public static boolean checkUsername(String username) {
        int[] count = count(username);
        return count[1] > 0 && count[2] == 0;

    }

    //判断用户名是否存在
    public static boolean contains(ArrayList<User> list, String str) {
        return index(list, str) >= 0;
    }

    //判断密码是否符合
    public static boolean checkPassword(String password) {
        int[] c = count(password);
        return c[0] > 0 && c[1] > 0 && c[2] == 0;
    }

    //验证码生成
    public static String getcode(Random r) {
        // 排除容易混淆的字符，例如 I、l、1 和 O、0。
        String letters = "ABCDEFGHJKMNPQRTUVWXY";
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            code.append(letters.charAt(r.nextInt(letters.length())));
        }
        code.insert(r.nextInt(5), r.nextInt(2, 10));
        return code.toString();
    }
}
