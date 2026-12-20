package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/** 按行读取玩家输入，将前两个单词解析为命令词和参数。 */
public class Parser {
    /** 用于校验命令和显示帮助的命令表。 */
    private final CommandWords commands;

    /** 游戏期间复用同一个读取器，避免丢失已经缓冲的输入。 */
    private final Scanner reader;

    /** 从标准输入读取命令。 */
    public Parser() {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 显示提示符并读取一行。命令词区分大小写，第二个单词之后的内容忽略。
     *
     * @return 本轮命令，空行和无效输入均返回未知命令
     */
    public Command getCommand() {
        System.out.print("> ");
        String inputLine = reader.nextLine();
        try (Scanner words = new Scanner(inputLine)) {
            String first = words.hasNext() ? words.next() : null;
            String second = words.hasNext() ? words.next() : null;
            return new Command(commands.isCommand(first) ? first : null, second);
        }
    }

    /** 列出当前可识别的命令，供帮助提示使用。 */
    public void showCommands() {
        commands.showAll();
    }
}
