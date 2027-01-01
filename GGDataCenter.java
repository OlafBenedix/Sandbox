public class GGDataCenter {
    
     public static void main(String[] args) {

        java.awt.EventQueue.invokeLater(() -> new DCMainGui().setVisible(true));

        IO.println("GGDataCenter.main() is still running, we can do more stuff here");






        IO.println("GGDataCenter.main() will now terminate. Bye!");
     }
}
