package hn.uth.poo.hotelsys.modelo;
import java.util.*;import java.util.stream.Collectors;
public class Hotel {
 private final String nombre; private final List<Habitacion> habitaciones=new ArrayList<>(); private final Map<Integer,Habitacion> porNumero=new HashMap<>();
 public Hotel(String nombre){if(nombre==null||nombre.isBlank())throw new IllegalArgumentException("Nombre obligatorio");this.nombre=nombre;}
 public String getNombre(){return nombre;} public void agregarHabitacion(Habitacion h){if(porNumero.putIfAbsent(h.getNumero(),h)!=null)throw new IllegalArgumentException("Número de habitación repetido");habitaciones.add(h);}
 public Optional<Habitacion> buscarPorNumero(int numero){return Optional.ofNullable(porNumero.get(numero));}
 public List<Habitacion> disponibles(){return habitaciones.stream().filter(h->h.getEstado()==EstadoHabitacion.DISPONIBLE).sorted(Comparator.comparingInt(Habitacion::getNumero)).collect(Collectors.toList());}
 public List<Habitacion> getHabitaciones(){return Collections.unmodifiableList(habitaciones);}
}
