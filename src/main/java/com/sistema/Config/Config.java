package com.sistema.Config;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Config {
    public static final String URL = "jdbc:mysql://localhost:3306/banconovo";
    public static final String USER = "root";
    public static final String PASSWORD = "171106KE#VI#N#*";

    static {
        try {
        Class.forName("com.mysql.cj.jdbc.Driver");
        }catch(ClassNotFoundException e){
            System.err.println("Driver não encontrado!" + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException{
        return DriverManager.getConnection(URL,USER,PASSWORD);
    }

    public static boolean testConnnection() {
        try(Connection conn = getConnection()){
            return true;
        }catch(SQLException e) {
            return false;
        }
    }
}