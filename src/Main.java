import util.ConexionDB;
import vista.Login;
import vista.SetupInicial;
import vista.VentanaPrincipal;
import modelo.Usuario;
import javax.swing.*;
import java.io.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            PrintWriter log = null;
            try {
                File appDir = new File(System.getProperty("user.home"), ".restaurante");
                if (!appDir.exists()) appDir.mkdirs();
                
                File logFile = new File(appDir, "error.log");
                log = new PrintWriter(new FileWriter(logFile, true));
                
                log.println("=== Iniciando app " + java.time.LocalDateTime.now() + " ===");
                
                ConexionDB.inicializar();
                log.println("DB inicializada");
                
                if (ConexionDB.esPrimeraEjecucion()) {
                    log.println("Primera ejecución - creando esquema...");
                    ConexionDB.crearEsquema();
                    log.println("Esquema creado");
                    
                    SetupInicial setup = new SetupInicial(null);
                    setup.setVisible(true);
                    
                    if (!setup.isCompletado()) {
                        log.println("Setup cancelado por usuario");
                        System.exit(0);
                    }
                } else {
                    log.println("BD ya existe - verificando esquema...");
                    ConexionDB.crearEsquema();
                }

                Login login = new Login(null);
                login.setVisible(true);
                
                Usuario usuario = login.getUsuarioAutenticado();
                if (usuario != null) {
                    log.println("Usuario autenticado: " + usuario.getUsuario() + " - " + usuario.getRol());
                    VentanaPrincipal mainWindow = new VentanaPrincipal(usuario);
                    mainWindow.setVisible(true);
                } else {
                    log.println("Login cancelado por usuario");
                    System.exit(0);
                }
                
                log.println("=== App iniciada exitosamente ===");
                
            } catch (Exception e) {
                String errorMsg = "Error al iniciar: " + e.getMessage();
                e.printStackTrace();
                if (log != null) {
                    log.println("ERROR: " + errorMsg);
                    e.printStackTrace(log);
                }
                JOptionPane.showMessageDialog(null, errorMsg + "\n\nConsulte el archivo de log para más detalles.", "Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            } finally {
                if (log != null) log.close();
            }
        });
    }
}