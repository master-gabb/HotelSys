package hn.uth.poo.hotelsys.modelo;
public class Huesped {
    private int id; private String nombre, documento, telefono, correo;
    public Huesped(int id,String nombre,String documento,String telefono,String correo){
        this.id=id; setNombre(nombre); setDocumento(documento); setTelefono(telefono); setCorreo(correo);
    }
    public int getId(){return id;} public String getNombre(){return nombre;} public String getDocumento(){return documento;}
    public String getTelefono(){return telefono;} public String getCorreo(){return correo;}
    public void setNombre(String v){if(v==null||v.isBlank())throw new IllegalArgumentException("Nombre obligatorio");nombre=v.trim();}
    public void setDocumento(String v){if(v==null||v.isBlank())throw new IllegalArgumentException("Identidad o pasaporte obligatorio");documento=v.trim();}
    public void setTelefono(String v){if(v==null||v.isBlank())throw new IllegalArgumentException("Teléfono obligatorio");telefono=v.trim();}
    public void setCorreo(String v){if(v==null||!v.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))throw new IllegalArgumentException("Correo inválido");correo=v.trim();}
}
