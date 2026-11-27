package hn.uth.poo.hotelsys.modelo;
public class Suite extends Habitacion {
    public Suite(int id,int numero,int piso,EstadoHabitacion estado){super(id,numero,piso,4,estado);}
    public double calcularTarifa(int noches){if(noches<=0)throw new IllegalArgumentException("Las noches deben ser mayores que cero.");double total=3500.0*noches;return noches>=3?total*.90:total;}
    public String getTipo(){return "SUITE";}
}
