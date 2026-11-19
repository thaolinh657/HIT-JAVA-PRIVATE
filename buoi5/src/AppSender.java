public class AppSender extends BaseMessageSender{

    public AppSender(String senderName) {
        super(senderName);
    }

    @Override
    public String send(String message) {
        return getSenderName() + " gửi thông báo ứng dụng: " + message;
    }
}
