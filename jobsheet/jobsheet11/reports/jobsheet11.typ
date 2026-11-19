#import "/laprak/_template/main.typ": lab_report, praktikum, tugas, tujuan, indent

#show: doc => lab_report(
  title: "LAPORAN PRAKTIKUM",
  course: "PEMROGRAMAN BERBASIS OBJEK",
  subtitle: "JOBSHEET 11 - SOLID PRINCIPLE DAN COLLECTIONS",
  name: "Mohammad Hafidz Rafi' Rabbani",
  nim: "254107020084",
  class: "2H",
  absent: "14",
  repository: "https://github.com/hafidzrafi/java-oop",
  footer_text: "Pemrograman Berbasis Objek - Jobsheet 11",
  study_program: "PROGRAM STUDI TEKNIK INFORMATIKA",
  department: "JURUSAN TEKNOLOGI INFORMASI",
  institution: "POLITEKNIK NEGERI MALANG",
  year: "2026",
  doc,
)

#tujuan(data: (
  "Menggantikan array biasa dengan ArrayList/Map dari Java Collections Framework dan menjelaskan keunggulannya dibanding array.",
  "Menerapkan Single Responsibility Principle dengan memisahkan tanggung jawab pencatatan transaksi ke class tersendiri.",
  "Menerapkan Dependency Inversion Principle dengan membuat sebuah class bergantung pada interface, bukan pada implementasi konkret.",
))

