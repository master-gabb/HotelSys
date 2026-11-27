package hn.uth.poo.hotelsys.excepciones;
public class HotelSysException extends RuntimeException {
 public HotelSysException(String mensaje) { super(mensaje); }
 public HotelSysException(String mensaje, Throwable causa) { super(mensaje, causa); }
}
