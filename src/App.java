import com.lml.ui.Fightgame;
import com.lml.ui.Login;

public class App {
    static void main() {
        //启动类
        //只负责启动程序
        /*Login login = new Login();
        login.start();*/
        Fightgame fightgame = new Fightgame();
        fightgame.gameStart("lai");

    }
}
