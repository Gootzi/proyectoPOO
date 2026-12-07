package com.ChazaPOS.Interfaz.Paneles;

import com.ChazaPOS.Aplicacion;
import com.ChazaPOS.Interfaz.Componentes.Ui;
import com.ChazaPOS.Seguridad.Rol;
import com.ChazaPOS.Seguridad.Usuario;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class UsuariosPanel extends JPanel {
    private final Aplicacion app;
    private final DefaultTableModel modelo=Ui.modelo("ID","Usuario","Nombre completo","Rol","Estado");
    private final JTable tabla=Ui.tabla(modelo);
    public UsuariosPanel(Aplicacion app){this.app=app;setLayout(new BorderLayout());JPanel pagina=Ui.pagina("Usuarios","Administra las cuentas, los roles y el acceso al sistema.");JPanel cuerpo=new JPanel(new BorderLayout(0,12));cuerpo.setOpaque(false);JPanel acciones=new JPanel(new FlowLayout(FlowLayout.LEFT));acciones.setOpaque(false);JButton crear=Ui.botonPrimario("+ Crear usuario"),rol=Ui.boton("Cambiar rol"),estado=Ui.boton("Activar / desactivar"),clave=Ui.boton("Restablecer contraseña"),actualizar=Ui.boton("Actualizar");acciones.add(crear);acciones.add(rol);acciones.add(estado);acciones.add(clave);acciones.add(actualizar);cuerpo.add(acciones,BorderLayout.NORTH);cuerpo.add(Ui.scroll(tabla),BorderLayout.CENTER);pagina.add(cuerpo,BorderLayout.CENTER);add(pagina);
        crear.addActionListener(e->crear());rol.addActionListener(e->cambiarRol());estado.addActionListener(e->cambiarEstado());clave.addActionListener(e->restablecer());actualizar.addActionListener(e->cargar());cargar();}
    private void cargar(){modelo.setRowCount(0);for(Usuario u:app.getUsuarios().listar())modelo.addRow(new Object[]{u.getId(),u.getNombreUsuario(),u.getNombreCompleto(),u.getRol(),u.isActivo()?"Activo":"Inactivo"});}
    private Usuario seleccionado(){int f=tabla.getSelectedRow();if(f<0){JOptionPane.showMessageDialog(this,"Selecciona un usuario.");return null;}int id=(int)modelo.getValueAt(tabla.convertRowIndexToModel(f),0);return app.getUsuarios().listar().stream().filter(u->u.getId()==id).findFirst().orElse(null);}
    private void crear(){JTextField usuario=new JTextField(),nombre=new JTextField();JPasswordField clave=new JPasswordField();JComboBox<Rol> rol=new JComboBox<>(Rol.values());JPanel f=new JPanel(new GridLayout(0,2,8,8));f.add(new JLabel("Nombre de usuario"));f.add(usuario);f.add(new JLabel("Nombre completo"));f.add(nombre);f.add(new JLabel("Contraseña inicial"));f.add(clave);f.add(new JLabel("Rol"));f.add(rol);if(JOptionPane.showConfirmDialog(this,f,"Crear usuario",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;try{app.getUsuarios().crear(usuario.getText().trim(),nombre.getText().trim(),clave.getPassword(),(Rol)rol.getSelectedItem());cargar();}catch(Exception ex){Ui.error(this,ex);}}
    private void cambiarRol(){Usuario u=seleccionado();if(u==null)return;JComboBox<Rol> r=new JComboBox<>(Rol.values());r.setSelectedItem(u.getRol());if(JOptionPane.showConfirmDialog(this,r,"Nuevo rol para "+u.getNombreUsuario(),JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){try{app.getUsuarios().cambiarRol(u,(Rol)r.getSelectedItem());cargar();}catch(Exception ex){Ui.error(this,ex);}}}
    private void cambiarEstado(){Usuario u=seleccionado();if(u==null)return;try{app.getUsuarios().cambiarEstado(u,!u.isActivo());cargar();}catch(Exception ex){Ui.error(this,ex);}}
    private void restablecer(){Usuario u=seleccionado();if(u==null)return;JPasswordField c=new JPasswordField();if(JOptionPane.showConfirmDialog(this,c,"Nueva contraseña para "+u.getNombreUsuario(),JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){try{app.getUsuarios().restablecerClave(u,c.getPassword());JOptionPane.showMessageDialog(this,"Contraseña actualizada.");}catch(Exception ex){Ui.error(this,ex);}}}
}
