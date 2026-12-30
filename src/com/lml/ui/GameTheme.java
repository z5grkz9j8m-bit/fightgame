package com.lml.ui;

import javax.swing.*;
import java.awt.*;

final class GameTheme {
    private GameTheme() {}
    static final Font font = new Font("Microsoft YaHei UI", Font.PLAIN, 17);
    static final Color dark = new Color(0x101827), mint = new Color(0x61EAC4);

    // 每次创建独立按钮并统一外观。点击后做什么，由调用方通过 addActionListener 指定。
    static JButton styledButton(String label) {
        JButton b = new JButton(label);
        b.setFont(font.deriveFont(Font.BOLD,16f));
        b.setBackground(mint);
        b.setForeground(dark);
        b.setFocusPainted(false);
        return b;
    }

}
