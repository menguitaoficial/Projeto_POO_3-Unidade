package Principal;

import dao.ConexaoFactory;
import view.TelaControleVeiculos;
import javax.swing.*;

public class App {
    public static void main(String[] args) {
        try {
            ConexaoFactory.criarTabelas();
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Erro ao preparar o banco de dados: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(() -> new TelaControleVeiculos().setVisible(true));
    }
}
