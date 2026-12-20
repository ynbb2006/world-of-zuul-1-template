package cn.edu.whut.sept.zuul;

/** 保存一次输入中识别出的命令词和可选参数。 */
public class Command {
    /** 已识别的命令词，空行或未知命令记为 {@code null}。 */
    private final String commandWord;

    /** 命令后的第一个参数，未提供时为 {@code null}。 */
    private final String secondWord;

    /**
     * 保存解析结果。命令是否有效与是否提供参数分别判断。
     *
     * @param commandWord 已识别的命令词，未识别时为 {@code null}
     * @param secondWord 第二个单词，缺省时为 {@code null}
     */
    public Command(String commandWord, String secondWord) {
        this.commandWord = commandWord;
        this.secondWord = secondWord;
    }

    /**
     * 取得命令词。
     *
     * @return 命令词，未识别时为 {@code null}
     */
    public String getCommandWord() {
        return commandWord;
    }

    /**
     * 取得命令的参数，例如 {@code go east} 中的 {@code east}。
     *
     * @return 第二个单词，缺省时为 {@code null}
     */
    public String getSecondWord() {
        return secondWord;
    }

    /**
     * 判断输入是否未能匹配命令。
     *
     * @return 空行或命令词无效时为 {@code true}
     */
    public boolean isUnknown() {
        return commandWord == null;
    }

    /**
     * 判断玩家是否提供了参数。
     *
     * @return 存在第二个单词时为 {@code true}
     */
    public boolean hasSecondWord() {
        return secondWord != null;
    }
}
