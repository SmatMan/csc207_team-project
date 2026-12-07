package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

import interface_adapter.ViewManagerModel;
import interface_adapter.ViewManagerModelListener;
import interface_adapter.recipe_detail.RecipeDetailViewModel;
import view.theme.Styles;
import view.theme.Theme;
import view.theme.Theme.Weight;

/**
 * The left sidebar groups the Ingredients, Restrictions and Favourites tabs.
 * The Add ingredient control sits below the tab content.
 * While a recipe is open, it shows that recipe's ingredients instead.
 */
public class SidebarView extends JPanel implements ViewManagerModelListener {

    public static final int SIDEBAR_WIDTH = 300;

    private static final String INGREDIENTS_TAB = "ingredients";
    private static final String PROFILE_TAB = "profile";
    private static final String FAVOURITES_TAB = "favourites";
    private static final String RECIPE_TAB = "recipe";

    private final CardLayout tabLayout = new CardLayout();
    private final JPanel tabContent = new JPanel(tabLayout);
    private final ProfilePanel profilePanel;
    private final AddIngredientPanel addIngredientPanel;
    private final ViewManagerModel viewManagerModel;
    private JPanel tabSwitch;
    // The tab to return to when the recipe is closed.
    private String currentTab = INGREDIENTS_TAB;

    /**
     * Builds the tab switcher and places the supplied panels in it.
     * @param pantryPanel the content of the Ingredients tab
     * @param profilePanel the content of the Restrictions tab
     * @param favouritesPanel the content of the Favourites tab
     * @param addIngredientPanel the add-ingredient button and search, pinned at the bottom
     * @param recipeIngredientsPanel the open recipe's ingredients, shown while a recipe is open
     * @param viewManagerModel which screen the main area shows, so the sidebar can follow it
     */
    public SidebarView(PantryPanel pantryPanel, ProfilePanel profilePanel, FavouritesPanel favouritesPanel,
                       AddIngredientPanel addIngredientPanel,
                       RecipeIngredientsPanel recipeIngredientsPanel, ViewManagerModel viewManagerModel) {
        super(new BorderLayout(0, Theme.GAP_L));
        setBackground(Theme.SURFACE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER),
                BorderFactory.createEmptyBorder(Theme.GAP_XL, Theme.GAP_L, Theme.GAP_L, Theme.GAP_L)));
        setPreferredSize(new Dimension(SIDEBAR_WIDTH, 0));

        tabContent.setOpaque(false);
        tabContent.add(pantryPanel, INGREDIENTS_TAB);
        tabContent.add(profilePanel, PROFILE_TAB);
        tabContent.add(favouritesPanel, FAVOURITES_TAB);
        tabContent.add(recipeIngredientsPanel, RECIPE_TAB);

        this.profilePanel = profilePanel;
        this.addIngredientPanel = addIngredientPanel;
        this.viewManagerModel = viewManagerModel;
        viewManagerModel.addListener(this);

        add(header(), BorderLayout.NORTH);
        add(tabContent, BorderLayout.CENTER);
        add(addIngredientPanel, BorderLayout.SOUTH);
    }

    private JPanel header() {
        final JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        final JLabel title = new JLabel("Leftasty");
        title.setFont(Theme.font(Weight.BOLD, Theme.SIZE_TITLE));
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        tabSwitch = tabSwitch();
        tabSwitch.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(Theme.GAP_M));
        header.add(tabSwitch);
        return header;
    }

    private JPanel tabSwitch() {
        final JToggleButton ingredients = Styles.clickable(Styles.segment(new JToggleButton("Ingredients", true)));
        final JToggleButton profile = Styles.clickable(Styles.segment(new JToggleButton("Restrictions")));
        final JToggleButton favourites = Styles.clickable(Styles.segment(new JToggleButton("Favourites")));

        final ButtonGroup group = new ButtonGroup();
        group.add(ingredients);
        group.add(profile);
        group.add(favourites);

        ingredients.addActionListener(evt -> showTab(INGREDIENTS_TAB));
        profile.addActionListener(evt -> showTab(PROFILE_TAB));
        favourites.addActionListener(evt -> showTab(FAVOURITES_TAB));

        // Three tabs share the sidebar's width, so give each less padding and slightly smaller text.
        for (JToggleButton tab : new JToggleButton[] {ingredients, profile, favourites}) {
            compact(tab);
        }

        final JPanel track = Styles.segmentTrack(new JPanel(new GridLayout(1, 3, Theme.GAP_XS, 0)));
        track.setBorder(BorderFactory.createEmptyBorder(Theme.GAP_XS, Theme.GAP_XS, Theme.GAP_XS, Theme.GAP_XS));
        track.add(ingredients);
        track.add(profile);
        track.add(favourites);
        track.setMaximumSize(new Dimension(Integer.MAX_VALUE, track.getPreferredSize().height));
        return track;
    }

    private static void compact(JToggleButton tab) {
        final Object style = tab.getClientProperty("FlatLaf.style");
        tab.putClientProperty("FlatLaf.style", String.valueOf(style).replace("margin: 6,12,6,12", "margin: 6,4,6,4"));
        tab.setFont(Theme.font(Weight.MEDIUM, Theme.SIZE_CAPTION + 1));
    }

    private void showTab(String tab) {
        currentTab = tab;
        tabLayout.show(tabContent, tab);
        // Show the add-ingredient control only on the Ingredients tab.
        addIngredientPanel.close();
        addIngredientPanel.setVisible(INGREDIENTS_TAB.equals(tab));
        // Refresh the picker to show the current saved profiles.
        if (PROFILE_TAB.equals(tab)) {
            profilePanel.refreshProfileList();
        }
    }

    /**
     * Follows the main area: while a recipe is open, show its ingredients instead of the tabs.
     */
    @Override
    public void viewChanged() {
        final boolean recipeOpen = RecipeDetailViewModel.VIEW_NAME.equals(viewManagerModel.getCurrentViewName());
        tabSwitch.setVisible(!recipeOpen);
        if (recipeOpen) {
            addIngredientPanel.close();
            addIngredientPanel.setVisible(false);
            tabLayout.show(tabContent, RECIPE_TAB);
        }
        else {
            showTab(currentTab);
        }
    }
}
