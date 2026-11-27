-- F2. Doanh thu theo phim (xem đề). Viết MỘT câu SELECT bên dưới, kết thúc bằng dấu ;
SELECT t.title AS movie_title,
       q.quantity AS so_ve,
       t.amount AS doanh_thu
FROM (
    SELECT s.movie_id,
           SUM(b.quantity) AS quantity,
           SUM(b.total_amount) AS amount
    FROM bookings b
    JOIN showtimes s ON b.showtime_id = s.id
    WHERE b.status = 'CONFIRMED'
    GROUP BY s.movie_id
) AS t
JOIN movies m ON t.movie_id = m.id
ORDER BY t.amount DESC, m.title ASC;
