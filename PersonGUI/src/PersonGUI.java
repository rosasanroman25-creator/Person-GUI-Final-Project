import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;

public class PersonGUI extends JFrame {
    private static final long serialVersionUID = 1L;

    private final ArrayList<Person> people = new ArrayList<Person>();
    private final DefaultListModel<Person> listModel = new DefaultListModel<Person>();
    private final JList<Person> personList = new JList<Person>(listModel);

    private final JMenuItem saveItem = new JMenuItem("Save");
    private final JMenuItem saveAsItem = new JMenuItem("Save As...");
    private final JLabel statusLabel = new JLabel("Ready");

    private final JPanel editorPanel = new JPanel(new GridBagLayout());
    private final JTextField firstNameField = new JTextField(18);
    private final JTextField lastNameField = new JTextField(18);
    private final JTextField dobField = new JTextField(18);
    private final JTextField governmentIDField = new JTextField(18);
    private final JTextField studentIDField = new JTextField(18);
    private final JLabel editorTitle = new JLabel("Create Person");

    private File currentFile;
    private boolean dirty = false;
    private boolean constructing = false;
    private int constructionType = 0;
    private Person sourcePerson;
    private RegisteredPerson sourceRegisteredPerson;

    private final JButton finishButton = new JButton("Finish");
    private final JButton cancelButton = new JButton("Cancel");

    public PersonGUI() {
        super("Person Manager");
        buildMenuBar();
        buildMainPanel();
        buildEditorPanel();

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }
        });

        setSize(900, 560);
        setLocationRelativeTo(null);
        updateActions();
    }

    private void buildMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem newItem = new JMenuItem("New");
        JMenuItem openItem = new JMenuItem("Open...");
        JMenuItem exitItem = new JMenuItem("Exit");

        newItem.addActionListener(e -> newFile());
        openItem.addActionListener(e -> openFile());
        saveItem.addActionListener(e -> saveFile());
        saveAsItem.addActionListener(e -> saveAsFile());
        exitItem.addActionListener(e -> exitApplication());

        fileMenu.add(newItem);
        fileMenu.add(openItem);
        fileMenu.addSeparator();
        fileMenu.add(saveItem);
        fileMenu.add(saveAsItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem instructionsItem = new JMenuItem("Instructions");
        JMenuItem aboutItem = new JMenuItem("About");
        instructionsItem.addActionListener(e -> showInstructions());
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(
                this, "Person Manager\nA Java Swing application for managing Persons.",
                "About", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(instructionsItem);
        helpMenu.add(aboutItem);

        bar.add(fileMenu);
        bar.add(helpMenu);
        setJMenuBar(bar);
    }

    private void buildMainPanel() {
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));

        JLabel heading = new JLabel("Current Persons");
        heading.setFont(heading.getFont().deriveFont(18f));

        personList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        personList.setVisibleRowCount(12);
        personList.setCellRenderer(new javax.swing.DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public java.awt.Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean selected, boolean focus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, selected, focus);
                Person p = (Person) value;
                label.setText(p.getFirstName() + " " + p.getLastName()
                        + "  —  " + p.getClass().getSimpleName());
                return label;
            }
        });
        personList.addListSelectionListener(e -> updateActions());

        JPanel listPanel = new JPanel(new BorderLayout(5, 8));
        listPanel.add(heading, BorderLayout.NORTH);
        listPanel.add(new JScrollPane(personList), BorderLayout.CENTER);

        JButton addPersonButton = new JButton("Add Person");
        JButton addRegisteredButton = new JButton("Add RegisteredPerson");
        JButton addOCCCButton = new JButton("Add OCCCPerson");
        JButton deleteButton = new JButton("Delete Selected");

        addPersonButton.addActionListener(e -> beginPerson());
        addRegisteredButton.addActionListener(e -> beginRegisteredPerson());
        addOCCCButton.addActionListener(e -> beginOCCCPerson());
        deleteButton.addActionListener(e -> deleteSelected());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addPersonButton);
        buttons.add(addRegisteredButton);
        buttons.add(addOCCCButton);
        buttons.add(deleteButton);

        JPanel center = new JPanel(new BorderLayout(5, 8));
        center.add(listPanel, BorderLayout.CENTER);
        center.add(buttons, BorderLayout.SOUTH);

        statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 2, 2, 2));
        main.add(center, BorderLayout.CENTER);
        main.add(statusLabel, BorderLayout.SOUTH);
        setContentPane(main);

        deleteButton.setName("deleteSelectedButton");
    }

    private void buildEditorPanel() {
        editorPanel.setBorder(BorderFactory.createTitledBorder("Person Details"));
        editorPanel.setVisible(false);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        editorPanel.add(editorTitle, c);

        c.gridwidth = 1;
        addEditorRow("First name:", firstNameField, 1, c);
        addEditorRow("Last name:", lastNameField, 2, c);
        addEditorRow("Date of birth (MM/DD/YYYY):", dobField, 3, c);
        addEditorRow("Government ID:", governmentIDField, 4, c);
        addEditorRow("Student ID:", studentIDField, 5, c);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(finishButton);
        actions.add(cancelButton);

        c.gridx = 0;
        c.gridy = 6;
        c.gridwidth = 2;
        editorPanel.add(actions, c);

        finishButton.addActionListener(e -> finishConstruction());
        cancelButton.addActionListener(e -> cancelConstruction());

        getContentPane().add(editorPanel, BorderLayout.EAST);
        editorPanel.setPreferredSize(new java.awt.Dimension(430, 300));
    }


    private void addEditorRow(String label, JTextField field, int row, GridBagConstraints c) {
    c.gridy = row;
    c.gridwidth = 1;

    c.gridx = 0;
    c.weightx = 0;
    c.fill = GridBagConstraints.NONE;
    editorPanel.add(new JLabel(label), c);

    c.gridx = 1;
    c.weightx = 1.0;
    c.fill = GridBagConstraints.HORIZONTAL;
    field.setColumns(18);
    editorPanel.add(field, c);

    c.weightx = 0;
    c.fill = GridBagConstraints.NONE;
}

    private void beginPerson() {
        if (constructing) return;
        constructionType = 1;
        sourcePerson = null;
        sourceRegisteredPerson = null;
        clearEditorFields();
        firstNameField.setEnabled(true);
        lastNameField.setEnabled(true);
        dobField.setEnabled(true);
        governmentIDField.setEnabled(false);
        studentIDField.setEnabled(false);
        editorTitle.setText("Create a new Person");
        startConstruction();
    }


