package com.lml.domain;
//敌方游戏角色
public class Enemycharacter extends Role {
    public String skill;
    public boolean defending;//防御姿态

    public Enemycharacter() {
        super();
    }

    public Enemycharacter(String name, int HP, int attack, int defense,String skill) {
        super(name, HP, attack, defense);
        this.skill = skill;
        this.defending = false;
    }

    @Override
    public int getDamage(int attack) {
        //判断是否处于防御状态
        int damage = Math.max(attack-defense,1);
        if (defending) {
            damage = Math.max(damage / 2, 1);
            defending = false;
        }
        return damage;
    }
}
