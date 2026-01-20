package board;

import domain.util.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class PositionTest {
     private Position position;

     @BeforeEach
      public void setUp() {
         position = new Position(5,5);
     }
     @Test
     public void TestMoveUp(){
         Position p = position.move("w");
         assertEquals(new Position(5, 4) , p);
     }

     @Test
     public void TestMoveDown(){
         Position p = position.move("s");
         assertEquals(new Position(5, 6), p);
     }

     @Test
     public void TestMoveLeft(){
         Position p = position.move("a");
         assertEquals(new Position(4, 5), p);
     }

     @Test
     public void TestMoveRight(){
         Position p = position.move("d");
         assertEquals(new Position(6, 5), p);
     }

     @Test
     public void TestMoveStay(){
         Position p = position.move("q");
         assertEquals(position, p);
         p = position.move("e");
         assertEquals(position, p);
     }
}
