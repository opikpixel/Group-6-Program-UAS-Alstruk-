import java.util.Scanner;
import javax.swing.SwingUtilities;
import gui.MenuInputGUI;

public class PlagiScanLite {

    public static final String[][] ANGGOTA_KELOMPOK = {
        {"Fathan Syahqila Hariel", "1257050011"},
        {"Ibham Wiradinata", "1257050013"},
        {"Kusnul Khotimah", "1257050023"},
        {"Lutfi Alhamsyah", "1257050117"},
        {"M. Adnan Syarif Ashidik", "1257050025"},
        {"Marcell Putra Pratama", "1257050118"}
    };

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("--cli")) {
            jalankanCli();
            return;
        }
        SwingUtilities.invokeLater(() -> new MenuInputGUI().setVisible(true));
    }

    private static void jalankanCli() {
        HashTable databaseDokumen = new HashTable();
        Scanner input = new Scanner(System.in);
        System.out.println("====================================================");
        System.out.println("  PLAGISCAN LITE v1.2.0 - KELOMPOK 6 ALSTRUK");
        System.out.println("====================================================");
        for (String[] anggota : ANGGOTA_KELOMPOK) {
            System.out.printf("  - %-26s (%s)%n", anggota[0], anggota[1]);
        }
        System.out.println("====================================================");
        MesinKata.menuInputDokumen(databaseDokumen, input);
        input.close();
    }
}
