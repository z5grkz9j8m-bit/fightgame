package com.lml.ui;

import javax.swing.*;
import java.awt.*;
import static com.lml.ui.GameTheme.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ArrayBlockingQueue;

// 阅读顺序：open 搭界面 → play 启动游戏 → prompt 显示选项 → submit 交回答案。
// 除了 play 及其中的读取操作，界面更新和点击回调都在 Swing 事件派发线程执行。
public class GameFrame {
    private final JFrame frame = new JFrame("FightGame · 文字格斗");
    private final BattlePanel log = new BattlePanel();
    private Login session;
    private final BattleHud hud = new BattleHud();
    private BattleHud.State battle;
    private JButton bag;
    private java.util.List<String> items = java.util.List.of();
    // 一次提问只接受一次提交。只在界面线程读写这个标记。
    private boolean waiting;
    private final JPanel actions = new JPanel(new GridLayout(1,0,10,0));
    // 跨线程传递答案：界面线程放入一条，游戏线程取走一条。队列容量 1 对应一次输入。
    private final ArrayBlockingQueue<String> answers = new ArrayBlockingQueue<>(1);

    public void open() {
        // BorderLayout 按方位摆放组件：顶部是标题和背包，中间是可滚动日志，底部是操作按钮。
        JPanel root = new JPanel(new BorderLayout(0,16));
        root.setBackground(dark);
        root.setBorder(BorderFactory.createEmptyBorder(22,26,24,26));
        JLabel title = new JLabel("FIGHTGAME    /    文字格斗游戏  ");
        title.setFont(font.deriveFont(Font.BOLD,24f));
        title.setForeground(mint);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title);
        bag = styledButton("背包 · 0");
        // 注册监听器时不会打开背包。点击后才执行箭头右侧的代码，读取最近一次背包快照。
        bag.addActionListener(e -> BackpackDialog.show(frame, items));
        header.add(bag, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(log);
        scroll.setBorder(null);
        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(hud, BorderLayout.NORTH);
        center.add(scroll);
        root.add(center);
        actions.setOpaque(false);
        actions.setPreferredSize(new Dimension(0,48));
        root.add(actions, BorderLayout.SOUTH);
        frame.setContentPane(root);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(940,740);
        frame.setMinimumSize(new Dimension(730,580));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        // 游戏循环会等待输入。放在单独的线程，等待期间窗口仍能重绘并响应点击。
        new Thread(this::play, "game").start();
    }

    private JButton button(String label, String value) {
        JButton b = styledButton(label);
        // 例如“强力一击”：显示给玩家的 label 是技能名，交给 Scanner 的 value 是字符串 "2"。
        b.addActionListener(e -> submit(value, label));
        return b;
    }

    private void submit(String value, String label) {
        if (!waiting) return;
        waiting = false;
        log.appendLog("  › " + label + "\n");
        // 把答案交给 play 中等待的 answers.take()，这里没有直接调用战斗方法。
        answers.add(value);
    }

    private void ask(String prompt) {
        // this::submit 是方法引用，相当于 (value, label) -> submit(value, label)。
        LoginDialog.show(frame, prompt, this::submit);
    }

