package questionbank.model;

public class Topic {
    private final String code;
    private final String title;

    public Topic(String code, String title) {
        this.code = code;
        this.title = title;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public boolean hasCode(String code) {
        return this.code.equals(code);
    }
}
