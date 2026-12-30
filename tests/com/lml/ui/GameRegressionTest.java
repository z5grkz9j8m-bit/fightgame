package com.lml.ui;

import com.lml.domain.*;
import java.util.*;

/** 固定输入和随机种子，检查两种入口共用的游戏规则。运行时启用 -ea。 */
public class GameRegressionTest {
    public static void main(String[] args) {
        Login login = new Login();
        login.r.setSeed(42);
        assert login.checkUsername("abc123") && !login.checkUsername("123");
        assert login.checkPassword("abc123") && !login.checkPassword("abc");
        for (int i = 0; i < 10; i++) System.out.println(login.getcode());

        ArrayList<User> users = new ArrayList<>();
        users.add(new User("abc123", "abc123"));
        login.sc = new Scanner("abc123\nx\ny\nz\n");
        login.login(users);
        assert !users.get(0).isStatus();

        Fightgame game = new Fightgame();
        game.r.setSeed(42);
        game.sc = new Scanner("0\n20\nn\n2\nn\n2\n1\nn\n3\ny\n1\n1\n");
        Herocharacter hero = game.creatPlayRole("Test");
        Enemycharacter enemy = new Enemycharacter("Enemy", 500, 15, 5, "猛击");
        hero.mp = 10;
        game.playerTurn(hero, enemy);
        assert hero.mp == 0 && hero.HP == 100 && enemy.HP == 415;
        game.playerTurn(hero, enemy);
        assert hero.mp == 0 && enemy.HP == 370;
        int restored = hero.recoverMPAfterWin();
        assert restored == 30;
        hero.HP = 50;
        game.playerTurn(hero, enemy);
        assert hero.mp == 20 && hero.HP >= 50 && hero.HP <= 70;
        int before = hero.HP;
        hero.packageList.add(new Consumable("桃子", 10));
        game.playerTurn(hero, enemy);
        assert hero.packageList.isEmpty() && hero.HP == before + 10;

        for (String skill : List.of("猛击", "快速攻击", "防御姿态", "火球术")) {
            enemy.skill = skill;
            for (int i = 0; i < 12; i++) {
                hero.HP = 100;
                game.enemyTurn(enemy, hero);
                System.out.println(hero.HP + " " + enemy.defending);
            }
        }
        for (int i = 0; i < 50; i++) {
            game.getItem(hero);
            assert hero.winsWithoutDrop < 3;
        }
        assert hero.packageList.size() >= 16;
        System.out.println("PASS");
    }
}
