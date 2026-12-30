package com.lml.ui;

import javax.swing.*;
import java.awt.*;
import static com.lml.ui.GameTheme.*;

import javax.swing.text.*;
import java.util.regex.Pattern;

/** 主界面的战斗记录区，负责文字和表情渲染。 */
final class BattlePanel extends JTextPane {
    private static final Pattern EMOJI = Pattern.compile("[🎮⚔🎉🌟💥💊💚🎁]️?");

    BattlePanel() {
        setEditable(false);

        setFont(font);
        setBackground(new Color(0x1C283B));
        setForeground(Color.WHITE);
        setMargin(new Insets(14,18,14,18));
    }

    // 中文沿用微软雅黑，表情单独使用 Windows 表情字体，避免显示成方框。
    void appendLog(String text) {
        // JTextPane 把文字和样式保存在文档里。每次从文档末尾插入，保留之前的战斗记录。
        StyledDocument doc = getStyledDocument();
        var matches = EMOJI.matcher(text);
        int start = 0;
        try {
            // 每找到一个表情，先追加它前面的普通文字，再单独设置表情样式。循环结束后补齐末尾文字。
            while (matches.find()) {
                doc.insertString(doc.getLength(), text.substring(start, matches.start()), null);
                String symbol = matches.group().replace("\uFE0F", "");
                SimpleAttributeSet style = new SimpleAttributeSet();
                StyleConstants.setFontFamily(style, "Segoe UI Emoji");
                StyleConstants.setFontSize(style, 19);
                StyleConstants.setForeground(style, switch (symbol) {
                    case "💚", "💊" -> mint;
                    case "💥" -> new Color(0xFF936B);
                    case "⚔", "🎮" -> new Color(0x88CEFF);
                    default -> new Color(0xFFDA75);
                });
                doc.insertString(doc.getLength(), symbol, style);
                start = matches.end();
            }
            doc.insertString(doc.getLength(), text.substring(start), null);
        } catch (BadLocationException e) {
            throw new IllegalStateException(e);
        }
    }

}
