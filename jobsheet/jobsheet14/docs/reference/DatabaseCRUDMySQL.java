import java.sql.*;

public class CobaDatabase {
    private static final String URL = "jdbc:mysql://localhost:3306/db_kampus", USER = "root", PASS = "";

    // Method reusable untuk membuka koneksi
    private static Connection conn() throws Exception {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static void create(String nim, String nama) throws Exception {
        try (var c = conn(); var ps = c.prepareStatement("INSERT INTO mahasiswa(nim, nama) VALUES(?,?)")) {
            ps.setString(1, nim); ps.setString(2, nama);
            ps.executeUpdate();
        }
    }

    public static String get(String nim) throws Exception {
        try (var c = conn(); var ps = c.prepareStatement("SELECT nama FROM mahasiswa WHERE nim = ?")) {
            ps.setString(1, nim);
            var rs = ps.executeQuery();
            return rs.next() ? rs.getString("nama") : null;
        }
    }

    public static void update(String nim, String namaBaru) throws Exception {
        try (var c = conn(); var ps = c.prepareStatement("UPDATE mahasiswa SET nama = ? WHERE nim = ?")) {
            ps.setString(1, namaBaru); ps.setString(2, nim);
            ps.executeUpdate();
        }
    }

    public static void delete(String nim) throws Exception {
        try (var c = conn(); var ps = c.prepareStatement("DELETE FROM mahasiswa WHERE nim = ?")) {
            ps.setString(1, nim);
            ps.executeUpdate();
        }
    }

    // Contoh pemanggilan
    public static void main(String[] args) throws Exception {
        create("123456", "Budi");
        System.out.println("Nama: " + get("123456"));
        
        update("123456", "Budi Santoso");
        delete("123456");
    }
}