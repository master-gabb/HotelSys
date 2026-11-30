package hn.uth.poo.hotelsys;
import hn.uth.poo.hotelsys.conexion.ConexionSQLite;import hn.uth.poo.hotelsys.dao.HuespedDAO;import hn.uth.poo.hotelsys.modelo.Huesped;import org.junit.jupiter.api.Test;import org.junit.jupiter.api.io.TempDir;import java.nio.file.Path;import java.sql.*;import static org.junit.jupiter.api.Assertions.*;
class DaoSQLiteTest {
 @TempDir Path temp;
 @Test void daoGuardaYConsultaEnBaseTemporal()throws Exception{Path db=temp.resolve("dao-test.db");ConexionSQLite.configurarUrl("jdbc:sqlite:"+db);try(Connection c=ConexionSQLite.abrir();Statement s=c.createStatement()){s.execute("CREATE TABLE huesped(id INTEGER PRIMARY KEY AUTOINCREMENT,nombre TEXT NOT NULL,documento TEXT NOT NULL UNIQUE,telefono TEXT NOT NULL,correo TEXT NOT NULL)");}HuespedDAO dao=new HuespedDAO();Huesped saved=dao.guardar(new Huesped(0,"Ana Pérez","0801199900001","99990000","ana@example.com"));assertTrue(saved.getId()>0);assertEquals("Ana Pérez",dao.buscarPorId(saved.getId()).orElseThrow().getNombre());assertEquals(1,dao.listar().size());assertTrue(dao.eliminar(saved.getId()));ConexionSQLite.configurarUrl("jdbc:sqlite:hotelsys.db");}
}
