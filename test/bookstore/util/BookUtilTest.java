package bookstore.util;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

public class BookUtilTest {

    @DataProvider
    public Object[][] languages() {
        return new Object[][]{{1, "german"}, {2, "english"}, {0, "unknown"}, {3, "unknown"}, {-1, "unknown"}};
    }

    @Test(dataProvider = "languages")
    public void getLanguage(int language, String expected) {
        assertEquals(BookUtil.getLanguage(language), expected);
    }

    @DataProvider
    public Object[][] types() {
        return new Object[][]{{1, "intimate"}, {2, "great ones"}, {3, "better ones"}, {4, "funny or magic"},
                {0, "unknown"}, {5, "unknown"}, {-1, "unknown"}};
    }

    @Test(dataProvider = "types")
    public void getType(int type, String expected) {
        assertEquals(BookUtil.getType(type), expected);
    }
}
