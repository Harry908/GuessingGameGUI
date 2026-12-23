import java.util.Random;

public class GuessingGame {

    // 7 Instance variables
    private int answer;
    private Random generator;
    private boolean gameOver;
    private int differential;
    private int max;
    private int maxGuessesAllowed;
    private int numGuessesTaken;

    // Default constructor: max is zero, create the random number generator
    public GuessingGame() {
        this.setMax(0);
        this.generator = new Random();
    }

    // Parameterized constructor: max is the largest number to guess
    public GuessingGame(int max) {
        this.setMax(max);
        this.generator = new Random();
    }

    // Start a new game
    public void newGame(int maxGuessesAllowed) {
        this.setMaxGuessesAllowed(maxGuessesAllowed);
        this.setAnswer(this.generator.nextInt(this.getMax() + 1));
        this.setGameOver(false);
        this.setDifferential(this.getMax());
        this.setNumGuessesTaken(0);
    }

    // Check one guess and return the response text
    public String guess(int guess) {
        // Guess out of range
        if (guess < 0 || guess > this.getMax()) {
            return "Guess out of range, The guess must be between 0 and " + this.getMax();
        }

        this.setNumGuessesTaken(this.getNumGuessesTaken() + 1);

        // Correct guess
        if (guess == this.getAnswer()) {
            this.setGameOver(true);
            return "Congratulation";
        }

        // Too high or too low
        String response;
        if (guess > this.getAnswer()) {
            response = "Too High";
        } else {
            response = "Too low";
        }

        // Warmer or colder compared to the previous guess
        int newDifferential = Math.abs(this.getAnswer() - guess);
        if (newDifferential < this.getDifferential()) {
            response = response + "\nGetting Warmer";
        } else if (newDifferential > this.getDifferential()) {
            response = response + "\nGetting Colder";
        }
        this.setDifferential(newDifferential);

        // Used all guesses without finding the answer
        if (this.getNumGuessesTaken() >= this.getMaxGuessesAllowed()) {
            this.setGameOver(true);
            response = response + "\n0 attempt left ! Game Over! \nThe answer was " + this.getAnswer();
        }

        return response;
    }

    public boolean isGameOver() {
        return this.getGameOver();
    }

    // Getters and setters (none for the Random generator)
    public int getAnswer() {
        return answer;
    }

    private void setAnswer(int answer) {
        this.answer = answer;
    }

    public boolean getGameOver() {
        return gameOver;
    }

    private void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }

    public int getDifferential() {
        return differential;
    }

    private void setDifferential(int differential) {
        this.differential = differential;
    }

    public int getMax() {
        return max;
    }

    private void setMax(int max) {
        this.max = max;
    }

    public int getMaxGuessesAllowed() {
        return maxGuessesAllowed;
    }

    private void setMaxGuessesAllowed(int maxGuessesAllowed) {
        this.maxGuessesAllowed = maxGuessesAllowed;
    }

    public int getNumGuessesTaken() {
        return numGuessesTaken;
    }

    private void setNumGuessesTaken(int numGuessesTaken) {
        this.numGuessesTaken = numGuessesTaken;
    }
}
