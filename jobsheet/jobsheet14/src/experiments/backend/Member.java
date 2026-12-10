package jobsheet.jobsheet14.src.experiments.backend;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/** Row of the anggota table. */
public class Member {

    private int idMember;
    private String name;
    private String address;
    private String phone;

    public Member() {
    }

    public Member(String name, String address, String phone) {
        this.name = name;
        this.address = address;
        this.phone = phone;
    }

    public int getIdMember() {
        return idMember;
    }

    public void setIdMember(int idMember) {
        this.idMember = idMember;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Member getById(int id) {
        String sql = "SELECT idanggota, nama, alamat, telepon FROM anggota WHERE idanggota = ?";
        try (ResultSet rows = DBHelper.selectQuery(sql, id)) {
            return rows.next() ? fromRow(rows) : null;
        } catch (SQLException e) {
            System.err.println("Member.getById failed: " + e.getMessage());
            return null;
        }
    }

    public ArrayList<Member> getAll() {
        ArrayList<Member> members = new ArrayList<>();
        String sql = "SELECT idanggota, nama, alamat, telepon FROM anggota ORDER BY nama";
        try (ResultSet rows = DBHelper.selectQuery(sql)) {
            while (rows.next()) {
                members.add(fromRow(rows));
            }
        } catch (SQLException e) {
            System.err.println("Member.getAll failed: " + e.getMessage());
        }
        return members;
    }

    public ArrayList<Member> search(String keyword) {
        ArrayList<Member> members = new ArrayList<>();
        String sql = "SELECT idanggota, nama, alamat, telepon FROM anggota "
                + "WHERE nama LIKE ? OR alamat LIKE ? OR telepon LIKE ? ORDER BY nama";
        String pattern = "%" + keyword + "%";
        try (ResultSet rows = DBHelper.selectQuery(sql, pattern, pattern, pattern)) {
            while (rows.next()) {
                members.add(fromRow(rows));
            }
        } catch (SQLException e) {
            System.err.println("Member.search failed: " + e.getMessage());
        }
        return members;
    }

    public void save() {
        if (this.idMember == 0) {
            String sql = "INSERT INTO anggota (nama, alamat, telepon) VALUES (?, ?, ?)";
            this.idMember = DBHelper.insertQueryGetId(sql, this.name, this.address, this.phone);
        } else {
            String sql = "UPDATE anggota SET nama = ?, alamat = ?, telepon = ? WHERE idanggota = ?";
            DBHelper.executeQuery(sql, this.name, this.address, this.phone, this.idMember);
        }
    }

    public boolean delete() {
        return DBHelper.executeQuery("DELETE FROM anggota WHERE idanggota = ?", this.idMember);
    }

    private static Member fromRow(ResultSet row) throws SQLException {
        Member member = new Member();
        member.setIdMember(row.getInt("idanggota"));
        member.setName(row.getString("nama"));
        member.setAddress(row.getString("alamat"));
        member.setPhone(row.getString("telepon"));
        return member;
    }

    @Override
    public String toString() {
        return name;
    }
}
