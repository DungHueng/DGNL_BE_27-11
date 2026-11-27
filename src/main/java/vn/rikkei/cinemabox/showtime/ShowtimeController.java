
package vn.rikkei.cinemabox.showtime;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/showtimes")
public class ShowtimeController {

    private final ShowtimeService showtimeService;

    public ShowtimeController(ShowtimeService showtimeService) {
        this.showtimeService = showtimeService;
    }

    // GET /api/showtimes/1
    @GetMapping("/{id}")
    public MovieShowtimeResponse getById(@PathVariable Long id) {
        return showtimeService.getById(id);
    }

    // GET /api/showtimes?date=2026-12-05
    @GetMapping(params = {"date", "!minAvailableSeats"})
    public List<MovieShowtimeResponse> listByDate(
            @RequestParam String date) {

        return showtimeService.listByDate(date);
    }

    // GET /api/showtimes?date=2026-12-05&minAvailableSeats=10
    @GetMapping(params = {"date", "minAvailableSeats"})
    public List<MovieShowtimeResponse> listByDateAndAvailableSeats(
            @RequestParam String date,
            @RequestParam int minAvailableSeats) {

        return showtimeService.listByDateAndAvailableSeats(
                date, minAvailableSeats);
    }
}
