import com.yx.controller.StatisticsController;
import com.yx.service.impl.BookInfoServiceImpl;
import com.yx.dao.BookInfoMapper;
import com.yx.po.BookInfo;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.*;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.Test;
import org.springframework.ui.ExtendedModelMap;
import java.lang.reflect.Field;
import java.sql.*;
import java.util.*;
import static org.junit.Assert.*;

public class ShelfTest {
    private static void inject(Object dest, String name, Object value) throws Exception {
        Field field = dest.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(dest, value);
    }
    private static Map<String,Integer> groups(StatisticsController controller) {
        ExtendedModelMap model = new ExtendedModelMap();
        assertEquals("count/statisticIndex",controller.statistics(model));
        Map<String,Integer> result = new LinkedHashMap<>();
        for(Object item : (List<?>)model.get("list")) {
            BookInfo book = (BookInfo)item;
            result.put(book.getName(),book.getCounts());
        }
        System.out.println(result);
        return result;
    }
    @Test public void compareShelfAndCategory() throws Exception {
        JdbcDataSource ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:shelf;MODE=MySQL");
        try(Connection conn=ds.getConnection(); Statement sql=conn.createStatement()) {
            sql.execute("create table admin(username varchar, password varchar, adminType int)");
            sql.execute("create table type_info(id int primary key, name varchar, remarks varchar)");
            sql.execute("create table book_info(id int primary key,name varchar,type_id int,status int,author varchar,publish varchar,isbn varchar,language varchar,price double,publish_date date,introduction varchar)");
            sql.execute("RUNSCRIPT FROM 'demo.sql' CHARSET 'UTF-8'");
            Configuration cfg = new Configuration(new Environment("local",new JdbcTransactionFactory(),ds));
            cfg.addMapper(BookInfoMapper.class);
            try(SqlSession session=new SqlSessionFactoryBuilder().build(cfg).openSession()) {
                BookInfoServiceImpl service = new BookInfoServiceImpl();
                inject(service,"bookInfoMapper",session.getMapper(BookInfoMapper.class));
                StatisticsController controller = new StatisticsController();
                inject(controller,"bookInfoService",service);
                Map<String,Integer> before = groups(controller);
                assertEquals(2,before.size());
                assertEquals(Integer.valueOf(2),before.get("文学"));
                assertEquals(Integer.valueOf(1),before.get("科学"));
                assertFalse(before.containsKey("历史"));
                sql.executeUpdate("update book_info set status=1 where id=1");
                session.clearCache();
                assertEquals(before,groups(controller));
                sql.executeUpdate("update book_info set type_id=3 where id=1");
                session.clearCache();
                Map<String,Integer> after = groups(controller);
                assertEquals(3,after.size());
                assertEquals(Integer.valueOf(1),after.get("历史"));
            }
        }
    }
}
