package vn.rikkei.cinemabox.showtime;

import java.time.LocalDateTime;

public record MovieShowtimeResponse(
        Long id,
        String movieTitle,
        String roomName,
        LocalDateTime startTime,
        Long price,
        Integer availableSeats
) {}
