package hn.uth.poo.hotelsys.modelo;
import hn.uth.poo.hotelsys.excepciones.ValidacionException;
public class Suite extends Habitacion {
 public static final double TARIFA=3500.0, DESCUENTO=0.10;
 public Suite(int numero,int piso){super(numero,piso,TARIFA,4,EstadoHabitacion.DISPONIBLE);}
 @Override public double calcularTarifa(int noches){
  if(noches<=0)throw new ValidacionException("Las noches deben ser mayores que cero.");
  double subtotal=getTarifaBase()*noches; return noches>=3?subtotal*(1-DESCUENTO):subtotal;
 }
}
