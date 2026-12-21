package com.rescue.modules.event.view;

import com.rescue.modules.shared.RescueTheme;
import com.rescue.modules.event.model.RescueEvent;
import com.rescue.modules.volunteer.model.Volunteer;
import com.rescue.modules.volunteer.model.VolunteerOptions;

import javax.swing.BorderFactory;
import javax.swing.DefaultListSelectionModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JList;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

import static com.rescue.modules.shared.RescueTheme.*;

public class EventView extends JFrame {
    private static final long serialVersionUID = 1L;
    private final JButton backButton = new JButton("Back to Menu");
    private final JTextField nameField = new JTextField(20);
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"Adoption","Fundraising","Vaccine"});
    private final JTextField dateField = new JTextField(20);
    private final JTextField locationField = new JTextField(20);
    private final JList<String> skillsList = new JList<>(VolunteerOptions.SKILLS.toArray(String[]::new));
    private final JTextField descriptionField = new JTextField(20);
    private final JTextField hoursField = new JTextField(20);
    private final JButton addButton = new RoundedButton("Add");
    private final JButton updateButton = new RoundedButton("Update");
    private final JButton deleteButton = new RoundedButton("Delete");
    private final JButton clearButton = new RoundedButton("Clear");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID","Event","Type","Date","Location","Required Skills","Description","Hours"},0) {
        private static final long serialVersionUID=1L;
        @Override public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable eventTable = new JTable(tableModel);
    private final JTextField registrationIdField = new JTextField(20);
    private final JComboBox<RescueEvent> eventBox = new JComboBox<>();
    private final JComboBox<Volunteer> volunteerBox = new JComboBox<>();
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"Registered","Confirmed","Completed","Cancelled"});
    private final JButton addRegistrationButton = new RoundedButton("Add");
    private final JButton updateRegistrationButton = new RoundedButton("Update");
    private final JButton deleteRegistrationButton = new RoundedButton("Delete");
    private final JButton clearRegistrationButton = new RoundedButton("Clear");
    private final DefaultTableModel registrationTableModel = new DefaultTableModel(
            new String[]{"ID","Event","Volunteer","Status","Registered At"},0) {
        private static final long serialVersionUID=1L;
        @Override public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable registrationTable = new JTable(registrationTableModel);
    private final JButton attendanceButton = new RoundedButton("Record Attendance");
    private final JButton reminderButton = new RoundedButton("Send Reminder");
    private final JButton issueTicketButton = new RoundedButton("Issue Ticket");
    private final JTextField registrationSearchField = new JTextField(16);
    private final JComboBox<String> registrationStatusFilter = new JComboBox<>(
            new String[]{"All statuses","Registered","Confirmed","Completed","Cancelled"});
    private final JButton registrationSearchButton = new RoundedButton("Search");
    private final JButton clearRegistrationSearchButton = new RoundedButton("Reset");

    public EventView() {
        setTitle("Animal Rescue | Events");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(850,650));
        JPanel mainPanel = new JPanel(new BorderLayout(0,20));
        mainPanel.setBackground(LIGHT_GREEN);
        mainPanel.setBorder(new EmptyBorder(25,30,25,30));
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(LIGHT_GREEN);
        header.add(header("Event Management"),BorderLayout.CENTER);
        backButton.setFont(FIELD);
        header.add(backButton,BorderLayout.EAST);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Events",scrollable(buildEventPanel()));
        tabs.addTab("Volunteer Registrations",scrollable(buildRegistrationPanel()));
        mainPanel.add(header,BorderLayout.NORTH);
        mainPanel.add(tabs,BorderLayout.CENTER);
        setContentPane(mainPanel);
        setSize(1000,760);
        setLocationRelativeTo(null);
    }
    private JPanel buildEventPanel() {
        JPanel panel=new JPanel(new BorderLayout(0,20));
        panel.setBackground(LIGHT_GREEN); panel.setBorder(new EmptyBorder(16,4,4,4));
        JPanel card=new JPanel(new GridBagLayout()); card.setBackground(WHITE); card.setBorder(new EmptyBorder(22,22,22,22));
        for(JTextField f:new JTextField[]{nameField,dateField,locationField,descriptionField,hoursField}) styleField(f);
        styleCombo(typeBox); styleMultiSelectList(skillsList);
        int row=0;
        addField(card,"Event Name",nameField,row++); addField(card,"Event Type",typeBox,row++);
        addField(card,"Date (YYYY-MM-DD)",dateField,row++); addField(card,"Location",locationField,row++);
        addField(card,"Required Skills (select one or more)",new JScrollPane(skillsList),row++);
        addField(card,"Description",descriptionField,row++); addField(card,"Event Hours",hoursField,row++);
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0)); buttons.setBackground(WHITE);
        for(JButton b:new JButton[]{addButton,updateButton,deleteButton,clearButton}){styleButton(b);buttons.add(b);}
        GridBagConstraints c=new GridBagConstraints();c.gridx=0;c.gridy=row;c.gridwidth=2;c.anchor=GridBagConstraints.WEST;
        c.insets=new Insets(18,0,0,0);card.add(buttons,c);
        panel.add(card,BorderLayout.NORTH);panel.add(buildTablePanel("Events",eventTable),BorderLayout.CENTER);return panel;
    }
    private JPanel buildRegistrationPanel() {
        JPanel panel=new JPanel(new BorderLayout(0,20));panel.setBackground(LIGHT_GREEN);panel.setBorder(new EmptyBorder(16,4,4,4));
        JPanel card=new JPanel(new GridBagLayout());card.setBackground(WHITE);card.setBorder(new EmptyBorder(22,22,22,22));
        styleField(registrationIdField);styleCombo(eventBox);styleCombo(volunteerBox);styleCombo(statusBox);
        addField(card,"Registration ID",registrationIdField,0);addField(card,"Event",eventBox,1);
        addField(card,"Volunteer",volunteerBox,2);addField(card,"Status",statusBox,3);
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));buttons.setBackground(WHITE);
        for(JButton b:new JButton[]{addRegistrationButton,updateRegistrationButton,deleteRegistrationButton,
                clearRegistrationButton,attendanceButton,reminderButton,issueTicketButton}){styleButton(b);buttons.add(b);}
        GridBagConstraints c=new GridBagConstraints();c.gridx=0;c.gridy=4;c.gridwidth=2;c.anchor=GridBagConstraints.WEST;
        c.insets=new Insets(18,0,0,0);card.add(buttons,c);
        JPanel search=new JPanel(new FlowLayout(FlowLayout.LEFT,8,6));search.setBackground(WHITE);
        styleField(registrationSearchField);styleCombo(registrationStatusFilter);registrationStatusFilter.setPreferredSize(new Dimension(180,38));
        styleButton(registrationSearchButton);styleButton(clearRegistrationSearchButton);
        search.add(new JLabel("Search event/volunteer:"));search.add(registrationSearchField);
        search.add(registrationStatusFilter);search.add(registrationSearchButton);search.add(clearRegistrationSearchButton);
        c=new GridBagConstraints();c.gridx=0;c.gridy=5;c.gridwidth=2;c.anchor=GridBagConstraints.WEST;
        c.insets=new Insets(12,0,0,0);card.add(search,c);
        panel.add(card,BorderLayout.NORTH);panel.add(buildTablePanel("Volunteer Registrations",registrationTable),BorderLayout.CENTER);
        return panel;
    }
    private static JPanel buildTablePanel(String title,JTable table) {
        JPanel p=new JPanel(new BorderLayout(0,10));p.setBackground(LIGHT_GREEN);p.add(sectionTitle(title),BorderLayout.NORTH);
        table.setFont(new Font("SansSerif",Font.PLAIN,13));table.setForeground(TEXT);table.setBackground(WHITE);
        table.setGridColor(SECTION_BORDER);table.setSelectionBackground(LIGHT_GREEN);table.setSelectionForeground(DARK_GREEN);
        table.setRowHeight(28);table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(LABEL);table.getTableHeader().setBackground(WHITE);table.getTableHeader().setForeground(TEXT);
        table.setAutoCreateRowSorter(true);table.setFillsViewportHeight(true);
        JScrollPane sp=new JScrollPane(table);sp.setBorder(BorderFactory.createLineBorder(SECTION_BORDER));
        sp.setPreferredSize(new Dimension(0,260));p.add(sp,BorderLayout.CENTER);return p;
    }
    private static JScrollPane scrollable(JPanel panel) {
        JScrollPane sp=new JScrollPane(panel,JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        sp.setBorder(null);sp.getVerticalScrollBar().setUnitIncrement(16);return sp;
    }
    private static void styleButton(JButton b){b.setFont(BUTTON);b.setPreferredSize(new Dimension(150,42));}
    private static void styleMultiSelectList(JList<String> list){list.setVisibleRowCount(6);list.setSelectionModel(new ToggleSelectionModel());list.setFont(FIELD);list.setForeground(TEXT);list.setBackground(WHITE);list.setBorder(BorderFactory.createLineBorder(FIELD_BORDER));}
    private static final class ToggleSelectionModel extends DefaultListSelectionModel{
        private static final long serialVersionUID=1L;
        @Override public void setSelectionInterval(int a,int b){if(a==b&&isSelectedIndex(a))removeSelectionInterval(a,b);else addSelectionInterval(a,b);}
    }
    private void styleField(JTextField f){RescueTheme.styleField(f);f.setPreferredSize(new Dimension(250,38));}
    private static void addField(JPanel p,String label,javax.swing.JComponent f,int row){RescueTheme.addField(p,label,f,row);}
    public void setRegistrationOptions(List<RescueEvent> events,List<Volunteer> volunteers){
        int selectedEvent=eventBox.getSelectedItem()==null?-1:((RescueEvent)eventBox.getSelectedItem()).getId();
        int selectedVolunteer=volunteerBox.getSelectedItem()==null?-1:((Volunteer)volunteerBox.getSelectedItem()).getId();
        eventBox.removeAllItems();events.forEach(eventBox::addItem);volunteerBox.removeAllItems();volunteers.forEach(volunteerBox::addItem);
        for(int i=0;i<eventBox.getItemCount();i++)if(eventBox.getItemAt(i).getId()==selectedEvent){eventBox.setSelectedIndex(i);break;}
        for(int i=0;i<volunteerBox.getItemCount();i++)if(volunteerBox.getItemAt(i).getId()==selectedVolunteer){volunteerBox.setSelectedIndex(i);break;}
    }
    public void showMessage(String message){JOptionPane.showMessageDialog(this,message);}
    public void clearEventFields(){nameField.setText("");typeBox.setSelectedIndex(0);dateField.setText("");locationField.setText("");skillsList.clearSelection();descriptionField.setText("");hoursField.setText("");eventTable.clearSelection();}
    public void clearRegistrationFields(){registrationIdField.setText("");if(eventBox.getItemCount()>0)eventBox.setSelectedIndex(0);if(volunteerBox.getItemCount()>0)volunteerBox.setSelectedIndex(0);statusBox.setSelectedIndex(0);registrationTable.clearSelection();}
    public JButton getBackButton(){return backButton;} public JTextField getNameField(){return nameField;}
    public JComboBox<String> getTypeBox(){return typeBox;} public JTextField getDateField(){return dateField;}
    public JTextField getLocationField(){return locationField;} public JList<String> getSkillsList(){return skillsList;}
    public JTextField getDescriptionField(){return descriptionField;} public JTextField getHoursField(){return hoursField;}
    public JButton getAddButton(){return addButton;} public JButton getUpdateButton(){return updateButton;}
    public JButton getDeleteButton(){return deleteButton;} public JButton getClearButton(){return clearButton;}
    public DefaultTableModel getTableModel(){return tableModel;} public JTable getEventTable(){return eventTable;}
    public JTextField getRegistrationIdField(){return registrationIdField;}
    public JComboBox<RescueEvent> getEventBox(){return eventBox;} public JComboBox<Volunteer> getVolunteerBox(){return volunteerBox;}
    public JComboBox<String> getStatusBox(){return statusBox;} public JButton getAddRegistrationButton(){return addRegistrationButton;}
    public JButton getUpdateRegistrationButton(){return updateRegistrationButton;} public JButton getDeleteRegistrationButton(){return deleteRegistrationButton;}
    public JButton getClearRegistrationButton(){return clearRegistrationButton;}
    public DefaultTableModel getRegistrationTableModel(){return registrationTableModel;} public JTable getRegistrationTable(){return registrationTable;}
    public JButton getAttendanceButton(){return attendanceButton;} public JButton getReminderButton(){return reminderButton;}
    public JButton getIssueTicketButton(){return issueTicketButton;}
    public JTextField getRegistrationSearchField(){return registrationSearchField;}
    public JComboBox<String> getRegistrationStatusFilter(){return registrationStatusFilter;}
    public JButton getRegistrationSearchButton(){return registrationSearchButton;}
    public JButton getClearRegistrationSearchButton(){return clearRegistrationSearchButton;}
}
