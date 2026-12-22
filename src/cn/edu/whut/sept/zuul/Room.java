package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** 地图中的一个地点，记录位置描述、各方向的出口和房间里的物品。 */
public class Room {
    /** 接在控制台提示语 “You are” 后的位置描述。 */
    private final String description;

    /** 每个方向至多对应一个相邻房间。 */
    private final Map<String, Room> exits = new HashMap<>();

    /** 每个房间各存一份列表，允许同名物品按放入顺序出现。 */
    private final List<Item> items = new ArrayList<>();

    /**
     * 创建一个尚未设置出口的房间。
     *
     * @param description 位置描述，不含末尾句号
     */
    public Room(String description) {
        this.description = description;
    }

    /**
     * 设置一个单向出口。要允许原路返回，需在对面房间另设出口。
     *
     * @param direction 移动方向
     * @param neighbor 该方向通往的房间，替换原有目的地
     */
    public void setExit(String direction, Room neighbor) {
        exits.put(direction, neighbor);
    }

    /**
     * 取得不含出口信息的位置描述。
     *
     * @return 创建房间时提供的描述
     */
    public String getShortDescription() {
        return description;
    }

    /**
     * 生成玩家进入房间时看到的两行文字。
     *
     * @return 当前位置及可用出口
     */
    public String getLongDescription() {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 列出可以使用的方向。
     *
     * @return 以 {@code Exits:} 开头的方向列表，无出口时只显示前缀
     */
    private String getExitString() {
        StringBuilder result = new StringBuilder("Exits:");
        for (String direction : exits.keySet()) {
            result.append(' ').append(direction);
        }
        return result.toString();
    }

    /**
     * 查找指定方向的目的地，不改变玩家的位置。
     *
     * @param direction 准备前往的方向
     * @return 相邻房间，该方向没有出口时为 {@code null}
     */
    public Room getExit(String direction) {
        return exits.get(direction);
    }

    /**
     * 确定玩家走进这个房间后的停留位置。普通房间不会再改变玩家的位置。
     *
     * @return 玩家实际抵达的房间
     */
    Room enter() {
        return this;
    }

    /**
     * 将一件物品放入当前房间。
     *
     * @param item 要放入的物品
     * @throws NullPointerException 传入的物品为 {@code null}
     */
    public void addItem(Item item) {
        items.add(Objects.requireNonNull(item, "item"));
    }

    /**
     * 按放入顺序列出物品。查看不会取走物品，也不会改变排列顺序。
     *
     * @return 每件物品的名称、重量和描述，没有物品时返回空房间提示
     */
    public String getItemDescription() {
        if (items.isEmpty()) {
            return "There are no items here.";
        }

        StringBuilder result = new StringBuilder("Items:");
        for (Item item : items) {
            result.append("\n  ").append(item.getName())
                    .append(" (").append(item.getWeightGrams()).append(" g) - ")
                    .append(item.getDescription());
        }
        return result.toString();
    }
}


