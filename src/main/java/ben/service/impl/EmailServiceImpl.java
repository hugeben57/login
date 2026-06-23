package ben.service.impl;


import ben.service.IEmailService;
import ben.utils.RandomCodeUtil;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;


@Slf4j
@Service
public class EmailServiceImpl implements IEmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String From;

    @Override
    public boolean sendEmail(String to, String subject, String content) {
        MimeMessage mimeMessage=mailSender.createMimeMessage();
        MimeMessageHelper helper=new MimeMessageHelper(mimeMessage);
        try {
            helper.setFrom(From);
            helper.setSubject(subject);
            helper.setTo(to);
            helper.setText(content);
            mailSender.send(mimeMessage);
            log.info("邮件发送成功");
            return true;
        } catch (MessagingException e) {
            log.error("邮件发送失败");
            return false;
        }

    }

    @Override
    public String sendCode(String email) {
        String code= RandomCodeUtil.getRandomCode();
        String subject="大奔的测试邮件";
        String content="您的验证码为"+code;
        boolean isSuccess=sendEmail(email,subject,content);
        if(isSuccess){
            log.info("验证码发送成功:{}", code);
            return code;
        }else {
            return null;
        }
    }
}
