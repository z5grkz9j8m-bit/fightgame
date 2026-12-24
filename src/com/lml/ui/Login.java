package com.lml.ui;

import com.lml.domain.User;

import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.Scanner;

public class Login {
    //登陆注册页面
    public void start() {
        ArrayList<User> users= new ArrayList<User>();


        //ctrl+arl+t,快捷键选择包裹体
        while (true) {
            System.out.println("游戏启动");
            System.out.println("╔════════════════════════════════╗");
            System.out.println("    🎮 欢迎来到文字格斗游戏 🎮   ");
            System.out.println("╚════════════════════════════════╝");
            System.out.println("请选择操作：1登录 2注册 3退出");

            Scanner sc = new Scanner(System.in);
            int choose = sc.nextInt();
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
    //键盘输入用户信息和密码，到容器中判断。

    public void login(ArrayList<User> users) {

    }

    //注册操作
    /*用户输入注册信息，保存在容器中*/
    public void register(ArrayList<User> users) {
        User u= new User();
        //用户输入信息，判断信息是否符合要求，用户名和密码，符合要求存入user对象
        //存入集合
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("请输入username：");
            String username = sc.nextLine();
            //用户名判断，唯一，长度3-16，字母数字组成
            checkLen(username,3,16);
            if (!checkLen(username,3,16) ) {
                System.out.println("用户名输入有误，必须在3-16位之间，且由数字字母组成");
                continue;
            }
            if (!checkUsername(username)) {
                System.out.println("用户名输入有误，只能由数字字母组成,不能是纯数字");
                continue;
            }
            if (contains(users,username)) {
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
            if (!checkLen(password,3,8)) {
                System.out.println("密码长度错误，长度位3-8，请重新输入");
                continue;
            }


        }
        System.out.println("再次输入密码：");
        String password2 = sc.nextLine();



    }
    //判断长度
    public boolean checkLen(String str,int minlen,int maxlen) {
        return  (str.length()>=minlen && str.length()<=maxlen);
    }
    //字符统计
    public int[] count(String userInfo) {
        int numcount = 0;
        int charcount = 0;
        int othercount = 0;
        for (int i = 0; i < userInfo.length(); i++) {
            char c =  userInfo.charAt(i);
            if (Character.isLetter(c)) {
                charcount ++;
            } else if (Character.isDigit(c) ) {
                numcount ++;
            }
            else  {
                othercount ++;
            }
        }
        return new int[]{numcount,charcount,othercount};
        //0：数字个数；1：字母个数；2：其他字符
    }
    //判断用户名符合
    public boolean checkUsername(String username) {
        int[] count = count(username);
        if ( count[2]!=0 ) {
            return false;
        }
            return count[1] != 0;

    }
    //判断用户名是否存在
    public boolean contains(ArrayList<User> list,String str) {
        for (int i = 0; i < list.size(); i++) {
            if ( list.get(i).getUsername().equals(str)) {
               return true;
            }
        }
        return false;
    }

      //判断密码是否符合
    public boolean checkPassword(String password) {
        int[] c = count(password);
        if (c[2]!=0) {
            return false;
        } else if (c[1]==0) {
            return false;
        }
        return c[0] != 0;
    }

}
