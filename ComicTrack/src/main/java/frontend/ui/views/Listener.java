package frontend.ui.views;

import backend.user.UserStorage;
import javax.swing.*;
import java.awt.event.ActionEvent;

public class Listener {

    public static void clicAnnuler(ActionEvent e) {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor((JButton) e.getSource());
        frame.dispose();
    }

    public static void clicSinscrire(ActionEvent e) {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor((JButton) e.getSource());
        frame.dispose();
        SwingUtilities.invokeLater(InscriptionView::new);
    }

    public static void clicSeConnecter(ActionEvent e) {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor((JButton) e.getSource());
        frame.dispose();
        SwingUtilities.invokeLater(ConnexionView::new);
    }

    public static void clicValiderConnexion(JTextField txtIdentifiant, JPasswordField txtMotDePasse) {
        String identifiant = txtIdentifiant.getText();
        String motDePasse = new String(txtMotDePasse.getPassword());

        if (!UserStorage.userExists(identifiant)) {
            JOptionPane.showMessageDialog(null, "L'utilisateur n'existe pas.");
            return;
        }

        if (!UserStorage.validateUser(identifiant, motDePasse)) {
            JOptionPane.showMessageDialog(null, "Le mot de passe est incorrect.");
            return;
        }

        System.out.println("Connexion réussie - Identifiant: " + identifiant);
    }

    public static void clicValiderInscription(JTextField txtIdentifiant, JPasswordField txtMotDePasse) {
        String identifiant = txtIdentifiant.getText();
        String motDePasse = new String(txtMotDePasse.getPassword());

        if (identifiant.isEmpty() || motDePasse.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Attention, les champs Identifiant et Mot de passe ne doivent pas être vides.");
            return;
        }

        if (UserStorage.userExists(identifiant)) {
            JOptionPane.showMessageDialog(null, "L'identifiant existe déjà. Veuillez en choisir un autre.");
            return;
        }

        UserStorage.addUser(identifiant, motDePasse);
        System.out.println("Inscription réussie - Identifiant: " + identifiant);
    }
}
