package hn.uth.poo.hotelsys.modelo;
import hn.uth.poo.hotelsys.excepciones.ValidacionException;
public class Huesped {
 private String documento,nombre,telefono,correo;
 public Huesped(String documento,String nombre,String telefono,String correo){setDocumento(documento);setNombre(nombre);setTelefono(telefono);setCorreo(correo);}
 private String requerido(String v,String campo){if(v==null||v.isBlank())throw new ValidacionException(campo+" es obligatorio.");return v.trim();}
 public String getDocumento(){return documento;} public void setDocumento(String v){documento=requerido(v,"El documento");}
 public String getNombre(){return nombre;} public void setNombre(String v){nombre=requerido(v,"El nombre");}
 public String getTelefono(){return telefono;} public void setTelefono(String v){telefono=requerido(v,"El teléfono");}
 public String getCorreo(){return correo;} public void setCorreo(String v){v=requerido(v,"El correo");if(!v.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))throw new ValidacionException("Correo inválido.");correo=v;}
 @Override public String toString(){return nombre+" ("+documento+")";}
}
