package com.lml.ui;

import com.lml.domain.Consumable;
import com.lml.domain.Enemycharacter;
import com.lml.domain.Herocharacter;

import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class Fightgame {
    Scanner sc = new Scanner(System.in);
    Random r = new Random();
    //道具池：名称与恢复生命值
    Consumable[] itemlist = new Consumable[]{
            new Consumable("桃子", 10),
            new Consumable("煎蛋", 20),
            new Consumable("花酿鸡", 30),
            new Consumable("黑背鲈鱼", 40),
            new Consumable("白玉汤", 50)
    };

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
        EnemyRolelist.add(new Enemycharacter("敏捷刺客", 60, 20, 5, "快速攻击"));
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
            System.out.println("⚔\uFE0F 第 " + count + "场战斗开始！对手：" + EnemyRolelist.get(index).name);
            //成长系统
            //怪物成长系统：赢下上一场后，下一场开始前敌方全体属性提升并回满生命
            if (win) {
                for (int i = 0; i < EnemyRolelist.size(); i++) {
                    EnemyRolelist.get(i).MaxHP += 10;
                    EnemyRolelist.get(i).HP = EnemyRolelist.get(i).MaxHP;
                    EnemyRolelist.get(i).attack += 3;
                    EnemyRolelist.get(i).defense += 2;
                }
                win = false;
            }
            //英雄成长系统：每累计赢3场，提升一次属性
            if (wincount == 3) {
                player.MaxHP += 30;
                player.heal(30);
                player.attack += 5;
                player.defense += 3;
                wincount = 0;
            }


            //回合开始：敌人被击败则 break 结束本场，玩家阵亡则结束整局
            int innercount = 1;
            while (EnemyRolelist.get(index).isAlive() && player.isAlive()) {
                System.out.println("---------------------------------------------------------");
                System.out.println("⚔\uFE0F第" + innercount + "回合战斗开始！");
                System.out.println(getHealthBar(player.name, player.HP, player.MaxHP));
                System.out.println(getHealthBar(EnemyRolelist.get(index).name, EnemyRolelist.get(index).HP, EnemyRolelist.get(index).MaxHP));
                //玩家回合
                playerTurn(player, EnemyRolelist.get(index));

                if (!EnemyRolelist.get(index).isAlive()) {
                    System.out.println("\uD83C\uDF89" + EnemyRolelist.get(index).name + "被你击败！");
                    wincount++;
                    win = true;
                    break;
                }
                //敌人回合
                enemyTurn(EnemyRolelist.get(index), player);
                if (!player.isAlive()) {
                    System.out.println("可惜！你已被击败！按回车返回登录界面……");
                    sc.nextLine();
                    return;
                }
                innercount++;
                //System.exit(0);
            }
            count++;
            int heal = r.nextInt(20, 41);
            int beforeHeal = player.HP;
            player.heal(heal);
            System.out.println("恭喜你战胜了" + EnemyRolelist.get(index).name + "！恢复" + (player.HP - beforeHeal) + "点生命值！");
            //战斗胜利结算：先回血，再按概率掉落道具
            getItem(player);
            while (true) {
                System.out.println("是否继续游戏？（y/n）");
                String yesno = sc.nextLine();
                if (yesno.equalsIgnoreCase("y")) {
                    break;
                }
                else if (yesno.equalsIgnoreCase("n")) {
                    return;
                }
                else {
                    System.out.println("选择有误！请重试");
                    continue;
                }
            }


        }


    }


    //获取道具：战斗胜利后调用，有30%概率随机获得一个回血道具并放入玩家背包
    public void getItem(Herocharacter player) {
        //r.nextInt(10) 生成 0~9 的随机整数，取值小于 3（即 0、1、2）就是 30% 的概率
        if (r.nextInt(10) < 3) {
            //从道具池 itemlist 中随机抽出一个道具
            Consumable drop = itemlist[r.nextInt(itemlist.length)];
            //复制一个新的 Consumable 放入背包，避免和道具池共用同一个对象
            player.packageList.add(new Consumable(drop.getName(), drop.getNum()));
            //只有成功获取才提示，没获取不输出
            System.out.println("\uD83C\uDF81 恭喜，获取道具：" + drop.getName() + "（生命+" + drop.getNum() + "）");
        }
    }


    //定义方法打印血条
    /*zhangsan: [████████████████████] 100/100 HP
    初级战士: [████████████████████] 80/80 HP*/
    public String getHealthBar(String name, int HP, int maxHP) {
        //满血状态下打印20个方块
        int barlength = 20;
        //不同血量下打印方块个数
        int filled = (int) (((HP * 1.0) / maxHP) * barlength);
        StringBuilder sb = new StringBuilder();
        sb.append(name).append("[");
        for (int i = 0; i < barlength; i++) {
            if (i < filled) {
                sb.append("█");
            } else {
                sb.append(" ");
            }
        }
        sb.append("]").append(HP).append("/").append(maxHP).append("HP");
        return sb.toString();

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
        System.out.println("1. 生命值 (每点+20 HP)");
        System.out.println("2. 攻击力 (每点+2 ATK)");
        System.out.println("3. 防御力 (每点+1 DEF)");
        int livepoints = getPoints("生命力", points);
        points -= livepoints;
        int attackpoints = getPoints("攻击力", points);
        points -= attackpoints;
        int defensepoints = getPoints("防御值", points);

        // 初始属性：生命=100+生命力点数*20，攻击=10+攻击点数*2，防御=防御点数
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


    //玩家回合
    //（1.普通攻击；2.强力一击；3，生命恢复）
    public void playerTurn(Herocharacter player, Enemycharacter enemy) {
        //道具单独询问：使用道具不占用本回合的出手机会
        askUseItem(player);
        while (true) {
            System.out.println("===== 你的回合 =====");
            System.out.println("1.普通攻击");
            System.out.println("2.强力一击（消耗10HP）");
            System.out.println("3.生命汲取（消耗10HP，恢复生命）");
            System.out.println("选择行动 (1-3):");
            int choose;
            try {
                choose = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("选择有误!");
                continue;
            }
            if (choose > 3 || choose < 1) {
                System.out.println("选择有误，请重新选择！");
                continue;
            }
            int hurt;
            int damage;
            switch (choose) {
                case 1:
                    // 普通攻击：按攻击力结算一次伤害
                    hurt = player.attack;
                    damage = enemy.getDamage(hurt);
                    enemy.takeDamage(damage);
                    System.out.println("💥使用普通攻击，你对" + enemy.name + "造成" + damage + "点伤害！");
                    return;

                case 2:
                    // 强力一击：1.8倍攻击力，需消耗10点生命
                    if (player.HP > 10) {
                        hurt = (int) (1.8 * player.attack);
                        player.HP -= 10;
                        damage = enemy.getDamage(hurt);
                        enemy.takeDamage(damage);
                        System.out.println("💥消耗10点生命值，使用强力一击，你对" + enemy.name + "造成" + damage + "点伤害！");
                    } else {
                        System.out.println("体力不足，攻击失败！");
                    }
                    return;
                case 3:
                    // 生命汲取：先消耗10点生命，再随机恢复0~20点（不超过最大生命）
                    if (player.HP > 10) {
                        player.HP -= 10;
                        int before = player.HP;
                        int i = r.nextInt(0, 21);
                        player.heal(i);
                        System.out.println("\uD83D\uDC9A消耗10点生命值，使用生命汲取技能恢复" + (player.HP - before) + "点生命值");
                    } else {
                        System.out.println("体力不足，技能释放失败！");
                    }
                    return;
                default:
                    return;

            }
        }


    }

    //询问并使用道具：选 y 打开背包选道具回血，用完后仍可选择本回合的攻击技能
    public void askUseItem(Herocharacter player) {
        //先问是否要用道具，输入不合法则重新询问
        while (true) {
            System.out.println("是否使用道具？（y/n）");
            String yesno = sc.nextLine().trim();
            if (yesno.equalsIgnoreCase("n")) {
                return;
            }
            if (yesno.equalsIgnoreCase("y")) {
                break;
            }
            System.out.println("选择有误！请重试");
        }
        //背包为空则提示，并直接进入战斗行动选择
        if (player.packageList.isEmpty()) {
            System.out.println("背包为空！");
            return;
        }
        //遍历背包按序号列出道具，让玩家选择，输入不合法则重新选择
        while (true) {
            System.out.println("您的背包中有：");
            for (int j = 0; j < player.packageList.size(); j++) {
                Consumable c = player.packageList.get(j);
                System.out.println((j + 1) + ". " + c.getName() + "（生命+" + c.getNum() + "）");
            }
            System.out.print("请选择要使用的道具：");
            int pick;
            try {
                pick = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("选择有误！");
                continue;
            }
            //序号换算成背包下标：序号从1开始，下标从0开始
            if (pick < 1 || pick > player.packageList.size()) {
                System.out.println("选择有误，请重新选择！");
                continue;
            }
            //remove 会从背包中删除该道具（使用后消耗掉）
            Consumable item = player.packageList.remove(pick - 1);
            //记录使用前血量，用来显示实际恢复了多少（不会超过最大生命）
            int beforeUse = player.HP;
            player.heal(item.getNum());
            System.out.println("\uD83D\uDC8A你使用了" + item.getName() + "，恢复" + (player.HP - beforeUse) + "点生命值！");
            return;
        }
    }

    //敌方回合
    public void enemyTurn(Enemycharacter enemy, Herocharacter player) {
        String action = "普通攻击";
        System.out.println(" ===== " + enemy.name + "的回合 =====");
        int num = r.nextInt(10);
        // 50% 概率使用专属技能，否则普通攻击
        if (num >= 5) {
            action = enemy.skill;
        }
        int damage;
        switch (action) {
            case "普通攻击":
                damage=player.getDamage(enemy.attack);
                player.takeDamage(damage);
                System.out.println("\uFE0F" + enemy.name + "对你使用普通攻击！造成" + damage+ "点伤害");
                break;
            case "猛击":
                // 猛击：1.5倍伤害
                damage=(int)(1.5*player.getDamage((enemy.attack)));
                player.takeDamage(damage);
                System.out.println("\uFE0F" + enemy.name + "对你使用猛击技能！造成" + damage+ "点伤害");
                break;
            case "快速攻击":
                // 快速攻击：连续攻击两次
                damage=(int)(player.getDamage(enemy.attack));
                player.takeDamage(damage);
                player.takeDamage(damage);
                System.out.println("\uFE0F" + enemy.name + "对你使用快速攻击！造成两次" + damage+ "点伤害");
                break;
            case "防御姿态":
                // 防御姿态：下次受到伤害减半（在 Enemycharacter.getDamage 中结算）
                enemy.defending= true;
                System.out.println("\uFE0F"+enemy.name+"使用技能，防御姿态，下回合伤害减半");
                break;
            case "火球术":
                // 火球术：按当前攻击公式结算一次伤害
                damage= (int)(1.8*enemy.getDamage(enemy.attack));
                player.takeDamage(damage);
                System.out.println("\uFE0F" + enemy.name + "对你使用火球术！造成" + damage+ "点伤害");
                break;
        }

    }


}
