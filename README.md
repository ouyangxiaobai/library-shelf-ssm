# 图书管理系统 · 借出一本书，分类饼图为什么没变？

[99源码网 · 系统介绍](https://ym.maptoface.com/archives/59252) ｜ 仓库免费提供 SSM 源码、六张空表、虚构样例、运行截图和可重复执行的统计实验。官网其他服务单独列出。

管理员可以维护图书、分类、读者、借阅记录、公告和管理员账号，也能查看统计分析。读者进入自己的菜单后可以浏览公告和查询图书。本项目使用 Spring MVC、MyBatis、JSP、Layui 和 ECharts。

## 登录与菜单

![原版登录页，管理员和读者共用入口](docs/login.jpg)

登录页通过 /verifyCode 获取验证码。LoginController 根据所选角色调用对应服务，登录成功后写入会话。index.jsp 根据角色加载 api/init.json 或 api/init2.json。新增菜单时，先确认修改了正确的角色配置。

![原项目统计分析页面](docs/stat.jpg)

原版截图展示页面布局。公开版没有原始人员、借阅记录或管理员凭据。下面三张图使用 demo.sql 的模拟数据，与原版截图的分类名称和比例不同。

## 不用安装数据库也能复现

在仓库根目录使用 JDK 21、Maven 3.9 运行以下命令。首次执行需要下载依赖。

~~~sh
mvn -B -ntp "-Dmaven.compiler.proc=none" clean package
~~~

构建会执行 src/test/java/ShelfTest.java。测试在 H2 的 MySQL 兼容模式下创建必要字段，导入 demo.sql，调用原项目的 StatisticsController、BookInfoServiceImpl 和 BookInfoMapper.xml。每次修改后清空 MyBatis 会话缓存，再从返回模型的 list 属性取回结果。只运行这一项可以用 mvn -Dtest=ShelfTest test。

### 第一轮，三个分类只有两组数据

![文学两本，科学一本，历史没有图书](docs/1.png)

分类表里有文学、科学、历史。查询从 book_info 开始，按 type_id 分组。历史没有对应的图书行，因此不会出现数量为零的历史分组。

### 第二轮，只改借阅状态

![晴窗已借出，分类比例不变](docs/2.png)

把《晴窗》的 status 从 0 改成 1，文学仍是两本。原查询统计 book.id 的数量，没有过滤已借出记录。这个数字表示按分类登记的馆藏量，不能直接当作可借数量。

### 第三轮，只改所属分类

![晴窗调入历史，三个分类各一本](docs/3.png)

保留借出状态，把《晴窗》的 type_id 从 1 调到 3。文学、科学、历史各一本。若想同时展示空分类和可借数量，可以从 type_info 出发，将可借条件放在连接条件中，并用 COUNT(book.id) 忽略未匹配的空行。

## 在本机部署

1. 准备独立的 MySQL 8 测试实例和 Tomcat 9。项目使用 javax.servlet。构建环境已验证 JDK 21，运行老版本 Spring 时建议使用隔离的 JDK 8 或 11 环境。
2. 从仓库根目录启动 mysql 客户端，使用 UTF-8 编码。在新库执行以下命令。schema.sql 创建 admin、book_info、lend_list、notice、reader_info 和 type_info。demo.sql 只需导入一次。

~~~sql
CREATE DATABASE library_demo CHARACTER SET utf8mb4;
USE library_demo;
SOURCE schema.sql;
SOURCE demo.sql;
SELECT type_id, COUNT(*) FROM book_info GROUP BY type_id;
~~~

3. 在 src/main/resources/db.properties 中配置仅能访问该库的本地测试用户。出厂配置连接 127.0.0.1 的 3306 端口，密码留空。不要上传修改后的配置或含本地密码的 WAR。
4. 重新执行上方打包命令，把 target/library.war 放入 Tomcat 的 webapps。启动后访问 http://localhost:8080/library/login ，选择管理员，输入虚构账号 shelf_demo、密码 ShelfLocal52 和页面验证码。截图中的账号没有导入。
5. 在统计分析中核对文学 2、科学 1。实验中的后两次修改只发生在内存库，MySQL 数据保持初始状态。若只导入了空表，需先导入样例。验证码失效时刷新登录页，菜单空白时检查 /library/api/init.json 是否可访问。

## 测试范围与授权

已通过 WAR 打包和一次包含三组对照的 JUnit 测试。未启动真实 MySQL、Tomcat 或执行登录、借还事务。样例只演示分类和借出标记，没有配套借阅流水。原系统保留明文口令比较、默认读者口令和旧版依赖，请仅在隔离环境学习，不要导入真实读者数据或对外提供服务。

自有代码按 MIT 授权，见 LICENSE。保留源码中的作者信息和组件声明。Layui、ECharts、jQuery、Font Awesome 及其他依赖、图片和字体各自遵循原许可。
