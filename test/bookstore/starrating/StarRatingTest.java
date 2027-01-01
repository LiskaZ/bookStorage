package bookstore.starrating;

import bookstore.testutil.Ui;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

import static org.testng.Assert.assertEquals;

public class StarRatingTest {

    private StarRating rating;

    @BeforeMethod
    public void createRating() {
        rating = new StarRating();
    }

    @DataProvider
    public Object[][] stars() {
        return new Object[][]{{1}, {2}, {3}, {4}, {5}};
    }

    @Test
    public void startsWithoutStars() {
        assertEquals(rating.getStar(), 0);
        assertEquals(selectedStars(), 0);
    }

    @Test(dataProvider = "stars")
    public void setStarSelectsAllStarsUpToTheRating(int star) {
        rating.setStar(star);

        assertEquals(rating.getStar(), star);
        assertEquals(selectedStars(), star);
    }

    @Test(dataProvider = "stars")
    public void clickingAStarSetsTheRating(int star) {
        Ui.findAll(rating, Star.class).get(star - 1).doClick();

        assertEquals(rating.getStar(), star);
        assertEquals(selectedStars(), star);
    }

    @Test
    public void ratingCanBeLowered() {
        rating.setStar(5);
        rating.setStar(2);

        assertEquals(selectedStars(), 2);
    }

    @Test
    public void resetRemovesAllStars() {
        rating.setStar(4);
        rating.starsReset();

        assertEquals(rating.getStar(), 0);
        assertEquals(selectedStars(), 0);
    }

    @Test
    public void listenersAreInformedAboutChanges() {
        List<Integer> events = new ArrayList<>();
        rating.addEventStarRating(events::add);

        rating.setStar(3);
        rating.starsReset();

        assertEquals(events, List.of(3, 0));
    }

    private long selectedStars() {
        return Ui.findAll(rating, Star.class).stream().filter(Star::isSelected).count();
    }
}
