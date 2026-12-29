# Hotel Reservation System

A Java Swing application to search, book and manage hotel rooms. Built as Task 4 of the CodeAlpha Java Programming Internship.

## Features
- Standard, Deluxe and Suite rooms, with a category filter
- Colour-coded room cards showing what is free today
- Booking with check-in and check-out dates
- 14-day availability calendar for all rooms
- Blocks overlapping (double) bookings
- Payment simulation (UPI, Card or Cash; no real payment)
- View booking details and cancel reservations
- Save a receipt as a text file
- Total bookings and earnings at the top
- Bookings are saved in `bookings.csv`

## Concepts Used
Object-oriented programming (`Room` and `Booking` classes), collections, file I/O, `java.time` dates and Swing.

## How to Run
Needs Java (JDK) 8 or later.

```
javac HotelReservationSystem.java
java HotelReservationSystem
```

## Screenshot
![Application window](screenshot.png)

![14-day availability calendar](calendar.png)

## Author
Rakshitha Reddy
