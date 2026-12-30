package com.lml.ui;

import java.awt.*;
import javax.swing.*;
import static com.lml.ui.GameTheme.*;

final class BattleHud extends JPanel {
    record State(int battle, int round, String hero, int hp, int maxHP, int mp, int maxMP,
                 int attack, int defense, String enemy, int enemyHP, int enemyMax,
                 int enemyAttack, int enemyDefense, String skill) {
        State(Fightgame g) {
            this(g.battleNumber, g.roundNumber, g.currentPlayer.name, g.currentPlayer.HP,
                 g.currentPlayer.MaxHP, g.currentPlayer.mp, g.currentPlayer.maxMP,
                 g.currentPlayer.attack, g.currentPlayer.defense, g.opponent.name,
                 g.opponent.HP, g.opponent.MaxHP, g.opponent.attack, g.opponent.defense,
                 g.opponent.skill + (g.opponent.defending ? " · 防御中" : ""));
        }
    }

    private final Color red = new Color(0xFF6478), blue = new Color(0x58ACFF);
    private final double[] shown = new double[3], target = new double[3];
    private State state;
    private final Timer timer = new Timer(16, e -> animate());

    BattleHud() {
        setPreferredSize(new Dimension(0, 208));
        setOpaque(false);
        setVisible(false);
    }

    void updateState(State s) {
        State old = state;
        state = s;
        setVisible(s != null);
        timer.stop();
        if (s == null) return;
        target[0] = (double)s.hp / s.maxHP;
        target[1] = (double)s.mp / s.maxMP;
        target[2] = (double)s.enemyHP / s.enemyMax;
        if (old == null) System.arraycopy(target, 0, shown, 0, 3);
        if (old == null || old.battle != s.battle) shown[2] = target[2];
        timer.start();
        repaint();
    }

    // 数字即时更新，进度条平滑追随最新数值，不阻塞操作。
    private void animate() {
        boolean moving = false;
        for (int i=0; i<3; i++) {
            double delta = target[i] - shown[i];
            if (Math.abs(delta) < .002) shown[i] = target[i];
            else {
                shown[i] += delta * .22;
                moving = true;
            }
        }
        if (!moving) timer.stop();
        repaint();
    }

    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (state == null) return;
        Graphics2D g = (Graphics2D)graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = (getWidth()-16)/2;
        card(g,w,true);
        g.translate(w+16,0);
        card(g,w,false);
        g.translate(-w-16,0);
        g.setColor(mint);
        g.setFont(font.deriveFont(Font.BOLD,15f));
        g.drawString("战斗日志     /     第 " + state.battle + " 场    ·    第 " + state.round + " 回合", 0,195);
        g.dispose();
    }

    private void card(Graphics2D g, int w, boolean hero) {
        State s = state;
        g.setColor(new Color(0x1C283B));
        g.fillRoundRect(0,0,w,156,22,22);
        g.setColor(hero ? mint : red);
        g.setFont(font.deriveFont(Font.BOLD,14f));
        g.drawString(hero ? "玩家" : "敌方",18,29);
        g.setColor(Color.WHITE);
        g.setFont(font.deriveFont(Font.BOLD,19f));
        g.drawString(hero ? s.hero : s.enemy,62,30);
        g.setFont(font.deriveFont(14f));
        g.setColor(new Color(0xBCCBDF));
        g.drawString("攻击  " + (hero?s.attack:s.enemyAttack) + "      防御  " + (hero?s.defense:s.enemyDefense),18,56);
        bar(g,w,hero?0:2,82,hero?s.hp:s.enemyHP,hero?s.maxHP:s.enemyMax);
        if (hero) bar(g,w,1,123,s.mp,s.maxMP);
        else {
            g.setColor(new Color(0xFFCD85));
            g.drawString("技能    " + s.skill,18,133);
        }
    }

    private void bar(Graphics2D g,int w,int i,int y,int value,int max) {
        g.setColor(Color.WHITE);
        g.drawString(i==1?"MP":"HP",18,y);
        String label = value + " / " + max;
        g.drawString(label,w-18-g.getFontMetrics().stringWidth(label),y);
        g.setColor(dark);
        g.fillRoundRect(18,y+7,w-36,10,10,10);
        g.setColor(i==1?blue:red);
        g.fillRoundRect(18,y+7,(int)Math.round((w-36)*shown[i]),10,10,10);
    }
}
