public class SmsSender  extends BaseMessageSender{
    public SmsSender(String senderName) {
        super(senderName);
    }
    @Override
    public String send(String message) {
        return getSenderName() + " gửi SMS: " + message;
    }


}
