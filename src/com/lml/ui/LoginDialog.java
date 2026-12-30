package com.lml.ui;

import javax.swing.*;
import java.awt.*;
import static com.lml.ui.GameTheme.*;

final class LoginDialog {
    static void show(JFrame frame, String prompt, java.util.function.BiConsumer<String, String> submit) {
        boolean password = prompt.contains("密码");
        // 第三个参数 true 表示模态弹窗：填写期间主窗口暂时不能点击。
        JDialog dialog = new JDialog(frame, "文字格斗游戏", true);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(dark);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x476077)),
                BorderFactory.createEmptyBorder(24, 28, 26, 28)));

        JPanel heading = new JPanel(new BorderLayout(0, 8));
        heading.setOpaque(false);
        JLabel brand = new JLabel("FIGHTGAME   /   文字格斗游戏");
        brand.setFont(font.deriveFont(Font.BOLD, 13f));
        brand.setForeground(mint);
        heading.add(brand, BorderLayout.NORTH);
        JLabel title = new JLabel(prompt.replaceFirst("：$", ""));
        title.setFont(font.deriveFont(Font.BOLD, 21f));
        title.setForeground(Color.WHITE);
        heading.add(title);
        panel.add(heading, BorderLayout.NORTH);

        // 输入时显示原文，提交后只在战斗记录中显示占位符。
        JTextField input = new JTextField(20);
        input.setFont(font.deriveFont(19f));
        input.setBackground(new Color(0x1C283B));
        input.setForeground(Color.WHITE);
        input.setCaretColor(mint);
        input.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(mint),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        panel.add(input);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.setOpaque(false);
        buttons.setPreferredSize(new Dimension(360, 42));
        JButton cancel = styledButton("取消");
        cancel.setBackground(new Color(0x293951));
        cancel.setForeground(Color.WHITE);
        // 取消只关闭弹窗，不提交空字符串。主窗口的“继续填写”能再次打开它。
        cancel.addActionListener(e -> dialog.dispose());
        JButton confirm = styledButton("确认");
        confirm.addActionListener(e -> {
            String value = input.getText();
            input.setText("");
            dialog.dispose();
            // 调用 GameFrame 传来的 submit 回调。第一个参数给游戏读取，第二个参数才显示在日志里。
            submit.accept(value, password ? "••••••" : value);
        });
        buttons.add(cancel);
        buttons.add(confirm);
        panel.add(buttons, BorderLayout.SOUTH);
        dialog.setContentPane(panel);
        // 将回车绑定到确认按钮；下面单独注册 Esc 关闭窗口。
        dialog.getRootPane().setDefaultButton(confirm);
        panel.registerKeyboardAction(e -> dialog.dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setLocationRelativeTo(frame);
        SwingUtilities.invokeLater(input::requestFocusInWindow);
        dialog.setVisible(true);
    }
}
