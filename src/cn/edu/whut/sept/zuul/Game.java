package cn.edu.whut.sept.zuul;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 控制一局校园探险，记录玩家的位置并处理输入的命令。
 * 从校门外出发，输入 {@code help} 可查看命令，输入 {@code quit} 结束游戏。
 *
 * @author Michael Kölling and David J. Barnes
 */
public class Game {
    /** 命令校验、帮助和执行共用的登记表。 */
    private final CommandWords commands;

    /** 读取并解析玩家输入。 */
    private final Parser parser;

    /** 本局游戏的输出位置。 */
    private final PrintStream output;

    /** 每次成功移动前的位置，最近离开的房间排在栈顶。 */
    private final Deque<Room> history = new ArrayDeque<>();

    /** 玩家所在的房间。 */
    private Room currentRoom;

    /** 在标准控制台开始一局校园探险。 */
    public Game() {
        this(Campus.create(), new CommandWords(), System.in, System.out);
    }

    /**
     * 指定游戏起点和交互方式，便于用小地图验证移动规则。
     *
     * @param start 玩家出发的房间
     * @param commands 本局可用的命令
     * @param input 玩家输入
     * @param output 游戏提示和执行结果的输出位置
     */
    Game(Room start, CommandWords commands, InputStream input, PrintStream output) {
        currentRoom = start;
        this.commands = commands;
        this.output = output;
        parser = new Parser(commands, input, output);
    }

    /** 显示起点，收到退出命令或读到输入末尾时结束游戏。 */
    public void play() {
        printWelcome();
        while (true) {
            Command command = parser.getCommand();
            if (command == null || processCommand(command)) {
                break;
            }
        }
        output.println("Thank you for playing.  Good bye.");
    }

    /** 显示游戏介绍、求助方式和起点的出口。 */
    private void printWelcome() {
        output.println();
        output.println("Welcome to the World of Zuul!");
        output.println("World of Zuul is a new, incredibly boring adventure game.");
        output.println("Type 'help' if you need help.");
        output.println();
        output.println(currentRoom.getLongDescription());
    }

    /**
     * 查找命令的处理方法。找不到时只提示错误，继续等待输入。
     *
     * @param command 本轮解析出的命令
     * @return 玩家要求退出时为 {@code true}
     */
    private boolean processCommand(Command command) {
        CommandWords.Handler handler = commands.find(command.getCommandWord());
        if (handler == null) {
            output.println("I don't know what you mean...");
            return false;
        }
        return handler.execute(this, command);
    }

    /**
     * 执行 {@code help}，列出所有命令或显示指定命令的用法。
     *
     * @param command 帮助命令，第二个单词指定要查询的命令
     * @return 始终为 {@code false}，继续游戏
     */
    boolean printHelp(Command command) {
        if (command.hasSecondWord()) {
            output.println(commands.usageFor(command.getSecondWord()));
            return false;
        }

        output.println("You are lost. You are alone. You wander");
        output.println("around at the university.");
        output.println();
        output.println("Your command words are:");
        parser.showCommands();
        commands.showUsages(output);
        output.println("Go west from the computing lab to try the teleport room.");
        return false;
    }

    /**
     * 查看当前房间的描述、出口和物品，保持玩家位置不变。
     *
     * @param command 查看命令，不接受额外参数
     * @return 始终为 {@code false}，继续游戏
     */
    boolean look(Command command) {
        if (command.hasSecondWord()) {
            output.println("Type 'look' without any arguments.");
            return false;
        }

        output.println(currentRoom.getLongDescription());
        output.println(currentRoom.getItemDescription());
        return false;
    }

    /**
     * 执行 {@code go}，尝试沿给定方向移动。
     *
     * @param command 包含移动方向的命令
     * @return 始终为 {@code false}，继续游戏
     */
    boolean goRoom(Command command) {
        if (!command.hasSecondWord()) {
            output.println("Go where?");
            return false;
        }

        Room entrance = currentRoom.getExit(command.getSecondWord());
        if (entrance == null) {
            output.println("There is no door!");
            return false;
        }

        // 进入传送房和抵达落点算一次移动，只保存进门前的位置。
        Room destination = entrance.enter();
        history.push(currentRoom);
        currentRoom = destination;
        if (destination != entrance) {
            output.println("You enter the teleport room. A flash of light carries you away!");
        }
        output.println(currentRoom.getLongDescription());
        return false;
    }

    /**
     * 返回最近一次成功移动前的房间，不要求原路有反向出口。
     *
     * @param command 返回命令，不接受额外参数
     * @return 始终为 {@code false}，继续游戏
     */
    boolean back(Command command) {
        if (command.hasSecondWord()) {
            output.println("Type 'back' without any arguments.");
            return false;
        }
        if (history.isEmpty()) {
            output.println("There is no previous room.");
            return false;
        }

        // 返回只弹出旧位置。若再把当前位置压栈，就会在两个房间之间来回切换。
        currentRoom = history.pop();
        output.println(currentRoom.getLongDescription());
        return false;
    }

    /**
     * 检查退出请求，避免将带有额外参数的输入当作确认退出。
     *
     * @param command 退出命令
     * @return 仅输入 {@code quit} 时为 {@code true}
     */
    boolean quit(Command command) {
        if (command.hasSecondWord()) {
            output.println("Quit what?");
            return false;
        }
        return true;
    }
}
