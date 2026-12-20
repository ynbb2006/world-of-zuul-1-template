package cn.edu.whut.sept.zuul;

/** World of Zuul 的控制台入口。 */
public class Main {
    /** 工具类只提供程序入口，无须创建实例。 */
    private Main() {
    }

    /**
     * 启动一局校园探险。
     *
     * @param args 命令行参数，当前游戏不使用
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
