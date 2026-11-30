package view;

import java.awt.BorderLayout;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import interface_adapter.IntoleranceOption;
import interface_adapter.create_profile.CreateProfileController;
import interface_adapter.create_profile.CreateProfileState;
import interface_adapter.create_profile.CreateProfileViewModel;
import interface_adapter.create_profile.CreateProfileViewModelListener;
import view.components.IntoleranceChecklist;
import view.theme.Styles;
import view.theme.Theme;
import view.theme.Theme.Weight;

/**
 * Lets the user name a profile and tick the ingredients to exclude. After
 * submission, the result appears below the checklist.
 */
public class CreateProfilePanel extends JPanel implements CreateProfileViewModelListener {

    private final CreateProfileViewModel createProfileViewModel;
    private CreateProfileController createProfileController;

    private final JTextField nameField = new JTextField();
    private final JLabel categoriesLabel = new JLabel("Tick anything you can't or won't eat");
    private final IntoleranceChecklist checklist = new IntoleranceChecklist();
    private final JLabel messageLabel = new JLabel();

    public CreateProfilePanel(CreateProfileViewModel createProfileViewModel) {
        super(new BorderLayout(0, Theme.GAP_S));
        this.createProfileViewModel = createProfileViewModel;
        // Listen for the result of a profile submission.
        this.createProfileViewModel.addListener(this);
        setOpaque(false);

        categoriesLabel.setFont(Theme.font(Weight.MEDIUM, Theme.SIZE_CAPTION));
        categoriesLabel.setForeground(Theme.TEXT_MUTED);

        final JPanel categoriesHolder = new JPanel(new BorderLayout(0, Theme.GAP_XS));
        categoriesHolder.setOpaque(false);
        categoriesHolder.add(categoriesLabel, BorderLayout.NORTH);
        categoriesHolder.add(checklist, BorderLayout.CENTER);

        final JScrollPane scrollPane = new JScrollPane(categoriesHolder);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        final JButton createButton = Styles.clickable(Styles.primaryButton(new JButton("Create profile")));
        createButton.addActionListener(evt -> submit());

        // Show the message label once the first result arrives.
        messageLabel.setFont(Theme.font(Weight.MEDIUM, Theme.SIZE_CAPTION));
        messageLabel.setForeground(Theme.PRIMARY_HOVER);
        messageLabel.setVisible(false);

        // Put the name above the checklist and the message and button below it.
        final JPanel top = new JPanel(new BorderLayout(0, Theme.GAP_XS));
        top.setOpaque(false);
        final JLabel nameLabel = new JLabel("Profile name");
        nameLabel.setFont(Theme.font(Weight.MEDIUM, Theme.SIZE_CAPTION));
        nameLabel.setForeground(Theme.TEXT_MUTED);
        top.add(nameLabel, BorderLayout.NORTH);
        top.add(nameField, BorderLayout.CENTER);

        final JPanel bottom = new JPanel(new BorderLayout(0, Theme.GAP_XS));
        bottom.setOpaque(false);
        bottom.add(messageLabel, BorderLayout.NORTH);
        bottom.add(createButton, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    /**
     * AppBuilder attaches the controller once it is ready. The panel then builds
     * its checklist from the controller's catalogue options.
     * @param createProfileController the controller this panel submits to
     */
    public void setCreateProfileController(CreateProfileController createProfileController) {
        this.createProfileController = createProfileController;
        final List<IntoleranceOption> available = createProfileController.getAvailableIntolerances();
        checklist.build(available);
    }

    // Read the name field and the checked ingredients.
    // Send both to the controller when the user submits.
    private void submit() {
        final Map<String, List<String>> selections = checklist.collectSelections();

        // A profile with no exclusions is valid.
        // An empty checklist can also mean the user missed the boxes.
        // Ask for confirmation before saving it (see docs/profile-use-case.md).
        if (selections.isEmpty()) {
            final int choice = JOptionPane.showConfirmDialog(this,
                    "You haven't excluded any ingredients. Create this profile anyway?",
                    "No restrictions selected", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }

        createProfileController.createProfile(nameField.getText(), selections);
    }

    // Refresh the message after the presenter updates the state.
    // Show an error first, or confirm the name that was saved.
    @Override
    public void stateChanged() {
        final CreateProfileState state = createProfileViewModel.getState();
        if (state.getError() != null) {
            messageLabel.setForeground(Theme.PRIMARY_HOVER);
            messageLabel.setText(state.getError());
            messageLabel.setVisible(true);
        }
        else if (state.getCreatedProfileName() != null) {
            messageLabel.setForeground(Theme.TEXT_MUTED);
            messageLabel.setText("Created \"" + state.getCreatedProfileName() + "\".");
            messageLabel.setVisible(true);
        }
    }
}
