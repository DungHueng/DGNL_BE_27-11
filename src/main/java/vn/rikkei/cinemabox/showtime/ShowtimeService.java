package vn.rikkei.cinemabox.showtime;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class ShowtimeService {

    private final ShowtimeRepository showtimeRepository;

    public ShowtimeService(ShowtimeRepository showtimeRepository) {
        this.showtimeRepository = showtimeRepository;
    }

    // Lấy chi tiết suất chiếu theo ID
    public MovieShowtimeResponse getById(Long id) {

        Showtime showtime = showtimeRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Showtime not found with id: " + id
                        )
                );

        return toResponse(showtime);
    }

    // Lấy danh sách suất chiếu theo ngày
    public List<MovieShowtimeResponse> listByDate(String date) {

        return showtimeRepository.findAll().stream()
                .filter(showtime ->
                        showtime.getStartTime().toLocalDate()
                                .toString().equals(date)
                )
                .map(this::toResponse)
                .toList();
    }

    // Lọc suất chiếu theo ngày và số ghế còn trống
    public List<MovieShowtimeResponse> listByDateAndAvailableSeats(
            String date, int minAvailableSeats) {

        return listByDate(date).stream()
                .filter(showtime ->
                        showtime.availableSeats() >= minAvailableSeats
                )
                .toList();
    }

    // Chuyển Entity thành DTO
    private MovieShowtimeResponse toResponse(Showtime showtime) {

        return new MovieShowtimeResponse(
                showtime.getId(),
                showtime.getMovie().getTitle(),
                showtime.getRoom().getName(),
                showtime.getStartTime(),
                showtime.getPrice(),
                showtime.getAvailableSeats()
        );
    }
}