#praktikum(data: (
  (
    subbab: "Langkah 1: Bank Beralih dari Array ke Map",
    deskripsi: [
      Pada Meeting 10, `Bank` menyimpan akun pada `Account[] accounts` berukuran tetap dengan field `count`, dan `findAccount()` menelusuri elemen satu per satu. Penyimpanan tersebut diganti dengan `Map<String, Account>` berbasis `LinkedHashMap`, memakai nomor akun sebagai key, sehingga pencarian tidak lagi bergantung pada jumlah akun dan kapasitas tidak perlu ditentukan saat konstruksi.

      ```java
      // Bank.java (sebelum, Meeting 10)
      public class Bank {
          private Account[] accounts;
          private int count;

          public Bank(int capacity) {
              accounts = new Account[capacity];
              count = 0;
          }

          public Account findAccount(String accountNumber) {
              for (int i = 0; i < count; i++) {
                  if (accounts[i].getAccountNumber().equals(accountNumber)) {
                      return accounts[i];
                  }
              }
              return null;
          }
      }
      ```

      ```java
      // InMemoryAccountRepository.java (setelah)
      package jobsheet.jobsheet11.src;

      import java.util.Collection;
      import java.util.LinkedHashMap;
      import java.util.Map;

      public class InMemoryAccountRepository implements AccountRepository {
          private Map<String, Account> accounts = new LinkedHashMap<>();

          @Override
          public void save(Account account) {
              accounts.put(account.getAccountNumber(), account);
          }

          @Override
          public Account findByNumber(String accountNumber) {
              return accounts.get(accountNumber);
          }

          @Override
          public Collection<Account> findAll() {
              return accounts.values();
          }
      }
      ```

      *Checkpoint:* output program identik dengan Meeting 10, yaitu baris `Withdrawal failed`, `Withdrawal succeeded`, `interest applied`, dan `monthly fee` untuk A001, A002, A003. Sebagai pembanding, proyek `bank-mini` pertemuan sebelumnya dijalankan ulang tanpa perubahan apa pun:

      #image("../screenshots/ss02_meeting10_baseline_array.png", width: 88%)

      Tujuh baris di atas menjadi acuan yang harus tetap muncul utuh setelah penyimpanan akun diganti `LinkedHashMap`. Pembuktian bahwa baris tersebut tidak berubah ada pada diff di Langkah 2.
    ],
    langkah: (),
    pertanyaan: (),
  ),
  (
    subbab: "Langkah 2: Transaction dan Single Responsibility Principle",
    deskripsi: [
      Sebelumnya `Bank Mini` tidak menyimpan riwayat transaksi sama sekali. Ditambahkan class `Transaction` yang tanggung jawabnya tunggal: merepresentasikan satu transaksi. `Account` menyimpan `List<Transaction> history` dan menambahkan entri baru setiap kali `deposit()` atau `withdraw()` berhasil.

      ```java
      // Transaction.java
      package jobsheet.jobsheet11.src;

      public class Transaction {
          private String type;
          private double amount;

          public Transaction(String type, double amount) {
              this.type = type;
              this.amount = amount;
          }

          public String getType() {
              return type;
          }

          public double getAmount() {
              return amount;
          }

          @Override
          public String toString() {
              return type + " " + amount;
          }
      }
      ```

      ```java
      // Account.java (potongan pencatatan transaksi)
      private List<Transaction> history = new ArrayList<>();

      public boolean deposit(double amount) {
          if (amount <= 0) {
              return false;
          }
          balance += amount;
          history.add(new Transaction("DEPOSIT", amount));
          return true;
      }

      public void withdraw(double amount) throws InsufficientBalanceException {
          if (!canWithdraw(amount)) {
              throw new InsufficientBalanceException(
                      accountNumber + ": insufficient balance for a withdrawal of " + amount);
          }
          balance -= amount;
          history.add(new Transaction("WITHDRAW", amount));
      }
      ```

      `history.add(...)` dipanggil setelah validasi lolos, bukan sebelum pengecekan `canWithdraw()` dan `amount <= 0`, sehingga transaksi yang gagal tidak pernah tercatat.

      ```java
      // Bank.java (potongan printHistory)
      public void printHistory(String accountNumber) {
          Account acc = findAccount(accountNumber);
          if (acc == null) {
              System.out.println("Account not found: " + accountNumber);
              return;
          }
          for (Transaction t : acc.getHistory()) {
              System.out.println(accountNumber + " " + t);
          }
      }
      ```

      *Checkpoint:* output Langkah 1 bertambah dua baris setelah baris `monthly fee`, yaitu `A003 WITHDRAW 30000.0` dan `A003 DEPOSIT 1400.0`. Dibuktikan dengan `diff` antara output Meeting 10 dan output akhir: satu-satunya perbedaan adalah tiga baris tambahan, sehingga tujuh baris sebelumnya terbukti tidak berubah satu karakter pun.

      #image("../screenshots/ss03_checkpoint_diff_step1_vs_step3.png", width: 88%)

      Dua baris pertama diff berasal dari `printHistory()` pada langkah ini, sedangkan baris ketiga berasal dari `totalAssets()` pada bagian tugas. `DEPOSIT 1400.0` muncul karena `applyInterest()` memanggil `deposit()`, sehingga bunga yang masuk juga tercatat sebagai transaksi.
    ],
    langkah: (),
    pertanyaan: (),
  ),
  (
    subbab: "Langkah 3: AccountRepository dan Dependency Inversion Principle",
    deskripsi: [
      Tanggung jawab penyimpanan dipisahkan ke interface `AccountRepository` dengan tiga operasi: `save`, `findByNumber`, dan `findAll`. `Bank` tidak lagi menyimpan `Map` di dalam dirinya, melainkan bergantung pada interface tersebut melalui konstruktor.

      ```java
      // AccountRepository.java
      package jobsheet.jobsheet11.src;

      import java.util.Collection;

      public interface AccountRepository {
          void save(Account account);

          Account findByNumber(String accountNumber);

          Collection<Account> findAll();
      }
      ```

      ```java
      // Bank.java (setelah)
      package jobsheet.jobsheet11.src;

      public class Bank {
          private AccountRepository repository;

          public Bank(AccountRepository repository) {
              this.repository = repository;
          }

          public boolean addAccount(Account account) {
              if (repository.findByNumber(account.getAccountNumber()) != null) {
                  return false;
              }
              repository.save(account);
              return true;
          }

          public Account findAccount(String accountNumber) {
              return repository.findByNumber(accountNumber);
          }

          public void processMonthEnd() {
              for (Account acc : repository.findAll()) {
                  if (acc instanceof InterestBearing bearing) {
                      bearing.applyInterest();
                      System.out.println(acc.getAccountNumber() + " interest applied, new balance: " + acc.getBalance());
                  }
                  System.out.println(acc.getAccountNumber() + " monthly fee: " + acc.monthlyFee());
              }
          }
      }
      ```

      ```java
      // Main.java (potongan)
      Bank bank = new Bank(new InMemoryAccountRepository());
      bank.addAccount(acc1);
      bank.addAccount(acc2);
      bank.addAccount(savings);
      bank.processMonthEnd();

      bank.printHistory("A003");
      ```

      *Checkpoint:* output identik dengan Langkah 2 meskipun cara penyimpanan akun berubah total. Berikut hasil kompilasi dan eksekusi akhir dari root repositori, dijalankan dengan `javac jobsheet/jobsheet11/src/*.java` lalu `java jobsheet.jobsheet11.src.Main`:

      #image("../screenshots/ss01_step3_output_and_total_assets.png", width: 88%)
    ],
    langkah: (),
    pertanyaan: (),
  ),
))

