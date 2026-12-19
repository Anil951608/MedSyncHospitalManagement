package com.hospital.notification;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class EmailService {

	private final JavaMailSender javaMailSender;
	
	@Value("${spring.mail.username}")
	private String senderEmail;
	
	public EmailService(JavaMailSender javaMailSender) {
		this.javaMailSender = javaMailSender;
	}

	public void sendAppointmentConfirmation(String toEmail,String patientName,String doctorName,LocalDate date,LocalTime startTime,LocalTime endTime) {
		try {
			MimeMessage message = javaMailSender.createMimeMessage();
			MimeMessageHelper messageHelper = new MimeMessageHelper(message);
			
			messageHelper.setFrom(senderEmail);
			messageHelper.setTo(toEmail);
			messageHelper.setSubject("Appointment Confirmation");
			messageHelper.setText(buildEmailContent(patientName, doctorName, date, startTime, endTime), true);
			
			javaMailSender.send(message);
			log.info("Appointment confirmation email sent successfully to {}",toEmail);
		} catch (MessagingException e) {
			e.printStackTrace();
		}
	}
	
	private String buildEmailContent(String patientName, String doctorName, LocalDate date, LocalTime startTime,
			LocalTime endTime) {
		return "<h2>Appointment Confirmation</h2>" +
	               "<p>Dear " + patientName + ",</p>" +
	               "<p>Your appointment has been successfully booked with <b>Dr. " + doctorName + "</b>.</p>" +
	               "<p><b>Date:</b> " + date + "<br>" +
	               "<b>Time:</b> " + startTime + " - " + endTime + "</p>" +
	               "<p>Thank you for choosing our hospital.</p>";
	}
	
}
