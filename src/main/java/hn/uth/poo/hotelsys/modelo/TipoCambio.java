package hn.uth.poo.hotelsys.modelo;
import java.time.LocalDateTime;
public record TipoCambio(String moneda,double valor,LocalDateTime fechaConsulta){public TipoCambio{if(moneda==null||moneda.isBlank()||valor<=0||fechaConsulta==null)throw new IllegalArgumentException("Tipo de cambio inválido");}}
