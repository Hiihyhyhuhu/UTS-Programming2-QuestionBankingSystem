package questionbank.model;

public class Clo {
    private final String code;
    private final String text;

    public Clo(String code, String text) {
        this.code = code;
        this.text = text;
    }

    public String getCode() {
        return code;
    }

    public String getText() {
        return text;
    }

    public boolean hasCode(String code) {
        return this.code.equals(code);
    }
}
