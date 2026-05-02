import BanqueModule.*;
import org.omg.PortableServer.*;
import java.sql.*;
import java.util.*;

public class GestionBanqueImpl extends GestionBanquePOA {
    private POA poa;
    private Connection conn;
    // Map to keep track of activated CORBA objects on the server
    private Map<Integer, Compte> activatedAccounts = new HashMap<>();

    public GestionBanqueImpl(POA poa) {
        this.poa = poa;
        initDatabase();
        loadExistingAccounts(); // Load from MySQL on startup
    }

    private void initDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = "jdbc:mysql://localhost:3306/BanqueDB?useSSL=false";
            this.conn = DriverManager.getConnection(url, "root", "1234");
            System.out.println(">>> Connected to MySQL.");
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadExistingAccounts() {
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM comptes");
            while (rs.next()) {
                int num = rs.getInt("numero");
                String tit = rs.getString("titulaire");
                float sol = rs.getFloat("solde");

                // Re-create the servant and activate it
                CompteImpl servant = new CompteImpl(tit, num, sol, this.conn);
                Compte ref = CompteHelper.narrow(poa.servant_to_reference(servant));

                activatedAccounts.put(num, ref);
                System.out.println(">>> Re-activated account: " + num + " (" + tit + ")");
            }
        } catch (Exception e) { System.err.println("Load error: " + e.getMessage()); }
    }

    @Override
    public Compte nouveau_compte(String titulaire, int numero, float soldeInitial) {
        try {
            // Save to DB
            String sql = "INSERT INTO comptes (numero, titulaire, solde) VALUES (?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, numero);
            pstmt.setString(2, titulaire);
            pstmt.setFloat(3, soldeInitial);
            pstmt.executeUpdate();

            // Create and activate
            CompteImpl servant = new CompteImpl(titulaire, numero, soldeInitial, this.conn);
            Compte ref = CompteHelper.narrow(poa.servant_to_reference(servant));
            activatedAccounts.put(numero, ref);

            return ref;
        } catch (Exception e) { return null; }
    }

    // NEW METHOD: Allows the client to ask the server for an existing account reference
    public Compte chercher_compte(int numero) {
        return activatedAccounts.get(numero);
    }
}
