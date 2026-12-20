package cn.edu.whut.sept.zuul;

/** 创建校园的五个地点和八个有向出口。每局游戏使用独立的一张地图。 */
final class Campus {
    /** 地图只通过创建方法构建。 */
    private Campus() {
    }

    /**
     * 创建并连接校园中的各个房间。
     *
     * @return 玩家出发的校门外，沿出口可到达其余地点
     */
    static Room create() {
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

        return outside;
    }
}
