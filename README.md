# FightGame · 文字格斗游戏

FightGame 是一个用 Java 编写的单人回合制格斗游戏。可以在 Swing 窗口里点击按钮，也可以在控制台输入数字。两个入口共用同一套登录、战斗和背包规则，只依赖 JDK。

## 快速开始

在 IntelliJ IDEA 中打开项目根目录，选择 JDK 25 或更高版本，语言级别设为 SDK 默认值。项目使用 JDK 27 测试。如果 IDEA 没有识别源码目录，右键 `src`，选择 **Mark Directory as → Sources Root**。

- **窗口版**　运行 [DesktopGame.java](src/DesktopGame.java)，点击「注册」创建测试账号，再登录。
- **控制台版**　运行 [App.java](src/App.java)。主菜单输入 `2` 注册、`1` 登录、`3` 退出，每次输入后按回车。

也可以在项目根目录打开 PowerShell，先编译，再任选一个入口运行。

```powershell
javac -encoding UTF-8 -sourcepath src -d out/classes src/App.java src/DesktopGame.java
java -cp out/classes DesktopGame
```

要运行控制台版，用 `java -cp out/classes App` 替换最后一行。

> 本项目的账号系统仅用于练习。窗口填写密码时可见明文，请使用虚构的测试密码。账号只保存在内存中，关闭程序后清空。每次开局都会创建新角色，背包和战斗进度不跨局保留。

## 第一场战斗

登录后，先把 20 点属性点分给生命值、攻击力和防御力。每回合先决定是否使用回血道具，再选择行动。使用道具不会占用出手机会。

| 行动 | 消耗 | 效果 |
| --- | --- | --- |
| 1 · 普通攻击 | 无 | 按攻击力和敌方防御结算伤害 |
| 2 · 强力一击 | 10 MP | 先将攻击力乘以 1.8 并取整，再结算防御 |
| 3 · 生命汲取 | 10 MP | 恢复 0～20 HP，不超过生命上限 |

初始蓝量为 100 MP。蓝量不足时可以重新选择行动。每次获胜后恢复 20～40 HP 和最大蓝量的 30%，均不超过上限。每场胜利有 30% 的基础概率获得道具，连续两场没有掉落时，第三场胜利必得。下一场开始前敌人会变强，玩家每累计三胜也会提升属性。

## 点一次「强力一击」，程序做了什么？

从熟悉的 `Scanner.nextLine()` 开始看最简单。在控制台里，玩家输入 `2` 并回车。在窗口里，按钮把同样的内容交给一个自定义输入流。两条路径都会让游戏读到字符串 `"2"`。

```text
窗口线程（Swing EDT）                         游戏线程
显示「强力一击」按钮                         Scanner.nextLine() 等待输入
        │                                           │
点击 → submit("2", "强力一击")                       │
        └── answers.add("2") ──────────→ answers.take() 取出 "2"
                                                    │
                                           输入流补上换行符
                                                    ↓
                                           Fightgame.playerTurn
                                                    ↓
                                           BattleService.playerTurn
                                                    ↓
                                           扣蓝、计算伤害、更新角色
                                                    ↓
更新日志和按钮 ←── SwingUtilities.invokeLater ── 下次读取输入时送出提示
```

### 1. 谁在等按钮被点击？

[DesktopGame](src/DesktopGame.java) 用 `SwingUtilities.invokeLater` 安排窗口创建工作。Swing 的事件派发线程（EDT）负责处理鼠标、键盘和重绘。[GameFrame.open](src/com/lml/ui/GameFrame.java) 创建窗口后，另开一个游戏线程执行 `play()`。这样即使游戏正在等答案，窗口也能响应点击。

### 2. 按钮如何调用 Java 方法？

在 `GameFrame.button` 里可以看到这行代码。

```java
b.addActionListener(e -> submit(value, label));
```

`addActionListener` 注册点击时要做的事。箭头左边的 `e` 是点击事件，右边的方法在点击发生时才执行。以第二个技能按钮为例，`value` 是给游戏的编号 `"2"`，`label` 是给玩家看的文字「强力一击」。

`submit` 把答案放进容量为 1 的阻塞队列。游戏线程在 `answers.take()` 等待，拿到答案后补上换行符，交给 `Scanner`。登录弹窗使用同一个方法，写法是 `this::submit`。弹窗确认时通过 `submit.accept(...)` 调用它。

### 3. 谁负责扣蓝和刷新界面？

[Fightgame.playerTurn](src/com/lml/ui/Fightgame.java) 读取选项，交给 [BattleService.playerTurn](src/com/lml/service/BattleService.java) 结算。业务方法更新角色并返回结果，`Fightgame` 再把提示写到 `out`。

窗口版的 `out` 连接到内存缓冲区。游戏下一次请求输入时，`GameFrame.play` 取出这批文字和背包快照，通过 `invokeLater` 让界面线程执行 `prompt`。旧日志保留在 [BattlePanel](src/com/lml/ui/BattlePanel.java) 中，底部操作区按最新提示重新生成。

**改提示词时要注意**　`prompt` 根据最后一行文字判断该显示哪些控件。例如「选择行动」对应三个技能按钮。修改提示词或调整选项顺序时，要同步检查 `GameFrame.prompt` 和 `options`，否则窗口可能显示错误的控件或提交错误的编号。

## 代码导航

| 想修改的内容 | 从这里开始 |
| --- | --- |
| 角色属性、生命值和蓝量 | [Role](src/com/lml/domain/Role.java)、[Herocharacter](src/com/lml/domain/Herocharacter.java) |
| 登录校验、技能结算、背包掉落 | [LoginService](src/com/lml/service/LoginService.java)、[BattleService](src/com/lml/service/BattleService.java)、[InventoryService](src/com/lml/service/InventoryService.java) |
| 登录流程、战斗回合 | [Login](src/com/lml/ui/Login.java)、[Fightgame](src/com/lml/ui/Fightgame.java) |
| 输入弹窗、背包窗口、按钮样式 | [LoginDialog](src/com/lml/ui/LoginDialog.java)、[BackpackDialog](src/com/lml/ui/BackpackDialog.java)、[GameTheme](src/com/lml/ui/GameTheme.java) |
| 初始蓝量、技能消耗、回蓝比例、保底场数 | [GameConfig](src/com/lml/util/GameConfig.java) |

更多说明见[项目结构](docs/项目结构.md)和[原始需求文档](docs/格斗游戏需求文档.md)。需求文档保留了早期扣血的示例，当前版本释放技能消耗 MP。

## 回归测试

在项目根目录运行以下命令。`-ea` 用于启用 Java 断言，最后出现 `PASS` 表示测试通过。[测试代码](tests/com/lml/ui/GameRegressionTest.java) 使用固定输入和随机种子，覆盖账号锁定、技能消耗、道具使用和掉落等规则。窗口布局与点击操作仍需单独检查。

```powershell
javac -encoding UTF-8 -sourcepath src -d out/check src/App.java src/DesktopGame.java tests/com/lml/ui/GameRegressionTest.java
java -ea -cp out/check com.lml.ui.GameRegressionTest
```

## Windows 打包

确保 PowerShell 能找到同一套 JDK 中的 `javac`、`jar` 和 `jpackage`，在项目根目录执行 [build.ps1](build.ps1)。

```powershell
.\build.ps1
```

完成后双击 `out/FightGame/FightGame.exe`。分发时请一起压缩整个 `FightGame` 目录，保留同级的 `app` 和 `runtime` 文件夹。接收者解压后可直接运行，无需单独安装 Java。
