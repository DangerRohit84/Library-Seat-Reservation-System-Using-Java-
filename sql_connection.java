
import java.sql.Connection;
import java.sql.DriverManager;

public class sql_connection {
    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/LSRS",
                "<enter name>",
                "<password password>"
            );
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}



//create table student_info(roll_no Varchar(100) Primary Key, name Varchar(100) not null, Branch Varchar(10) not null, Section Int not null, Email Varchar(200) not null, password Varchar(100) not null);
