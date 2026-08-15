package ch.antonovic.springintegrationmail.mail;

import org.springframework.integration.annotation.MessagingGateway;

@MessagingGateway(defaultRequestChannel = "mailRequestChannel")
public interface MailGateway {

	void send(MailRequest request);

}
