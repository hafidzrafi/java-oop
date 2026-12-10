package jobsheet.jobsheet14.src.experiments.frontend;

import jobsheet.jobsheet14.src.experiments.backend.Book;
import jobsheet.jobsheet14.src.experiments.backend.Category;
import jobsheet.jobsheet14.src.experiments.backend.DBHelper;
import jobsheet.jobsheet14.src.experiments.backend.Member;

/**
 * Console driver for the backend classes, run with:
 *
 * <pre>
 * java --enable-native-access=ALL-UNNAMED \
 *      -cp "jobsheet/jobsheet14/lib/sqlite-jdbc-3.54.1.0.jar:out" \
 *      jobsheet.jobsheet14.src.experiments.frontend.TestBackend
 * </pre>
 *
 * The tables are emptied first so a repeated run does not stack duplicate
 * rows and make the form look broken. Row ids keep climbing because the
 * tables are AUTOINCREMENT.
 */
public class TestBackend {

    public static void main(String[] args) {
        reset();

        System.out.println("== Category ==");
        testCategory();
        System.out.println();
        System.out.println("== Member ==");
        testMember();
        System.out.println();
        System.out.println("== Book ==");
        testBook();
    }

    private static void reset() {
        // Children first, otherwise the foreign keys reject the delete.
        DBHelper.executeQuery("DELETE FROM peminjaman");
        DBHelper.executeQuery("DELETE FROM buku");
        DBHelper.executeQuery("DELETE FROM anggota");
        DBHelper.executeQuery("DELETE FROM kategori");
        System.out.println("Reset: peminjaman, buku, anggota, kategori emptied.");
        System.out.println();
    }

    private static void testCategory() {
        Category novel = new Category("Novel", "Koleksi buku novel");
        Category comic = new Category("Comic", "Koleksi buku komik");
        Category scientific = new Category("Scientific Book", "Koleksi buku ilmiah");
        novel.save();
        comic.save();
        scientific.save();
        System.out.println("Inserted 3 categories, last id " + scientific.getIdCategory());

        novel.setDescription("Koleksi novel terbaru");
        novel.save();
        System.out.println("Updated Novel: " + novel.getById(novel.getIdCategory()).getDescription());

        comic.delete();
        System.out.println("Deleted Comic, id " + comic.getIdCategory());

        System.out.println("All categories:");
        for (Category category : new Category().getAll()) {
            System.out.println("  " + category.getIdCategory() + " | "
                    + category.getName() + " | " + category.getDescription());
        }

        System.out.println("Search \"ilmiah\":");
        for (Category category : new Category().search("ilmiah")) {
            System.out.println("  " + category.getName());
        }
    }

    private static void testMember() {
        Member rafi = new Member("Rafi", "Malang", "0812-1111-2222");
        Member sari = new Member("Sari", "Surabaya", "0812-3333-4444");
        rafi.save();
        sari.save();
        System.out.println("Inserted 2 members, last id " + sari.getIdMember());

        rafi.setAddress("Batu");
        rafi.save();
        System.out.println("Updated Rafi: " + rafi.getById(rafi.getIdMember()).getAddress());

        System.out.println("All members:");
        for (Member member : new Member().getAll()) {
            System.out.println("  " + member.getIdMember() + " | "
                    + member.getName() + " | " + member.getAddress() + " | " + member.getPhone());
        }

        System.out.println("Search \"Surabaya\":");
        for (Member member : new Member().search("Surabaya")) {
            System.out.println("  " + member.getName());
        }
    }

    /**
     * Follows Appendix 2, except that the category is created here instead of
     * fetched by a hard-coded id. The jobsheet calls getById(27) on an empty
     * table, which returns null and fails on the next line.
     */
    private static void testBook() {
        Category category = new Category("Novel", "Koleksi buku novel");
        category.save();

        Book timunMas = new Book(category, "Timun Mas", "Elex Media", "Bang Supit");
        timunMas.save();
        System.out.println("Inserted book id " + timunMas.getIdBook()
                + " category " + timunMas.getCategory().getName());

        Book loaded = new Book().getById(timunMas.getIdBook());
        System.out.println("Loaded: " + loaded.getTitle() + " | "
                + loaded.getCategory().getName() + " | "
                + loaded.getPublisher() + " | " + loaded.getAuthor());

        System.out.println("All books:");
        for (Book book : new Book().getAll()) {
            System.out.println("  " + book.getIdBook() + " | " + book.getTitle()
                    + " | " + book.getCategory().getName());
        }

        System.out.println("Search \"Timun\":");
        for (Book book : new Book().search("Timun")) {
            System.out.println("  " + book.getTitle());
        }
    }
}
