package com.lml.ui;

import com.lml.domain.Enemycharacter;
import com.lml.domain.Herocharacter;

import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class Fightgame {
    Scanner sc = new Scanner(System.in);
    Random r = new Random();

    //启动游戏
    public void gameStart(String username) {
        // 1.显示游戏标题
        System.out.println("╔════════════════════════════════╗");
        System.out.println("    🎮 欢迎" + username + "来到文字格斗游戏 🎮   ");
        System.out.println("╚════════════════════════════════╝");

        //2.创建玩家角色
        Herocharacter player = creatPlayRole(username);
        //3.创建敌方角色
        ArrayList<Enemycharacter> EnemyRolelist = new ArrayList<>();
        EnemyRolelist.add(new Enemycharacter("初级战士", 80, 15, 10, "猛击"));
        EnemyRolelist.add(new Enemycharacter("敏捷刺客", 60, 20, 5, "快捷攻击"));
        EnemyRolelist.add(new Enemycharacter("重装坦克", 120, 10, 20, "防御姿态"));
        EnemyRolelist.add(new Enemycharacter("神秘法师", 70, 25, 8, "火球术"));

        //4.准备战斗
        int count = 1;//游戏场次
        int wincount = 0;//胜场数
        boolean win = false;//战斗结果

        //循环战斗，我方角色存活判断
       while (player.isAlive()) {
           //开始战斗，选取随机敌人
            int index = r.nextInt(EnemyRolelist.size());
            System.out.println("═══════════════════════════════════════");
            System.out.println("⚔\uFE0F 第 "+count+"场战斗开始！对手："+EnemyRolelist.get(index).name);
            count++;
            //成长系统
            //怪物成长系统
            if (win){
                for (int i = 0; i < EnemyRolelist.size(); i++) {
                    EnemyRolelist.get(i).MaxHP+=10;
                    EnemyRolelist.get(i).HP=EnemyRolelist.get(i).MaxHP;
                    EnemyRolelist.get(i).attack+=3;
                    EnemyRolelist.get(i).defense+=2;
                }
                win=false;
            }
            //英雄成长系统
            if (wincount==3){
                player.HP+=30;
                player.attack+=5;
                player.defense+=3;
            }
            //回合开始

           while (EnemyRolelist.get(index).isAlive()&&player.isAlive()) {
               System.out.println("---------------------------------------------------------");
               int innercount = 1;
               System.out.println("第"+innercount+"回合战斗开始");
               System.out.println();

           }


       }


    }

    //创建玩家角色
    //输入：用户名
    //输出：玩家角色
    public Herocharacter creatPlayRole(String username) {
        System.out.println("创建您的角色");
        System.out.println("您的角色名为：" + username);

        //属性分配
        int points = 20;
        System.out.println("请分配属性点（共20点）");
        System.out.println("1. 生命值 (每点+10 HP)");
        System.out.println("2. 攻击力 (每点+2 ATK)");
        System.out.println("3. 防御力 (每点+1 DEF)");
        int livepoints = getPoints("生命力", points);
        points -= livepoints;
        int attackpoints = getPoints("攻击力", points);
        points -= attackpoints;
        int defensepoints = getPoints("防御值", points);

        Herocharacter hc = new Herocharacter(
                username,
                100 + livepoints * 20,
                10 + attackpoints * 2,
                defensepoints);
        //技能创建
        hc.skilllist.add("普通攻击");
        hc.skilllist.add("强力一击");
        hc.skilllist.add("生命汲取");
        System.out.println("角色创建成功！");
        System.out.println("\uD83C\uDF1F 初始属性为：");
        hc.show();
        System.out.println("\uD83C\uDF1F 初始技能：" + hc.skilllist.toString());
        return hc;


    }

    //属性点分配
    public int getPoints(String string, int points) {
        if (points <= 0) {
            System.out.println("属性点已分配完，" + string + "默认分配0");
            return 0;
        }
        while (true) {
            System.out.print("分配点数到" + string + "（剩余点数：" + points + "）：");
            int point = Integer.parseInt(sc.nextLine().trim());
            if (point < 0 || point > points) {
                System.out.println("输入有误，请重新分配！");
                continue;
            }
            return point;
        }
    }


}
