package hn.uth.poo.hotelsys.modelo;
public abstract class Habitacion implements Cobrable {
    private int id, numero, piso, capacidad;
    private EstadoHabitacion estado;
    protected Habitacion(int id, int numero, int piso, int capacidad, EstadoHabitacion estado) {
        if(numero<=0 || piso<0 || capacidad<=0) throw new IllegalArgumentException("Número, piso o capacidad inválidos.");
        this.id=id; this.numero=numero; this.piso=piso; this.capacidad=capacidad; this.estado=estado;
    }
    public int getId(){return id;} public int getNumero(){return numero;} public int getPiso(){return piso;}
    public int getCapacidad(){return capacidad;} public EstadoHabitacion getEstado(){return estado;}
    public void setEstado(EstadoHabitacion estado){if(estado==null) throw new IllegalArgumentException("Estado requerido"); this.estado=estado;}
    public abstract String getTipo();
    @Override public String toString(){return numero+" - "+getTipo()+" ("+estado+")";}
}
