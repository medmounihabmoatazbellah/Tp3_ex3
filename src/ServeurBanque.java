import BanqueModule.*;
import org.omg.CosNaming.*;
import org.omg.CORBA.*;
import org.omg.PortableServer.*;

public class ServeurBanque {
    public static void main(String[] args) {
        try {
            ORB orb = ORB.init(args, null);
            POA rootpoa = POAHelper.narrow(orb.resolve_initial_references("RootPOA"));
            rootpoa.the_POAManager().activate();

            // Création du servant pour la gestion des comptes
            GestionBanqueImpl gestionServant = new GestionBanqueImpl(rootpoa);
            org.omg.CORBA.Object ref = rootpoa.servant_to_reference(gestionServant);
            GestionBanque ghref = GestionBanqueHelper.narrow(ref);

            // Utilisation du service de nommage (ou affichage de l'IOR)
            org.omg.CORBA.Object objRef = orb.resolve_initial_references("NameService");
            NamingContextExt ncRef = NamingContextExtHelper.narrow(objRef);
            NameComponent path[] = ncRef.to_name("BanqueService");
            ncRef.rebind(path, ghref);

            System.out.println("Serveur prêt...");
            orb.run();
        } catch (Exception e) { e.printStackTrace(); }
    }
}
