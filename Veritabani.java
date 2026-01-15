package uygulama;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Veritabani {

    private static final String DB_URL = "jdbc:sqlserver://localhost:1433;databaseName=KayipEsyaDB;user=sa;password=1234;encrypt=true;trustServerCertificate=true;";

    public static Connection baglantiKur() {
        try {
            return DriverManager.getConnection(DB_URL);
        } catch (SQLException e) {
            System.out.println("Bağlantı Hatası: " + e.getMessage());
            return null;
        }
    }
}