package com.lml.ui;

import com.lml.domain.User;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class Login {
    //登陆注册页面
    Scanner sc = new Scanner(System.in);
    Random r = new Random();

    public void start() {
        ArrayList<User> users = new ArrayList<>();


        //ctrl+arl+t,快捷键选择包裹体
        while (true) {
            System.out.println("游戏启动");
            System.out.println("╔════════════════════════════════╗");
            System.out.println("    🎮 欢迎来到文字格斗游戏 🎮   ");
            System.out.println("╚════════════════════════════════╝");
            System.out.println("请选择操作：1登录 2注册 3退出");

            //读入一行并去掉首尾空格，再转成整数
            int choose;
            try {
                choose = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                //输入的不是数字，parseInt 会抛异常，这里捕获后不崩溃，提示并重新选择
                System.out.println("选择有误");
                continue;
            }
            switch (choose) {
                case 1 -> login(users);
                case 2 -> register(users);
                case 3 -> {
                    System.out.println("退出游戏");
                    System.exit(0);
                }
                default -> System.out.println("选择有误");
            }
        }
    }

    //登录操作
    //键盘输入用户信息和密码，到容器中判断。超过三次错误则锁定用户
    public void login(ArrayList<User> users) {
        //用户名判断

        System.out.println("请输入用户名：");
        String username = sc.nextLine();
        //用户名不存在，返回主页面
        if (!contains(users, username)) {
            System.out.println("用户名不存在！请先注册再使用");
            return;
        }
        int index = index(users, username);
        //用户存在，取出用户信息，判断状态
        if (!users.get(index).isStatus()) {
            System.out.println("用户已被锁定，请联系客服");
            return;
        }


        //没被禁用，输密码和验证码
        int passcount = 0;
        while (true) {
            System.out.println("请输入密码：");
            String password = sc.nextLine();
            String code = getcode();
            System.out.printf("请输入验证码，验证码为%s%n", code);
            String usercode=sc.nextLine();

            if (!users.get(index).getPassword().equals(password)) {
                passcount++;
                if (passcount < 3) {
                    System.out.println("密码错误!请重新输入，还剩" + (3 - passcount) + "次机会");
                    continue;
                } else {
                    users.get(index).setStatus(false);
                    System.out.println("密码错误次数过多，用户已锁定，请联系客服");
                    return;
                }
            }
            //验证码判断
            if (!code.equals(usercode)) {
                System.out.println("验证码输入有误！请重新输入");
                continue;
            }
            System.out.println("密码验证码正确，登录成功");
            Fightgame fg= new Fightgame();
            fg.gameStart(username);
            break;
        }


    }

    //注册操作
    /*用户输入注册信息，保存在容器中*/
    public void register(ArrayList<User> users) {
        User u = new User();
        //用户输入信息，判断信息是否符合要求，用户名和密码，符合要求存入user对象
        //存入集合
        while (true) {
            System.out.println("请输入username：");
            String username = sc.nextLine();
            //用户名判断，唯一，长度3-16，字母数字组成
            if (!checkLen(username, 3, 16)) {
                System.out.println("用户名输入有误，必须在3-16位之间，且由数字字母组成");
                continue;
            }
            if (!checkUsername(username)) {
                System.out.println("用户名输入有误，只能由数字字母组成,不能是纯数字");
                continue;
            }
            if (contains(users, username)) {
                System.out.println("用户名已存在，请重新输入");
                continue;
            }
            //符合要求放入user对象
            u.setUsername(username);
            break;
        }

        //密码判断，长度3-8，只能是字母加数字

        while (true) {
            System.out.println("请输入密码：");
            String password = sc.nextLine();
            if (!checkLen(password, 3, 8)) {
                System.out.println("密码长度错误，长度3-8，请重新输入");
                continue;
            }
            if (!checkPassword(password)) {
                System.out.println("密码格式错误，密码由数字和字母组成，请重新输入");
                continue;
            }
            System.out.println("再次输入密码：");
            String password2 = sc.nextLine();
            if (!password.equals(password2)) {
                System.out.println("二次验证错误！请重试");
                continue;
            }
            u.setPassword(password);
            break;
        }
        //用户注册成功，把用户信息放入集合
        users.add(u);
        System.out.println("注册成功，用户ID：" + u.getId());
    }

    //取用户位置
    public int index(ArrayList<User> users, String username) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUsername().equals(username)) {
                return i;
            }
        }
        return -1;
    }

    //判断长度
    public boolean checkLen(String str, int minlen, int maxlen) {
        return (str.length() >= minlen && str.length() <= maxlen);
    }

    //字符统计
    public int[] count(String userInfo) {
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
    public boolean checkUsername(String username) {
        int[] count = count(username);
        return count[1] > 0 && count[2] == 0;

    }

    //判断用户名是否存在
    public boolean contains(ArrayList<User> list, String str) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getUsername().equals(str)) {
                return true;
            }
        }
        return false;
    }

    //判断密码是否符合
    public boolean checkPassword(String password) {
        int[] c = count(password);
        return c[0] > 0 && c[1] > 0 && c[2] == 0;
    }

    //验证码生成
    public String getcode() {
        ArrayList<Character> list = new ArrayList<>();
        for (int i = 0; i < 26; i++) {
            list.add((char) (i + 'a'));
            list.add((char) (i + 'A'));
        }
        StringBuilder code = new StringBuilder();


       /* //循环 5 次，拼出 5 位验证码（1 个数字 + 4 个字母）
        int num_index = r.nextInt(5);
        for(int i=0;i<5;i++){
            if(i==num_index) {
                //当前位置是数字位：随机取 0 ~ 9 的数字拼入
                code.append(r.nextInt(10));
            }
            else{
                //当前位置是字母位：随机取 0 ~ 51 的下标，取出对应字母拼入
                code.append(list.get(r.nextInt(list.size())));
            }
        }*/
        //方法2：用inset插入
        for (int i = 0; i < 4; i++) {
            code.append(list.get(r.nextInt(list.size())));
        }
        code.insert(r.nextInt(5), r.nextInt(10));

        return code.toString();
    }
}
