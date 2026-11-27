package hn.uth.poo.hotelsys.modelo;
public class HabitacionDoble extends Habitacion {
    public HabitacionDoble(int id,int numero,int piso,EstadoHabitacion estado){super(id,numero,piso,3,estado);}
    public double calcularTarifa(int noches){if(noches<=0)throw new IllegalArgumentException("Las noches deben ser mayores que cero.");return 1800.0*noches;}
    public double calcularTarifa(int noches,int personas){if(personas<1||personas>3)throw new IllegalArgumentException("Capacidad máxima: 3 personas.");return calcularTarifa(noches)+Math.max(0,personas-2)*200.0*noches;}
    public String getTipo(){return "DOBLE";}
}
