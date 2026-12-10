package jobsheet.jobsheet14.src.experiments.backend;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Row of the kategori table. Column names are Indonesian because they come
 * from the jobsheet schema; the Java identifiers are English.
 */
public class Category {

    private int idCategory;
    private String name;
    private String description;

    public Category() {
    }

    public Category(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public int getIdCategory() {
        return idCategory;
    }

    public void setIdCategory(int idCategory) {
        this.idCategory = idCategory;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Category getById(int id) {
        String sql = "SELECT idkategori, nama, keterangan FROM kategori WHERE idkategori = ?";
        try (ResultSet rows = DBHelper.selectQuery(sql, id)) {
            return rows.next() ? fromRow(rows) : null;
        } catch (SQLException e) {
            System.err.println("Category.getById failed: " + e.getMessage());
            return null;
        }
    }

    public ArrayList<Category> getAll() {
        ArrayList<Category> categories = new ArrayList<>();
        String sql = "SELECT idkategori, nama, keterangan FROM kategori ORDER BY nama";
        try (ResultSet rows = DBHelper.selectQuery(sql)) {
            while (rows.next()) {
                categories.add(fromRow(rows));
            }
        } catch (SQLException e) {
            System.err.println("Category.getAll failed: " + e.getMessage());
        }
        return categories;
    }

    public ArrayList<Category> search(String keyword) {
        ArrayList<Category> categories = new ArrayList<>();
        String sql = "SELECT idkategori, nama, keterangan FROM kategori "
                + "WHERE nama LIKE ? OR keterangan LIKE ? ORDER BY nama";
        String pattern = "%" + keyword + "%";
        try (ResultSet rows = DBHelper.selectQuery(sql, pattern, pattern)) {
            while (rows.next()) {
                categories.add(fromRow(rows));
            }
        } catch (SQLException e) {
            System.err.println("Category.search failed: " + e.getMessage());
        }
        return categories;
    }

    public void save() {
        if (this.idCategory == 0) {
            String sql = "INSERT INTO kategori (nama, keterangan) VALUES (?, ?)";
            this.idCategory = DBHelper.insertQueryGetId(sql, this.name, this.description);
        } else {
            String sql = "UPDATE kategori SET nama = ?, keterangan = ? WHERE idkategori = ?";
            DBHelper.executeQuery(sql, this.name, this.description, this.idCategory);
        }
    }

    public boolean delete() {
        return DBHelper.executeQuery("DELETE FROM kategori WHERE idkategori = ?", this.idCategory);
    }

    private static Category fromRow(ResultSet row) throws SQLException {
        Category category = new Category();
        category.setIdCategory(row.getInt("idkategori"));
        category.setName(row.getString("nama"));
        category.setDescription(row.getString("keterangan"));
        return category;
    }

    /** The combo box in FrmBook renders the category by this value. */
    @Override
    public String toString() {
        return name;
    }
}