#tugas(data: (
  (
    subbab: "Tugas 1: Bank.totalAssets()",
    konten: [
      Ditambahkan method `totalAssets()` pada `Bank` yang menjumlahkan saldo seluruh akun melalui `repository.findAll()`, lalu hasilnya dicetak di `Main`.

      ```java
      // Bank.java
      public double totalAssets() {
          double total = 0;
          for (Account acc : repository.findAll()) {
              total += acc.getBalance();
          }
          return total;
      }
      ```

      ```java
      // Main.java
      System.out.println("Total assets: " + bank.totalAssets());
      ```

      Hasil: `Total assets: 776400.0`, yaitu `505000.0` milik A001 setelah bunga, ditambah `200000.0` milik A002 (`monthlyFee()` hanya dicetak, tidak dipotong dari saldo), ditambah `71400.0` milik A003 (100000.0 dikurangi penarikan 30000.0, lalu bunga 1400.0). Karena penjumlahan dilakukan lewat `repository.findAll()`, method ini tidak bergantung pada jenis struktur data penyimpanan.
    ],
  ),
  (
    subbab: "Tugas 2: Pertanyaan Konseptual",
    konten: [
      *(a) Perbedaan kecepatan pencarian `findAccount()` pada Map dibanding array.*

      Pada versi array, `findAccount()` melakukan *linear search*: menelusuri indeks 0 sampai `count - 1` dan membandingkan `getAccountNumber().equals()` satu per satu, sehingga kompleksitasnya O(n) dan jumlah perbandingan bertambah sebanding dengan jumlah akun. Pada `LinkedHashMap`, `accounts.get(accountNumber)` menghitung `hashCode()` key, memetakan hasilnya ke indeks bucket, lalu hanya membandingkan elemen di bucket tersebut, sehingga rata-rata O(1) tanpa melihat jumlah akun. `LinkedHashMap` dipilih, bukan `HashMap`, karena mempertahankan urutan penyisipan sehingga `findAll()` tetap mengembalikan akun dalam urutan `addAccount()` seperti pada versi array.

      *(b) Alasan `Bank.java` tidak perlu diubah saat `InMemoryAccountRepository` diganti `JdbcAccountRepository`.*

      `Bank` hanya menyimpan field bertipe `AccountRepository` dan memanggil tiga method kontraknya (`save`, `findByNumber`, `findAll`); tidak ada referensi ke `LinkedHashMap`, `Map`, maupun `InMemoryAccountRepository` di dalam `Bank`. Selama `JdbcAccountRepository` mengimplementasikan ketiga method yang sama, `Bank` tetap dikompilasi dan berjalan tanpa perubahan, dan satu-satunya baris yang berubah adalah `new Bank(new InMemoryAccountRepository())` menjadi `new Bank(new JdbcAccountRepository(...))` di `Main`. Prinsip yang memungkinkan ini adalah *Dependency Inversion Principle*: class tingkat tinggi bergantung pada abstraksi, bukan pada implementasi konkret, sehingga arah dependensi berbalik dan implementasi penyimpanan dapat ditukar tanpa menyentuh logika bisnis.
    ],
  ),
))
