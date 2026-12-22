package cn.edu.whut.sept.zuul;

import java.util.List;
import java.util.Objects;
import java.util.function.IntUnaryOperator;

/** 玩家进入后会立即离开，只能传送到普通房间。 */
final class TeleportRoom extends Room {
    /** 固定可选地点，避免地图建好后外部列表的变化影响传送。 */
    private final List<Room> destinations;

    /** 根据候选数量选出一个下标，每次进入时重新选择。 */
    private final IntUnaryOperator chooseIndex;

    /**
     * 创建传送房。游戏使用随机选择，测试可以指定下标来复现某条路线。
     *
     * @param destinations 可以到达的普通房间
     * @param chooseIndex 输入候选数量，返回从零开始且小于该数量的下标
     * @throws IllegalArgumentException 没有候选房间，或目标中包含传送房
     */
    TeleportRoom(List<Room> destinations, IntUnaryOperator chooseIndex) {
        super("in the teleport room");
        this.destinations = List.copyOf(destinations);
        if (this.destinations.isEmpty()) {
            throw new IllegalArgumentException("A teleport room needs a destination.");
        }
        for (Room destination : this.destinations) {
            if (destination instanceof TeleportRoom) {
                throw new IllegalArgumentException("A teleport room cannot lead to another teleport room.");
            }
        }
        this.chooseIndex = Objects.requireNonNull(chooseIndex);
    }

    /**
     * 进入时只选一次目的地，不再触发下一次传送。
     *
     * @return 玩家落脚的普通房间
     */
    @Override
    Room enter() {
        return destinations.get(chooseIndex.applyAsInt(destinations.size()));
    }
}
