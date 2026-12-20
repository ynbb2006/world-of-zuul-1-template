package cn.edu.whut.sept.zuul;

/**
 * 控制一局校园探险，记录玩家的位置并处理输入的命令。
 * 从校门外出发，输入 {@code help} 可查看命令，输入 {@code quit} 结束游戏。
 *
 * @author Michael Kölling and David J. Barnes
 */
public class Game {
    /** 读取玩家输入并检查命令词。 */
    private final Parser parser;

    /** 玩家所在的房间。 */
    private Room currentRoom;

    /** 创建校园地图，并准备从控制台读取玩家的第一条命令。 */
    public Game() {
        createRooms();
        parser = new Parser();
    }

    /** 连接校园中的五个地点，并把起点设在校门外。 */
    private void createRooms() {
        Room outside = new Room("outside the main entrance of the university");
        Room theater = new Room("in a lecture theater");
        Room pub = new Room("in the campus pub");
        Room lab = new Room("in a computing lab");
        Room office = new Room("in the computing admin office");

        // 出口是单向的，去程和回程需要分别设置。
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);
        theater.setExit("west", outside);
        pub.setExit("east", outside);
        lab.setExit("north", outside);
        lab.setExit("east", office);
        office.setExit("west", lab);

        currentRoom = outside;
    }

    /** 显示起点，逐条处理玩家输入，直到收到有效的退出命令。 */
    public void play() {
        printWelcome();
        boolean finished = false;
        while (!finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /** 显示游戏介绍、求助方式和起点的出口。 */
    private void printWelcome() {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 分派一条命令，未知命令只提示错误。
     *
     * @param command 本轮解析出的命令
     * @return 玩家要求退出时为 {@code true}
     */
    private boolean processCommand(Command command) {
        if (command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        String commandWord = command.getCommandWord();
        if (commandWord.equals("help")) {
            printHelp();
        } else if (commandWord.equals("go")) {
            goRoom(command);
        } else if (commandWord.equals("quit")) {
            return quit(command);
        }
        return false;
    }

    /** 显示游戏背景和所有可用命令。 */
    private void printHelp() {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 尝试沿给定方向移动。缺少方向或没有出口时，玩家停留在原地。
     *
     * @param command 包含移动方向的命令
     */
    private void goRoom(Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Go where?");
            return;
        }
        Room nextRoom = currentRoom.getExit(command.getSecondWord());
        if (nextRoom == null) {
            System.out.println("There is no door!");
        } else {
            currentRoom = nextRoom;
            System.out.println(currentRoom.getLongDescription());
        }
    }

    /**
     * 检查退出请求，避免将带有额外参数的输入当作确认退出。
     *
     * @param command 退出命令
     * @return 仅输入 {@code quit} 时为 {@code true}
     */
    private boolean quit(Command command) {
        if (command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        return true;
    }
}
