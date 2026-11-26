package com.sabre.travelanywherebe.payloads;

public class BookingRequestPayload {

    private String hotelId;
    private String hotelName;
    private String firstName;
    private String lastName;
    private String birthDate;
    private String email;
    private String startDate;
    private String endDate;
    private int numberOfGuests;

    public BookingRequestPayload() {
    }

    public static BookingRequestPayload defaultValidPayload() {
        BookingRequestPayload payload = new BookingRequestPayload();
        payload.setHotelId("100126882");
        payload.setHotelName("Studio Krakow Lea by Renters");
        payload.setFirstName("Sabre");
        payload.setLastName("Academy");
        payload.setBirthDate("2025-06-10");
        payload.setEmail("academy@sabre.com");
        payload.setStartDate("2029-12-16");
        payload.setEndDate("2029-12-26");
        payload.setNumberOfGuests(2);
        return payload;
    }

    public String getHotelId() {
        return hotelId;
    }

    public BookingRequestPayload setHotelId(String hotelId) {
        this.hotelId = hotelId;
        return this;
    }

    public String getHotelName() {
        return hotelName;
    }

    public BookingRequestPayload setHotelName(String hotelName) {
        this.hotelName = hotelName;
        return this;
    }

    public String getFirstName() {
        return firstName;
    }

    public BookingRequestPayload setFirstName(String firstName) {
        this.firstName = firstName;
        return this;
    }

    public String getLastName() {
        return lastName;
    }

    public BookingRequestPayload setLastName(String lastName) {
        this.lastName = lastName;
        return this;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public BookingRequestPayload setBirthDate(String birthDate) {
        this.birthDate = birthDate;
        return this;
    }

    public String getEmail() {
        return email;
    }

    public BookingRequestPayload setEmail(String email) {
        this.email = email;
        return this;
    }

    public String getStartDate() {
        return startDate;
    }

    public BookingRequestPayload setStartDate(String startDate) {
        this.startDate = startDate;
        return this;
    }

    public String getEndDate() {
        return endDate;
    }

    public BookingRequestPayload setEndDate(String endDate) {
        this.endDate = endDate;
        return this;
    }

    public int getNumberOfGuests() {
        return numberOfGuests;
    }

    public BookingRequestPayload setNumberOfGuests(int numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
        return this;
    }
}
