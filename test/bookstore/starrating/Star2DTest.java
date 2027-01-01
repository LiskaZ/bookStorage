package bookstore.starrating;

import org.testng.annotations.Test;

import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

import static org.testng.Assert.*;

public class Star2DTest {

    private final Star2D star = new Star2D(50, 60, 10, 20, 5);

    @Test
    public void constructorAssignsEveryValue() {
        assertEquals(star.getX(), 50.0);
        assertEquals(star.getY(), 60.0);
        assertEquals(star.getInnerRadius(), 10.0);
        assertEquals(star.getOuterRadius(), 20.0);
        assertEquals(star.getBranchesCount(), 5);
    }

    @Test
    public void containsItsCenterButNotPointsOutside() {
        assertTrue(star.contains(50, 60));
        assertTrue(star.contains(new Point2D.Double(50, 60)));
        assertFalse(star.contains(50, 81));
        assertFalse(star.contains(0, 0));
    }

    @Test
    public void boundsStayWithinTheOuterRadius() {
        Rectangle2D bounds = star.getBounds2D();

        assertTrue(new Rectangle2D.Double(29.99, 39.99, 40.02, 40.02).contains(bounds), bounds.toString());
        assertTrue(bounds.getWidth() > 20 && bounds.getHeight() > 20, bounds.toString());
    }

    @Test
    public void movingTheStarMovesItsShape() {
        Star2D moved = new Star2D(50, 60, 10, 20, 5);
        moved.setX(200);
        moved.setY(300);

        assertTrue(moved.contains(200, 300));
        assertFalse(moved.contains(50, 60));
    }
}
