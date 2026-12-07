package dao;
import java.sql.*;
import java.util.Scanner;
import model.Transaksi;

public class transaksidao {

    // ===== Menampilkan semua transaksi (ringkas) =====
    public static void tampilDataTransaksi(){
        System.out.println("| id_transaksi | tanggal | id_pelanggan | id_user | total_bayar | status_bayar |");
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement("SELECT * FROM sistemlaundrydb.transaksi ORDER BY id_transaksi");
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Transaksi t = new Transaksi(
                        rs.getString("id_transaksi"),
                        rs.getString("tanggal"),
                        rs.getString("id_pelanggan"),
                        rs.getString("id_user"),
                        rs.getDouble("total_bayar"),
                        rs.getString("status_bayar"));
                System.out.println(t);
            }
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + ex.getSQLState() + " - " + ex.getMessage());
        }
    }

    // ===== Menampilkan satu nota lengkap beserta rincian layanannya =====
    public static void cariTransaksiById(String id_transaksi){
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement(
        "SELECT t.id_transaksi, t.tanggal, p.nama AS nama_pelanggan, u.nama AS nama_user, t.total_bayar, t.status_bayar "
        + "FROM sistemlaundrydb.transaksi t "
        + "JOIN sistemlaundrydb.pelanggan p ON p.id_pelanggan = t.id_pelanggan "
        + "JOIN sistemlaundrydb.user u ON u.id_user = t.id_user "
        + "WHERE t.id_transaksi = ?");
            PreparedStatement ps2 = con.prepareStatement(
        "SELECT d.id_detail, l.nama_layanan, d.jumlah, l.satuan, d.harga_satuan, d.subtotal "
        + "FROM sistemlaundrydb.detail_transaksi d "
        + "JOIN sistemlaundrydb.layanan l ON l.kode_layanan = d.kode_layanan "
        + "WHERE d.id_transaksi = ? ORDER BY d.id_detail")) {
            ps.setString(1, id_transaksi);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("============== NOTA LAUNDRY ==============");
                System.out.println("No. Nota  : " + rs.getString("id_transaksi"));
                System.out.println("Tanggal   : " + rs.getString("tanggal"));
                System.out.println("Pelanggan : " + rs.getString("nama_pelanggan"));
                System.out.println("Dilayani  : " + rs.getString("nama_user"));
                System.out.println("------------------------------------------");
                ps2.setString(1, id_transaksi);
                ResultSet rs2 = ps2.executeQuery();
                while (rs2.next()) {
                    System.out.println(rs2.getString("nama_layanan") + " | "
                            + rs2.getDouble("jumlah") + " " + rs2.getString("satuan") + " x "
                            + rs2.getDouble("harga_satuan") + " = " + rs2.getDouble("subtotal"));
                }
                System.out.println("------------------------------------------");
                System.out.println("TOTAL     : " + rs.getDouble("total_bayar"));
                System.out.println("Status    : " + rs.getString("status_bayar"));
                System.out.println("==========================================");
            } else {
                System.out.println("Transaksi dengan ID " + id_transaksi + " tidak ditemukan.");
            }
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + ex.getSQLState() + " - " + ex.getMessage());
        }
    }

    // ===== Membuat nota baru (total awal 0, tanggal hari ini, status Belum) =====
    // true kalau nota berhasil dibuat
    public static boolean buatTransaksi(String id_transaksi, String id_pelanggan, String id_user){
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement(
        "INSERT INTO sistemlaundrydb.transaksi(id_transaksi, tanggal, id_pelanggan, id_user, total_bayar, status_bayar) "
        + "values(?, CURRENT_DATE, ?, ?, 0, 'Belum')")) {
            ps.setString(1, id_transaksi);
            ps.setString(2, id_pelanggan);
            ps.setString(3, id_user);
            int affected = ps.executeUpdate();
            return affected > 0;
        } catch (SQLException ex) {
            if ("23505".equals(ex.getSQLState())) {
                System.err.println("ID transaksi " + id_transaksi + " sudah dipakai.");
            } else if ("23503".equals(ex.getSQLState())) {
                System.err.println("ID pelanggan atau ID user tidak ditemukan.");
            } else {
                System.err.println("Akses database gagal: " + ex.getSQLState() + " - " + ex.getMessage());
            }
            return false;
        }
    }

    // ===== Menambah satu layanan ke nota =====
    // Tarif diambil otomatis dari tabel layanan, subtotal = jumlah x tarif.
    // ID detail dibentuk dari ID nota + nomor urut, contoh: TRX003-1
    // true kalau layanan berhasil ditambahkan
    public static boolean tambahDetail(String id_transaksi, int urutan, String kode_layanan, double jumlah){
        String id_detail = id_transaksi + "-" + urutan;
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement(
        "INSERT INTO sistemlaundrydb.detail_transaksi(id_detail, id_transaksi, kode_layanan, jumlah, harga_satuan, subtotal) "
        + "SELECT ?, ?, kode_layanan, ?, tarif, tarif * ? "
        + "FROM sistemlaundrydb.layanan WHERE kode_layanan = ?")) {
            ps.setString(1, id_detail);
            ps.setString(2, id_transaksi);
            ps.setDouble(3, jumlah);
            ps.setDouble(4, jumlah);
            ps.setString(5, kode_layanan);
            int affected = ps.executeUpdate();
            if (affected > 0) {
                System.out.println("Layanan ditambahkan ke nota.");
                return true;
            } else {
                System.out.println("Kode layanan " + kode_layanan + " tidak ditemukan.");
                return false;
            }
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + ex.getSQLState() + " - " + ex.getMessage());
            return false;
        }
    }

    // ===== Menghitung total nota dari semua subtotal detail =====
    public static void hitungTotal(String id_transaksi){
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement(
        "UPDATE sistemlaundrydb.transaksi SET total_bayar = "
        + "COALESCE((SELECT SUM(subtotal) FROM sistemlaundrydb.detail_transaksi WHERE id_transaksi = ?), 0) "
        + "WHERE id_transaksi = ?")) {
            ps.setString(1, id_transaksi);
            ps.setString(2, id_transaksi);
            int affected = ps.executeUpdate();
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + ex.getSQLState() + " - " + ex.getMessage());
        }
    }

    // ===== Menandai nota sebagai lunas =====
    public static void bayarTransaksi(String id_transaksi){
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement(
        "UPDATE sistemlaundrydb.transaksi SET status_bayar = 'Lunas' WHERE id_transaksi = ?")) {
            ps.setString(1, id_transaksi);
            int affected = ps.executeUpdate();
            if (affected > 0) System.out.println("Transaksi " + id_transaksi + " berstatus Lunas.");
            else System.out.println("Transaksi dengan ID " + id_transaksi + " tidak ditemukan.");
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + ex.getSQLState() + " - " + ex.getMessage());
        }
    }

    // ===== Menghapus nota (detail dihapus dulu, baru nota) =====
    public static void hapusTransaksi(String id_transaksi){
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement(
        "DELETE FROM sistemlaundrydb.detail_transaksi WHERE id_transaksi = ?");
            PreparedStatement ps2 = con.prepareStatement(
        "DELETE FROM sistemlaundrydb.transaksi WHERE id_transaksi = ?")) {
            ps.setString(1, id_transaksi);
            ps.executeUpdate();
            ps2.setString(1, id_transaksi);
            int affected = ps2.executeUpdate();
            if (affected > 0) System.out.println("Transaksi " + id_transaksi + " berhasil dihapus.");
            else System.out.println("Transaksi dengan ID " + id_transaksi + " tidak ditemukan.");
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + ex.getSQLState() + " - " + ex.getMessage());
        }
    }

    // ===== SUBMENU TRANSAKSI (dipanggil dari Main) =====
    public static void menuTransaksi(Scanner input){
        int pilihan;
        do {
            System.out.println("---------- TRANSAKSI ----------");
            System.out.println("1. Tampilkan semua transaksi");
            System.out.println("2. Lihat / cetak nota");
            System.out.println("3. Transaksi baru");
            System.out.println("4. Bayar transaksi (set Lunas)");
            System.out.println("5. Hapus transaksi");
            System.out.println("0. Kembali ke menu utama");
            System.out.println("-------------------------------");
            System.out.print("Pilih : ");
            pilihan = input.nextInt();
            input.nextLine();   // membuang sisa enter setelah angka
            System.out.println();

            switch (pilihan) {
                case 1:
                    tampilDataTransaksi();
                    break;
                case 2:
                    System.out.print("ID transaksi : ");
                    String idCari = input.nextLine();
                    cariTransaksiById(idCari);
                    break;
                case 3:
                    System.out.print("ID transaksi baru : ");
                    String idBaru = input.nextLine();
                    System.out.print("ID pelanggan      : ");
                    String idPelanggan = input.nextLine();
                    System.out.print("ID user (kasir)   : ");
                    String idUser = input.nextLine();

                    if (buatTransaksi(idBaru, idPelanggan, idUser)) {
                        int urutan = 1;
                        String lagi;
                        do {
                            System.out.print("Kode layanan : ");
                            String kodeLayanan = input.nextLine();
                            System.out.print("Jumlah (kg / pcs) : ");
                            double jumlah = input.nextDouble();
                            input.nextLine();

                            if (jumlah > 0) {
                                if (tambahDetail(idBaru, urutan, kodeLayanan, jumlah)) {
                                    urutan++;
                                }
                            } else {
                                System.out.println("Jumlah harus lebih dari 0.");
                            }

                            System.out.print("Tambah layanan lagi? (y/n) : ");
                            lagi = input.nextLine();
                        } while (lagi.equals("y"));

                        hitungTotal(idBaru);
                        if (urutan == 1) {
                            System.out.println("Nota dibuat tanpa layanan. Hapus nota ini lewat menu 5 kalau tidak dipakai.");
                        }
                        System.out.println();
                        cariTransaksiById(idBaru);
                    }
                    break;
                case 4:
                    System.out.print("ID transaksi yang dibayar : ");
                    String idBayar = input.nextLine();
                    bayarTransaksi(idBayar);
                    break;
                case 5:
                    System.out.print("ID transaksi yang dihapus : ");
                    String idHapus = input.nextLine();
                    hapusTransaksi(idHapus);
                    break;
                case 0:
                    System.out.println("Kembali ke menu utama.");
                    break;
                default:
                    System.out.println("Pilihan tidak valid, coba lagi.");
            }
            System.out.println();

        } while (pilihan != 0);
    }
}
