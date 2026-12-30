package com.lml.domain;

//消耗品（回血道具）
public class Consumable {
    private String name;//道具名称
    private int num;//恢复的生命值

    public Consumable() {
    }

    public Consumable(String name, int num) {
        this.name = name;
        this.num = num;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getNum() {
        return num;
    }

    public void setNum(int num) {
        this.num = num;
    }
}
