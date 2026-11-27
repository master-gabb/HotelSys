package hn.uth.poo.hotelsys.modelo;
import hn.uth.poo.hotelsys.excepciones.ValidacionException;
import java.util.*;
public class Hotel {
 private final String nombre; private final List<Habitacion> habitaciones=new ArrayList<>();
 private final Map<Integer,Habitacion> habitacionesPorNumero=new HashMap<>();
 public Hotel(String nombre){if(nombre==null||nombre.isBlank())throw new ValidacionException("Nombre del hotel obligatorio.");this.nombre=nombre.trim();}
 public String getNombre(){return nombre;}
 public List<Habitacion> getHabitaciones(){return Collections.unmodifiableList(habitaciones);}
 public Map<Integer,Habitacion> getHabitacionesPorNumero(){return Collections.unmodifiableMap(habitacionesPorNumero);}
 public void agregarHabitacion(Habitacion h){if(h==null)throw new ValidacionException("Habitación obligatoria.");if(habitacionesPorNumero.containsKey(h.getNumero()))throw new ValidacionException("Número de habitación duplicado.");habitaciones.add(h);habitacionesPorNumero.put(h.getNumero(),h);}
}
