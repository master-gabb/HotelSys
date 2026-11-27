package hn.uth.poo.hotelsys.modelo;
import hn.uth.poo.hotelsys.excepciones.ValidacionException;
import java.time.LocalDateTime;
public class TipoCambio {
 private final String moneda; private final double valor; private final LocalDateTime fechaConsulta;
 public TipoCambio(String moneda,double valor,LocalDateTime fechaConsulta){
  if(moneda==null||moneda.isBlank()||!Double.isFinite(valor)||valor<=0||fechaConsulta==null)throw new ValidacionException("Datos de tipo de cambio inválidos.");
  this.moneda=moneda.trim().toUpperCase();this.valor=valor;this.fechaConsulta=fechaConsulta;
 }
 public String getMoneda(){return moneda;} public double getValor(){return valor;} public LocalDateTime getFechaConsulta(){return fechaConsulta;}
}
