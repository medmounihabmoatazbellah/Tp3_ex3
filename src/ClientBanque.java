import BanqueModule.*;
import org.omg.CosNaming.*;
import org.omg.CORBA.*;
import java.util.*;

public class ClientBanque {
    public static void main(String[] args) {
        try {
            ORB orb = ORB.init(args, null);
            org.omg.CORBA.Object objRef = orb.resolve_initial_references("NameService");
            NamingContextExt ncRef = NamingContextExtHelper.narrow(objRef);
            GestionBanque banque = GestionBanqueHelper.narrow(ncRef.resolve_str("BanqueService"));

            Scanner sc = new Scanner(System.in);
            // Map to store created account references locally (Key: Account Number)
            Map<Integer, Compte> activeAccounts = new HashMap<>();

            while (true) {
                System.out.println("\n===== MAIN MENU =====");
                System.out.println("1. Create New Account");
                System.out.println("2. Select & Manage Account");
                System.out.println("3. Exit");
                System.out.print("Choice: ");

                int mainChoice = Integer.parseInt(sc.nextLine());

                if (mainChoice == 1) {
                    // --- CREATION LOGIC ---
                    System.out.print("Name: "); String name = sc.nextLine();
                    System.out.print("ID (long): "); int id = Integer.parseInt(sc.nextLine());
                    System.out.print("Initial Solde: "); float s = Float.parseFloat(sc.nextLine());

                    Compte c = banque.nouveau_compte(name, id, s);
                    activeAccounts.put(id, c);
                    System.out.println("Account created and stored locally.");

                } else if (mainChoice == 2) {
// Inside your "Select & Manage Account" logic (Option 2):
                    System.out.print("Enter Account ID: ");
                    int targetId = Integer.parseInt(sc.nextLine());

// Instead of looking in a local Map, ask the SERVER directly
                    Compte selected = banque.chercher_compte(targetId);

                    if (selected != null) {
                        manageAccount(selected, banque, sc);
                    } else {
                        System.out.println("Account " + targetId + " does not exist on the server!");
                    }

                } else {
                    break;
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // Secondary Menu for specific account operations
    private static void manageAccount(Compte acc, GestionBanque banque, Scanner sc) {
        try {
            boolean back = false;
            while (!back) {
                System.out.println("\n--- Managing Account: " + acc.titulaire() + " (ID: " + acc.numero() + ") ---");
                System.out.println("1. Check Balance");
                System.out.println("2. Credit");
                System.out.println("3. Debit");
                System.out.println("4. Prelevement (Transfer)"); // Added this
                System.out.println("5. Show Total Operations");
                System.out.println("6. Back to Main Menu");
                System.out.print("Action: ");

                int action = Integer.parseInt(sc.nextLine());
                switch (action) {
                    case 1:
                        System.out.println("Current Solde: " + acc.solde());
                        break;
                    case 2:
                        System.out.print("Amount to Credit: ");
                        acc.credit(Float.parseFloat(sc.nextLine()));
                        System.out.println("Done.");
                        break;
                    case 3:
                        System.out.print("Amount to Debit: ");
                        acc.debit(Float.parseFloat(sc.nextLine()));
                        System.out.println("Done.");
                        break;
                    case 4:
                        // --- PRELEVEMENT LOGIC ---
                        System.out.print("Enter Destination Account ID: ");
                        int destId = Integer.parseInt(sc.nextLine());

                        // Look up the destination account on the server
                        Compte destination = banque.chercher_compte(destId);

                        if (destination != null) {
                            System.out.print("Amount to Transfer: ");
                            float amount = Float.parseFloat(sc.nextLine());

                            // Perform the remote transfer
                            acc.prelevement(destination, amount);
                            System.out.println("Transfer successful!");
                        } else {
                            System.out.println("Error: Destination account not found.");
                        }
                        break;
                    case 5:
                        System.out.println("Total Ops: " + acc.nombre_operations());
                        break;
                    case 6:
                        back = true;
                        break;
                }
            }
        } catch (Exception e) {
            System.out.println("Operation failed: " + e.getMessage());
        }
    }
}
