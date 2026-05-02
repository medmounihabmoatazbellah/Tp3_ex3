import BanqueModule.*;
import org.omg.PortableServer.*;
import java.sql.*;

public class CompteImpl extends ComptePOA {
    private String titulaire;
    private int numero;
    private float solde;
    private int nbOps = 0;
    private Connection conn; // Database connection

    public CompteImpl(String t, int n, float s, Connection conn) {
        this.titulaire = t;
        this.numero = n;
        this.solde = s;
        this.conn = conn;
    }

    public String titulaire() { return titulaire; }
    public int numero() { return numero; }
    public float solde() { return solde; }

    // Helper method to sync Java object state with MySQL
    private void updateDatabase() {
        try {
            String sql = "UPDATE comptes SET solde = ? WHERE numero = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setFloat(1, this.solde);
            pstmt.setInt(2, this.numero);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to sync with DB: " + e.getMessage());
        }
    }

    public void credit(float montant) {
        this.solde += montant;
        this.nbOps++;
        updateDatabase();
        System.out.println("Compte " + numero + ": Credited " + montant);
    }

    public void debit(float montant) {
        this.solde -= montant;
        this.nbOps++;
        updateDatabase();
        System.out.println("Compte " + numero + ": Debited " + montant);
    }

    public void prelevement(Compte destination, float montant) {
        // We perform the debit locally
        this.debit(montant);
        // We call the credit method on the remote CORBA object (destination)
        destination.credit(montant);
        System.out.println("Transfer: " + montant + " from " + this.numero + " to " + destination.numero());
    }

    public int nombre_operations() {
        return nbOps;
    }
}
