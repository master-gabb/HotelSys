package hn.uth.poo.hotelsys.vista;
import hn.uth.poo.hotelsys.dao.*;import hn.uth.poo.hotelsys.modelo.*;import hn.uth.poo.hotelsys.servicio.*;import hn.uth.poo.hotelsys.integracion.*;
import javax.swing.*;import javax.swing.table.DefaultTableModel;import java.awt.*;import java.time.*;import java.util.*;
public class VentanaPrincipal extends JFrame {
 private final JDesktopPane desktop=new JDesktopPane();private final HotelDAO hotel=new HotelDAO();private final HuespedDAO huesped=new HuespedDAO();private final ReservacionServicio reservas=new ReservacionServicio();
 public VentanaPrincipal(){super("HotelSys – Hotel Brisas de Tela");setSize(1100,700);setDefaultCloseOperation(EXIT_ON_CLOSE);setLocationRelativeTo(null);setContentPane(desktop);JMenuBar bar=new JMenuBar();JMenu m=new JMenu("Módulos");addMenu(m,"Habitaciones",this::habitaciones);addMenu(m,"Huéspedes",this::huespedes);addMenu(m,"Reservaciones",this::reservaciones);addMenu(m,"Consultas",this::consultas);addMenu(m,"Tipo de cambio USD/HNL",this::tipoCambio);addMenu(m,"Publicar resumen REST",this::publicar);addMenu(m,"Probar PUT JSONPlaceholder",this::actualizarRest);addMenu(m,"Probar DELETE JSONPlaceholder",this::eliminarRest);bar.add(m);setJMenuBar(bar);JLabel welcome=new JLabel("<html><h1>Hotel Brisas de Tela</h1><p>Gestión de recepción y reservaciones</p></html>");welcome.setBounds(30,25,500,100);desktop.add(welcome);}
 private void addMenu(JMenu m,String title,Runnable r){JMenuItem i=new JMenuItem(title);i.addActionListener(e->safe(r));m.add(i);}
 private void safe(Runnable r){try{r.run();}catch(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"HotelSys",JOptionPane.ERROR_MESSAGE);}}
 private JInternalFrame frame(String title,int w,int h){JInternalFrame f=new JInternalFrame(title,true,true,true,true);f.setSize(w,h);f.setVisible(true);desktop.add(f);try{f.setSelected(true);}catch(Exception ignored){}return f;}
 private void habitaciones(){
  JInternalFrame f=frame("Gestión de habitaciones",980,600);
  JPanel p=new JPanel(new BorderLayout(8,8));
  p.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
  DefaultTableModel model=new DefaultTableModel(new Object[]{"ID","Número","Piso","Tipo","Capacidad","Estado"},0){
   public boolean isCellEditable(int r,int c){return false;}
  };
  JTable t=new JTable(model);
  t.setRowHeight(28);
  t.setFont(new Font("SansSerif",Font.PLAIN,13));
  t.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,13));
  t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
  t.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
  int[] widths={65,100,80,170,110,180};
  for(int i=0;i<widths.length;i++)t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
  DefaultTableCellRenderer center=new DefaultTableCellRenderer();
  center.setHorizontalAlignment(SwingConstants.CENTER);
  for(int i:new int[]{0,1,2,4})t.getColumnModel().getColumn(i).setCellRenderer(center);
  DefaultTableCellRenderer left=new DefaultTableCellRenderer();
  left.setHorizontalAlignment(SwingConstants.LEFT);
  t.getColumnModel().getColumn(3).setCellRenderer(left);
  t.getColumnModel().getColumn(5).setCellRenderer(left);
  t.setFillsViewportHeight(true);
  Runnable load=()->{
   model.setRowCount(0);
   hotel.listarHabitaciones().forEach(x->model.addRow(new Object[]{x.id(),x.numero(),x.piso(),x.tipo(),x.capacidad(),x.estado()}));
  };
  JButton add=new JButton("Agregar habitación"),edit=new JButton("Cambiar estado"),del=new JButton("Eliminar"),refresh=new JButton("Actualizar");
  add.addActionListener(e->safe(()->{
   String n=JOptionPane.showInputDialog(f,"Número de habitación:");
   if(n==null)return;
   String tipo=(String)JOptionPane.showInputDialog(f,"Tipo de habitación:","Tipo",JOptionPane.QUESTION_MESSAGE,null,new String[]{"SENCILLA","DOBLE","SUITE"},"SENCILLA");
   if(tipo==null)return;
   int cap=tipo.equals("SENCILLA")?1:tipo.equals("DOBLE")?3:4;
   hotel.guardarHabitacion(null,Integer.parseInt(n.trim()),1,tipo,cap,"DISPONIBLE");load.run();
  }));
  edit.addActionListener(e->safe(()->{
   int row=t.getSelectedRow();if(row<0)throw new IllegalArgumentException("Seleccione una habitación.");
   int id=Integer.parseInt(String.valueOf(model.getValueAt(row,0)));
   String estado=(String)JOptionPane.showInputDialog(f,"Seleccione el estado:","Cambiar estado",JOptionPane.QUESTION_MESSAGE,null,new String[]{"DISPONIBLE","OCUPADA","MANTENIMIENTO"},model.getValueAt(row,5));
   if(estado!=null)hotel.guardarHabitacion(id,Integer.parseInt(String.valueOf(model.getValueAt(row,1))),Integer.parseInt(String.valueOf(model.getValueAt(row,2))),(String)model.getValueAt(row,3),Integer.parseInt(String.valueOf(model.getValueAt(row,4))),estado);
   load.run();
  }));
  del.addActionListener(e->safe(()->{
   int row=t.getSelectedRow();if(row<0)throw new IllegalArgumentException("Seleccione una habitación.");
   if(JOptionPane.showConfirmDialog(f,"¿Eliminar la habitación seleccionada?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
    hotel.eliminarHabitacion(Integer.parseInt(String.valueOf(model.getValueAt(row,0))));load.run();
   }
  }));
  refresh.addActionListener(e->load.run());
  JPanel buttons=new JPanel(new FlowLayout(FlowLayout.LEFT,8,5));
  for(JButton b:new JButton[]{add,edit,del,refresh})buttons.add(b);
  p.add(new JScrollPane(t),BorderLayout.CENTER);
  p.add(buttons,BorderLayout.SOUTH);
  f.setContentPane(p);f.setSize(1000,620);load.run();
 }
 private void huespedes(){
  JInternalFrame f=frame("Gestión de huéspedes",900,560);
  JPanel root=new JPanel(new BorderLayout(10,10)); root.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
  DefaultTableModel model=new DefaultTableModel(new Object[]{"ID","Nombre","Documento","Teléfono","Correo"},0){public boolean isCellEditable(int r,int c){return false;}};
  JTable table=new JTable(model); table.setRowHeight(25); table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
  Runnable load=()->{model.setRowCount(0);huesped.listar().forEach(h->model.addRow(new Object[]{h.getId(),h.getNombre(),h.getDocumento(),h.getTelefono(),h.getCorreo()}));};
  JPanel form=new JPanel(new GridBagLayout()); form.setBorder(BorderFactory.createTitledBorder("Datos del huésped"));
  JTextField nombre=new JTextField(22), documento=new JTextField(18), telefono=new JTextField(18), correo=new JTextField(22);
  GridBagConstraints g=new GridBagConstraints();g.insets=new Insets(7,8,7,8);g.anchor=GridBagConstraints.WEST;
  String[] labels={"Nombre completo","Identidad / pasaporte","Teléfono","Correo electrónico"};
  JComponent[] fields={nombre,documento,telefono,correo};
  for(int i=0;i<labels.length;i++){g.gridx=0;g.gridy=i;form.add(new JLabel(labels[i]+":"),g);g.gridx=1;form.add(fields[i],g);}
  JButton save=new JButton("Guardar huésped"), clear=new JButton("Limpiar"), edit=new JButton("Cargar seleccionado"), del=new JButton("Eliminar"), refresh=new JButton("Actualizar");
  final int[] editing={0};
  Runnable reset=()->{editing[0]=0;nombre.setText("");documento.setText("");telefono.setText("");correo.setText("");save.setText("Guardar huésped");table.clearSelection();};
  save.addActionListener(e->safe(()->{if(nombre.getText().trim().isEmpty()||documento.getText().trim().isEmpty())throw new IllegalArgumentException("Nombre y documento son obligatorios.");huesped.guardar(new Huesped(editing[0],nombre.getText().trim(),documento.getText().trim(),telefono.getText().trim(),correo.getText().trim()));load.run();reset.run();JOptionPane.showMessageDialog(f,"Huésped guardado correctamente.");}));
  clear.addActionListener(e->reset.run());
  edit.addActionListener(e->safe(()->{int r=table.getSelectedRow();if(r<0)throw new IllegalArgumentException("Seleccione un huésped de la tabla.");editing[0]=(int)model.getValueAt(r,0);nombre.setText(""+model.getValueAt(r,1));documento.setText(""+model.getValueAt(r,2));telefono.setText(""+model.getValueAt(r,3));correo.setText(""+model.getValueAt(r,4));save.setText("Guardar cambios");}));
  del.addActionListener(e->safe(()->{int r=table.getSelectedRow();if(r<0)throw new IllegalArgumentException("Seleccione un huésped.");if(JOptionPane.showConfirmDialog(f,"¿Eliminar el huésped seleccionado?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){huesped.eliminar((int)model.getValueAt(r,0));load.run();reset.run();}}));
  refresh.addActionListener(e->load.run());
  JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));for(JButton b:new JButton[]{save,clear,edit,del,refresh})actions.add(b);
  JPanel top=new JPanel(new BorderLayout(8,8));top.add(form,BorderLayout.CENTER);top.add(actions,BorderLayout.SOUTH);
  root.add(top,BorderLayout.NORTH);root.add(new JScrollPane(table),BorderLayout.CENTER);f.setContentPane(root);f.setSize(940,650);load.run();
 }


 private void reservaciones(){
  JInternalFrame f=frame("Gestión de reservaciones",1000,620);
  JPanel root=new JPanel(new BorderLayout(10,10));root.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
  DefaultTableModel model=new DefaultTableModel(new Object[]{"ID","Huésped","Habitación","Entrada","Salida","Personas","Estado","Total (L.)"},0){public boolean isCellEditable(int r,int c){return false;}};
  JTable table=new JTable(model);table.setRowHeight(24);table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
  Runnable load=()->{model.setRowCount(0);reservas.listar().forEach(a->model.addRow(a));};
  JPanel form=new JPanel(new GridBagLayout());form.setBorder(BorderFactory.createTitledBorder("Datos de la reservación"));
  JComboBox<String> guestBox=new JComboBox<>(),roomBox=new JComboBox<>();
  java.util.List<Huesped> guests=huesped.listar(); java.util.List<HotelDAO.HabitacionFila> rooms=hotel.listarHabitaciones().stream().filter(x->!x.estado().equals("MANTENIMIENTO")).toList();
  for(Huesped h:guests)guestBox.addItem(h.getId()+" - "+h.getNombre()+" ("+h.getDocumento()+")");
  for(var r:rooms)roomBox.addItem("Habitación "+r.numero()+" - "+r.tipo()+" | Capacidad: "+r.capacidad()+" | "+r.estado());
  CampoFecha entrada=new CampoFecha(LocalDate.now()), salida=new CampoFecha(LocalDate.now().plusDays(1));
  JSpinner personas=new JSpinner(new SpinnerNumberModel(1,1,10,1));
  JLabel hint=new JLabel("Fechas en formato AAAA-MM-DD. La habitación debe estar disponible para todo el rango.");
  GridBagConstraints g=new GridBagConstraints();g.insets=new Insets(8,10,8,10);g.anchor=GridBagConstraints.WEST;
  Object[][] rows={{"Huésped:",guestBox},{"Habitación:",roomBox},{"Fecha de entrada (día / mes / año):",entrada},{"Fecha de salida (día / mes / año):",salida},{"Número de personas:",personas}};
  for(int i=0;i<rows.length;i++){g.gridx=0;g.gridy=i;form.add(new JLabel((String)rows[i][0]),g);g.gridx=1;g.fill=GridBagConstraints.HORIZONTAL;form.add((Component)rows[i][1],g);g.fill=GridBagConstraints.NONE;}
  g.gridx=0;g.gridy=rows.length;g.gridwidth=2;form.add(hint,g);
  JButton create=new JButton("Crear reservación"),clear=new JButton("Limpiar"),in=new JButton("Registrar entrada"),out=new JButton("Registrar salida"),cancel=new JButton("Cancelar"),cons=new JButton("Agregar consumo"),refresh=new JButton("Actualizar");
  create.addActionListener(e->safe(()->{if(guestBox.getSelectedIndex()<0)throw new IllegalArgumentException("Primero registre o seleccione un huésped.");if(roomBox.getSelectedIndex()<0)throw new IllegalArgumentException("No hay habitaciones disponibles para seleccionar.");int hid=guests.get(guestBox.getSelectedIndex()).getId();int rid=rooms.get(roomBox.getSelectedIndex()).id();LocalDate en=entrada.getDate(),sa=salida.getDate();int n=(Integer)personas.getValue();reservas.crear(hid,rid,en,sa,n);load.run();JOptionPane.showMessageDialog(f,"Reservación creada correctamente.");}));
  clear.addActionListener(e->{entrada.setDate(LocalDate.now());salida.setDate(LocalDate.now().plusDays(1));personas.setValue(1);});
  in.addActionListener(e->safe(()->{reservas.cambiarEstado(selected(table,model),EstadoReservacion.OCUPADA);load.run();}));
  out.addActionListener(e->safe(()->{double total=reservas.registrarSalida(selected(table,model));JOptionPane.showMessageDialog(f,"Total de la estadía: L. "+String.format(java.util.Locale.US,"%.2f",total));load.run();}));
  cancel.addActionListener(e->safe(()->{reservas.cambiarEstado(selected(table,model),EstadoReservacion.CANCELADA);load.run();}));
  cons.addActionListener(e->safe(()->{int id=selected(table,model);JPanel cp=new JPanel(new GridLayout(2,2,8,8));JTextField desc=new JTextField(),amount=new JTextField();cp.add(new JLabel("Descripción:"));cp.add(desc);cp.add(new JLabel("Monto (L.):"));cp.add(amount);if(JOptionPane.showConfirmDialog(f,cp,"Agregar consumo",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){reservas.agregarConsumo(id,desc.getText().trim(),Double.parseDouble(amount.getText().trim()));load.run();JOptionPane.showMessageDialog(f,"Consumo registrado. El total se ha actualizado.");}}));
  refresh.addActionListener(e->load.run());
  JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));for(JButton b:new JButton[]{create,clear,in,cons,out,cancel,refresh})actions.add(b);
  JPanel top=new JPanel(new BorderLayout(8,8));top.add(form,BorderLayout.CENTER);top.add(actions,BorderLayout.SOUTH);
  root.add(top,BorderLayout.NORTH);root.add(new JScrollPane(table),BorderLayout.CENTER);f.setContentPane(root);f.setSize(1040,720);load.run();
 }

 private int selected(JTable t,DefaultTableModel m){int r=t.getSelectedRow();if(r<0)throw new IllegalArgumentException("Seleccione una reservación.");return Integer.parseInt(String.valueOf(m.getValueAt(r,0)));}
 private void consultas(){
  JInternalFrame f=frame("Consulta de disponibilidad",850,520);
  JPanel p=new JPanel(new BorderLayout(10,10));p.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
  CampoFecha desde=new CampoFecha(LocalDate.now()), hasta=new CampoFecha(LocalDate.now().plusDays(1));
  JPanel filtros=new JPanel(new GridBagLayout());filtros.setBorder(BorderFactory.createTitledBorder("Período de búsqueda"));
  GridBagConstraints g=new GridBagConstraints();g.insets=new Insets(7,9,7,9);g.anchor=GridBagConstraints.WEST;
  g.gridx=0;g.gridy=0;filtros.add(new JLabel("Fecha desde (día / mes / año):"),g);g.gridx=1;filtros.add(desde,g);
  g.gridx=0;g.gridy=1;filtros.add(new JLabel("Fecha hasta (día / mes / año):"),g);g.gridx=1;filtros.add(hasta,g);
  DefaultTableModel m=new DefaultTableModel(new Object[]{"ID","Número","Tipo","Capacidad","Disponibilidad"},0){public boolean isCellEditable(int r,int c){return false;}};
  JTable t=new JTable(m);t.setRowHeight(25);t.setFillsViewportHeight(true);
  JLabel resultado=new JLabel("Seleccione un período y pulse Consultar disponibilidad.");
  JButton buscar=new JButton("Consultar disponibilidad");
  buscar.addActionListener(e->safe(()->{
   LocalDate d=desde.getDate(),h=hasta.getDate();
   if(!h.isAfter(d))throw new IllegalArgumentException("La fecha hasta debe ser posterior a la fecha desde.");
   m.setRowCount(0);
   java.util.List<String[]> habitaciones=reservas.consultarDisponibilidad(d,h);
   int libres=0;
   for(String[] x:habitaciones){m.addRow(new Object[]{x[0],x[1],x[2],x[3],x[4]});if("DISPONIBLE".equals(x[4]))libres++;}
   resultado.setText("Habitaciones disponibles: "+libres+" de "+habitaciones.size()+" | No disponibles: "+(habitaciones.size()-libres));
  }));
  JPanel north=new JPanel(new BorderLayout(8,8));north.add(filtros,BorderLayout.CENTER);north.add(buscar,BorderLayout.SOUTH);
  p.add(north,BorderLayout.NORTH);p.add(new JScrollPane(t),BorderLayout.CENTER);p.add(resultado,BorderLayout.SOUTH);
  f.setContentPane(p);f.setSize(880,540);
 }
 private void tipoCambio(){safe(()->{ServicioTipoCambio s=new ServicioTipoCambio();var c=s.actualizar();JOptionPane.showMessageDialog(this,"1 USD = L. "+c.hnl()+"\nActualización: "+c.fecha()+"\n"+(c.actualizado()?"Dato actualizado en línea":"Se utilizó el último dato guardado (sin conexión/API)"));});}
 private void actualizarRest(){safe(()->{try{String r=new ClienteJsonPlaceholder().actualizar(1,"Prueba de actualización HotelSys");JOptionPane.showMessageDialog(this,"HTTP 200 – "+r);}catch(Exception ex){throw new RuntimeException(ex);}});}
 private void eliminarRest(){safe(()->{try{String r=new ClienteJsonPlaceholder().eliminar(1);JOptionPane.showMessageDialog(this,"HTTP 200 – "+r);}catch(Exception ex){throw new RuntimeException(ex);}});}
 private void publicar(){safe(()->{try{int total=hotel.listarHabitaciones().size();int ocupadas=0;for(var r:reservas.listar())if(r[6].equals("CONFIRMADA")||r[6].equals("OCUPADA"))ocupadas++;String response=new ClienteJsonPlaceholder().enviarResumen(total,ocupadas);JOptionPane.showMessageDialog(this,"HTTP 201 – Respuesta recibida:\n"+response);}catch(Exception ex){throw new RuntimeException(ex);}});}

 private static class CampoFecha extends JPanel {
  private final JTextField dia=new JTextField(2), mes=new JTextField(2), anio=new JTextField(4);
  CampoFecha(LocalDate fecha){
   super(new FlowLayout(FlowLayout.LEFT,4,0));
   dia.setHorizontalAlignment(JTextField.CENTER);mes.setHorizontalAlignment(JTextField.CENTER);anio.setHorizontalAlignment(JTextField.CENTER);
   add(dia);add(new JLabel("/"));add(mes);add(new JLabel("/"));add(anio);
   setDate(fecha);
   dia.setToolTipText("Día");mes.setToolTipText("Mes");anio.setToolTipText("Año");
  }
  void setDate(LocalDate fecha){
   dia.setText(String.format("%02d",fecha.getDayOfMonth()));
   mes.setText(String.format("%02d",fecha.getMonthValue()));
   anio.setText(String.valueOf(fecha.getYear()));
  }
  LocalDate getDate(){
   try{return LocalDate.of(Integer.parseInt(anio.getText().trim()),Integer.parseInt(mes.getText().trim()),Integer.parseInt(dia.getText().trim()));}
   catch(Exception ex){throw new IllegalArgumentException("Fecha inválida. Complete día, mes y año en sus casillas (DD / MM / AAAA).");}
  }
 }
}
