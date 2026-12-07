package com.ChazaPOS.Interfaz.Paneles;

import com.ChazaPOS.Aplicacion;
import com.ChazaPOS.Interfaz.Componentes.Ui;
import com.ChazaPOS.Negocio.Producto;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.file.Path;
import java.util.List;

public class ProductosPanel extends JPanel {
    private final Aplicacion app;
    private final DefaultTableModel modelo = Ui.modelo("Código", "Nombre", "Categoría", "Precio", "Stock", "Mínimo", "Estado");
    private final JTable tabla = Ui.tabla(modelo);
    private final JTextField busqueda = new JTextField(20);

    public ProductosPanel(Aplicacion app) {
        this.app = app; setLayout(new BorderLayout());
        JPanel pagina = Ui.pagina("Productos", "Administra el catálogo, los precios y la disponibilidad.");
        JPanel cuerpo = new JPanel(new BorderLayout(0, 12)); cuerpo.setOpaque(false);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); acciones.setOpaque(false);
        busqueda.setPreferredSize(new Dimension(230, 34));
        JButton buscar = Ui.boton("Buscar"), limpiar = Ui.boton("Limpiar"), nuevo = Ui.botonPrimario("+ Nuevo producto"), editar = Ui.boton("Editar"), desactivar = Ui.boton("Desactivar");
        acciones.add(new JLabel("Buscar:")); acciones.add(busqueda); acciones.add(buscar); acciones.add(limpiar); acciones.add(Box.createHorizontalStrut(12));
        if (app.getAutenticacion().puede(com.ChazaPOS.Seguridad.Permiso.GESTIONAR_PRODUCTOS)) { acciones.add(nuevo); acciones.add(editar); acciones.add(desactivar); }
        cuerpo.add(acciones, BorderLayout.NORTH); cuerpo.add(Ui.scroll(tabla), BorderLayout.CENTER); pagina.add(cuerpo, BorderLayout.CENTER); add(pagina);
        buscar.addActionListener(e -> cargar(app.getInventario().buscar(busqueda.getText())));
        busqueda.addActionListener(e -> buscar.doClick()); limpiar.addActionListener(e -> {busqueda.setText(""); refrescar();});
        nuevo.addActionListener(e -> dialogo(null)); editar.addActionListener(e -> {Producto p=seleccionado(); if(p!=null) dialogo(p);});
        desactivar.addActionListener(e -> desactivar()); refrescar();
    }
    private void refrescar() { cargar(app.getInventario().listar()); }
    private void cargar(List<Producto> productos) {
        modelo.setRowCount(0);
        for (Producto p : productos) modelo.addRow(new Object[]{p.getCodigo(),p.getNombre(),p.getCategoria(),Ui.MONEDA.format(p.getPrecio()),p.getStock(),p.getStockMinimo(),p.getStock()<=0?"Agotado":p.stockBajo()?"Stock bajo":"Disponible"});
    }
    private Producto seleccionado() {
        int fila=tabla.getSelectedRow(); if(fila<0){JOptionPane.showMessageDialog(this,"Selecciona un producto.");return null;}
        return app.getInventario().getRepo().buscarCodigo((int)modelo.getValueAt(tabla.convertRowIndexToModel(fila),0)).orElse(null);
    }
    private void dialogo(Producto existente) {
        JTextField nombre=new JTextField(existente==null?"":existente.getNombre(),20), categoria=new JTextField(existente==null?"":existente.getCategoria(),20);
        JSpinner precio=new JSpinner(new SpinnerNumberModel(existente==null?1000.0:existente.getPrecio(),0.01,100000000.0,100.0));
        JSpinner stock=new JSpinner(new SpinnerNumberModel(existente==null?0:existente.getStock(),0,1000000,1));
        JSpinner minimo=new JSpinner(new SpinnerNumberModel(existente==null?0:existente.getStockMinimo(),0,1000000,1));
        JTextField imagen=new JTextField(existente==null?"":String.valueOf(existente.getRutaImagen()),18); imagen.setEditable(false);
        JButton elegir=Ui.boton("Elegir imagen…"); final Path[] ruta={null}; elegir.addActionListener(e->{JFileChooser fc=new JFileChooser(); if(fc.showOpenDialog(this)==JFileChooser.APPROVE_OPTION){ruta[0]=fc.getSelectedFile().toPath(); imagen.setText(ruta[0].toString());}});
        JPanel form=new JPanel(new GridLayout(0,2,8,9)); form.add(new JLabel("Nombre"));form.add(nombre);form.add(new JLabel("Categoría"));form.add(categoria);form.add(new JLabel("Precio (COP)"));form.add(precio);form.add(new JLabel("Stock"));form.add(stock);form.add(new JLabel("Stock mínimo"));form.add(minimo);form.add(new JLabel("Imagen (opcional)"));JPanel ip=new JPanel(new BorderLayout(4,0));ip.add(imagen);ip.add(elegir,BorderLayout.EAST);form.add(ip);
        int op=JOptionPane.showConfirmDialog(this,form,existente==null?"Nuevo producto":"Editar producto",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
        if(op!=JOptionPane.OK_OPTION)return;
        try { Producto p=new Producto(existente==null?0:existente.getCodigo(),(int)stock.getValue(),(int)minimo.getValue(),nombre.getText().trim(),categoria.getText().trim(),existente==null?null:existente.getRutaImagen(),true,((Number)precio.getValue()).doubleValue()); app.getInventario().guardar(p,ruta[0]); refrescar(); }
        catch(Exception ex){Ui.error(this,ex);}
    }
    private void desactivar(){Producto p=seleccionado();if(p==null)return;if(JOptionPane.showConfirmDialog(this,"¿Desactivar «"+p.getNombre()+"»?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){try{app.getInventario().desactivar(p);refrescar();}catch(Exception ex){Ui.error(this,ex);}}}
}
