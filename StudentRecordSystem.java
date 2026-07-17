import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class StudentRecordSystem extends JFrame {

    JTextField tfName, tfRoll, tfDept, tfScore;
    JTable table;
    DefaultTableModel model;

    Connection conn;

    public StudentRecordSystem() {

        setTitle("Student Record System");
        setSize(800,450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        connectDB();
        createTable();

        JPanel form = new JPanel(new GridLayout(2,4,10,10));
        form.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        tfName = new JTextField();
        tfRoll = new JTextField();
        tfDept = new JTextField();
        tfScore = new JTextField();

        form.add(new JLabel("Name"));
        form.add(tfName);

        form.add(new JLabel("Roll No"));
        form.add(tfRoll);

        form.add(new JLabel("Department"));
        form.add(tfDept);

        form.add(new JLabel("10th Score"));
        form.add(tfScore);

        add(form,BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Roll","Name","Department","10th Score"},0);

        table = new JTable(model);

        add(new JScrollPane(table),BorderLayout.CENTER);

        JPanel buttons = new JPanel();

        JButton addBtn = new JButton("Add Student");
        JButton updateBtn = new JButton("Update Student");
        JButton deleteBtn = new JButton("Delete Student");
        JButton clearBtn = new JButton("Clear");
        JButton exitBtn = new JButton("Exit");

        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);
        buttons.add(clearBtn);
        buttons.add(exitBtn);

        add(buttons,BorderLayout.SOUTH);

        loadStudents();

        table.getSelectionModel().addListSelectionListener(e -> {

            int row = table.getSelectedRow();

            if(row!=-1){

                tfRoll.setText(model.getValueAt(row,0).toString());
                tfName.setText(model.getValueAt(row,1).toString());
                tfDept.setText(model.getValueAt(row,2).toString());
                tfScore.setText(model.getValueAt(row,3).toString());
            }
        });

        addBtn.addActionListener(e -> addStudent());

        updateBtn.addActionListener(e -> updateStudent());

        deleteBtn.addActionListener(e -> deleteStudent());

        clearBtn.addActionListener(e -> clearFields());

        exitBtn.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    void connectDB(){

        try{

            Class.forName("org.sqlite.JDBC");

            conn = DriverManager.getConnection("jdbc:sqlite:students.db");

        }catch(Exception e){

            e.printStackTrace();
        }
    }

    void createTable(){

        try{

            String sql =
                    "CREATE TABLE IF NOT EXISTS students(" +
                    "roll TEXT," +
                    "name TEXT," +
                    "department TEXT," +
                    "score TEXT)";

            Statement stmt = conn.createStatement();

            stmt.execute(sql);

        }catch(Exception e){

            e.printStackTrace();
        }
    }

    void addStudent(){

        try{

            String sql = "INSERT INTO students VALUES(?,?,?,?)";

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, tfRoll.getText());
            ps.setString(2, tfName.getText());
            ps.setString(3, tfDept.getText());
            ps.setString(4, tfScore.getText());

            ps.executeUpdate();

            loadStudents();
            clearFields();

        }catch(Exception e){

            e.printStackTrace();
        }
    }

    void updateStudent(){

        try{

            String sql =
                    "UPDATE students SET name=?, department=?, score=? WHERE roll=?";

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, tfName.getText());
            ps.setString(2, tfDept.getText());
            ps.setString(3, tfScore.getText());
            ps.setString(4, tfRoll.getText());

            ps.executeUpdate();

            loadStudents();
            clearFields();

        }catch(Exception e){

            e.printStackTrace();
        }
    }

    void deleteStudent(){

        try{

            String sql = "DELETE FROM students WHERE roll=?";

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, tfRoll.getText());

            ps.executeUpdate();

            loadStudents();
            clearFields();

        }catch(Exception e){

            e.printStackTrace();
        }
    }

    void loadStudents(){

        try{

            model.setRowCount(0);

            String sql = "SELECT * FROM students";

            Statement stmt = conn.createStatement();

            ResultSet rs = stmt.executeQuery(sql);

            while(rs.next()){

                model.addRow(new Object[]{
                        rs.getString("roll"),
                        rs.getString("name"),
                        rs.getString("department"),
                        rs.getString("score")
                });
            }

        }catch(Exception e){

            e.printStackTrace();
        }
    }

    void clearFields(){

        tfRoll.setText("");
        tfName.setText("");
        tfDept.setText("");
        tfScore.setText("");
    }

    public static void main(String[] args) {

        new StudentRecordSystem();
    }
}