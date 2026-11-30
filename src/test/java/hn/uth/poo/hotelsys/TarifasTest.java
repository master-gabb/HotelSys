package hn.uth.poo.hotelsys;
import hn.uth.poo.hotelsys.modelo.*;import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;
class TarifasTest {
 @Test void sencilla(){assertEquals(2400,new HabitacionSencilla(1,1,1,EstadoHabitacion.DISPONIBLE).calcularTarifa(2));}
 @Test void dobleDosPersonas(){assertEquals(3600,new HabitacionDoble(1,1,1,EstadoHabitacion.DISPONIBLE).calcularTarifa(2,2));}
 @Test void dobleTerceraPersona(){assertEquals(4000,new HabitacionDoble(1,1,1,EstadoHabitacion.DISPONIBLE).calcularTarifa(2,3));}
 @Test void suiteDosNoches(){assertEquals(7000,new Suite(1,1,1,EstadoHabitacion.DISPONIBLE).calcularTarifa(2));}
 @Test void suiteTresNochesDescuento(){assertEquals(9450,new Suite(1,1,1,EstadoHabitacion.DISPONIBLE).calcularTarifa(3));}
 @Test void nochesInvalidas(){assertThrows(IllegalArgumentException.class,()->new Suite(1,1,1,EstadoHabitacion.DISPONIBLE).calcularTarifa(0));}
 @Test void fechasInvalidas(){assertThrows(IllegalArgumentException.class,()->new Reservacion(1,1,1,java.time.LocalDate.now(),java.time.LocalDate.now(),1,EstadoReservacion.CONFIRMADA));}
 @Test void noAgregarConsumoSinEntrada(){Reservacion r=new Reservacion(1,1,1,java.time.LocalDate.now(),java.time.LocalDate.now().plusDays(1),1,EstadoReservacion.CONFIRMADA);assertThrows(IllegalStateException.class,()->r.agregarConsumo(new Consumo(1,"Lavandería",100,java.time.LocalDate.now())));}
 @Test void noCambiarFinalizada(){Reservacion r=new Reservacion(1,1,1,java.time.LocalDate.now(),java.time.LocalDate.now().plusDays(1),1,EstadoReservacion.FINALIZADA);assertThrows(IllegalStateException.class,()->r.cambiarEstado(EstadoReservacion.OCUPADA));}
 @Test void correoInvalido(){assertThrows(IllegalArgumentException.class,()->new Huesped(0,"Ana","0801","999","correo"));}
}
