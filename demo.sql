INSERT INTO admin (username,password,adminType) VALUES ('shelf_demo','ShelfLocal52',1);
INSERT INTO type_info (id,name,remarks) VALUES (1,'文学','示例'),(2,'科学','示例'),(3,'历史','示例');
INSERT INTO book_info (id,name,type_id,status,author,publish,isbn,language,price,publish_date,introduction) VALUES
(1,'晴窗',1,0,'作者甲','示例社','D001','中文',20,'2024-01-01','模拟数据'),
(2,'山径',1,1,'作者乙','示例社','D002','中文',25,'2024-01-02','模拟数据'),
(3,'月相',2,0,'作者丙','示例社','D003','中文',30,'2024-01-03','模拟数据');
