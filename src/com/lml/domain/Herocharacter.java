package com.lml.domain;

import com.lml.util.GameConfig;
import java.util.ArrayList;
//我方游戏角色
public class Herocharacter extends Role {
   public ArrayList<String> skilllist;// 组合技
   public ArrayList<Consumable> packageList;// 背包（回血道具）

    public int winsWithoutDrop;

    // 只有玩家使用蓝量。新角色满蓝，连续战斗时保留剩余蓝量。
    public static final int SKILL_COST = GameConfig.SKILL_COST;
    public int maxMP = GameConfig.INITIAL_MP;
    public int mp = maxMP;

    // 蓝量足够才扣除，刚好剩 10 MP 也能释放一次技能。
    public boolean spendSkillMP() {
        if (mp < SKILL_COST) return false;
        mp -= SKILL_COST;
        return true;
    }

    // 战胜敌人后恢复最大蓝量的 30%，返回实际恢复值，避免满蓝时显示虚假回复。
    public int recoverMPAfterWin() {
        int before = mp;
        mp = Math.min(maxMP, mp + maxMP * GameConfig.MP_RECOVERY_PERCENT / 100);
        return mp - before;
    }

    @Override
    public String describe() {
        return super.describe() + System.lineSeparator() + "蓝量：" + mp + "/" + maxMP + " MP";
    }

    public Herocharacter() {
        skilllist = new ArrayList<>();
        packageList = new ArrayList<>();
    }

    public Herocharacter(String name, int HP, int attack, int defense) {
        super(name, HP, attack, defense);
        skilllist = new ArrayList<>();
        packageList = new ArrayList<>();
    }

}
