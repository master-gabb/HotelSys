package hn.uth.poo.hotelsys.modelo;
import java.time.LocalDate;
public record Consumo(int id, String descripcion, double monto, LocalDate fecha) {
    public Consumo { if(descripcion==null||descripcion.isBlank()||monto<=0||fecha==null) throw new IllegalArgumentException("Consumo inválido"); }
}
