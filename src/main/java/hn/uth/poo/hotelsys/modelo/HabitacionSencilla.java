package hn.uth.poo.hotelsys.modelo;
public class HabitacionSencilla extends Habitacion {
    public HabitacionSencilla(int id,int numero,int piso,EstadoHabitacion estado){super(id,numero,piso,1,estado);}
    public double calcularTarifa(int noches){validarNoches(noches);return 1200.0*noches;}
    private void validarNoches(int n){if(n<=0)throw new IllegalArgumentException("Las noches deben ser mayores que cero.");}
    public String getTipo(){return "SENCILLA";}
}
