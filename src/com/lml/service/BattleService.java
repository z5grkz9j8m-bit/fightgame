package com.lml.service;

import com.lml.domain.*;
import java.util.Random;

/** 结算一次行动，只更新角色状态并返回结果，不读取输入或打印提示。 */
public final class BattleService {
    private BattleService() {}

    public record PlayerResult(boolean success, int damage, int restored) {}
    public record EnemyResult(String action, int damage) {}

    public static PlayerResult playerTurn(Herocharacter player, Enemycharacter enemy,
                                          int choice, Random random) {
        if (choice < 1 || choice > 3) throw new IllegalArgumentException("无效行动");
        if (choice != 1 && !player.spendSkillMP()) return new PlayerResult(false, 0, 0);
        if (choice == 3) {
            int before = player.HP;
            player.heal(random.nextInt(0, 21));
            return new PlayerResult(true, 0, player.HP - before);
        }
        int attack = choice == 1 ? player.attack : (int) (1.8 * player.attack);
        int damage = enemy.getDamage(attack);
        enemy.takeDamage(damage);
        return new PlayerResult(true, damage, 0);
    }

    public static EnemyResult enemyTurn(Enemycharacter enemy, Herocharacter player, Random random) {
        String action = random.nextInt(10) >= 5 ? enemy.skill : "普通攻击";
        int damage = switch (action) {
            case "普通攻击", "快速攻击" -> player.getDamage(enemy.attack);
            case "猛击" -> (int) (1.5 * player.getDamage(enemy.attack));
            // 保留原版火球术按敌方防御计算的公式，结构调整不改变伤害。
            case "火球术" -> (int) (1.8 * enemy.getDamage(enemy.attack));
            case "防御姿态" -> {
                enemy.defending = true;
                yield 0;
            }
            default -> 0;
        };
        if (damage > 0) player.takeDamage(damage);
        if ("快速攻击".equals(action)) player.takeDamage(damage);
        return new EnemyResult(action, damage);
    }

    public static void growEnemies(java.util.List<Enemycharacter> enemies) {
        for (Enemycharacter enemy : enemies) {
            enemy.MaxHP += 10;
            enemy.HP = enemy.MaxHP;
            enemy.attack += 3;
            enemy.defense += 2;
        }
    }

    public static void growHero(Herocharacter player) {
        player.MaxHP += 30;
        player.heal(30);
        player.attack += 5;
        player.defense += 3;
    }
}
