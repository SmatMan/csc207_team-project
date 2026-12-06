package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import interface_adapter.IntoleranceOption;
import interface_adapter.create_profile.CreateProfileController;
import interface_adapter.create_profile.CreateProfileState;
import interface_adapter.create_profile.CreateProfileViewModel;
import interface_adapter.create_profile.CreateProfileViewModelListener;
import interface_adapter.edit_profile.EditProfileController;
import interface_adapter.edit_profile.EditProfileState;
import interface_adapter.edit_profile.EditProfileViewModel;
import interface_adapter.edit_profile.EditProfileViewModelListener;
import view.components.IntoleranceChecklist;
import view.theme.Styles;
import view.theme.Theme;
import view.theme.Theme.Weight;

/**
 * The Profile tab. The user picks a saved profile to open it; ticking or unticking an
 * ingredient then saves that change to the open profile straight away. A new profile is
 * made by typing a name and pressing New, which creates it and opens it.
 */
public class ProfilePanel extends JPanel implements CreateProfileViewModelListener, EditProfileViewModelListener {

    private final CreateProfileViewModel createProfileViewModel;
    private final EditProfileViewModel editProfileViewModel;
    private CreateProfileController createProfileController;
    private EditProfileController editProfileController;

    private final DefaultListModel<String> profileListModel = new DefaultListModel<>();
    private final JList<String> profileList = new JList<>(profileListModel);
    // Suppress selection events while stateChanged() refreshes the picker.
    // Swing fires the same listener for a programmatic selection as for a user click.
    private boolean suppressSelectionEvent;

    private final JTextField nameField = new JTextField();
    private final JLabel categoriesLabel = new JLabel();
    private final IntoleranceChecklist checklist = new IntoleranceChecklist();
    private final JLabel messageLabel = new JLabel();
    private final JButton deleteButton;

    private String openProfileName;
    // The saved selections last copied into the checklist.
    private List<IntoleranceOption> lastSyncedIntolerances;
    // The name just submitted with New, opened once the profile has been created.
    private String pendingNewName;

