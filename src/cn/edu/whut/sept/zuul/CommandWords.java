package cn.edu.whut.sept.zuul;

import java.io.PrintStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** 将命令词与处理方法一一对应，供输入校验、帮助提示和命令分派共用。 */
public final class CommandWords {
    /** 一条命令对应的操作。 */
    @FunctionalInterface
    interface Handler {
        /**
         * 在指定游戏中执行命令。
         *
         * @param game 接收命令的这一局游戏
         * @param command 玩家输入的命令及参数
         * @return 需要结束游戏时为 {@code true}
         */
        boolean execute(Game game, Command command);
    }

    /** 保留登记顺序，使帮助列表的顺序稳定。 */
    private final Map<String, Handler> handlers = new LinkedHashMap<>();

    /** 按帮助列表的显示顺序登记可用命令。 */
    public CommandWords() {
        register("go", Game::goRoom);
        register("quit", Game::quit);
        register("help", Game::printHelp);
        register("look", Game::look);
        register("back", Game::back);
    }

    /**
     * 增加命令，防止重名的命令悄悄替换原来的处理方法。
     *
     * @param word 单个命令词
     * @param handler 执行这条命令的方法
     * @throws IllegalArgumentException 命令词为空、包含空白字符或重复
     */
    void register(String word, Handler handler) {
        if (word == null || word.isEmpty() || word.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException("Invalid command word: " + word);
        }
        if (handlers.putIfAbsent(word, Objects.requireNonNull(handler)) != null) {
            throw new IllegalArgumentException("Duplicate command: " + word);
        }
    }

    /**
     * 检查玩家输入的第一个单词。
     *
     * @param word 待检查的单词，空行时为 {@code null}
     * @return 命令词已登记时为 {@code true}
     */
    public boolean isCommand(String word) {
        return handlers.containsKey(word);
    }

    /**
     * 查找命令对应的操作。
     *
     * @param word 解析后的命令词
     * @return 对应的处理方法，未知命令返回 {@code null}
     */
    Handler find(String word) {
        return handlers.get(word);
    }

    /** 在标准输出中列出命令词。 */
    public void showAll() {
        showAll(System.out);
    }

    /**
     * 按登记顺序列出命令，保留原版命令词之间的两个空格。
     *
     * @param output 接收命令列表的输出流
     */
    void showAll(PrintStream output) {
        for (String word : handlers.keySet()) {
            output.print(word + "  ");
        }
        output.println();
    }
}
