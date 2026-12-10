package jobsheet.jobsheet14.src.assignments.backend;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

import jobsheet.jobsheet14.src.experiments.backend.Book;
import jobsheet.jobsheet14.src.experiments.backend.Category;
import jobsheet.jobsheet14.src.experiments.backend.DBHelper;
import jobsheet.jobsheet14.src.experiments.backend.Member;

/**
 * Row of the peminjaman table. Dates are ISO 8601 text (yyyy-MM-dd) so that
 * ORDER BY and date() work; the form converts to the display format.
 */
public class Borrowing {

    private int idLoan;
    private Member member = new Member();
    private Book book = new Book();
    private String borrowDate;
    private String returnDate;

    public Borrowing() {
    }

    public Borrowing(Member member, Book book, String borrowDate, String returnDate) {
        this.member = member;
        this.book = book;
        this.borrowDate = borrowDate;
        this.returnDate = returnDate;
    }

    public int getIdLoan() {
        return idLoan;
    }

    public void setIdLoan(int idLoan) {
        this.idLoan = idLoan;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public String getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(String borrowDate) {
        this.borrowDate = borrowDate;
    }

    public String getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(String returnDate) {
        this.returnDate = returnDate;
    }

    public boolean isReturned() {
        return returnDate != null && !returnDate.isBlank();
    }

    public ArrayList<Borrowing> getAll() {
        ArrayList<Borrowing> loans = new ArrayList<>();
        String sql = "SELECT p.idpeminjaman, p.tanggalpinjam, p.tanggalkembali, "
                + "a.idanggota, a.nama, a.alamat, a.telepon, "
                + "b.idbuku, b.judul, b.penerbit, b.penulis, "
                + "k.idkategori, k.nama AS nama_kategori, k.keterangan "
                + "FROM peminjaman p "
                + "JOIN anggota a ON p.idanggota = a.idanggota "
                + "JOIN buku b ON p.idbuku = b.idbuku "
                + "JOIN kategori k ON b.idkategori = k.idkategori "
                + "ORDER BY p.idpeminjaman DESC";
        try (ResultSet rows = DBHelper.selectQuery(sql)) {
            while (rows.next()) {
                loans.add(fromRow(rows));
            }
        } catch (SQLException e) {
            System.err.println("Borrowing.getAll failed: " + e.getMessage());
        }
        return loans;
    }

    public ArrayList<Borrowing> search(String keyword) {
        ArrayList<Borrowing> loans = new ArrayList<>();
        String sql = "SELECT p.idpeminjaman, p.tanggalpinjam, p.tanggalkembali, "
                + "a.idanggota, a.nama, a.alamat, a.telepon, "
                + "b.idbuku, b.judul, b.penerbit, b.penulis, "
                + "k.idkategori, k.nama AS nama_kategori, k.keterangan "
                + "FROM peminjaman p "
                + "JOIN anggota a ON p.idanggota = a.idanggota "
                + "JOIN buku b ON p.idbuku = b.idbuku "
                + "JOIN kategori k ON b.idkategori = k.idkategori "
                + "WHERE a.nama LIKE ? OR b.judul LIKE ? "
                + "ORDER BY p.idpeminjaman DESC";
        String pattern = "%" + keyword + "%";
        try (ResultSet rows = DBHelper.selectQuery(sql, pattern, pattern)) {
            while (rows.next()) {
                loans.add(fromRow(rows));
            }
        } catch (SQLException e) {
            System.err.println("Borrowing.search failed: " + e.getMessage());
        }
        return loans;
    }

    public void save() {
        if (this.idLoan == 0) {
            String sql = "INSERT INTO peminjaman (idanggota, idbuku, tanggalpinjam, tanggalkembali) "
                    + "VALUES (?, ?, ?, ?)";
            this.idLoan = DBHelper.insertQueryGetId(sql, this.member.getIdMember(),
                    this.book.getIdBook(), this.borrowDate, emptyToNull(this.returnDate));
        } else {
            String sql = "UPDATE peminjaman SET idanggota = ?, idbuku = ?, "
                    + "tanggalpinjam = ?, tanggalkembali = ? WHERE idpeminjaman = ?";
            DBHelper.executeQuery(sql, this.member.getIdMember(), this.book.getIdBook(),
                    this.borrowDate, emptyToNull(this.returnDate), this.idLoan);
        }
    }

    /** Marks the loan as returned today. */
    public boolean returnBook() {
        this.returnDate = LocalDate.now().toString();
        String sql = "UPDATE peminjaman SET tanggalkembali = ? WHERE idpeminjaman = ?";
        return DBHelper.executeQuery(sql, this.returnDate, this.idLoan);
    }

    public boolean delete() {
        return DBHelper.executeQuery("DELETE FROM peminjaman WHERE idpeminjaman = ?", this.idLoan);
    }

    private static String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private static Borrowing fromRow(ResultSet row) throws SQLException {
        Category category = new Category();
        category.setIdCategory(row.getInt("idkategori"));
        category.setName(row.getString("nama_kategori"));
        category.setDescription(row.getString("keterangan"));

        Book book = new Book();
        book.setIdBook(row.getInt("idbuku"));
        book.setCategory(category);
        book.setTitle(row.getString("judul"));
        book.setPublisher(row.getString("penerbit"));
        book.setAuthor(row.getString("penulis"));

        Member member = new Member();
        member.setIdMember(row.getInt("idanggota"));
        member.setName(row.getString("nama"));
        member.setAddress(row.getString("alamat"));
        member.setPhone(row.getString("telepon"));

        Borrowing loan = new Borrowing();
        loan.setIdLoan(row.getInt("idpeminjaman"));
        loan.setMember(member);
        loan.setBook(book);
        loan.setBorrowDate(row.getString("tanggalpinjam"));
        loan.setReturnDate(row.getString("tanggalkembali"));
        return loan;
    }
}
