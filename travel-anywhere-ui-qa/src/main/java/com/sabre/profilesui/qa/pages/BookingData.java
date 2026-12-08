package com.sabre.profilesui.qa.pages;

import java.time.LocalDate;

public record BookingData(String firstName,
                          String lastName,
                          LocalDate birthDate,
                          String email,
                          LocalDate startDate,
                          LocalDate endDate,
                          int numberOfGuests) {

    public static BookingData valid() {
        LocalDate start = LocalDate.now().plusDays(30);
        return new BookingData("Jan", "Kowalski", LocalDate.of(1990, 5, 15),
                "ui.test." + System.currentTimeMillis() + "@example.com",
                start, start.plusDays(3), 2);
    }

    public BookingData withDates(LocalDate startDate, LocalDate endDate) {
        return new BookingData(firstName, lastName, birthDate, email, startDate, endDate, numberOfGuests);
    }
}
