package com.ChazaPOS.Interfaz.Paneles;

import com.ChazaPOS.Aplicacion;
import com.ChazaPOS.Interfaz.Componentes.Ui;
import com.ChazaPOS.Negocio.Producto;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class InventarioPanel extends JPanel {
    private final Aplicacion app;
    private final DefaultTableModel modelo=Ui.modelo("Código","Producto","Categoría","Stock actual","Stock mínimo","Estado");
    private final JTable tabla=Ui.tabla(modelo);
    public InventarioPanel(Aplicacion app){this.app=app;setLayout(new BorderLayout());JPanel pagina=Ui.pagina("Inventario","Consulta existencias y detecta productos que necesitan reposición.");JPanel cuerpo=new JPanel(new BorderLayout(0,12));cuerpo.setOpaque(false);
        JPanel acciones=new JPanel(new FlowLayout(FlowLayout.LEFT));acciones.setOpaque(false);JButton actualizar=Ui.boton("Actualizar"), bajo=Ui.boton("Ver stock bajo"), todos=Ui.boton("Ver todos"), reponer=Ui.botonPrimario("Reponer stock");acciones.add(actualizar);acciones.add(bajo);acciones.add(todos);if(app.getAutenticacion().puede(com.ChazaPOS.Seguridad.Permiso.GESTIONAR_PRODUCTOS))acciones.add(reponer);
        cuerpo.add(acciones,BorderLayout.NORTH);cuerpo.add(Ui.scroll(tabla),BorderLayout.CENTER);pagina.add(cuerpo,BorderLayout.CENTER);add(pagina);
        actualizar.addActionListener(e->cargar(app.getInventario().listar()));todos.addActionListener(e->cargar(app.getInventario().listar()));bajo.addActionListener(e->cargar(app.getInventario().conStockBajo()));reponer.addActionListener(e->reponer());cargar(app.getInventario().listar());}
    private void cargar(java.util.List<Producto> ps){modelo.setRowCount(0);for(Producto p:ps)modelo.addRow(new Object[]{p.getCodigo(),p.getNombre(),p.getCategoria(),p.getStock(),p.getStockMinimo(),p.getStock()<=0?"Agotado":p.stockBajo()?"Stock bajo":"Disponible"});}
    private void reponer(){int f=tabla.getSelectedRow();if(f<0){JOptionPane.showMessageDialog(this,"Selecciona un producto.");return;}int codigo=(int)modelo.getValueAt(tabla.convertRowIndexToModel(f),0);Producto p=app.getInventario().getRepo().buscarCodigo(codigo).orElse(null);if(p==null)return;JSpinner cantidad=new JSpinner(new SpinnerNumberModel(1,1,100000,1));if(JOptionPane.showConfirmDialog(this,cantidad,"Unidades que deseas agregar a "+p.getNombre(),JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){try{app.getInventario().reponerStock(p,(int)cantidad.getValue());cargar(app.getInventario().listar());}catch(Exception ex){Ui.error(this,ex);}}}
}
