package cn.edu.whut.sept.zuul;

/** 房间里的一件物品，创建后名称、描述和重量保持不变。 */
public final class Item {
    /** 物品在列表中显示的名称。 */
    private final String name;

    /** 玩家查看物品时读到的说明。 */
    private final String description;

    /** 重量统一按克记录。 */
    private final int weightGrams;

    /**
     * 创建一件可以放进房间的物品。
     *
     * @param name 物品名称
     * @param description 物品描述
     * @param weightGrams 重量，单位为克
     * @throws IllegalArgumentException 名称或描述为空白，或重量不为正数
     */
    public Item(String name, String description, int weightGrams) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name must not be blank.");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Item description must not be blank.");
        }
        if (weightGrams <= 0) {
            throw new IllegalArgumentException("Item weight must be positive.");
        }
        this.name = name.strip();
        this.description = description.strip();
        this.weightGrams = weightGrams;
    }

    /**
     * 取得物品名称。
     *
     * @return 列表中显示的名称
     */
    public String getName() {
        return name;
    }

    /**
     * 取得物品的详细说明。
     *
     * @return 玩家查看时读到的描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * 取得物品重量。
     *
     * @return 以克为单位的重量
     */
    public int getWeightGrams() {
        return weightGrams;
    }
}
