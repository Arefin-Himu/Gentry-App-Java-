package PKG_DBConnection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    public String error = "";
    public Connection naafcoDBConnection() {
        Connection conn = null;
        
        try {
            Class.forName("org.postgresql.Driver");
           
        //    conn = DriverManager.getConnection("jdbc:postgresql://172.16.253.22:5433/gentry130824","adempiere","adempiere");

            conn = DriverManager.getConnection("jdbc:postgresql://172.16.253.22:5433/gentrydb_21dec2025","adempiere","adempiere");

        //    conn = DriverManager.getConnection("jdbc:postgresql://127.0.0.1:5432/idempiere","adempiere","adempiere");  //gentry test
     
        //    conn = DriverManager.getConnection("jdbc:postgresql://127.0.0.1:5432/idempiere","adempiere","adempiere"); //gentry live
            
            return conn;
        } catch (SQLException e) {
            error = e.getMessage();
            System.err.println(error);
        } catch (ClassNotFoundException e) {
            error = e.getMessage();
            System.err.println(error);
        }
        
        return conn;
    }
    
}
