public class GGDataCenter {
    
   static GuessHistory guessHistory;

     public static void main(String[] args) {

      guessHistory = new GuessHistory("DCTestUser");

        java.awt.EventQueue.invokeLater(() -> new DCMainGui().setVisible(true));

        poke();//poke yourself!!






        IO.println("GGDataCenter.main() will now terminate. Bye!");
     }

   public static void poke() {
      IO.println("GGDataCenter is alive! GuessHistory for: " + guessHistory.getPlayerName());
   }
}
