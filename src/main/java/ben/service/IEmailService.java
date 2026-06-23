package ben.service;

public interface IEmailService {

    boolean sendEmail(String to,String subject,String content);

    String sendCode(String email);

}
