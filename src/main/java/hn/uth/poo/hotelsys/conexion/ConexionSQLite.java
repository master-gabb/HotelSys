package hn.uth.poo.hotelsys.conexion;
import java.sql.*; import java.nio.file.*;
public final class ConexionSQLite {
    private static volatile String URL="jdbc:sqlite:hotelsys.db";
    public static void configurarUrl(String url){if(url==null||!url.startsWith("jdbc:sqlite:"))throw new IllegalArgumentException("URL SQLite inválida");URL=url;}
    private ConexionSQLite(){}
    public static Connection abrir() throws SQLException {Connection c=DriverManager.getConnection(URL);try(Statement s=c.createStatement()){s.execute("PRAGMA foreign_keys=ON");}return c;}
    public static void inicializar() throws SQLException {
        try(Connection c=abrir();Statement s=c.createStatement()){
            s.executeUpdate("CREATE TABLE IF NOT EXISTS habitacion(id INTEGER PRIMARY KEY AUTOINCREMENT, numero INTEGER NOT NULL UNIQUE, piso INTEGER NOT NULL, tipo TEXT NOT NULL, capacidad INTEGER NOT NULL, estado TEXT NOT NULL)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS huesped(id INTEGER PRIMARY KEY AUTOINCREMENT,nombre TEXT NOT NULL,documento TEXT NOT NULL UNIQUE,telefono TEXT NOT NULL,correo TEXT NOT NULL)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS reservacion(id INTEGER PRIMARY KEY AUTOINCREMENT,huesped_id INTEGER NOT NULL REFERENCES huesped(id),habitacion_id INTEGER NOT NULL REFERENCES habitacion(id),entrada TEXT NOT NULL,salida TEXT NOT NULL,personas INTEGER NOT NULL,estado TEXT NOT NULL,total REAL DEFAULT 0)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS consumo(id INTEGER PRIMARY KEY AUTOINCREMENT,reservacion_id INTEGER NOT NULL REFERENCES reservacion(id) ON DELETE CASCADE,descripcion TEXT NOT NULL,monto REAL NOT NULL,fecha TEXT NOT NULL)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS tipo_cambio(id INTEGER PRIMARY KEY AUTOINCREMENT,moneda TEXT NOT NULL,valor REAL NOT NULL,fecha_consulta TEXT NOT NULL)");
            try(ResultSet rs=s.executeQuery("SELECT COUNT(*) FROM habitacion")){if(rs.next()&&rs.getInt(1)==0){for(int i=1;i<=40;i++){String tipo=i<=20?"SENCILLA":i<=34?"DOBLE":"SUITE";int cap=tipo.equals("SENCILLA")?1:tipo.equals("DOBLE")?3:4;try(PreparedStatement p=c.prepareStatement("INSERT INTO habitacion(numero,piso,tipo,capacidad,estado) VALUES(?,?,?,?,?)")){p.setInt(1,i);p.setInt(2,(i-1)/10+1);p.setString(3,tipo);p.setInt(4,cap);p.setString(5,"DISPONIBLE");p.executeUpdate();}}}}
        }
    }
}
