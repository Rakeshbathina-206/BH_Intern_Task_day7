package BH_Intern_Task5;
public class InvalidProductDataException extends Exception {
    private final String line;
    public InvalidProductDataException(String message, String line) {
        super(message);
        this.line = line;
    }
    public String getLine() {
        return line;
    }
}
