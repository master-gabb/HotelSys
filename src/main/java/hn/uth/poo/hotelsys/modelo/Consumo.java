package hn.uth.poo.hotelsys.modelo;
import hn.uth.poo.hotelsys.excepciones.ValidacionException;
import java.time.LocalDate;
public class Consumo {
 private int id; private String descripcion; private double monto; private LocalDate fecha;
 public Consumo(int id,String descripcion,double monto,LocalDate fecha){setId(id);setDescripcion(descripcion);setMonto(monto);setFecha(fecha);}
 public int getId(){return id;} public void setId(int v){if(v<0)throw new ValidacionException("ID inválido.");id=v;}
 public String getDescripcion(){return descripcion;} public void setDescripcion(String v){if(v==null||v.isBlank())throw new ValidacionException("Descripción obligatoria.");descripcion=v.trim();}
 public double getMonto(){return monto;} public void setMonto(double v){if(!Double.isFinite(v)||v<=0)throw new ValidacionException("Monto inválido.");monto=v;}
 public LocalDate getFecha(){return fecha;} public void setFecha(LocalDate v){if(v==null)throw new ValidacionException("Fecha obligatoria.");fecha=v;}
}
