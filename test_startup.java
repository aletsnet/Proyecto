import util.ConexionDB;
public class test_startup {
    public static void main(String[] args) {
        try {
            System.out.println("1. Inicializando...");
            ConexionDB.inicializar();
            System.out.println("2. Creando esquema...");
            ConexionDB.crearEsquema();
            System.out.println("3. Verificando...");
            System.out.println("Primera ejecucion: " + ConexionDB.esPrimeraEjecucion());
            System.out.println("OK - Setup completo");
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
