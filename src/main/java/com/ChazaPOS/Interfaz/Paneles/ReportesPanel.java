package com.ChazaPOS.Interfaz.Paneles;

import com.ChazaPOS.Aplicacion;
import com.ChazaPOS.Interfaz.Componentes.Ui;
import com.ChazaPOS.Negocio.Producto;
import com.ChazaPOS.Negocio.Venta;
import com.ChazaPOS.Reportes.*;
import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ReportesPanel extends JPanel {
    private final Aplicacion app;
    private final JTextField desde=new JTextField(LocalDate.now().withDayOfMonth(1).toString(),10);
    private final JTextField hasta=new JTextField(LocalDate.now().toString(),10);
    private final JTextArea salida=new JTextArea();
    private String contenidoActual="";
    private TablaDatos tablaExportable;
    public ReportesPanel(Aplicacion app){this.app=app;setLayout(new BorderLayout());JPanel pagina=Ui.pagina("Reportes","Consulta el comportamiento de ventas y el estado del inventario.");JPanel cuerpo=new JPanel(new BorderLayout(0,12));cuerpo.setOpaque(false);
        JPanel acciones=new JPanel(new FlowLayout(FlowLayout.LEFT,8,4));acciones.setBackground(Color.WHITE);acciones.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));acciones.add(new JLabel("Desde (AAAA-MM-DD)"));acciones.add(desde);acciones.add(new JLabel("Hasta (AAAA-MM-DD)"));acciones.add(hasta);JButton ventas=Ui.botonPrimario("Reporte de ventas"),inventario=Ui.boton("Reporte de inventario"),exportar=Ui.boton("Exportar…");acciones.add(ventas);acciones.add(inventario);acciones.add(exportar);
        salida.setEditable(false);salida.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));salida.setMargin(new Insets(12,12,12,12));cuerpo.add(acciones,BorderLayout.NORTH);cuerpo.add(new JScrollPane(salida),BorderLayout.CENTER);pagina.add(cuerpo,BorderLayout.CENTER);add(pagina);
        ventas.addActionListener(e->generarVentas());inventario.addActionListener(e->generarInventario());exportar.addActionListener(e->exportar());generarVentas();}
    private LocalDate[] periodo(){LocalDate d=LocalDate.parse(desde.getText().trim()),h=LocalDate.parse(hasta.getText().trim());if(h.isBefore(d))throw new IllegalArgumentException("La fecha final no puede ser anterior a la inicial.");return new LocalDate[]{d,h};}
    private void generarVentas(){try{LocalDate[] p=periodo();LocalDateTime inicio=p[0].atStartOfDay(),fin=p[1].plusDays(1).atStartOfDay().minusNanos(1);List<Venta> vs=app.getVentas().getVentas().buscarFecha(inicio,fin);ReporteVentas r=new ReporteVentas(vs,inicio,fin);contenidoActual=r.generar();
        tablaExportable=new TablaDatos(List.of("Código venta","Fecha","Vendedor","Total"));
        for(Venta v:vs) tablaExportable.agregarFila(List.of(v.getCodigo(),v.getFechaHora(),v.getVendedor()==null?"":v.getVendedor().getNombreCompleto(),v.total()));
        salida.setText(contenidoActual);salida.setCaretPosition(0);}catch(Exception ex){Ui.error(this,ex);}}
    private void generarInventario(){try{List<Producto> ps=app.getInventario().listar();ReporteInventario r=new ReporteInventario(ps);contenidoActual=r.generar();tablaExportable=app.getEstadisticas().generarTablaConsolidada();salida.setText(contenidoActual);salida.setCaretPosition(0);}catch(Exception ex){Ui.error(this,ex);}}
    private void exportar(){if(contenidoActual.isBlank()){JOptionPane.showMessageDialog(this,"Primero genera un reporte.");return;}JFileChooser fc=new JFileChooser();fc.setSelectedFile(new java.io.File("reporte-chazapos.txt"));if(fc.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;try{Path path=fc.getSelectedFile().toPath();String nombre=path.getFileName().toString().toLowerCase();boolean ok;if(nombre.endsWith(".csv")){if(tablaExportable==null)throw new IllegalStateException("No hay datos tabulares para exportar.");ok=app.getExportadorCSV().exportarTabla(tablaExportable,path.toString());}else{ok=app.getExportadorTexto().exportar(contenidoActual,path.toString());}if(ok)JOptionPane.showMessageDialog(this,"Reporte exportado en:\n"+path);else JOptionPane.showMessageDialog(this,"No fue posible exportar el reporte.","Error",JOptionPane.ERROR_MESSAGE);}catch(Exception ex){Ui.error(this,ex);}}
}
