# Hotel Reservation System

A Java application to search, book and manage hotel rooms, with a window (Swing) version and a console version. Built as Task 4 of the CodeAlpha Java Programming Internship.

## Features
- Standard, Deluxe and Suite rooms
- Booking with check-in and check-out dates
- Blocks overlapping (double) bookings
- Cancel reservations and view booking details
- Payment simulation (UPI, Card or Cash; no real payment)
- Both versions share the same bookings, saved in `bookings.csv`

Window version only:
- Colour-coded room cards and a category filter
- 14-day availability calendar
- Save a receipt as a text file
- Total bookings and earnings

## Concepts Used
Object-oriented programming, collections, file I/O, `java.time` dates and Swing.

## How to Run
You need Java (JDK) 8 or later. Open a terminal in the project folder and compile:

```
javac HotelReservationSystem.java HotelConsole.java
```

### Window version
```
java HotelReservationSystem
```
Click a room to book it. Use the buttons for the calendar, details, receipt and cancelling.

### Console version
```
java HotelConsole
```
Type the menu number and press Enter. Dates are entered as `YYYY-MM-DD`.

Run one version at a time, so both see the latest bookings.

## Screenshots
<img width="629" height="464" alt="image" src="https://github.com/user-attachments/assets/073d00f8-25fb-4503-b03d-9dfa44780c72" />
<img width="628" height="467" alt="image" src="https://github.com/user-attachments/assets/62286b14-945a-40f3-ac5a-9fcb75027ca7" />
<img width="705" height="331" alt="image" src="https://github.com/user-attachments/assets/3797b85f-afb9-4841-b5e1-a92a03bd07f4" />




## Author
P.Rakshitha Reddy
