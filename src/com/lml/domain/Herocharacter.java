package com.lml.domain;

import java.util.ArrayList;
//我方游戏角色
public class Herocharacter extends Role {
   public ArrayList<String> skilllist;// 组合技
   public ArrayList<Consumable> packageList;// 背包（回血道具）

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
