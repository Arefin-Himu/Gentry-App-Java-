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
           
        //  Pick exactly ONE active line. 127.0.0.1 = the database on the same machine as the API.

        //  OLD TEST copy (deleted from the DB server):
        //    conn = DriverManager.getConnection("jdbc:postgresql://172.16.253.22:5433/gentry130824","adempiere","adempiere");

        //  TEST copy on office DB server (data up to Jul 2026):
        //    conn = DriverManager.getConnection("jdbc:postgresql://172.16.253.22:5433/gentrydb_21dec2025","adempiere","adempiere");

        //  TEST: copy of LIVE taken 11 Oct 2026, on office DB server (active for local testing):
            conn = DriverManager.getConnection("jdbc:postgresql://172.16.253.22:5433/gentrylivedb_11oct2026","adempiere","adempiere");

        //  OLD TEST server 122.144.11.24 (its own local database):
        //    conn = DriverManager.getConnection("jdbc:postgresql://127.0.0.1:5432/idempiere","adempiere","adempiere");  //gentry test

        //  LIVE server 122.144.11.21 (use ONLY in the WAR deployed to live):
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
