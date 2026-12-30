package com.lml.ui;

import java.io.PrintStream;
import com.lml.util.GameConfig;
import com.lml.service.BattleService;
import com.lml.service.InventoryService;

import com.lml.domain.Consumable;
import com.lml.domain.Enemycharacter;
import com.lml.domain.Herocharacter;

import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class Fightgame {
    Scanner sc;
    Random r = new Random();
    private final PrintStream out;

    public Fightgame() {
        this(new Scanner(System.in), System.out);
    }

    public Fightgame(Scanner sc, PrintStream out) {
        this.sc = sc;
        this.out = out;
    }

    //启动游戏
    Herocharacter currentPlayer;
    Enemycharacter opponent;
    int battleNumber, roundNumber;

    public void gameStart(String username) {
        // 1.显示游戏标题
        out.println("╔════════════════════════════════╗");
        out.println("    🎮 欢迎" + username + "来到文字格斗游戏 🎮   ");
        out.println("╚════════════════════════════════╝");

        //2.创建玩家角色
        Herocharacter player = creatPlayRole(username);
        currentPlayer = player;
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
            out.println("═══════════════════════════════════════");
            out.println("⚔\uFE0F 第 " + count + "场战斗开始！对手：" + EnemyRolelist.get(index).name);
            //成长系统
            //怪物成长系统：赢下上一场后，下一场开始前敌方全体属性提升并回满生命
            if (win) {
                BattleService.growEnemies(EnemyRolelist);
                win = false;
            }
            //英雄成长系统：每累计赢3场，提升一次属性
            if (wincount == 3) {
                BattleService.growHero(player);
                wincount = 0;
            }

            //回合开始：敌人被击败则 break 结束本场，玩家阵亡则结束整局
            opponent = EnemyRolelist.get(index);
            battleNumber = count;
            int innercount = 1;
            while (EnemyRolelist.get(index).isAlive() && player.isAlive()) {
                roundNumber = innercount;
                out.println("---------------------------------------------------------");
                out.println("⚔\uFE0F第" + innercount + "回合战斗开始！");
                printPlayerBars(player);
                out.println(getHealthBar(EnemyRolelist.get(index).name, EnemyRolelist.get(index).HP, EnemyRolelist.get(index).MaxHP));
                //玩家回合
                playerTurn(player, EnemyRolelist.get(index));

                if (!EnemyRolelist.get(index).isAlive()) {
                    out.println("\uD83C\uDF89" + EnemyRolelist.get(index).name + "被你击败！");
                    wincount++;
                    win = true;
                    break;
                }
                //敌人回合
                enemyTurn(EnemyRolelist.get(index), player);
                if (!player.isAlive()) {
                    out.println("可惜！你已被击败！按回车返回登录界面……");
                    sc.nextLine();
                    return;
                }
                innercount++;
            }
            count++;
            int heal = r.nextInt(20, 41);
            int beforeHeal = player.HP;
            player.heal(heal);
            out.println("恭喜你战胜了" + EnemyRolelist.get(index).name + "！恢复" + (player.HP - beforeHeal) + "点生命值！");
            // 每次胜利只回蓝一次，结算时展示恢复后的状态。
            out.println("恢复 " + player.recoverMPAfterWin() + " MP");
            printPlayerBars(player);
            getItem(player);
            while (true) {
                out.println("是否继续游戏？（y/n）");
                String yesno = sc.nextLine();
                if (yesno.equalsIgnoreCase("y")) {
                    break;
                }
                else if (yesno.equalsIgnoreCase("n")) {
                    return;
                }
                else {
                    out.println("选择有误！请重试");
                    continue;
                }
            }

        }

    }

    // 连续两次未掉落后，下一次胜利必得。计数独立于角色升级。
    public void getItem(Herocharacter player) {
        var result = InventoryService.award(player, r);
        Consumable drop = result.item();
        if (drop != null) {
            out.println("🎁 " + (result.guaranteed() ? "保底获得道具：" : "获得道具：")
                    + drop.getName() + "（生命+" + drop.getNum() + "）");
        } else {
            out.println("本场未获得道具。" + (player.winsWithoutDrop == GameConfig.WINS_UNTIL_DROP - 1
                    ? "下场胜利必得道具！" : "接下来两场胜利中至少获得一件道具。"));
        }
        out.println("当前背包：" + player.packageList.size() + " 件道具");
    }

    // 生命和蓝量共用 20 格进度条，空格用浅色方块表示，避免比例字体下空条缩短。
    private String statusBar(String name, int current, int max, String unit) {
        int filled = max > 0 ? current * 20 / max : 0;
        return name + " [" + "█".repeat(filled) + "░".repeat(20 - filled)
                + "] " + current + "/" + max + " " + unit;
    }

    public String getHealthBar(String name, int HP, int maxHP) {
        return statusBar(name, HP, maxHP, "HP");
    }

    private void printPlayerBars(Herocharacter player) {
        out.println(getHealthBar(player.name, player.HP, player.MaxHP));
        out.println(statusBar(player.name, player.mp, player.maxMP, "MP"));
    }

    //创建玩家角色
    //输入：用户名
    //输出：玩家角色
    public Herocharacter creatPlayRole(String username) {
        out.println("创建您的角色");
        out.println("您的角色名为：" + username);

        //属性分配
        int points = 20;
        out.println("请分配属性点（共20点）");
        out.println("1. 生命值 (每点+20 HP)");
        out.println("2. 攻击力 (每点+2 ATK)");
        out.println("3. 防御力 (每点+1 DEF)");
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
        out.println("角色创建成功！");
        out.println("\uD83C\uDF1F 初始属性为：");
        out.println(hc.describe());
        out.println("\uD83C\uDF1F 初始技能：" + hc.skilllist.toString());
        return hc;

    }

    //属性点分配
    public int getPoints(String string, int points) {
        if (points <= 0) {
            out.println("属性点已分配完，" + string + "默认分配0");
            return 0;
        }
        while (true) {
            out.print("分配点数到" + string + "（剩余点数：" + points + "）：");
            int point;
            try {
                point = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                out.println("请输入整数！");
                continue;
            }
            if (point < 0 || point > points) {
                out.println("输入有误，请重新分配！");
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
            out.println("===== 你的回合 =====");
            out.println("1.普通攻击");
            out.println("2.强力一击（消耗" + Herocharacter.SKILL_COST + " MP）");
            out.println("3.生命汲取（消耗" + Herocharacter.SKILL_COST + " MP，恢复生命）");
            out.println("选择行动 (1-3):");
            int choose;
            try {
                choose = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                out.println("选择有误!");
                continue;
            }
            if (choose > 3 || choose < 1) {
                out.println("选择有误，请重新选择！");
                continue;
            }
            // 控制台输入 2 和点击“强力一击”都会到这里。业务层更新角色并返回结果，下面只负责提示和重选。
            var result = BattleService.playerTurn(player, enemy, choose, r);
            if (!result.success()) {
                out.println("蓝量不足，需要 " + Herocharacter.SKILL_COST + " MP，请重新选择！");
                continue;
            }
            switch (choose) {
                case 1 -> {
                    out.println("💥使用普通攻击，你对" + enemy.name + "造成" + result.damage() + "点伤害！");
                    return;
                }
                case 2 -> out.println("💥强力一击对" + enemy.name + "造成" + result.damage() + "点伤害！");
                case 3 -> out.println("💚生命汲取恢复" + result.restored() + "点生命值！");
            }
            out.println("消耗 " + Herocharacter.SKILL_COST + " MP，剩余 " + player.mp + "/" + player.maxMP + " MP");
            return;
        }
    }

    //询问并使用道具：选 y 打开背包选道具回血，用完后仍可选择本回合的攻击技能
    public void askUseItem(Herocharacter player) {
        //先问是否要用道具，输入不合法则重新询问
        while (true) {
            out.println("是否使用道具？（y/n）");
            String yesno = sc.nextLine().trim();
            if (yesno.equalsIgnoreCase("n")) {
                return;
            }
            if (yesno.equalsIgnoreCase("y")) {
                break;
            }
            out.println("选择有误！请重试");
        }
        //背包为空则提示，并直接进入战斗行动选择
        if (player.packageList.isEmpty()) {
            out.println("背包为空！");
            return;
        }
        //遍历背包按序号列出道具，让玩家选择，输入不合法则重新选择
        while (true) {
            out.println("您的背包中有：");
            for (int j = 0; j < player.packageList.size(); j++) {
                Consumable c = player.packageList.get(j);
                out.println((j + 1) + ". " + c.getName() + "（生命+" + c.getNum() + "）");
            }
            out.print("请选择要使用的道具：");
            int pick;
            try {
                pick = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                out.println("选择有误！");
                continue;
            }
            //序号换算成背包下标：序号从1开始，下标从0开始
            if (pick < 1 || pick > player.packageList.size()) {
                out.println("选择有误，请重新选择！");
                continue;
            }
            var used = InventoryService.use(player, pick - 1);
            out.println("\uD83D\uDC8A你使用了" + used.item().getName() + "，恢复" + used.restored() + "点生命值！");
            return;
        }
    }

    //敌方回合
    public void enemyTurn(Enemycharacter enemy, Herocharacter player) {
        out.println(" ===== " + enemy.name + "的回合 =====");
        var result = BattleService.enemyTurn(enemy, player, r);
        int damage = result.damage();
        switch (result.action()) {
            case "普通攻击" -> out.println("⚔️ " + enemy.name + "对你使用普通攻击！造成" + damage+ "点伤害");
            case "猛击" -> out.println("⚔️ " + enemy.name + "对你使用猛击技能！造成" + damage+ "点伤害");
            case "快速攻击" -> out.println("⚔️ " + enemy.name + "对你使用快速攻击！造成两次" + damage+ "点伤害");
            case "防御姿态" -> out.println("⚔️ "+enemy.name+"使用技能，防御姿态，下回合伤害减半");
            case "火球术" -> out.println("⚔️ " + enemy.name + "对你使用火球术！造成" + damage+ "点伤害");
        }
    }
}
