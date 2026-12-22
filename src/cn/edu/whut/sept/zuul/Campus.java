package cn.edu.whut.sept.zuul;

import java.util.List;
import java.util.function.IntUnaryOperator;
import java.util.random.RandomGenerator;

/** 每局创建五个普通地点和一间传送房，所有路线从校门外出发。 */
final class Campus {
    /** 地图只通过创建方法构建。 */
    private Campus() {
    }

    /**
     * 连接校园中的各个房间，并放置初始物品。
     *
     * @return 玩家出发的校门外，沿出口可到达其余地点
     */
    static Room create() {
        return create(RandomGenerator.getDefault()::nextInt);
    }

    /**
     * 使用指定的选点方式构建地图，便于逐个验证传送出口。
     *
     * @param chooseIndex 根据候选房间数量选择下标
     * @return 游戏起点
     */
    static Room create(IntUnaryOperator chooseIndex) {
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

        // 传送房只能从实验室进入，落点排除实验室和传送房本身。
        List<Room> destinations = List.of(outside, theater, pub, office);
        lab.setExit("west", new TeleportRoom(destinations, chooseIndex));

        // 校门口的地图和实验室的笔记给出了通往办公室的两段路线。
        outside.addItem(new Item("Campus map", "The computing lab is south of the main entrance.", 40));
        theater.addItem(new Item("Chalk", "A short stick of blue chalk.", 12));
        pub.addItem(new Item("Coffee mug", "The university crest is printed on the side.", 280));
        lab.addItem(new Item("USB drive", "The label reads 'Zuul'.", 15));
        lab.addItem(new Item("Lab notebook", "The admin office is east of the lab.", 320));

        return outside;
    }
}
