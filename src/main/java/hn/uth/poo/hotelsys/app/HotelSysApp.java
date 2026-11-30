package hn.uth.poo.hotelsys.app;
import hn.uth.poo.hotelsys.conexion.ConexionSQLite;import hn.uth.poo.hotelsys.vista.VentanaPrincipal;import javax.swing.*;
public class HotelSysApp {public static void main(String[] args){try{ConexionSQLite.inicializar();SwingUtilities.invokeLater(()->new VentanaPrincipal().setVisible(true));}catch(Exception e){JOptionPane.showMessageDialog(null,"No se pudo iniciar HotelSys: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}}}
