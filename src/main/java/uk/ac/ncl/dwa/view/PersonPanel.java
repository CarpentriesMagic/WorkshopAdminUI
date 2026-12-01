package uk.ac.ncl.dwa.view;

import net.miginfocom.swing.MigLayout;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import uk.ac.ncl.dwa.database.SpecificQueriesHelper;
import uk.ac.ncl.dwa.model.People;
import uk.ac.ncl.dwa.model.Person;
import javax.swing.*;
import static uk.ac.ncl.dwa.view.FocusUtils.lastRow;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Swing panel for displaying, editing, and maintaining person records.
 *
 * Provides a table-based view of people alongside a read-only text area used to show calculated status information. The
 * panel includes controls for saving changed records, adding new records, deleting the selected record, and calculating
 * instructor and helper totals from a specified start date.
 *
 * User actions are handled by the panel through the {@link ActionListener} interface. Save operations persist newly
 * added and updated people through the table model's backing collection. Add operations append a new blank person record,
 * delete operations remove the currently selected table row, and total calculations populate the text area with aggregate
 * instructor and helper status information.
 *
 * @see JPanel
 * @see ActionListener
 * @see PersonTable
 */
public class PersonPanel extends JPanel implements ActionListener {
    Logger logger = LoggerFactory.getLogger(PersonPanel.class);
    JTextArea textArea = new JTextArea();
    PersonTable personTable = new PersonTable(textArea);
    JTextField tf_startdate = new JTextField(30);
    JScrollPane personTableScrollPane = new JScrollPane(personTable);
    JScrollPane personTextFieldScrollPane = new JScrollPane(textArea);

    public PersonPanel() {
        setLayout(new MigLayout("", "[30%][70%]", "[fill][fill]"));

        // Add components to the frame
        JPanel personTablePanel = new JPanel(new MigLayout("fill", "[]", "[fill]"));
        JPanel personTextFieldPanel = new JPanel(new MigLayout("fill", "[]", "[fill]"));
        textArea.setEditable(false);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, personTablePanel, personTextFieldPanel);
        splitPane.setResizeWeight(0.3); // Initial divider position at 50%
        splitPane.setContinuousLayout(true); // Smooth dragging
        splitPane.setLeftComponent(personTableScrollPane);
        splitPane.setRightComponent(personTextFieldScrollPane);
        personTable.setFillsViewportHeight(true);
        JPanel buttonPanel = new JPanel();
        JButton btn_save = new JButton("Save");
        JButton btn_add = new JButton("Add");
        JButton btn_del = new JButton("Delete");
        JLabel lbl_startdate = new JLabel("Start Date");
        JButton btn_calcTotals = new JButton("Calculate Totals");
        btn_calcTotals.addActionListener(this);
        btn_calcTotals.setToolTipText("<html>Calculate the number of times this person acted as a <br>" +
                "helper and an instructor, start from the slug (date) specified.</html>");
        btn_save.addActionListener(this);
        btn_add.addActionListener(this);
        btn_del.addActionListener(this);
        buttonPanel.add(btn_save);
        buttonPanel.add(btn_add);
        buttonPanel.add(btn_del);
        buttonPanel.add(lbl_startdate);
        buttonPanel.add(tf_startdate);
        buttonPanel.add(btn_calcTotals);

        // Add panel and scroll pane to the frame
        this.add(buttonPanel, "span, grow, wrap");
        this.add(splitPane, "span, grow, push, wrap");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        logger.debug(e.getActionCommand());
        People people = personTable.getModel().getPeople();
        switch (e.getActionCommand()) {
            case "Save" -> {
                people.forEach(person -> {
                    switch (person.getStatus()) {
                        case 'n':
                            if (people.insertPerson(person)) {
                                person.setStatus('s');
                                person.setKey(person.getPerson_id());
                            }
                            break;
                        case 'u': people.updatePerson(person);
                            break;
                   }
                });
            }
            case "Add" -> {
                logger.info("Adding new Person");
                people.add(people.size(), new Person());
                lastRow(personTable, personTableScrollPane);
            }
            case "Delete" -> {
                int row =  personTable.getSelectedRow();
                if (row != -1) {
                    people.remove(row);
                } else {
                    JOptionPane.showMessageDialog(this, "Please select a row");
                }

            }
            case "Calculate Totals" -> {
                if (tf_startdate.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter start date");
                } else {
                    String results = "Instructors:\n";
                    results += SpecificQueriesHelper.getAllStatus("instructors", tf_startdate.getText(), "");
                    results += "Helpers:\n";
                    results += SpecificQueriesHelper.getAllStatus("helpers", tf_startdate.getText(), "");
                    textArea.setText(results);
                }
            }
        }
        
        personTable.revalidate();
        personTable.repaint();
    }

}
