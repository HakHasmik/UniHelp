package hasmik.hakobyan.unihelp;
public class Message {
    private String text;
    private boolean isUser; // true — если отправил человек, false — если бот

    public Message(String text, boolean isUser) {
        this.text = text;
        this.isUser = isUser;
    }

    public String getText() { return text; }
    public boolean isUser() { return isUser; }
}