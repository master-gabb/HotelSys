package hn.uth.poo.hotelsys.excepciones;
public class HotelSysException extends RuntimeException {
    public HotelSysException(String message) { super(message); }
    public HotelSysException(String message, Throwable cause) { super(message, cause); }
}
