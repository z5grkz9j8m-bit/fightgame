package com.lml.domain;

public class Role {
    public String name;//角色名
    public int HP; //生命
    public int MaxHP;//最大生命
    public int attack;//攻击力
    public int defense;//防御值

    public Role() {
    }

    public Role(String name, int HP, int attack, int defense) {
        this.HP = HP;
        this.name = name;
        MaxHP = HP;
        this.attack = attack;
        this.defense = defense;
    }

    //判断角色是否存活
    public boolean isAlive() {
        return HP > 0;
    }

    //回血
    public void heal(int amount) {
        HP += amount;
        if (HP > MaxHP) {
            HP = MaxHP;
        }
    }
    //计算伤害，传入攻击力
    public int getDamage(int attack) {
        return Math.max(attack-defense,1);
    }
    //受伤害扣血
    public void takeDamage(int damage) {
        HP -= damage;
        if (HP <= 0) {
            HP = 0;
        }
    }

    //展示目前状态
    public void show(){
        System.out.println(describe());
    }

    public String describe() {
        return name+"当前生命值:"+HP+"，攻击："+attack+",防御值："+defense;
    }

}
