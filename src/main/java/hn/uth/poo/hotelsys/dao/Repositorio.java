package hn.uth.poo.hotelsys.dao;
import java.util.*;
public interface Repositorio<T,ID>{T guardar(T entidad);Optional<T> buscarPorId(ID id);List<T> listar();boolean eliminar(ID id);}
