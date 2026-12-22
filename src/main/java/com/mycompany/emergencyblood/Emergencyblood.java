package com.mycompany.emergencyblood;

import com.mycompany.emergencyblood.ui.LoginFrame;
import com.mycompany.emergencyblood.util.Database;
import javax.swing.SwingUtilities;

public class Emergencyblood {
    public static void main(String[] args) {
        Database.initialize();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
