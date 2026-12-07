package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import com.formdev.flatlaf.icons.FlatClearIcon;

import interface_adapter.favourites.FavouritesController;
import interface_adapter.favourites.FavouritesState;
import interface_adapter.favourites.FavouritesViewModel;
import interface_adapter.favourites.FavouritesViewModelListener;
import interface_adapter.recipe_detail.RecipeDetailController;
import view.components.HeartIcon;
import view.components.HoverRow;
import view.components.RoundedPhoto;
import view.theme.Styles;
import view.theme.Theme;
import view.theme.Theme.Weight;

/**
 * The Favourites tab: every favourited recipe with its photo and name, in the order they
 * were added. Clicking a recipe opens it; the button that appears on hover removes it.
 */
public class FavouritesPanel extends JPanel implements FavouritesViewModelListener {

    private static final String EMPTY_CARD = "empty";
    private static final String LIST_CARD = "list";
    private static final int PHOTO_SIZE = 44;
    // Wide enough for the name beside the photo and the remove button in the sidebar.
    private static final int NAME_WIDTH = 150;

    private final FavouritesViewModel favouritesViewModel;
    private FavouritesController favouritesController;
    private RecipeDetailController recipeDetailController;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final JPanel list = new JPanel();
    private final JLabel countLabel = new JLabel(" ");
    private final JLabel errorLabel = new JLabel();

    /**
     * Creates the panel and starts listening to the favourites.
     * @param favouritesViewModel the favourites to show
     */
    public FavouritesPanel(FavouritesViewModel favouritesViewModel) {
        super(new BorderLayout(0, Theme.GAP_S));
        this.favouritesViewModel = favouritesViewModel;
        favouritesViewModel.addListener(this);
        setOpaque(false);

        countLabel.setFont(Theme.font(Weight.MEDIUM, Theme.SIZE_CAPTION));
        countLabel.setForeground(Theme.TEXT_MUTED);

        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        // Hug the rows instead of stretching them to fill the tab.
        final JPanel listHolder = new JPanel(new BorderLayout());
        listHolder.setOpaque(false);
        listHolder.add(list, BorderLayout.NORTH);

        final JScrollPane scrollPane = new JScrollPane(listHolder);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        cards.setOpaque(false);
        cards.add(emptyState(), EMPTY_CARD);
        cards.add(scrollPane, LIST_CARD);

        errorLabel.setFont(Theme.font(Weight.MEDIUM, Theme.SIZE_CAPTION));
        errorLabel.setForeground(Theme.PRIMARY_HOVER);
        errorLabel.setVisible(false);

        add(countLabel, BorderLayout.NORTH);
        add(cards, BorderLayout.CENTER);
        add(errorLabel, BorderLayout.SOUTH);
        stateChanged();
    }

    /**
     * Sets where removals are sent.
     * @param controller the favourites controller
     */
    public void setFavouritesController(FavouritesController controller) {
        this.favouritesController = controller;
    }

    /**
     * Sets what opens a recipe when one is clicked.
     * @param controller the recipe screen's controller
     */
    public void setRecipeDetailController(RecipeDetailController controller) {
        this.recipeDetailController = controller;
    }

    @Override
    public void stateChanged() {
        final FavouritesState state = favouritesViewModel.getState();

        list.removeAll();
        for (FavouritesState.Item item : state.getRecipes()) {
            list.add(row(item));
            list.add(Box.createVerticalStrut(Theme.GAP_XS));
        }
        list.revalidate();
        list.repaint();

        final int count = state.getRecipes().size();
        countLabel.setText(count == 0 ? " " : count + (count == 1 ? " saved recipe" : " saved recipes"));
        cardLayout.show(cards, count == 0 ? EMPTY_CARD : LIST_CARD);

        errorLabel.setText(state.getError());
        errorLabel.setVisible(state.getError() != null);
    }

    /**
     * One favourite: its photo, its name (up to two lines) and, on hover, a remove button.
     */
    private JPanel row(FavouritesState.Item item) {
        final JButton remove = Styles.clickable(new JButton(new FlatClearIcon()));
        remove.putClientProperty("JButton.buttonType", "toolBarButton");
        remove.setFocusable(false);
        remove.setToolTipText("Remove from favourites");
        remove.addActionListener(evt -> {
            if (favouritesController != null) {
                favouritesController.removeFavourite(item.getId());
            }
        });

        final HoverRow row = new HoverRow(new BorderLayout(Theme.GAP_M, 0), remove);
        row.setBorder(BorderFactory.createEmptyBorder(Theme.GAP_XS + 2, Theme.GAP_XS + 2,
                Theme.GAP_XS + 2, Theme.GAP_XS));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        row.setToolTipText("Open " + item.getName());

        final RoundedPhoto photo = new RoundedPhoto(item.getImageUrl(),
                new Dimension(PHOTO_SIZE, PHOTO_SIZE), Theme.ARC_TILE + 4, false);
        final JPanel photoHolder = new JPanel(new GridBagLayout());
        photoHolder.setOpaque(false);
        photoHolder.add(photo);

        // HTML so long names wrap onto a second line within the sidebar.
        final JLabel name = new JLabel("<html><div style='width:" + NAME_WIDTH + "px'>"
                + escape(item.getName()) + "</div></html>");
        name.setFont(Theme.font(Weight.MEDIUM, Theme.SIZE_BODY));
        name.setForeground(Theme.TEXT);

        row.add(photoHolder, BorderLayout.WEST);
        row.add(name, BorderLayout.CENTER);
        row.add(remove, BorderLayout.EAST);

        final MouseAdapter open = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                if (recipeDetailController != null) {
                    recipeDetailController.open(item.getId());
                }
            }
        };
        row.addMouseListener(open);
        // Clicks and hover on the photo and name count as the row's.
        for (Component child : new Component[] {photo, photoHolder, name}) {
            child.addMouseListener(open);
            for (MouseListener tracker : row.getMouseListeners()) {
                if (tracker != open) {
                    child.addMouseListener(tracker);
                }
            }
        }
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    private static JPanel emptyState() {
        final JLabel heart = new JLabel(new HeartIcon(28, false, Theme.TEXT_MUTED));
        heart.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JLabel title = new JLabel("No favourites yet", SwingConstants.CENTER);
        title.setFont(Theme.font(Weight.SEMIBOLD, Theme.SIZE_BODY));
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JLabel message = new JLabel("<html><div style='text-align:center;width:180px'>"
                + "Tap the heart on a recipe to save it here.</div></html>", SwingConstants.CENTER);
        message.setFont(Theme.font(Weight.REGULAR, Theme.SIZE_CAPTION + 1));
        message.setForeground(Theme.TEXT_MUTED);
        message.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.add(heart);
        column.add(Box.createVerticalStrut(Theme.GAP_S));
        column.add(title);
        column.add(Box.createVerticalStrut(Theme.GAP_XS));
        column.add(message);

        // GridBagLayout with no constraints centres its single child.
        final JPanel centred = new JPanel(new GridBagLayout());
        centred.setOpaque(false);
        centred.add(column);
        return centred;
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
