package cn.edu.whut.sept.zuul;

/** 保存玩家可输入的命令词，供解析输入和显示帮助时使用。 */
public class CommandWords {
    /** 按帮助文本的显示顺序排列。 */
    private static final String[] VALID_COMMANDS = {"go", "quit", "help"};

    /** 使用游戏预设的命令词。 */
    public CommandWords() {
    }

    /**
     * 检查玩家输入的第一个单词。
     *
     * @param word 待检查的单词，空行时为 {@code null}
     * @return 单词与某条命令完全匹配时为 {@code true}
     */
    public boolean isCommand(String word) {
        for (String command : VALID_COMMANDS) {
            if (command.equals(word)) {
                return true;
            }
        }
        return false;
    }

    /** 在一行中打印命令词，每个命令词后保留两个空格。 */
    public void showAll() {
        for (String command : VALID_COMMANDS) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
