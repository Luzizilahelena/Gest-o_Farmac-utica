package farmacia;

import farmacia.view.LoginFrame;

public class Main {
    public static void main(String[] args) {
        // 1. Initialize JPA early (optional, but catches DB errors at startup)
        try {
            farmacia.util.JPAUtil.getEntityManagerFactory();
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error connecting to Database: " + e.getMessage());
        }
        
        // Configurar look and feel
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Criar e exibir a tela de login
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new LoginFrame().setVisible(true);
            }
        });
    }
}