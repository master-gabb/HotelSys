package hn.uth.poo.hotelsys.modelo;
import java.time.LocalDate; import java.util.*;
public class Reservacion {
    private int id, huespedId, habitacionId, personas; private LocalDate entrada,salida;
    private EstadoReservacion estado; private double total; private final List<Consumo> consumos=new ArrayList<>();
    public Reservacion(int id,int huespedId,int habitacionId,LocalDate entrada,LocalDate salida,int personas,EstadoReservacion estado){
        if(entrada==null||salida==null||!salida.isAfter(entrada))throw new IllegalArgumentException("La salida debe ser posterior a la entrada.");
        if(personas<=0)throw new IllegalArgumentException("Número de personas inválido.");
        this.id=id;this.huespedId=huespedId;this.habitacionId=habitacionId;this.entrada=entrada;this.salida=salida;this.personas=personas;this.estado=estado;
    }
    public int getId(){return id;} public int getHuespedId(){return huespedId;} public int getHabitacionId(){return habitacionId;}
    public LocalDate getEntrada(){return entrada;} public LocalDate getSalida(){return salida;} public int getPersonas(){return personas;}
    public EstadoReservacion getEstado(){return estado;} public double getTotal(){return total;}
    public void agregarConsumo(Consumo c){if(estado!=EstadoReservacion.OCUPADA)throw new IllegalStateException("Solo se agregan consumos a reservaciones OCUPADAS.");consumos.add(c);}
    public List<Consumo> getConsumos(){return Collections.unmodifiableList(consumos);}
    public void cambiarEstado(EstadoReservacion nuevo){
        if(estado==EstadoReservacion.FINALIZADA||estado==EstadoReservacion.CANCELADA)throw new IllegalStateException("Una reservación finalizada o cancelada no cambia de estado.");
        if(nuevo==EstadoReservacion.OCUPADA&&estado!=EstadoReservacion.CONFIRMADA)throw new IllegalStateException("Solo una confirmada puede ocupar habitación.");
        if(nuevo==EstadoReservacion.FINALIZADA&&estado!=EstadoReservacion.OCUPADA)throw new IllegalStateException("Debe registrar entrada antes de la salida.");
        estado=nuevo;
    }
    public void setTotal(double total){if(total<0)throw new IllegalArgumentException("Total inválido");this.total=total;}
}
