# World of Zuul 软件工程实践一报告

游戏刚开始时，玩家站在校门外，输入 `back` 会提示没有上一步。从实验室向西走，也有可能被传送到校门外。这时输入同样的 `back`，却应该回到实验室。两个场景的位置完全相同，区别在于玩家是怎么走到这里的。这也是实现多级返回和随机传送时需要一起考虑的问题。

[编译与运行](README.md) · [原版源码](https://github.com/ynbb2006/world-of-zuul-1-template/tree/9c688399fe804257567817fe9840b65fcbd81d23/src/cn/edu/whut/sept/zuul) · [改进版源码](src/cn/edu/whut/sept/zuul) · [运行对照](第五天.md)

## 1. 样例工程的代码结构

课程附件《c7-样例工程结构基本说明》图 7-1 展示了游戏的 5 个核心类。仓库中的 Java 工程还提供了单独的启动类 `Main`。从 `Main.main()` 开始，可以看到 6 个类如何配合。

### 1.1 原版 UML 类图

```mermaid
classDiagram
    direction TB
    class Main {
        +main(args) void$
    }
    class Game {
        -Room currentRoom
        -createRooms() void
        +play() void
        -processCommand(command) boolean
    }
    class Parser {
        +getCommand() Command
        +showCommands() void
    }
    class CommandWords {
        +isCommand(word) boolean
        +showAll() void
    }
    class Command {
        -String commandWord
        -String secondWord
        +isUnknown() boolean
    }
    class Room {
        -HashMap exits
        -String description
        +getExit(direction) Room
        +getLongDescription() String
    }
    Main ..> Game : 创建并启动
    Game --> Parser : 读取输入
    Game ..> Command : 处理
    Game --> Room : 当前位置
    Parser ..> Command : 创建
    Parser --> CommandWords : 校验命令词
```

为便于阅读，类图只列出主要成员，省略方法的参数类型。实线箭头表示持有对象引用，虚线箭头表示创建或使用，空心三角指向父类。

### 1.2 一条移动命令经过了哪些类

`Main` 创建 `Game` 后调用 `play()`。原版由 `Game.createRooms()` 建立 5 个地点和 8 个有向出口，把校门外设为起点。以第一次输入 `go south` 为例，可以沿着程序的执行顺序看清各个类的分工。

1. `Parser.getCommand()` 读入一行，取出 `go` 和 `south`，向 `CommandWords` 查询 `go` 是否有效。
2. `Parser` 创建 `Command`，把命令词和方向一起交给 `Game`。如果命令词无法识别，`Command` 的第一个字段为 `null`。
3. `Game.processCommand()` 判断命令词，调用 `goRoom()`。当前的 `Room` 按方向查询出口，`getExit("south")` 返回实验室对象。
4. `Game` 把 `currentRoom` 改为实验室，显示新位置及出口，继续等下一条命令。

这条路能走回去，是因为实验室另外登记了向北的出口。`setExit` 只建立一个方向的连接。原版地图和全部往返路线见[第一天的记录](第一天.md)。

## 2. 设计改进

### 2.1 让命令识别、帮助和执行共用一张表

原版的有效命令存在 `CommandWords` 的字符串数组里，执行逻辑则写在 `Game.processCommand()` 的多个条件分支里。例如，只把 `look` 放进数组，帮助里就能看到它，游戏却不会显示房间里的物品。每加一条命令都要记得同步修改两处。

现在由 [CommandWords](src/cn/edu/whut/sept/zuul/CommandWords.java) 用 `LinkedHashMap` 保存命令词和处理方法。保留登记顺序后，帮助列表的顺序也固定下来。

```java
register("go", Game::goRoom);
register("quit", Game::quit);
register("help", Game::printHelp);
register("look", Game::look);
register("back", Game::back);
```

[Parser](src/cn/edu/whut/sept/zuul/Parser.java) 和 [Game](src/cn/edu/whut/sept/zuul/Game.java) 共用这个对象。解析时检查表里有没有该词，显示帮助时依次列出键，执行时通过 `find` 取得 `Handler`。处理方法返回 `true` 时结束游戏，否则继续读下一条命令。以后增加命令，写好处理方法并登记即可，`processCommand()` 的分支数不会随之增加。

为验证这点，[CommandWordsTest](test/cn/edu/whut/sept/zuul/CommandWordsTest.java) 只在测试中登记了 `mark`。输入 `help` 后列表多出 `mark`，再输入 `mark gate`，处理方法收到了 `gate`。新建的默认命令表中没有 `mark`。

### 2.2 把地图移出 `Game`，让解析逻辑可以单独测试

[Campus.create()](src/cn/edu/whut/sept/zuul/Campus.java) 负责建立出口、放置物品、设置传送落点，最后返回起始房间。`Game` 只需从这个房间开始运行。测试单向出口时，可以直接传入一张只有校门和花园的小地图，不必修改整张校园地图。

`Parser.getCommand()` 负责读一行，`parse(String line)` 负责拆分。这样可以单独传入空行、`go` 或 `go east now`，检查解析结果。整局测试则把预先写好的输入交给 `Game`，收集每一步的输出，检查玩家最终到了哪里。

### 2.3 改进后的 UML 类图

```mermaid
classDiagram
    direction TB
    class Main {
        +main(args) void$
    }
    class Game {
        -Room currentRoom
        -Deque~Room~ history
        +play() void
        ~goRoom(command) boolean
        ~back(command) boolean
    }
    class Parser {
        +getCommand() Command
        +parse(line) Command
    }
    class Command {
        -String commandWord
        -String secondWord
    }
    class CommandWords {
        ~register(word, handler)
        ~find(word) Handler
    }
    class Handler {
        <<interface>>
        +execute(game, cmd) boolean
    }
    class Campus {
        ~create() Room$
    }
    class Room {
        -Map exits
        +getExit(direction) Room
        +addItem(item) void
        ~enter() Room
    }
    class Item {
        -String name
        -String description
        -int weightGrams
    }
    class TeleportRoom {
        -List destinations
        ~enter() Room
    }
    Main ..> Game : 启动
    Game --> Parser : 读入
    Game --> CommandWords : 查找
    Parser --> CommandWords : 校验
    Parser ..> Command : 创建
    Game ..> Command : 处理
    CommandWords --> "0..*" Handler : 登记
    Game ..> Campus : 创建地图
    Game --> Room : 位置与历史
    Campus ..> Room : 连接
    Room --> "0..*" Item : 存放
    Room <|-- TeleportRoom
```

原有 6 个类保留，新增 `Campus`、`Item` 和 `TeleportRoom`。图中的 `Handler` 是 `CommandWords` 内部的函数式接口。`Room` 新增的 `enter()` 把“走进哪个出口”和“最后停在哪个房间”分开了。

## 3. 功能实现

### 3.1 用 `look` 查看房间与物品

一次移动只显示房间和出口。输入 `look` 才会列出物品。从校门外向南走，在实验室输入 `look` 可以看到两件物品。

```text
You are in a computing lab.
Exits: east north west
Items:
  USB drive (15 g) - The label reads 'Zuul'.
  Lab notebook (320 g) - The admin office is east of the lab.
```

[Item](src/cn/edu/whut/sept/zuul/Item.java) 保存名称、描述和以克为单位的正整数重量。每个 [Room](src/cn/edu/whut/sept/zuul/Room.java) 有独立的物品列表，按加入顺序显示，同名物品也能共存。校园里的 5 件物品分布在 4 个地点，办公室特意留空，用于检查 `There are no items here.` 这条提示。连续查看不会改变物品顺序或移动历史。

### 3.2 用 `back` 逐步返回

`Game` 用 `ArrayDeque<Room>` 保存走过的房间。确认出口有效并取得落点后，先把出发房间压栈，再更新当前位置。`back` 弹出栈顶房间并直接回到那里。若返回时也把刚离开的房间压栈，连续两次 `back` 就会在两个地点之间来回走。

下表从一次新游戏开始，历史一栏最右边的地点是下一次返回的位置。

| 输入 | 执行后的位置 | 历史（栈底 → 栈顶） |
| --- | --- | --- |
| 开始游戏 | 校门外 | 空 |
| `go south` | 实验室 | 校门外 |
| `go east` | 办公室 | 校门外 → 实验室 |
| `go down`，没有这个出口 | 办公室 | 校门外 → 实验室 |
| `back` | 实验室 | 校门外 |
| `back` | 校门外 | 空 |
| `back` | 校门外，提示 `There is no previous room.` | 空 |

沿已有出口走回去仍是一次新的移动。例如 `go east` 之后执行 `go west`，人已经走回校门外，此时再输入 `back` 会回到阶梯教室。

### 3.3 经过传送房只记一步

实验室新增了向西的出口。沿这个出口走会进入 [TeleportRoom](src/cn/edu/whut/sept/zuul/TeleportRoom.java)。普通房间的 `enter()` 返回自身，传送房重写该方法，每次从校门外、阶梯教室、酒吧和办公室中随机选一个落点。校园地图排除了入口所在的实验室，传送房构造方法还会拒绝空列表和其他传送房，避免连续传送。

`Game.goRoom()` 在检查完方向和出口后，按下面的顺序更新位置。

```java
Room destination = entrance.enter();
history.push(currentRoom);
currentRoom = destination;
```

从实验室到酒吧只输入了一次 `go west`，所以栈里只多出实验室。返回时直接取出实验室，不再调用传送房的 `enter()`。开头两种情况的区别也由此得到了验证。刚开局时栈为空，传送到校门外时栈顶仍是实验室。

## 4. 测试与验收

在 Windows 11、JDK 23.0.2、Maven 3.9.9 下运行 `mvn clean test`。[pom.xml](pom.xml) 指定 Java 17 编译目标和 JUnit 5.11.4。7 个测试类共执行 **50 项测试，全部通过**，没有跳过的用例。

| 测试类 | 主要检查内容 | 通过数 |
| --- | --- | ---: |
| [ParserTest](test/cn/edu/whut/sept/zuul/ParserTest.java) | 空行、缺少参数、大小写、未知命令和多余单词 | 5 |
| [CommandWordsTest](test/cn/edu/whut/sept/zuul/CommandWordsTest.java) | 命令登记、重名、无效命令词和自定义地图 | 4 |
| [RoomTest](test/cn/edu/whut/sept/zuul/RoomTest.java) | 单向出口、替换出口、物品列表独立性和同名物品 | 6 |
| [ItemTest](test/cn/edu/whut/sept/zuul/ItemTest.java) | 物品字段、空白内容和非法重量 | 3 |
| [GameTest](test/cn/edu/whut/sept/zuul/GameTest.java) | 原有 8 个出口、异常输入、查看物品和退出 | 12 |
| [MovementTest](test/cn/edu/whut/sept/zuul/MovementTest.java) | 多级返回、返回后改走新路线、传送后继续移动 | 11 |
| [TeleportRoomTest](test/cn/edu/whut/sept/zuul/TeleportRoomTest.java) | 4 个落点、重复进入、无效落点和列表拷贝 | 9 |

直接多玩几次，很难保证每个落点都出现。`Campus.create()` 在游戏中使用随机数，在测试中可以传入选取下标的方法。`TeleportRoomTest` 依次指定 0、1、2、3，逐个核对落点。`MovementTest` 再单独指定校门外，验证玩家传送回起点后仍能返回实验室。

最后，分别在原版和改进版中输入[同样的 13 条命令](第五天.md)，走遍原来的 8 个有向出口。输出只在实验室的出口列表中多了 `west`，原有路线和错误提示都保留了。

## 5. 代码维护与后续改进

原版 `Game` 的类说明位于 `package` 声明之前。把说明移到类声明前，包的用途单独写进 [package-info.java](src/cn/edu/whut/sept/zuul/package-info.java)。在方法注释中说明参数、返回值和异常条件，在移动代码旁注明何时记录历史。用 Javadoc 生成包含私有成员的文档，检查通过。

开发时先为原版写回归测试，再改命令分派。加入物品和 `look` 后，测试从 19 项增加到 30 项。加入返回和传送后增至 50 项。

目前命令表可以自动列出命令词，但 `look` 和 `back` 的用法说明仍写在 `Game.printHelp()` 中。以后如果继续增加命令，可以在登记处理方法时一并登记用法，再让帮助方法按顺序输出，减少漏写说明的机会。
