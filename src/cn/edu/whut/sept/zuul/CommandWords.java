package cn.edu.whut.sept.zuul;

import java.io.PrintStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** 将命令词、用法和处理方法一起登记，供输入校验、帮助提示和命令分派共用。 */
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

    /**
     * 一条命令的说明和操作，重名登记失败时两者都应保持不变。
     *
     * @param usage 玩家查询这条命令时看到的说明
     * @param handler 实际执行的方法
     */
    private record Entry(String usage, Handler handler) {
    }

    /** 保留登记顺序，使帮助列表的顺序稳定。 */
    private final Map<String, Entry> entries = new LinkedHashMap<>();

    /** 按帮助列表的显示顺序登记可用命令。 */
    public CommandWords() {
        register("go", "Type 'go <direction>' to move through an exit, e.g. 'go south'.", Game::goRoom);
        register("quit", "Type 'quit' to end the game.", Game::quit);
        register("help", "Type 'help <command>' to show how to use one command.", Game::printHelp);
        register("look", "Type 'look' to see the room, its exits and any items.", Game::look);
        register("back", "Type 'back' to retrace your steps, one room at a time.", Game::back);
    }

    /**
     * 登记命令，防止后来的同名命令替换已有的帮助和处理方法。
     *
     * @param word 单个命令词
     * @param usage 一行用法说明
     * @param handler 执行这条命令的方法
     * @throws IllegalArgumentException 命令词无效、重复或用法为空
     * @throws NullPointerException 未提供处理方法
     */
    void register(String word, String usage, Handler handler) {
        if (word == null || word.isEmpty() || word.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException("Invalid command word: " + word);
        }
        if (usage == null || usage.isBlank()) {
            throw new IllegalArgumentException("Missing usage for " + word);
        }
        Entry entry = new Entry(usage, Objects.requireNonNull(handler));
        if (entries.putIfAbsent(word, entry) != null) {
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
        return entries.containsKey(word);
    }

    /**
     * 查找命令对应的操作。
     *
     * @param word 解析后的命令词
     * @return 对应的处理方法，未知命令返回 {@code null}
     */
    Handler find(String word) {
        Entry entry = entries.get(word);
        return entry == null ? null : entry.handler();
    }

    /**
     * 只查询用法，不执行玩家询问的命令。
     *
     * @param word 要查询的命令词
     * @return 已登记的用法，或提示玩家查看完整命令列表的消息
     */
    String usageFor(String word) {
        Entry entry = entries.get(word);
        return entry == null ? "No help for '" + word + "'. Type 'help' to list commands." : entry.usage();
    }

    /**
     * 按照命令列表的顺序输出每条命令的用法。
     *
     * @param output 接收用法说明的输出流
     */
    void showUsages(PrintStream output) {
        for (Entry entry : entries.values()) {
            output.println(entry.usage());
        }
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
        for (String word : entries.keySet()) {
            output.print(word + "  ");
        }
        output.println();
    }
}
