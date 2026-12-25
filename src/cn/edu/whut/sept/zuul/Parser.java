package cn.edu.whut.sept.zuul;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Scanner;

/** 按行读取玩家输入，将前两个单词解析为命令词和参数。 */
public class Parser {
    /** 用于校验命令和显示帮助的命令表。 */
    private final CommandWords commands;

    /** 每局游戏复用一个读取器，避免丢失已经缓冲的输入。 */
    private final Scanner reader;

    /** 显示输入提示符和命令列表的输出流。 */
    private final PrintStream output;

    /** 使用默认命令表和标准控制台。 */
    public Parser() {
        this(new CommandWords(), System.in, System.out);
    }

    /**
     * 使用游戏提供的命令表和输入输出流。流的生命周期由调用者管理。
     *
     * @param commands 游戏使用的命令表
     * @param input 玩家输入
     * @param output 提示符和命令列表的输出位置
     */
    Parser(CommandWords commands, InputStream input, PrintStream output) {
        this.commands = commands;
        reader = new Scanner(input);
        this.output = output;
    }

    /**
     * 显示提示符并读取一行。
     *
     * @return 有输入时返回解析结果，只有输入流结束时才返回 {@code null}
     */
    public Command getCommand() {
        output.print("> ");
        // 空行也是一次输入，仍须交给 parse 处理。
        return reader.hasNextLine() ? parse(reader.nextLine()) : null;
    }

    /**
     * 解析单行文本。命令词区分大小写，第二个单词之后的内容忽略。
     *
     * @param line 一行玩家输入
     * @return 解析结果，空行和无效输入均返回未知命令
     */
    public Command parse(String line) {
        try (Scanner words = new Scanner(line)) {
            String first = words.hasNext() ? words.next() : null;
            String second = words.hasNext() ? words.next() : null;
            return new Command(commands.isCommand(first) ? first : null, second);
        }
    }

    /** 显示本局可以使用的命令。 */
    public void showCommands() {
        commands.showAll(output);
    }
}
