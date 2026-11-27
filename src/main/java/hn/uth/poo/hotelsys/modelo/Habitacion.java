package hn.uth.poo.hotelsys.modelo;
import hn.uth.poo.hotelsys.excepciones.ValidacionException;
public abstract class Habitacion implements Cobrable {
 private int numero, piso, capacidad;
 private double tarifaBase;
 private EstadoHabitacion estado;
 protected Habitacion(int numero,int piso,double tarifaBase,int capacidad,EstadoHabitacion estado) {
  setNumero(numero); setPiso(piso); setTarifaBase(tarifaBase); setCapacidad(capacidad); setEstado(estado);
 }
 public int getNumero(){return numero;}
 public void setNumero(int v){if(v<=0)throw new ValidacionException("El número debe ser positivo.");numero=v;}
 public int getPiso(){return piso;}
 public void setPiso(int v){if(v<0)throw new ValidacionException("El piso no puede ser negativo.");piso=v;}
 public double getTarifaBase(){return tarifaBase;}
 protected void setTarifaBase(double v){if(!Double.isFinite(v)||v<=0)throw new ValidacionException("Tarifa inválida.");tarifaBase=v;}
 public int getCapacidad(){return capacidad;}
 public void setCapacidad(int v){if(v<=0)throw new ValidacionException("Capacidad inválida.");capacidad=v;}
 public EstadoHabitacion getEstado(){return estado;}
 public void setEstado(EstadoHabitacion v){if(v==null)throw new ValidacionException("Estado obligatorio.");estado=v;}
 @Override public String toString(){return "Habitación "+numero+" ("+getClass().getSimpleName()+")";}
}
