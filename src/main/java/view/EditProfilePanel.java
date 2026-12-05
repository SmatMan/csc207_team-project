package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

import interface_adapter.IntoleranceOption;
import interface_adapter.edit_profile.EditProfileController;
import interface_adapter.edit_profile.EditProfileState;
import interface_adapter.edit_profile.EditProfileViewModel;
import interface_adapter.edit_profile.EditProfileViewModelListener;
import view.components.IntoleranceChecklist;
import view.theme.Styles;
import view.theme.Theme;
import view.theme.Theme.Weight;

/**
 * Lets the user pick a saved profile, update its excluded ingredients or delete it.
 * Saving keeps the existing profile name.
 */
public class EditProfilePanel extends JPanel implements EditProfileViewModelListener {

    private final EditProfileViewModel editProfileViewModel;
    private EditProfileController editProfileController;

    private final DefaultListModel<String> profileListModel = new DefaultListModel<>();
    private final JList<String> profileList = new JList<>(profileListModel);
    // Suppress selection events while stateChanged() refreshes the picker.
    // Swing fires the same listener for a programmatic selection as for a user click.
    private boolean suppressSelectionEvent;

    private final JLabel categoriesLabel = new JLabel("Tick anything you can't or won't eat");
    private final IntoleranceChecklist checklist = new IntoleranceChecklist();
    private final JLabel messageLabel = new JLabel();
    private final JButton saveButton;
    private final JButton deleteButton;

    private String loadedProfileName;
    private List<IntoleranceOption> lastSyncedIntolerances;

    public EditProfilePanel(EditProfileViewModel editProfileViewModel) {
        super(new BorderLayout(0, Theme.GAP_S));
        this.editProfileViewModel = editProfileViewModel;
        this.editProfileViewModel.addListener(this);
        setOpaque(false);

        categoriesLabel.setFont(Theme.font(Weight.MEDIUM, Theme.SIZE_CAPTION));
        categoriesLabel.setForeground(Theme.TEXT_MUTED);

        final JPanel categoriesHolder = new JPanel(new BorderLayout(0, Theme.GAP_XS));
        categoriesHolder.setOpaque(false);
        categoriesHolder.add(categoriesLabel, BorderLayout.NORTH);
        categoriesHolder.add(checklist, BorderLayout.CENTER);

        final JScrollPane categoriesScroll = new JScrollPane(categoriesHolder);
        categoriesScroll.setBorder(BorderFactory.createEmptyBorder());
        categoriesScroll.setOpaque(false);
        categoriesScroll.getViewport().setOpaque(false);
        categoriesScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        final JLabel profilesLabel = new JLabel("Saved profiles");
        profilesLabel.setFont(Theme.font(Weight.MEDIUM, Theme.SIZE_CAPTION));
        profilesLabel.setForeground(Theme.TEXT_MUTED);

        profileList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        profileList.setVisibleRowCount(5);
        profileList.addListSelectionListener(evt -> {
            if (!evt.getValueIsAdjusting() && !suppressSelectionEvent) {
                final String selected = profileList.getSelectedValue();
                if (selected != null) {
                    editProfileController.loadProfile(selected);
                }
            }
        });
        final JScrollPane profileListScroll = new JScrollPane(profileList);
        profileListScroll.setPreferredSize(new Dimension(0, 110));

        final JPanel top = new JPanel(new BorderLayout(0, Theme.GAP_XS));
        top.setOpaque(false);
        top.add(profilesLabel, BorderLayout.NORTH);
        top.add(profileListScroll, BorderLayout.CENTER);

        saveButton = Styles.clickable(Styles.primaryButton(new JButton("Save changes")));
        saveButton.addActionListener(evt -> submit());

        deleteButton = Styles.clickable(new JButton("Delete profile"));
        deleteButton.addActionListener(evt -> {
            final int choice = JOptionPane.showConfirmDialog(this,
                    "Delete \"" + loadedProfileName + "\"? This can't be undone.",
                    "Delete profile", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
            editProfileController.deleteProfile(loadedProfileName);
        });

        final JPanel buttons = new JPanel(new BorderLayout(Theme.GAP_S, 0));
        buttons.setOpaque(false);
        buttons.add(saveButton, BorderLayout.CENTER);
        buttons.add(deleteButton, BorderLayout.EAST);

        messageLabel.setFont(Theme.font(Weight.MEDIUM, Theme.SIZE_CAPTION));
        messageLabel.setVisible(false);

        final JPanel bottom = new JPanel(new BorderLayout(0, Theme.GAP_XS));
        bottom.setOpaque(false);
        bottom.add(messageLabel, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(categoriesScroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        setButtonsEnabled(false);
    }

    public void setEditProfileController(EditProfileController editProfileController) {
        this.editProfileController = editProfileController;
        final List<IntoleranceOption> available = editProfileController.getAvailableIntolerances();
        checklist.build(available);
        editProfileController.listProfiles();
    }

    /**
     * Refreshes the picker when the tab opens so it reflects profiles created or
     * deleted while the tab was hidden.
     */
    public void refreshProfileList() {
        if (editProfileController != null) {
            editProfileController.listProfiles();
        }
    }

    private void setButtonsEnabled(boolean enabled) {
        saveButton.setEnabled(enabled);
        deleteButton.setEnabled(enabled);
    }

    private void submit() {
        editProfileController.saveEdits(loadedProfileName, checklist.collectSelections());
    }

    @Override
    public void stateChanged() {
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

        loadedProfileName = state.getLoadedProfileName();
        setButtonsEnabled(loadedProfileName != null);

        // Only sync the checklist when loaded selections change (load, save, clear),
        // not on list refreshes or failed saves so unsaved ticks are preserved.
        final List<IntoleranceOption> currentIntolerances = state.getLoadedIntolerances();
        if (currentIntolerances != lastSyncedIntolerances) {
            lastSyncedIntolerances = currentIntolerances;
            checklist.applySelections(currentIntolerances == null ? List.of() : currentIntolerances);
        }

        if (state.getMessage() != null) {
            messageLabel.setForeground(state.isError() ? Theme.PRIMARY_HOVER : Theme.TEXT_MUTED);
            messageLabel.setText(state.getMessage());
            messageLabel.setVisible(true);
        }
        else {
            messageLabel.setVisible(false);
        }
    }
}
