package com.metrodata.serverapp.service;

import com.metrodata.serverapp.entity.Booking;
import com.metrodata.serverapp.entity.Room;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendBookingReminder(Booking booking) {
        String roomNames = booking.getRooms().stream()
                .map(Room::getName)
                .sorted()
                .collect(Collectors.joining(", "));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(booking.getBooker().getEmail());
        message.setSubject("Reminder: Upcoming Room Booking - " + booking.getTitle());
        message.setText(String.format(
                """
                        Halo %s (%s),
                        
                        Ini adalah pengingat untuk jadwal pemesanan ruangan Anda:
                        - Agenda : %s
                        - Ruangan: %s
                        - Waktu  : %s s/d %s WIB
                        
                        Terima kasih.""",
                booking.getBooker().getName(),
                booking.getBooker().getDepartment(),
                booking.getTitle(),
                roomNames,
                booking.getStartAt().format(formatter),
                booking.getEndAt().format(formatter)
        ));

        mailSender.send(message);
        log.info("Reminder email sent to {} for booking ID {}", booking.getBooker().getEmail(), booking.getId());
    }
}
