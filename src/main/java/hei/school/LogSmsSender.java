package hei.school;

import org.springframework.stereotype.Component;

@Component
public class LogSmsSender implements SmsSender {

    @Override
    public void send(String phoneNumber, String message) {
        System.out.println("[SMS] " + phoneNumber + " : " + message);
    }
}
