package com.lml.service;

import com.lml.domain.*;
import com.lml.util.GameConfig;
import java.util.Random;

/** 背包数据只在玩家身上保存，服务只负责掉落与消耗规则。 */
public final class InventoryService {
    private InventoryService() {}

    //道具池：名称与恢复生命值
    private static final Consumable[] ITEMS = new Consumable[]{
            new Consumable("桃子", 10),
            new Consumable("煎蛋", 20),
            new Consumable("花酿鸡", 30),
            new Consumable("黑背鲈鱼", 40),
            new Consumable("白玉汤", 50)
    };

    public record Drop(Consumable item, boolean guaranteed) {}
    public record UsedItem(Consumable item, int restored) {}

    public static Drop award(Herocharacter player, Random random) {
        boolean guaranteed = player.winsWithoutDrop >= GameConfig.WINS_UNTIL_DROP - 1;
        // 保底不额外抽取概率，以保持原来的随机数顺序。
        if (!guaranteed && random.nextInt(10) >= 3) {
            player.winsWithoutDrop++;
            return new Drop(null, false);
        }
        Consumable template = ITEMS[random.nextInt(ITEMS.length)];
        Consumable item = new Consumable(template.getName(), template.getNum());
        player.packageList.add(item);
        player.winsWithoutDrop = 0;
        return new Drop(item, guaranteed);
    }

    public static UsedItem use(Herocharacter player, int index) {
        Consumable item = player.packageList.remove(index);
        int before = player.HP;
        player.heal(item.getNum());
        return new UsedItem(item, player.HP - before);
    }
}
