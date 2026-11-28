package hn.uth.poo.hotelsys.servicio;
import hn.uth.poo.hotelsys.conexion.ConexionSQLite;import hn.uth.poo.hotelsys.modelo.*;import java.sql.*;import java.time.*;import java.util.*;
public class ReservacionServicio {
 public int crear(int huesped,int habitacion,LocalDate entrada,LocalDate salida,int personas){
  if(!salida.isAfter(entrada))throw new IllegalArgumentException("La salida debe ser posterior a la entrada.");
  try(Connection c=ConexionSQLite.abrir()){
   c.setAutoCommit(false);
   try{
    int cap;String tipo;try(PreparedStatement p=c.prepareStatement("SELECT capacidad,tipo FROM habitacion WHERE id=? AND estado<>'MANTENIMIENTO'")){p.setInt(1,habitacion);try(ResultSet r=p.executeQuery()){if(!r.next())throw new IllegalArgumentException("Habitación no disponible.");cap=r.getInt(1);tipo=r.getString(2);}}
    if(personas>cap)throw new IllegalArgumentException("La cantidad de personas supera la capacidad.");
    String q="SELECT COUNT(*) FROM reservacion WHERE habitacion_id=? AND estado IN ('CONFIRMADA','OCUPADA') AND NOT(salida<=? OR entrada>=?)";
    try(PreparedStatement p=c.prepareStatement(q)){p.setInt(1,habitacion);p.setString(2,entrada.toString());p.setString(3,salida.toString());try(ResultSet r=p.executeQuery()){r.next();if(r.getInt(1)>0)throw new IllegalArgumentException("La habitación ya está reservada en esas fechas.");}}
    try(PreparedStatement p=c.prepareStatement("INSERT INTO reservacion(huesped_id,habitacion_id,entrada,salida,personas,estado,total) VALUES(?,?,?,?,?,'CONFIRMADA',0)",Statement.RETURN_GENERATED_KEYS)){p.setInt(1,huesped);p.setInt(2,habitacion);p.setString(3,entrada.toString());p.setString(4,salida.toString());p.setInt(5,personas);p.executeUpdate();try(ResultSet k=p.getGeneratedKeys()){k.next();int id=k.getInt(1);c.commit();return id;}}
   }catch(SQLException | RuntimeException e){c.rollback();throw e;}
  }catch(SQLException e){throw new RuntimeException("Error al crear reservación: "+e.getMessage(),e);}
 }
 public void cambiarEstado(int id,EstadoReservacion estado){
  try(Connection c=ConexionSQLite.abrir()){c.setAutoCommit(false);try{
   int habitacion;String actual;try(PreparedStatement q=c.prepareStatement("SELECT habitacion_id,estado FROM reservacion WHERE id=?")){q.setInt(1,id);try(ResultSet r=q.executeQuery()){if(!r.next())throw new IllegalArgumentException("Reservación no encontrada.");habitacion=r.getInt(1);actual=r.getString(2);}}
   if(actual.equals("FINALIZADA")||actual.equals("CANCELADA"))throw new IllegalStateException("La reservación ya terminó.");
   if(estado==EstadoReservacion.OCUPADA&&!actual.equals("CONFIRMADA"))throw new IllegalStateException("Solo una confirmada puede registrar entrada.");
   if(estado==EstadoReservacion.FINALIZADA)throw new IllegalStateException("Use Registrar salida para cerrar y cobrar.");
   try(PreparedStatement p=c.prepareStatement("UPDATE reservacion SET estado=? WHERE id=?")){p.setString(1,estado.name());p.setInt(2,id);p.executeUpdate();}
   if(estado==EstadoReservacion.OCUPADA||estado==EstadoReservacion.CANCELADA){try(PreparedStatement p=c.prepareStatement("UPDATE habitacion SET estado=? WHERE id=?")){p.setString(1,estado==EstadoReservacion.OCUPADA?"OCUPADA":"DISPONIBLE");p.setInt(2,habitacion);p.executeUpdate();}}
   c.commit();
  }catch(SQLException|RuntimeException e){c.rollback();throw e;}}
  catch(SQLException e){throw new RuntimeException("No se pudo cambiar el estado: "+e.getMessage(),e);}
 }
 public void agregarConsumo(int id,String descripcion,double monto){
  if(descripcion==null||descripcion.isBlank())throw new IllegalArgumentException("Ingrese la descripción del consumo.");
  if(monto<=0)throw new IllegalArgumentException("El monto del consumo debe ser mayor que cero.");
  try(Connection c=ConexionSQLite.abrir()){
   c.setAutoCommit(false);
   try{
    String q="SELECT r.entrada,r.salida,r.personas,h.tipo FROM reservacion r JOIN habitacion h ON h.id=r.habitacion_id WHERE r.id=? AND r.estado='OCUPADA'";
    LocalDate entrada,salida;int personas;String tipo;
    try(PreparedStatement p=c.prepareStatement(q)){
     p.setInt(1,id);
     try(ResultSet r=p.executeQuery()){
      if(!r.next())throw new IllegalStateException("Solo se agregan consumos a reservaciones OCUPADAS.");
      entrada=LocalDate.parse(r.getString(1));salida=LocalDate.parse(r.getString(2));personas=r.getInt(3);tipo=r.getString(4);
     }
    }
    try(PreparedStatement p=c.prepareStatement("INSERT INTO consumo(reservacion_id,descripcion,monto,fecha) VALUES(?,?,?,?)")){
     p.setInt(1,id);p.setString(2,descripcion.trim());p.setDouble(3,monto);p.setString(4,LocalDate.now().toString());p.executeUpdate();
    }
    long noches=Math.max(1,java.time.temporal.ChronoUnit.DAYS.between(entrada,salida));
    Habitacion room=switch(tipo){case "SENCILLA"->new HabitacionSencilla(0,1,1,EstadoHabitacion.OCUPADA);case "DOBLE"->new HabitacionDoble(0,1,1,EstadoHabitacion.OCUPADA);default->new Suite(0,1,1,EstadoHabitacion.OCUPADA);};
    double base=room instanceof HabitacionDoble d?d.calcularTarifa((int)noches,personas):room.calcularTarifa((int)noches);
    double consumos;
    try(PreparedStatement p=c.prepareStatement("SELECT COALESCE(SUM(monto),0) FROM consumo WHERE reservacion_id=?")){
     p.setInt(1,id);try(ResultSet r=p.executeQuery()){r.next();consumos=r.getDouble(1);}
    }
    try(PreparedStatement p=c.prepareStatement("UPDATE reservacion SET total=? WHERE id=? AND estado='OCUPADA'")){
     p.setDouble(1,base+consumos);p.setInt(2,id);p.executeUpdate();
    }
    c.commit();
   }catch(SQLException|RuntimeException e){c.rollback();throw e;}
  }catch(SQLException e){throw new RuntimeException("No se pudo registrar el consumo: "+e.getMessage(),e);}
 }
 public double registrarSalida(int id){
  try(Connection c=ConexionSQLite.abrir()){c.setAutoCommit(false);try{
   String q="SELECT r.habitacion_id,r.entrada,r.salida,r.personas,h.tipo,COALESCE(SUM(c.monto),0) FROM reservacion r JOIN habitacion h ON h.id=r.habitacion_id LEFT JOIN consumo c ON c.reservacion_id=r.id WHERE r.id=? AND r.estado='OCUPADA' GROUP BY r.id";
   int hab,personas;long noches;String tipo;double extras;
   try(PreparedStatement p=c.prepareStatement(q)){p.setInt(1,id);try(ResultSet r=p.executeQuery()){if(!r.next())throw new IllegalStateException("Debe registrar entrada antes de la salida.");hab=r.getInt(1);noches=Math.max(1,java.time.temporal.ChronoUnit.DAYS.between(LocalDate.parse(r.getString(2)),LocalDate.parse(r.getString(3))));personas=r.getInt(4);tipo=r.getString(5);extras=r.getDouble(6);}}
   Habitacion room=switch(tipo){case "SENCILLA"->new HabitacionSencilla(0,1,1,EstadoHabitacion.OCUPADA);case "DOBLE"->new HabitacionDoble(0,1,1,EstadoHabitacion.OCUPADA);default->new Suite(0,1,1,EstadoHabitacion.OCUPADA);};
   double base=room instanceof HabitacionDoble d?d.calcularTarifa((int)noches,personas):room.calcularTarifa((int)noches);double total=base+extras;
   try(PreparedStatement p=c.prepareStatement("UPDATE reservacion SET total=?,estado='FINALIZADA' WHERE id=? AND estado='OCUPADA'")){p.setDouble(1,total);p.setInt(2,id);p.executeUpdate();}
   try(PreparedStatement p=c.prepareStatement("UPDATE habitacion SET estado='DISPONIBLE' WHERE id=?")){p.setInt(1,hab);p.executeUpdate();}
   c.commit();return total;
  }catch(SQLException | RuntimeException e){c.rollback();throw e;}}catch(SQLException e){throw new RuntimeException("Error al registrar salida: "+e.getMessage(),e);}
 }
 public List<String[]> listar(){List<String[]> l=new ArrayList<>();try(Connection c=ConexionSQLite.abrir();PreparedStatement p=c.prepareStatement("SELECT r.id,h.nombre,ha.numero,r.entrada,r.salida,r.personas,r.estado,r.total FROM reservacion r JOIN huesped h ON h.id=r.huesped_id JOIN habitacion ha ON ha.id=r.habitacion_id ORDER BY r.id DESC");ResultSet r=p.executeQuery()){while(r.next())l.add(new String[]{""+r.getInt(1),r.getString(2),""+r.getInt(3),r.getString(4),r.getString(5),""+r.getInt(6),r.getString(7),""+r.getDouble(8)});return l;}catch(SQLException e){throw new RuntimeException(e);}}
 public List<String[]> disponibles(LocalDate desde,LocalDate hasta){List<String[]> l=new ArrayList<>();String q="SELECT id,numero,tipo,capacidad FROM habitacion h WHERE estado<>'MANTENIMIENTO' AND NOT EXISTS(SELECT 1 FROM reservacion r WHERE r.habitacion_id=h.id AND r.estado IN ('CONFIRMADA','OCUPADA') AND NOT(r.salida<=? OR r.entrada>=?)) ORDER BY numero";try(Connection c=ConexionSQLite.abrir();PreparedStatement p=c.prepareStatement(q)){p.setString(1,desde.toString());p.setString(2,hasta.toString());try(ResultSet r=p.executeQuery()){while(r.next())l.add(new String[]{""+r.getInt(1),""+r.getInt(2),r.getString(3),""+r.getInt(4)});}return l;}catch(SQLException e){throw new RuntimeException(e);}}
 public List<String[]> consultarDisponibilidad(LocalDate desde,LocalDate hasta){
  if(desde==null||hasta==null||!hasta.isAfter(desde))throw new IllegalArgumentException("El rango de fechas no es válido.");
  List<String[]> l=new ArrayList<>();
  String q="SELECT h.id,h.numero,h.tipo,h.capacidad,CASE WHEN h.estado='MANTENIMIENTO' THEN 'NO DISPONIBLE' WHEN EXISTS(SELECT 1 FROM reservacion r WHERE r.habitacion_id=h.id AND r.estado IN ('CONFIRMADA','OCUPADA') AND NOT(r.salida<=? OR r.entrada>=?)) THEN 'NO DISPONIBLE' ELSE 'DISPONIBLE' END AS disponibilidad FROM habitacion h ORDER BY h.numero";
  try(Connection c=ConexionSQLite.abrir();PreparedStatement p=c.prepareStatement(q)){
   p.setString(1,desde.toString());p.setString(2,hasta.toString());
   try(ResultSet r=p.executeQuery()){while(r.next())l.add(new String[]{String.valueOf(r.getInt("id")),String.valueOf(r.getInt("numero")),r.getString("tipo"),String.valueOf(r.getInt("capacidad")),r.getString("disponibilidad")});}
   return l;
  }catch(SQLException e){throw new RuntimeException("No se pudo consultar la disponibilidad: "+e.getMessage(),e);}
 }
}
