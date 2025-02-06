package gr.unipi.ds.triviaApp;


import gr.unipi.ds.triviaApp.ui.TriviaGameApp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Unit test for simple App.
 */
public class AppTest {

    /**
     * Rigorous Test :-)
     */
    @Test
    public void shouldAnswerWithTrue() {
        assertTrue(true);
    }
    
    @Test
    void testMapCategoryToId() {
        TriviaGameApp app = new TriviaGameApp(); 

        // Kathe kathogria antistoixei se kapoio sugkekrimeno ID, gia na steiloume api request sto open trivia database prepei na antistoixisoume to onoma thw kathgorias twn erwthsewn me to antistoixo ID etsi wste h open trivia sto response na mas steilei tis katallhles erwthseis-apanthseis
        //Edw to test elegxei an h antistoixh kathgoria exei to swsto ID to opoio tha stalei mesw tou API request, o elegxos ginetai sti methodo "mapCategoryToId"
        assertEquals(9, app.mapCategoryToId("General Knowledge"));
        assertEquals(17, app.mapCategoryToId("Science"));
        assertEquals(23, app.mapCategoryToId("History"));
        assertEquals(11, app.mapCategoryToId("Entertainment"));

        assertEquals(9, app.mapCategoryToId("Unknown"));
    }
}
