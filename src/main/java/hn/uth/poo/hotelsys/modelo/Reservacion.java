package hn.uth.poo.hotelsys.modelo;
import hn.uth.poo.hotelsys.excepciones.ValidacionException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
public class Reservacion {
 private final int numero; private Huesped huesped; private Habitacion habitacion;
 private LocalDate entrada,salida; private int personas; private EstadoReservacion estado;
 private final List<Consumo> consumos=new ArrayList<>();
 public Reservacion(int numero,Huesped huesped,Habitacion habitacion,LocalDate entrada,LocalDate salida,int personas){
  if(numero<=0)throw new ValidacionException("Número de reservación inválido.");this.numero=numero;
  setHuesped(huesped);setHabitacion(habitacion);setFechas(entrada,salida);setPersonas(personas);estado=EstadoReservacion.CONFIRMADA;
 }
 public int getNumero(){return numero;} public Huesped getHuesped(){return huesped;}
 public void setHuesped(Huesped v){if(v==null)throw new ValidacionException("Huésped obligatorio.");huesped=v;}
 public Habitacion getHabitacion(){return habitacion;}
 public void setHabitacion(Habitacion v){if(v==null)throw new ValidacionException("Habitación obligatoria.");habitacion=v;}
 public LocalDate getEntrada(){return entrada;} public LocalDate getSalida(){return salida;}
 public void setFechas(LocalDate e,LocalDate s){if(e==null||s==null||!s.isAfter(e))throw new ValidacionException("La salida debe ser posterior a la entrada.");entrada=e;salida=s;}
 public int getPersonas(){return personas;}
 public void setPersonas(int v){if(v<1||(habitacion!=null&&v>habitacion.getCapacidad()))throw new ValidacionException("Cantidad de personas fuera de capacidad.");personas=v;}
 public EstadoReservacion getEstado(){return estado;}
 public List<Consumo> getConsumos(){return Collections.unmodifiableList(consumos);}
 public void agregarConsumo(Consumo c){if(estado!=EstadoReservacion.OCUPADA)throw new ValidacionException("Solo se agregan consumos a reservaciones OCUPADAS.");if(c==null)throw new ValidacionException("Consumo obligatorio.");consumos.add(c);}
 public void registrarEntrada(){if(estado!=EstadoReservacion.CONFIRMADA)throw new ValidacionException("La reservación no está CONFIRMADA.");estado=EstadoReservacion.OCUPADA;habitacion.setEstado(EstadoHabitacion.OCUPADA);}
 public void finalizar(){if(estado!=EstadoReservacion.OCUPADA)throw new ValidacionException("Solo una reservación OCUPADA puede finalizar.");estado=EstadoReservacion.FINALIZADA;habitacion.setEstado(EstadoHabitacion.DISPONIBLE);}
 public void cancelar(){if(estado!=EstadoReservacion.CONFIRMADA)throw new ValidacionException("Solo una reservación CONFIRMADA puede cancelarse.");estado=EstadoReservacion.CANCELADA;}
 public long getNoches(){return ChronoUnit.DAYS.between(entrada,salida);}
 public double calcularTotal(){double total=habitacion instanceof HabitacionDoble?((HabitacionDoble)habitacion).calcularTarifa((int)getNoches(),personas):habitacion.calcularTarifa((int)getNoches());for(Consumo c:consumos)total+=c.getMonto();return total;}
}
