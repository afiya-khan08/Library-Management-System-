package com.library;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class LoansPanel extends JPanel {
    private final DefaultTableModel model = Ui.model("Loan ID","Book","Member","Issue date","Due date","Return date","Fee");
    private final JTable table = new JTable(model);

    public LoansPanel() {
        super(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        setBackground(Ui.BACKGROUND);
        JLabel note=new JLabel("Issue a book using its ID and the member ID. Default loan period: 14 days. Overdue fee estimate: ₹2/day.");
        add(note,BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));actions.setOpaque(false);
        JButton issue=Ui.button("Issue book"),ret=Ui.button("Return selected loan"),refresh=Ui.button("Refresh");
        actions.add(issue);actions.add(ret);actions.add(refresh);add(actions,BorderLayout.SOUTH);
        issue.addActionListener(e->issueBook());ret.addActionListener(e->returnBook());refresh.addActionListener(e->load());
        load();
    }

    private void load() {
        model.setRowCount(0);
        String sql="SELECT l.id,b.title,m.full_name,l.issue_date,l.due_date,l.return_date,l.fee FROM loans l JOIN books b ON b.id=l.book_id JOIN members m ON m.id=l.member_id ORDER BY l.id DESC";
        try(Connection c=Db.getConnection();PreparedStatement p=c.prepareStatement(sql);ResultSet r=p.executeQuery()){
            while(r.next())model.addRow(new Object[]{r.getLong(1),r.getString(2),r.getString(3),r.getDate(4),r.getDate(5),r.getDate(6),r.getBigDecimal(7)});
        }catch(Exception ex){Ui.error(this,ex);}
    }

    private void issueBook() {
        Integer bookId=Ui.askInt(this,"Enter book ID (see Books tab):");if(bookId==null)return;
        Integer memberId=Ui.askInt(this,"Enter member ID (see Members tab):");if(memberId==null)return;
        LocalDate issue=LocalDate.now(),due=issue.plusDays(14);
        try(Connection c=Db.getConnection()){
            c.setAutoCommit(false);
            try {
                int available;
                try(PreparedStatement p=c.prepareStatement("SELECT available_copies FROM books WHERE id=? FOR UPDATE")){
                    p.setInt(1,bookId);
                    try(ResultSet r=p.executeQuery()){if(!r.next())throw new IllegalArgumentException("Book ID not found.");available=r.getInt(1);}
                }
                try(PreparedStatement p=c.prepareStatement("SELECT id FROM members WHERE id=?")){
                    p.setInt(1,memberId);try(ResultSet r=p.executeQuery()){if(!r.next())throw new IllegalArgumentException("Member ID not found.");}
                }
                if(available<1)throw new IllegalArgumentException("No copies of this book are currently available.");
                try(PreparedStatement p=c.prepareStatement("UPDATE books SET available_copies=available_copies-1 WHERE id=?")){
                    p.setInt(1,bookId);p.executeUpdate();
                }
                try(PreparedStatement p=c.prepareStatement("INSERT INTO loans(book_id,member_id,issue_date,due_date) VALUES(?,?,?,?)")){
                    p.setInt(1,bookId);p.setInt(2,memberId);p.setDate(3,Date.valueOf(issue));p.setDate(4,Date.valueOf(due));p.executeUpdate();
                }
                c.commit();
                JOptionPane.showMessageDialog(this,"Book issued. Due date: "+due);
            }catch(Exception ex){c.rollback();throw ex;}
        }catch(Exception ex){Ui.error(this,ex);}
        load();
    }

    private void returnBook() {
        int view=table.getSelectedRow();
        if(view<0){JOptionPane.showMessageDialog(this,"Select a loan row first.");return;}
        int row=table.convertRowIndexToModel(view);
        long loanId=((Number)model.getValueAt(row,0)).longValue();
        if(model.getValueAt(row,5)!=null){JOptionPane.showMessageDialog(this,"This loan has already been returned.");return;}
        if(JOptionPane.showConfirmDialog(this,"Confirm return of this book?","Return book",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        try(Connection c=Db.getConnection()){
            c.setAutoCommit(false);
            try{
                long bookId; LocalDate due;
                try(PreparedStatement p=c.prepareStatement("SELECT book_id,due_date,return_date FROM loans WHERE id=? FOR UPDATE")){
                    p.setLong(1,loanId);try(ResultSet r=p.executeQuery()){
                        if(!r.next())throw new IllegalArgumentException("Loan not found.");
                        if(r.getDate("return_date")!=null)throw new IllegalArgumentException("This loan was already returned.");
                        bookId=r.getLong("book_id");due=r.getDate("due_date").toLocalDate();
                    }
                }
                LocalDate today=LocalDate.now();
                long overdueDays=Math.max(0,ChronoUnit.DAYS.between(due,today));
                BigDecimal fee=BigDecimal.valueOf(overdueDays).multiply(BigDecimal.valueOf(2));
                try(PreparedStatement p=c.prepareStatement("UPDATE loans SET return_date=?,fee=? WHERE id=? AND return_date IS NULL")){
                    p.setDate(1,Date.valueOf(today));p.setBigDecimal(2,fee);p.setLong(3,loanId);
                    if(p.executeUpdate()!=1)throw new IllegalStateException("Loan was already returned.");
                }
                try(PreparedStatement p=c.prepareStatement("UPDATE books SET available_copies=available_copies+1 WHERE id=?")){
                    p.setLong(1,bookId);p.executeUpdate();
                }
                c.commit();
                JOptionPane.showMessageDialog(this,"Book returned. Overdue fee estimate: ₹"+fee);
            }catch(Exception ex){c.rollback();throw ex;}
        }catch(Exception ex){Ui.error(this,ex);}
        load();
    }
}
