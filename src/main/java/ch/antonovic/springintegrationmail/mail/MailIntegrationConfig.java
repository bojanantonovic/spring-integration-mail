package ch.antonovic.springintegrationmail.mail;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.mail.dsl.Mail;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.messaging.MessageChannel;

@Configuration
public class MailIntegrationConfig {

	@Value("${app.mail.from}")
	private String fromAddress;

	@Bean
	public MessageChannel mailRequestChannel() {
		return new DirectChannel();
	}

	@Bean
	public IntegrationFlow mailOutboundFlow(MessageChannel mailRequestChannel, JavaMailSender mailSender) {
		return IntegrationFlow.from(mailRequestChannel)
				.transform(MailRequest.class, this::toMailMessage)
				.handle(Mail.outboundAdapter(mailSender))
				.get();
	}

	private SimpleMailMessage toMailMessage(MailRequest request) {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(fromAddress);
		message.setTo(request.to());
		message.setSubject(request.subject());
		message.setText(request.body());
		return message;
	}

}
