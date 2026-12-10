package jobsheet.jobsheet14.src.experiments.backend;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Row of the buku table. The category is kept as an object rather than a bare
 * foreign key so the table view can show the category name without a second
 * query.
 */
public class Book {

    private int idBook;
    private Category category = new Category();
    private String title;
    private String publisher;
    private String author;

    public Book() {
    }

    public Book(Category category, String title, String publisher, String author) {
        this.category = category;
        this.title = title;
        this.publisher = publisher;
        this.author = author;
    }

    public int getIdBook() {
        return idBook;
    }

    public void setIdBook(int idBook) {
        this.idBook = idBook;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public Book getById(int id) {
        String sql = "SELECT b.idbuku, b.judul, b.penerbit, b.penulis, "
                + "k.idkategori, k.nama, k.keterangan "
                + "FROM buku b JOIN kategori k ON b.idkategori = k.idkategori "
                + "WHERE b.idbuku = ?";
        try (ResultSet rows = DBHelper.selectQuery(sql, id)) {
            return rows.next() ? fromRow(rows) : null;
        } catch (SQLException e) {
            System.err.println("Book.getById failed: " + e.getMessage());
            return null;
        }
    }

    public ArrayList<Book> getAll() {
        ArrayList<Book> books = new ArrayList<>();
        String sql = "SELECT b.idbuku, b.judul, b.penerbit, b.penulis, "
                + "k.idkategori, k.nama, k.keterangan "
                + "FROM buku b JOIN kategori k ON b.idkategori = k.idkategori "
                + "ORDER BY b.judul";
        try (ResultSet rows = DBHelper.selectQuery(sql)) {
            while (rows.next()) {
                books.add(fromRow(rows));
            }
        } catch (SQLException e) {
            System.err.println("Book.getAll failed: " + e.getMessage());
        }
        return books;
    }

    public ArrayList<Book> search(String keyword) {
        ArrayList<Book> books = new ArrayList<>();
        String sql = "SELECT b.idbuku, b.judul, b.penerbit, b.penulis, "
                + "k.idkategori, k.nama, k.keterangan "
                + "FROM buku b JOIN kategori k ON b.idkategori = k.idkategori "
                + "WHERE b.judul LIKE ? OR b.penerbit LIKE ? OR b.penulis LIKE ? OR k.nama LIKE ? "
                + "ORDER BY b.judul";
        String pattern = "%" + keyword + "%";
        try (ResultSet rows = DBHelper.selectQuery(sql, pattern, pattern, pattern, pattern)) {
            while (rows.next()) {
                books.add(fromRow(rows));
            }
        } catch (SQLException e) {
            System.err.println("Book.search failed: " + e.getMessage());
        }
        return books;
    }

    public void save() {
        if (this.idBook == 0) {
            String sql = "INSERT INTO buku (idkategori, judul, penerbit, penulis) VALUES (?, ?, ?, ?)";
            this.idBook = DBHelper.insertQueryGetId(sql,
                    this.category.getIdCategory(), this.title, this.publisher, this.author);
        } else {
            String sql = "UPDATE buku SET idkategori = ?, judul = ?, penerbit = ?, penulis = ? "
                    + "WHERE idbuku = ?";
            DBHelper.executeQuery(sql, this.category.getIdCategory(),
                    this.title, this.publisher, this.author, this.idBook);
        }
    }

    public boolean delete() {
        return DBHelper.executeQuery("DELETE FROM buku WHERE idbuku = ?", this.idBook);
    }

    private static Book fromRow(ResultSet row) throws SQLException {
        Category category = new Category();
        category.setIdCategory(row.getInt("idkategori"));
        category.setName(row.getString("nama"));
        category.setDescription(row.getString("keterangan"));

        Book book = new Book();
        book.setIdBook(row.getInt("idbuku"));
        book.setCategory(category);
        book.setTitle(row.getString("judul"));
        book.setPublisher(row.getString("penerbit"));
        book.setAuthor(row.getString("penulis"));
        return book;
    }

    @Override
    public String toString() {
        return title;
    }
}