    public ProfilePanel(CreateProfileViewModel createProfileViewModel, EditProfileViewModel editProfileViewModel) {
        super(new BorderLayout(0, Theme.GAP_S));
        this.createProfileViewModel = createProfileViewModel;
        this.editProfileViewModel = editProfileViewModel;
        createProfileViewModel.addListener(this);
        editProfileViewModel.addListener(this);
        setOpaque(false);

        // Saved profiles: pick one to open it.
        profileList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        profileList.setVisibleRowCount(4);
        profileList.addListSelectionListener(evt -> {
            if (!evt.getValueIsAdjusting() && !suppressSelectionEvent && editProfileController != null) {
                final String selected = profileList.getSelectedValue();
                if (selected != null) {
                    editProfileController.loadProfile(selected);
                }
            }
        });
        final JScrollPane profileListScroll = new JScrollPane(profileList);
        profileListScroll.setPreferredSize(new Dimension(0, 96));

        // New profile: a name and a button.
        nameField.putClientProperty("JTextField.placeholderText", "New profile name");
        nameField.addActionListener(evt -> createProfile());
        final JButton newButton = Styles.clickable(Styles.primaryButton(new JButton("New")));
        newButton.addActionListener(evt -> createProfile());
        final JPanel newRow = new JPanel(new BorderLayout(Theme.GAP_S, 0));
        newRow.setOpaque(false);
        newRow.add(nameField, BorderLayout.CENTER);
        newRow.add(newButton, BorderLayout.EAST);

        final JPanel top = new JPanel(new BorderLayout(0, Theme.GAP_XS));
        top.setOpaque(false);
        top.add(caption("Profiles"), BorderLayout.NORTH);
        top.add(profileListScroll, BorderLayout.CENTER);
        top.add(newRow, BorderLayout.SOUTH);

        // The open profile's exclusions. Each tick is saved immediately.
        categoriesLabel.setFont(Theme.font(Weight.MEDIUM, Theme.SIZE_CAPTION));
        categoriesLabel.setForeground(Theme.TEXT_MUTED);
        checklist.setChangeListener(this::saveOpenProfile);

        final JPanel categoriesHolder = new JPanel(new BorderLayout(0, Theme.GAP_XS));
        categoriesHolder.setOpaque(false);
        categoriesHolder.add(categoriesLabel, BorderLayout.NORTH);
        categoriesHolder.add(checklist, BorderLayout.CENTER);

        final JScrollPane categoriesScroll = new JScrollPane(categoriesHolder);
        categoriesScroll.setBorder(BorderFactory.createEmptyBorder());
        categoriesScroll.setOpaque(false);
        categoriesScroll.getViewport().setOpaque(false);
        categoriesScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        deleteButton = Styles.clickable(new JButton("Delete profile"));
        deleteButton.addActionListener(evt -> deleteOpenProfile());

        messageLabel.setFont(Theme.font(Weight.MEDIUM, Theme.SIZE_CAPTION));
        messageLabel.setVisible(false);

        final JPanel bottom = new JPanel(new BorderLayout(0, Theme.GAP_XS));
        bottom.setOpaque(false);
        bottom.add(messageLabel, BorderLayout.NORTH);
        bottom.add(deleteButton, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(categoriesScroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        showOpenProfile(null);
    }

    /**
     * AppBuilder attaches the create controller once it is ready.
     * @param createProfileController the controller New submits to
     */
    public void setCreateProfileController(CreateProfileController createProfileController) {
        this.createProfileController = createProfileController;
    }

    /**
     * AppBuilder attaches the edit controller once it is ready. The panel then builds its
     * checklist from the catalogue and loads the saved profile names.
     * @param editProfileController the controller for opening, saving and deleting profiles
     */
    public void setEditProfileController(EditProfileController editProfileController) {
        this.editProfileController = editProfileController;
        final List<IntoleranceOption> available = editProfileController.getAvailableIntolerances();
        checklist.build(available);
        checklist.setBoxesEnabled(openProfileName != null);
        editProfileController.listProfiles();
    }

    /**
     * Refreshes the picker when the tab opens.
     */
    public void refreshProfileList() {
        if (editProfileController != null) {
            editProfileController.listProfiles();
        }
    }

    private static JLabel caption(String text) {
        final JLabel label = new JLabel(text);
        label.setFont(Theme.font(Weight.MEDIUM, Theme.SIZE_CAPTION));
        label.setForeground(Theme.TEXT_MUTED);
        return label;
    }

    // Create a profile with no exclusions; it opens once created so the user can tick boxes.
    private void createProfile() {
        if (createProfileController == null) {
            return;
        }
        pendingNewName = nameField.getText();
        createProfileController.createProfile(pendingNewName, Map.of());
    }

    private void saveOpenProfile() {
        if (openProfileName != null && editProfileController != null) {
            editProfileController.saveEdits(openProfileName, checklist.collectSelections());
        }
    }

    private void deleteOpenProfile() {
        if (openProfileName == null) {
            return;
        }
        final int choice = JOptionPane.showConfirmDialog(this,
                "Delete \"" + openProfileName + "\"? This can't be undone.",
                "Delete profile", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            // The presenter takes the deleted name out of the list, so no refresh is needed.
            editProfileController.deleteProfile(openProfileName);
        }
    }

    private void showOpenProfile(String profileName) {
        openProfileName = profileName;
        deleteButton.setEnabled(profileName != null);
        checklist.setBoxesEnabled(profileName != null);
        categoriesLabel.setText(profileName == null
                ? "Pick a profile above, or make a new one"
                : "Tick anything \"" + profileName + "\" can't or won't eat");
    }

    private void showMessage(String message, boolean error) {
        if (message == null) {
            messageLabel.setVisible(false);
            return;
        }
        messageLabel.setForeground(error ? Theme.PRIMARY_HOVER : Theme.TEXT_MUTED);
        messageLabel.setText(message);
        messageLabel.setVisible(true);
    }

    /**
     * Result of New: on success, list the new profile and open it; otherwise show the error.
     */
    @Override
    public void stateChanged() {
        // Both view models call this; tell them apart by which one has news.
        final CreateProfileState createState = createProfileViewModel.getState();
        if (pendingNewName != null && (createState.getError() != null || createState.getCreatedProfileName() != null)) {
            pendingNewName = null;
            if (createState.getError() != null) {
                showMessage(createState.getError(), true);
            }
            else {
                final String created = createState.getCreatedProfileName();
                nameField.setText("");
                editProfileController.listProfiles();
                editProfileController.loadProfile(created);
                showMessage("Created \"" + created + "\". Tick what to exclude.", false);
            }
            // Clear the result so the next notification isn't mistaken for it.
            createState.setError(null);
            createState.setCreatedProfileName(null);
            return;
        }
        applyEditState();
    }

    private void applyEditState() {
        final EditProfileState state = editProfileViewModel.getState();

        suppressSelectionEvent = true;
        try {
            profileListModel.clear();
            for (String name : state.getProfileNames()) {
                profileListModel.addElement(name);
            }
            if (state.getLoadedProfileName() != null) {
                profileList.setSelectedValue(state.getLoadedProfileName(), true);
            }
            else {
                profileList.clearSelection();
            }
        }
        finally {
            suppressSelectionEvent = false;
        }

        // Re-tick the boxes only when the saved selections change (a profile opened, saved or
        // closed), not on list refreshes or failed saves, so unsaved ticks are kept.
        final String loaded = state.getLoadedProfileName();
        final List<IntoleranceOption> loadedIntolerances = state.getLoadedIntolerances();
        if (loadedIntolerances != lastSyncedIntolerances
                || loaded == null || !loaded.equals(openProfileName)) {
            lastSyncedIntolerances = loadedIntolerances;
            checklist.applySelections(loadedIntolerances == null ? List.of() : loadedIntolerances);
        }
        showOpenProfile(loaded);
        if (state.getMessage() != null) {
            showMessage(state.getMessage(), state.isError());
        }
    }
}
