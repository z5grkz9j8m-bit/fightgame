package com.lml.ui;

import java.io.PrintStream;
import com.lml.util.GameConfig;
import com.lml.service.LoginService;

import com.lml.domain.User;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class Login {
    private Fightgame activeGame;

    // 在游戏线程复制数值，窗口刷新时不直接读取正在变化的角色。
    BattleHud.State battleState() {
        return activeGame == null || activeGame.opponent == null ? null : new BattleHud.State(activeGame);
    }

    public java.util.List<String> inventory() {
        if (activeGame == null || activeGame.currentPlayer == null) return java.util.List.of();
        return activeGame.currentPlayer.packageList.stream()
                .map(item -> item.getName() + "（生命+" + item.getNum() + "）").toList();
    }

    //登陆注册页面
    Scanner sc;
    Random r = new Random();
    private final PrintStream out;

    public Login() {
        this(new Scanner(System.in), System.out);
    }

    // 由启动入口传入输入输出流，登录成功后继续传给 Fightgame，保持同一条交互通道。
    public Login(Scanner sc, PrintStream out) {
        this.sc = sc;
        this.out = out;
    }

    public void start() {
        ArrayList<User> users = new ArrayList<>();

        while (true) {
            out.println("游戏启动");
            out.println("╔════════════════════════════════╗");
            out.println("    🎮 欢迎来到文字格斗游戏 🎮   ");
            out.println("╚════════════════════════════════╝");
            out.println("请选择操作：登录 注册 退出");

            //读入一行并去掉首尾空格，再转成整数
            int choose;
            try {
                choose = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                //输入的不是数字，parseInt 会抛异常，这里捕获后不崩溃，提示并重新选择
                out.println("选择有误");
                continue;
            }
            switch (choose) {
                case 1 -> login(users);
                case 2 -> register(users);
                case 3 -> {
                    out.println("退出游戏");
                    System.exit(0);
                }
                default -> out.println("选择有误");
            }
        }
    }

    //登录操作
    //键盘输入用户信息和密码，到容器中判断。超过三次错误则锁定用户
    public void login(ArrayList<User> users) {
        //用户名判断

        out.println("请输入用户名：");
        String username = sc.nextLine();
        //用户名不存在，返回主页面
        if (!contains(users, username)) {
            out.println("用户名不存在！请先注册再使用");
            return;
        }
        int index = index(users, username);
        //用户存在，取出用户信息，判断状态
        if (!users.get(index).isStatus()) {
            out.println("用户已被锁定，请联系客服");
            return;
        }

        //没被禁用，输密码和验证码
        int passcount = 0;
        while (true) {
            out.println("请输入密码：");
            String password = sc.nextLine();
            if (!LoginService.verifyPassword(users.get(index), password, passcount + 1)) {
                passcount++;
                if (passcount < GameConfig.PASSWORD_ATTEMPTS) {
                    out.println("密码错误!请重新输入，还剩" + (GameConfig.PASSWORD_ATTEMPTS - passcount) + "次机会");
                    continue;
                } else {
                    out.println("密码错误次数过多，用户已锁定，请联系客服");
                    return;
                }
            }
            String code = getcode();
            while (true) {
                out.printf("请输入验证码（不区分大小写）：%s%n", code);
                if (code.equalsIgnoreCase(sc.nextLine().strip())) break;
                out.println("验证码输入有误，请重新输入。");
            }
            out.println("密码验证码正确，登录成功");
            activeGame = new Fightgame(sc, out);
            try {
                activeGame.gameStart(username);
            } finally {
                activeGame = null;
            }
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
            out.println("请输入username：");
            String username = sc.nextLine();
            //用户名判断，唯一，长度3-16，字母数字组成
            if (!checkLen(username, 3, 16)) {
                out.println("用户名输入有误，必须在3-16位之间，且由数字字母组成");
                continue;
            }
            if (!checkUsername(username)) {
                out.println("用户名输入有误，只能由数字字母组成,不能是纯数字");
                continue;
            }
            if (contains(users, username)) {
                out.println("用户名已存在，请重新输入");
                continue;
            }
            //符合要求放入user对象
            u.setUsername(username);
            break;
        }

        //密码判断，长度3-8，只能是字母加数字

        while (true) {
            out.println("请输入密码：");
            String password = sc.nextLine();
            if (!checkLen(password, 3, 8)) {
                out.println("密码长度错误，长度3-8，请重新输入");
                continue;
            }
            if (!checkPassword(password)) {
                out.println("密码格式错误，密码由数字和字母组成，请重新输入");
                continue;
            }
            out.println("再次输入密码：");
            String password2 = sc.nextLine();
            if (!password.equals(password2)) {
                out.println("二次验证错误！请重试");
                continue;
            }
            u.setPassword(password);
            break;
        }
        //用户注册成功，把用户信息放入集合
        users.add(u);
        out.println("注册成功，用户ID：" + u.getId());
    }

    // 保留原有公共方法，校验逻辑统一由 LoginService 处理。
    public int index(ArrayList<User> users, String username) {
        return LoginService.index(users, username);
    }

    public boolean checkLen(String str, int minlen, int maxlen) {
        return LoginService.checkLen(str, minlen, maxlen);
    }

    public int[] count(String userInfo) {
        return LoginService.count(userInfo);
    }

    public boolean checkUsername(String username) {
        return LoginService.checkUsername(username);
    }

    public boolean contains(ArrayList<User> list, String str) {
        return LoginService.contains(list, str);
    }

    public boolean checkPassword(String password) {
        return LoginService.checkPassword(password);
    }

    public String getcode() {
        return LoginService.getcode(r);
    }

}
