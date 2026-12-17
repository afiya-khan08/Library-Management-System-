package com.library;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public final class MembersPanel extends JPanel {
    private final DefaultTableModel model = Ui.model("ID", "Full name", "Email", "Phone");
    private final JTable table = new JTable(model);
    private final JTextField search = new JTextField(22);

    public MembersPanel() {
        super(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        setBackground(Ui.BACKGROUND);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT)); top.setOpaque(false);
        top.add(new JLabel("Search name/email:")); top.add(search);
        JButton find=Ui.button("Search"), all=Ui.button("Show all"); top.add(find); top.add(all);
        add(top,BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT)); actions.setOpaque(false);
        JButton add=Ui.button("Register member"), edit=Ui.button("Edit selected"), del=Ui.button("Delete selected"), refresh=Ui.button("Refresh");
        actions.add(add); actions.add(edit); actions.add(del); actions.add(refresh); add(actions,BorderLayout.SOUTH);
        find.addActionListener(e->load(search.getText().trim()));
        all.addActionListener(e->{search.setText("");load("");});
        refresh.addActionListener(e->load(""));
        add.addActionListener(e->addMember()); edit.addActionListener(e->editMember()); del.addActionListener(e->deleteMember());
        load("");
    }

    private void load(String term) {
        model.setRowCount(0);
        String sql="SELECT id,full_name,email,phone FROM members WHERE full_name LIKE ? OR email LIKE ? ORDER BY full_name";
        try(Connection c=Db.getConnection();PreparedStatement p=c.prepareStatement(sql)){
            String q="%"+term+"%";p.setString(1,q);p.setString(2,q);
            try(ResultSet r=p.executeQuery()){while(r.next())model.addRow(new Object[]{r.getLong(1),r.getString(2),r.getString(3),r.getString(4)});}
        }catch(Exception ex){Ui.error(this,ex);}
    }

    private void addMember() {
        JTextField name=new JTextField(),email=new JTextField(),phone=new JTextField();
        JPanel form=form(name,email,phone);
        if(JOptionPane.showConfirmDialog(this,form,"Register member",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        if(name.getText().trim().isEmpty()){JOptionPane.showMessageDialog(this,"Full name is required.");return;}
        try(Connection c=Db.getConnection();PreparedStatement p=c.prepareStatement("INSERT INTO members(full_name,email,phone) VALUES(?,?,?)")){
            p.setString(1,name.getText().trim());p.setString(2,blankNull(email.getText()));p.setString(3,blankNull(phone.getText()));p.executeUpdate();load(search.getText().trim());
        }catch(Exception ex){Ui.error(this,ex);}
    }

    private void editMember() {
        int row=selected();if(row<0)return;long id=((Number)model.getValueAt(row,0)).longValue();
        JTextField name=new JTextField(s(model.getValueAt(row,1))),email=new JTextField(s(model.getValueAt(row,2))),phone=new JTextField(s(model.getValueAt(row,3)));
        JPanel form=form(name,email,phone);
        if(JOptionPane.showConfirmDialog(this,form,"Edit member",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        if(name.getText().trim().isEmpty()){JOptionPane.showMessageDialog(this,"Full name is required.");return;}
        try(Connection c=Db.getConnection();PreparedStatement p=c.prepareStatement("UPDATE members SET full_name=?,email=?,phone=? WHERE id=?")){
            p.setString(1,name.getText().trim());p.setString(2,blankNull(email.getText()));p.setString(3,blankNull(phone.getText()));p.setLong(4,id);p.executeUpdate();load(search.getText().trim());
        }catch(Exception ex){Ui.error(this,ex);}
    }

    private void deleteMember() {
        int row=selected();if(row<0)return;long id=((Number)model.getValueAt(row,0)).longValue();
        if(JOptionPane.showConfirmDialog(this,"Delete this member? Members with loan history cannot be deleted.","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        try(Connection c=Db.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM members WHERE id=?")){p.setLong(1,id);p.executeUpdate();load(search.getText().trim());}
        catch(Exception ex){Ui.error(this,ex);}
    }

    private int selected(){int r=table.getSelectedRow();if(r<0){JOptionPane.showMessageDialog(this,"Select a row first.");return -1;}return table.convertRowIndexToModel(r);}
    private static JPanel form(JTextField name,JTextField email,JTextField phone){
        JPanel p=new JPanel(new GridLayout(3,2,8,8));p.add(new JLabel("Full name"));p.add(name);p.add(new JLabel("Email (optional)"));p.add(email);p.add(new JLabel("Phone (optional)"));p.add(phone);return p;
    }
    private static String blankNull(String s){return s==null||s.trim().isEmpty()?null:s.trim();}
    private static String s(Object o){return o==null?"":o.toString();}
}
