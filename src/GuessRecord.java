// One row of the guess history
public class GuessRecord {

    private final int guess;
    private final String result;
    private final String change;

    // result: for example "Too High". change: "Warmer", "Colder", or empty.
    public GuessRecord(int guess, String result, String change) {
        this.guess = guess;
        this.result = result;
        this.change = change;
    }

    public int getGuess() {
        return guess;
    }

    public String getResult() {
        return result;
    }

    public String getChange() {
        return change;
    }
}