private void beginRegisteredPerson() {
    if (constructing) return;

    Person selected = personList.getSelectedValue();

    constructionType = 2;
    sourcePerson = selected == null ? null : new Person(selected);
    sourceRegisteredPerson = null;

    clearEditorFields();

    if (selected == null) {
        firstNameField.setEnabled(true);
        lastNameField.setEnabled(true);
        dobField.setEnabled(true);
        editorTitle.setText("Create a new RegisteredPerson");
        firstNameField.requestFocusInWindow();
    } else {

        firstNameField.setText(selected.getFirstName());
        lastNameField.setText(selected.getLastName());
        dobField.setText(selected.getDOB() == null ? ""
                : selected.getDOB().toString().split(", ", 2)[1]);

        firstNameField.setEnabled(false);
        lastNameField.setEnabled(false);
        dobField.setEnabled(false);

        editorTitle.setText("Create RegisteredPerson from "
                + selected.getFirstName() + " " + selected.getLastName());
    }

    governmentIDField.setEnabled(true);
    studentIDField.setEnabled(false);

    startConstruction();

    }


private void beginOCCCPerson() {
    if (constructing) return;

    Person selected = personList.getSelectedValue();

    if (selected != null && !(selected instanceof RegisteredPerson)) {
        showSelectMessage(
            "Select a RegisteredPerson or clear the selection to create an OCCCPerson directly.");
        return;
    }

    constructionType = 3;
    sourceRegisteredPerson = selected == null
            ? null : (RegisteredPerson) selected;
    sourcePerson = selected;

    clearEditorFields();

    if (selected == null) {

        firstNameField.setEnabled(true);
        lastNameField.setEnabled(true);
        dobField.setEnabled(true);
        governmentIDField.setEnabled(true);

        editorTitle.setText("Create a new OCCCPerson");
    } else {

        firstNameField.setText(selected.getFirstName());
        lastNameField.setText(selected.getLastName());
        dobField.setText(selected.getDOB() == null ? ""
                : selected.getDOB().toString().split(", ", 2)[1]);

        governmentIDField.setText(
                sourceRegisteredPerson.getGovernmentID());

        firstNameField.setEnabled(false);
        lastNameField.setEnabled(false);
        dobField.setEnabled(false);
        governmentIDField.setEnabled(false);

        editorTitle.setText("Create OCCCPerson from "
                + selected.getFirstName() + " " + selected.getLastName());
    }

    studentIDField.setEnabled(true);
    startConstruction();

    }

    private void startConstruction() {
        constructing = true;
        editorPanel.setVisible(true);
        updateActions();
        revalidate();
        repaint();
        if (constructionType == 1) firstNameField.requestFocusInWindow();
        else if (constructionType == 2) governmentIDField.requestFocusInWindow();
        else studentIDField.requestFocusInWindow();
    }

    private void finishConstruction() {
        try {
            Person newPerson;

            if (constructionType == 1) {
                String first = firstNameField.getText().trim();
                String last = lastNameField.getText().trim();
                if (first.isEmpty() || last.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Enter both a first and last name.",
                            "Missing Information", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                OCCCDate dob = parseDateField();
                if (dobField.getText().trim().length() > 0 && dob == null) return;
                newPerson = new Person(first, last, dob);
            
        } else if (constructionType == 2) {
            String govID = governmentIDField.getText().trim();

            if (govID.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Enter a Government ID.",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

                if (sourcePerson == null) {
  
                String first = firstNameField.getText().trim();
                String last = lastNameField.getText().trim();

                if (first.isEmpty() || last.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "Enter both a first and last name.");
                    return;
                }

                OCCCDate dob = parseDateField();
                if (!dobField.getText().trim().isEmpty() && dob == null) return;

                Person base = new Person(first, last, dob);
                newPerson = new RegisteredPerson(base, govID);
            } else {
  
                newPerson = new RegisteredPerson(sourcePerson, govID);
            }
            
            
        } else {
            String studentID = studentIDField.getText().trim();

            if (studentID.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Enter a Student ID.",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            
            if (sourceRegisteredPerson == null) {

                String first = firstNameField.getText().trim();
                String last = lastNameField.getText().trim();
                String govID = governmentIDField.getText().trim();

                if (first.isEmpty() || last.isEmpty() || govID.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "Enter first name, last name, and Government ID.");
                    return;
                }
                
                
               
                	
                
                OCCCDate dob = parseDateField();
                if (!dobField.getText().trim().isEmpty() && dob == null) return;
               
                
            
                
                Person base = new Person(first, last, dob);
                RegisteredPerson registered = new RegisteredPerson(base, govID);
                newPerson = new OCCCPerson(registered, studentID);
            
           
                
                
              
                
            } else {

                newPerson = new OCCCPerson(sourceRegisteredPerson, studentID);
            }
        }
            people.add(newPerson);
            refreshList();
            dirty = true;
            
            endConstruction();
            
            
            personList.setSelectedIndex(people.size() - 1);
            
            
            	
            
              statusLabel.setText("Added " + newPerson.getFirstName() + " " + newPerson.getLastName() + " — unsaved changes");
            
            
            
        } catch (OCCCDateException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Date!", "Invalid Date", JOptionPane.ERROR_MESSAGE);
            dobField.setText("");
            dobField.requestFocusInWindow();
     
            }
    }
            
                
    private OCCCDate parseDateField() {
        String value = dobField.getText().trim();
        if (value.isEmpty()) return null;

        String[] parts = value.split("/");
        if (parts.length != 3) throw new OCCCDateException("Invalid date format");

        try {
            int month = Integer.parseInt(parts[0].trim());
            int day = Integer.parseInt(parts[1].trim());
            int year = Integer.parseInt(parts[2].trim());
            return new OCCCDate(day, month, year);
        } catch (NumberFormatException ex) {
            throw new OCCCDateException("Invalid date format");
        }
    }

    private void cancelConstruction() {
        endConstruction();
        statusLabel.setText("Person construction cancelled");
    }

    private void endConstruction() {
        constructing = false;
        constructionType = 0;
        sourcePerson = null;
        sourceRegisteredPerson = null;
        editorPanel.setVisible(false);
        clearEditorFields();
        updateActions();
        revalidate();
        repaint();
    }

    private void clearEditorFields() {
        firstNameField.setText("");
        lastNameField.setText("");
        dobField.setText("");
        governmentIDField.setText("");
        studentIDField.setText("");
    }

    private void deleteSelected() {
        if (constructing) return;
        int index = personList.getSelectedIndex();
        if (index < 0) {
            showSelectMessage("Select a Person to delete.");
            return;
        }
        Person selected = people.get(index);
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete " + selected.getFirstName() + " " + selected.getLastName() + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            people.remove(index);
            refreshList();
            dirty = true;
            statusLabel.setText("Person deleted — unsaved changes");
        }
    }

    private void refreshList() {
        listModel.clear();
        for (Person p : people) listModel.addElement(p);
        updateActions();
    }

    private void updateActions() {
        boolean canSave = !constructing;
        saveItem.setEnabled(canSave);
        saveAsItem.setEnabled(canSave);
        statusLabel.setText((currentFile == null ? "No file" : currentFile.getName())
                + (dirty ? " — unsaved changes" : " — saved")
                + (constructing ? " — person under construction" : ""));
    }

    private void newFile() {
        if (constructing) {
            JOptionPane.showMessageDialog(this, "Finish or cancel the Person under construction first.");
            return;
        }
        if (!confirmDiscardChanges()) return;
        people.clear();
        refreshList();
        currentFile = null;
        dirty = false;
        statusLabel.setText("New file");
        updateActions();
    }

    private boolean confirmDiscardChanges() {
        if (!dirty) return true;
        Object[] options = {"Save", "Don't Save", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this,
                "Save before continuing?", "Unsaved Changes",
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE,
                null, options, options[0]);

        if (choice == 0) return saveFile();
        if (choice == 1) return true;
        return false;
    }

    private void openFile() {
        if (constructing) {
            JOptionPane.showMessageDialog(this, "Finish or cancel the Person under construction first.");
            return;
        }
        if (!confirmDiscardChanges()) return;

        JFileChooser chooser = createChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(file))) {
            Object object = input.readObject();
            if (!(object instanceof ArrayList<?>)) {
                throw new IllegalArgumentException("The selected file does not contain a Person list.");
            }
            ArrayList<?> loaded = (ArrayList<?>) object;
            ArrayList<Person> validated = new ArrayList<Person>();
            for (Object item : loaded) {
                if (!(item instanceof Person)) {
                    throw new IllegalArgumentException("The file contains an object that is not a Person.");
                }
                validated.add((Person) item);
            }
            people.clear();
            people.addAll(validated);
            currentFile = file;
            dirty = false;
            refreshList();
            statusLabel.setText("Loaded " + file.getName());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not open file:\n" + ex.getMessage(),
                    "Open Error", JOptionPane.ERROR_MESSAGE);
        }
        updateActions();
    }

    private boolean saveFile() {
        if (constructing) return false;
        if (currentFile == null) return saveAsFile();
        return writeFile(currentFile);
    }

    private boolean saveAsFile() {
        if (constructing) return false;
        JFileChooser chooser = createChooser();
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return false;

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".ser")) {
            file = new File(file.getParentFile(), file.getName() + ".ser");
        }
        if (file.exists()) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "That file already exists. Overwrite it?", "Confirm Overwrite",
                    JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) return false;
        }

        if (writeFile(file)) {
            currentFile = file;
            updateActions();
            return true;
        }
        return false;
    }

    private boolean writeFile(File file) {
        try (ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(file))) {
            output.writeObject(new ArrayList<Person>(people));
            dirty = false;
            statusLabel.setText("Saved " + file.getName());
            updateActions();
            return true;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not save file:\n" + ex.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private JFileChooser createChooser() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Serialized Person Files (*.ser)", "ser"));
        return chooser;
    }

    private void exitApplication() {
    
        if (constructing) endConstruction();
        if (!confirmDiscardChanges()) return;
        dispose();
    }

    private void showInstructions() {
        JOptionPane.showMessageDialog(this,
                "Select a Person in the list before creating a RegisteredPerson.\n"
                + "Select a RegisteredPerson before creating an OCCCPerson.\n"
                + "Dates must be entered as MM/DD/YYYY.\n"
                + "Use File > Save or File > Save As to save the list.",
                "Person Manager Help", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showSelectMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Selection Required", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) { }
            new PersonGUI().setVisible(true);
        });
    }
}
