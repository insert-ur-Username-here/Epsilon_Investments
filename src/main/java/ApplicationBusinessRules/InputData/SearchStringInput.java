package ApplicationBusinessRules.InputData;

public class SearchStringInput {

    private final String input;

    public SearchStringInput(String input) {
        String trimmed = input.trim();
        if (trimmed.matches("\\d+")) { // if the string is just numbers
            this.input = "";
        } else {
            this.input = trimmed;
        }
    }

    public String getInput() {
        return input;
    }
}
