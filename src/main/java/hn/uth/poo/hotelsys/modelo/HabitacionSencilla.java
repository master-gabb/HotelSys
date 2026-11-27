package hn.uth.poo.hotelsys.modelo;
import hn.uth.poo.hotelsys.excepciones.ValidacionException;
public class HabitacionSencilla extends Habitacion {
 public static final double TARIFA=1200.0;
 public HabitacionSencilla(int numero,int piso){super(numero,piso,TARIFA,1,EstadoHabitacion.DISPONIBLE);}
 @Override public double calcularTarifa(int noches){if(noches<=0)throw new ValidacionException("Las noches deben ser mayores que cero.");return getTarifaBase()*noches;}
}
