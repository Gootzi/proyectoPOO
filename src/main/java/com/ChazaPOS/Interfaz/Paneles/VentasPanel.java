package com.ChazaPOS.Interfaz.Paneles;

import com.ChazaPOS.Aplicacion;
import com.ChazaPOS.Interfaz.Componentes.Ui;
import com.ChazaPOS.Negocio.*;
import com.ChazaPOS.Reportes.FormatoRecibo;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VentasPanel extends JPanel {
    private final Aplicacion app;
    private Venta carrito;
    private final JComboBox<Producto> producto=new JComboBox<>();
    private final JSpinner cantidad=new JSpinner(new SpinnerNumberModel(1,1,999,1));
    private final DefaultTableModel modelo=Ui.modelo("Código","Producto","Cantidad","Precio unitario","Subtotal");
    private final JTable tabla=Ui.tabla(modelo);
    private final JLabel total=new JLabel("Total: $0");
    public VentasPanel(Aplicacion app){this.app=app;this.carrito=app.getVentas().nuevaVenta();setLayout(new BorderLayout());JPanel pagina=Ui.pagina("Ventas","Registra una compra, confirma el pago y genera el recibo.");JPanel cuerpo=new JPanel(new BorderLayout(0,14));cuerpo.setOpaque(false);
        JPanel controles=new JPanel(new FlowLayout(FlowLayout.LEFT,8,4));controles.setBackground(Color.WHITE);controles.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));producto.setPreferredSize(new Dimension(300,34));cargarProductos();controles.add(new JLabel("Producto"));controles.add(producto);controles.add(new JLabel("Cantidad"));controles.add(cantidad);JButton agregar=Ui.botonPrimario("Agregar al carrito"), quitar=Ui.boton("Quitar seleccionado"), nueva=Ui.boton("Nueva venta");controles.add(agregar);controles.add(quitar);controles.add(nueva);
        JPanel abajo=new JPanel(new BorderLayout());abajo.setOpaque(false);total.setFont(new Font("SansSerif",Font.BOLD,20));total.setForeground(com.ChazaPOS.Interfaz.Estilo.TEXTO);JButton confirmar=Ui.botonPrimario("Confirmar venta y generar recibo");JPanel pie=new JPanel(new FlowLayout(FlowLayout.RIGHT));pie.setOpaque(false);pie.add(total);pie.add(confirmar);abajo.add(pie,BorderLayout.EAST);
        cuerpo.add(controles,BorderLayout.NORTH);cuerpo.add(Ui.scroll(tabla),BorderLayout.CENTER);cuerpo.add(abajo,BorderLayout.SOUTH);pagina.add(cuerpo,BorderLayout.CENTER);add(pagina);
        agregar.addActionListener(e->agregar());quitar.addActionListener(e->quitar());nueva.addActionListener(e->reiniciar());confirmar.addActionListener(e->confirmar());actualizarTabla();}
    private void cargarProductos(){producto.removeAllItems();for(Producto p:app.getInventario().listar())if(p.getStock()>0)producto.addItem(p);producto.setRenderer(new DefaultListCellRenderer(){@Override public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f){super.getListCellRendererComponent(l,v,i,s,f);if(v instanceof Producto p)setText(p.getNombre()+" · "+Ui.MONEDA.format(p.getPrecio())+" · Stock: "+p.getStock());return this;}});}
    private void agregar(){Producto p=(Producto)producto.getSelectedItem();if(p==null){JOptionPane.showMessageDialog(this,"No hay productos disponibles con stock.");return;}try{app.getVentas().agregarCarrito(carrito,p,(int)cantidad.getValue());actualizarTabla();}catch(Exception ex){Ui.error(this,ex);}}
    private void quitar(){int f=tabla.getSelectedRow();if(f<0)return;int codigo=(int)modelo.getValueAt(tabla.convertRowIndexToModel(f),0);Venta nuevo=app.getVentas().nuevaVenta();for(LineaVenta l:carrito.getLineas())if(l.getProductoCodigo()!=codigo)nuevo.cargarLineas(new LineaVenta(l.getProductoCodigo(),l.getNombreProducto(),l.getPrecio(),l.getCantidad()));carrito=nuevo;actualizarTabla();}
    private void reiniciar(){carrito=app.getVentas().nuevaVenta();actualizarTabla();}
    private void actualizarTabla(){modelo.setRowCount(0);for(LineaVenta l:carrito.getLineas())modelo.addRow(new Object[]{l.getProductoCodigo(),l.getNombreProducto(),l.getCantidad(),Ui.MONEDA.format(l.getPrecio()),Ui.MONEDA.format(l.subtotal())});total.setText("Total: "+Ui.MONEDA.format(carrito.total()));}
    private void confirmar(){if(carrito.getLineas().isEmpty()){JOptionPane.showMessageDialog(this,"Agrega al menos un producto.");return;}if(JOptionPane.showConfirmDialog(this,"Total de la venta: "+Ui.MONEDA.format(carrito.total())+"\n¿Confirmar?","Confirmar venta",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;try{Venta confirmada=app.getVentas().confirmar(carrito);String recibo=new FormatoRecibo(confirmada).generarTextoRecibo();JTextArea area=new JTextArea(recibo,22,48);area.setEditable(false);area.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));JOptionPane.showMessageDialog(this,new JScrollPane(area),"Venta #"+confirmada.getCodigo()+" registrada",JOptionPane.INFORMATION_MESSAGE);reiniciar();cargarProductos();}catch(Exception ex){Ui.error(this,ex);cargarProductos();}}
}
