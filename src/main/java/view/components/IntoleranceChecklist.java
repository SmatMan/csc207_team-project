package view.components;

import java.awt.Component;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import interface_adapter.IntoleranceOption;
import view.theme.Styles;
import view.theme.Theme;
import view.theme.Theme.Weight;

/**
 * Shared checkbox list for the Profile and Edit Profile tabs. It groups ingredients
 * by intolerance category and can tick boxes from a saved profile.
 */
public class IntoleranceChecklist extends JPanel {

    private final Map<String, List<JCheckBox>> checkboxesByCategory = new LinkedHashMap<>();

    public IntoleranceChecklist() {
        super();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        Styles.card(this);
    }

    /**
     * Rebuilds the checklist with one section for each available category.
     * @param available the categories to show, each with its ingredient names
     */
    public void build(List<IntoleranceOption> available) {
        removeAll();
        checkboxesByCategory.clear();
        for (IntoleranceOption option : available) {
            add(categorySection(option));
        }
        revalidate();
        repaint();
    }

    /**
     * Ticks the boxes in the selection and clears the rest. An empty list clears all boxes.
     * @param selections the categories and ingredient names to tick
     */
    public void applySelections(List<IntoleranceOption> selections) {
        final Map<String, List<String>> selectedByCategory = new LinkedHashMap<>();
        for (IntoleranceOption option : selections) {
            selectedByCategory.put(option.getCategoryName(), option.getIngredientNames());
        }
        for (Map.Entry<String, List<JCheckBox>> entry : checkboxesByCategory.entrySet()) {
            final List<String> selected = selectedByCategory.getOrDefault(entry.getKey(), List.of());
            for (JCheckBox checkBox : entry.getValue()) {
                checkBox.setSelected(selected.contains(checkBox.getText()));
            }
        }
    }

    /**
     * Returns checked ingredient names grouped by category. Skips categories with
     * no boxes checked.
     * @return the current selections
     */
    public Map<String, List<String>> collectSelections() {
        final Map<String, List<String>> selections = new LinkedHashMap<>();
        for (Map.Entry<String, List<JCheckBox>> entry : checkboxesByCategory.entrySet()) {
            final List<String> selected = new ArrayList<>();
            for (JCheckBox checkBox : entry.getValue()) {
                if (checkBox.isSelected()) {
                    selected.add(checkBox.getText());
                }
            }
            if (!selected.isEmpty()) {
                selections.put(entry.getKey(), selected);
            }
        }
        return selections;
    }

    private JPanel categorySection(IntoleranceOption option) {
        final JLabel title = new JLabel(option.getCategoryName());
        title.setFont(Theme.font(Weight.SEMIBOLD, Theme.SIZE_BODY));
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        final JPanel section = new JPanel();
        section.setOpaque(false);
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setAlignmentX(Component.LEFT_ALIGNMENT);
        section.add(title);

        final List<JCheckBox> checkboxes = new ArrayList<>();
        for (String ingredientName : option.getIngredientNames()) {
            final JCheckBox checkBox = new JCheckBox(ingredientName);
            checkBox.setOpaque(false);
            checkBox.setAlignmentX(Component.LEFT_ALIGNMENT);
            checkboxes.add(checkBox);
            section.add(checkBox);
        }
        checkboxesByCategory.put(option.getCategoryName(), checkboxes);

        section.add(Box.createVerticalStrut(Theme.GAP_S));
        return section;
    }
}
