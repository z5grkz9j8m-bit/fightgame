import com.lml.ui.GameFrame;
import javax.swing.SwingUtilities;

/** Windows 桌面启动入口，保留原打包类名。 */
public class DesktopGame {
    public static void main(String[] args) {
        // Swing 用事件派发线程（EDT）绘制窗口、处理点击。invokeLater 把创建界面的任务交给它。
        SwingUtilities.invokeLater(() -> new GameFrame().open());
    }
}
