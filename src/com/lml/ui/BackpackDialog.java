package com.lml.ui;

import javax.swing.*;
import java.awt.*;
import static com.lml.ui.GameTheme.*;

final class BackpackDialog {
    // 这里只展示背包快照。实际使用道具要在玩家回合选择，交给 InventoryService 结算。
    static void show(JFrame frame, java.util.List<String> items) {
        JList<String> list = new JList<>(items.toArray(String[]::new));
        list.setFont(font);
        list.setVisibleRowCount(Math.min(8, items.size()));
        JOptionPane.showMessageDialog(frame, items.isEmpty() ? "背包为空，战斗胜利后有机会获得道具。"
                : new JScrollPane(list), "我的背包 · " + items.size() + " 件", JOptionPane.PLAIN_MESSAGE);
    }
}
