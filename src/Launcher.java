import engine.GameRunner;
import ui.CLI;

public class Launcher {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("ERROR: this program requires a path to levels directory as an argument");
            System.exit(-1);
        }

        CLI cli = new CLI();
        GameRunner gameRunner = new GameRunner(args, cli.getMessageCallback(), cli.getInputCallback());

        System.out.println("Welcome to our DnD game, good luck and have fun!");
        gameRunner.launch();
    }
}