    private void prompt(String output) {
        String visible = output.replaceAll("(?m)^[╔╚]═+[╗╝]\\R?", "");
        if (battle != null) {
            // 只过滤已由面板和按钮呈现的控制台提示，保留战斗事件。
            visible = visible.replaceAll("(?m)^(?:.*\\[.*\\] \\d+/\\d+ [HM]P|[-═]+|===== 你的回合 =====|[123]\\.(?:普通攻击|强力一击|生命汲取).*|选择行动.*|是否使用道具.*)\\R?", "");
        }
        log.appendLog(visible);
        log.setCaretPosition(log.getDocument().getLength());
        // 窗口根据最后一行提示选择控件。修改 Login 或 Fightgame 的提示词时要检查下面的匹配条件。
        String last = output.strip().lines().reduce("", (a,b) -> b);
        waiting = true;
        // 保留上方的历史日志，只替换上一轮操作区的组件。
        actions.removeAll();
        if (last.contains("请选择操作")) options("登录","注册","退出");
        else if (last.contains("是否使用道具")) combatActions(true);
        else if (last.contains("选择行动")) combatActions(false);
        else if (last.contains("是否继续游戏")) {
            actions.add(button("下一场","y"));
            actions.add(button("返回主菜单","n"));
        }
        else if (last.contains("y/n")) {
            actions.add(button("是","y"));
            actions.add(button("否","n"));
        } else if (last.contains("按回车")) actions.add(button("返回登录",""));
        else if (last.startsWith("分配点数到")) {
            // 从“分配点数到生命力（剩余点数：20）：”中取出 20，用作滑块上限。
            int max = Integer.parseInt(last.substring(last.lastIndexOf('：',last.length()-2)+1,last.indexOf('）')));
            JSlider slider = new JSlider(0,max,0);
            slider.setOpaque(false);
            JButton confirm = styledButton("分配 0 点");
            // 拖动只更新按钮上的数字；点击确认才把点数送给游戏。
            slider.addChangeListener(e -> confirm.setText("分配 " + slider.getValue() + " 点"));
            confirm.addActionListener(e -> submit(String.valueOf(slider.getValue()),confirm.getText()));
            actions.add(slider);
            actions.add(confirm);
        } else if (last.contains("请选择要使用的道具")) {
            String[] items = output.lines().filter(line -> line.matches("\\d+\\. .*（生命\\+.*")).toArray(String[]::new);
            JComboBox<String> list = new JComboBox<>(items);
            list.setFont(font);
            JButton use = styledButton("使用道具");
            // 下拉框下标从 0 开始，游戏菜单编号从 1 开始，所以提交时要加 1。
            use.addActionListener(e -> submit(String.valueOf(list.getSelectedIndex()+1),String.valueOf(list.getSelectedItem())));
            actions.add(list);
            actions.add(use);
        } else {
            String message = last.replace("username","用户名");
            JButton retry = styledButton("继续填写");
            retry.addActionListener(e -> ask(message));
            actions.add(retry);
            SwingUtilities.invokeLater(() -> ask(message));
        }
        // 组件数量变了，先请求重新计算布局，再请求重绘。
        actions.revalidate();
        actions.repaint();
    }
    // 按钮顺序决定提交的编号，必须与控制台菜单和业务逻辑里的选项编号一致。
    private void combatActions(boolean canUseItem) {
        int cost = com.lml.util.GameConfig.SKILL_COST;
        String[] names = {"普通攻击", "强力一击", "生命汲取"};
        String[] tips = {"不消耗蓝量，按攻击力结算伤害", "造成 180% 攻击力的伤害，扣除敌方防御", "随机恢复 0~20 HP，不超过生命上限"};
        for (int i=0; i<3; i++) {
            // 直接攻击时同时回答控制台的道具询问，使用道具后只需提交技能编号。
            String answer = (canUseItem ? "n\n" : "") + (i+1);
            JButton skill = styledButton(names[i] + (i==0 ? "" : "  "+cost+" MP"));
            String name = names[i];
            skill.addActionListener(e -> submit(answer, name));
            skill.setEnabled(i==0 || battle.mp() >= cost);
            skill.setToolTipText((skill.isEnabled() ? "" : "蓝量不足 · ") + tips[i]);
            if (!skill.isEnabled()) skill.setBackground(new Color(0x35445A));
            actions.add(skill);
        }
        JButton use = button("使用道具","y");
        use.setEnabled(canUseItem && !items.isEmpty());
        use.setToolTipText(!canUseItem ? "本回合已使用道具" : items.isEmpty() ? "背包为空" : "使用道具后仍可攻击");
        use.setBackground(use.isEnabled() ? new Color(0xFFCD85) : new Color(0x35445A));
        actions.add(use);
    }

    private void options(String... labels) {
        for (int i=0; i<labels.length; i++) actions.add(button(labels[i], String.valueOf(i+1)));
    }

    // 每次 Scanner 请求新输入时，把这一轮的输出交给窗口，再等待玩家操作。
    private void play() {

        // Login 和 Fightgame 的 out.println 会先把文字写进内存，等下次请求输入时一起显示。
        var buffer = new ByteArrayOutputStream();
        var outputStream = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        // 为 Scanner 实现一个输入流，让按钮和弹窗也能像键盘一样提供一行文字。
        var inputStream = new InputStream() {
            private ByteArrayInputStream line = new ByteArrayInputStream(new byte[0]);
            public int read() throws IOException {
                byte[] one = new byte[1];
                read(one,0,1);
                return one[0] & 255;
            }
            public int read(byte[] dest,int offset,int length) throws IOException {
                if (length == 0) return 0;
                // 上一条答案已经读完，取出本轮输出。reset 只清空缓冲区，不删除窗口里的日志。
                if (line.available() == 0) {
                    String output = buffer.toString(StandardCharsets.UTF_8);
                    buffer.reset();
                    // 在游戏线程复制道具信息，避免界面线程直接遍历正在变化的背包。
                    var snapshot = session.inventory();
                    var state = session.battleState();
                    // 把界面更新排到 EDT。游戏线程随后等待，EDT 仍能处理玩家的操作。
                    SwingUtilities.invokeLater(() -> {
                        battle = state;
                        hud.updateState(state);
                        items = snapshot;
                        bag.setText("背包 · " + items.size());
                        prompt(output);
                    });
                    try {
                        // take 在没有答案时阻塞游戏线程。补上换行符，相当于输入后按回车，nextLine 才能读完。
                        line = new ByteArrayInputStream((answers.take()+"\n").getBytes(StandardCharsets.UTF_8));
                    } catch (InterruptedException e) {
                        throw new InterruptedIOException();
                    }
                }
                // Scanner 可能分多次请求字节，下面只返回本次请求的长度，剩余部分留给下一次读取。
                return line.read(dest,offset,length);
            }
        };
        try {
            // 控制台默认读写 System.in 和 System.out，窗口版改用上面创建的两个流，共用登录和战斗流程。
            session = new Login(new java.util.Scanner(inputStream, StandardCharsets.UTF_8), outputStream);
            session.start();
        } catch (RuntimeException e) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(frame,"游戏中断，请重新启动。\n"+e));
        }
    }
}
