package hn.uth.poo.hotelsys.modelo;
import hn.uth.poo.hotelsys.excepciones.ValidacionException;
public class HabitacionDoble extends Habitacion {
 public static final double TARIFA=1800.0, ADICIONAL_TERCERA_PERSONA=200.0;
 public HabitacionDoble(int numero,int piso){super(numero,piso,TARIFA,3,EstadoHabitacion.DISPONIBLE);}
 @Override public double calcularTarifa(int noches){return calcularTarifa(noches,2);}
 public double calcularTarifa(int noches,int personas){
  if(noches<=0)throw new ValidacionException("Las noches deben ser mayores que cero.");
  if(personas<1||personas>getCapacidad())throw new ValidacionException("La habitación doble admite de 1 a 3 personas.");
  return (getTarifaBase()+(personas==3?ADICIONAL_TERCERA_PERSONA:0))*noches;
 }
}
