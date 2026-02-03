package DB;

import java.sql.Connection;
import java.sql.DriverManager;

public class Conexion {
    Connection conectar = null;

    String dataBase = "BaseNegocio.db";
    String direccion = "jdbc:sqlite:" + System.getProperty("user.dir")+ "/"+ dataBase;

    public Connection establecerConexion(){
        Connection conectar = null;
        try {
            Class.forName("org.sqlite.JDBC");
            conectar = DriverManager.getConnection(direccion);
            //System.out.println("Se conecto a la base de datos Correctamente");
        } catch (Exception e) {
            System.out.println("No se pudo conectar" + e.toString());
        }
        return conectar;
    }

    public void cerrarConexion(){
        try {
            if(conectar != null){
                conectar.close();
                System.out.println("Se cerro la conexión correctamente");
            }
        } catch (Exception e) {
            System.out.println("No se cerro la conexión" + e.toString());
        }
    }

}
