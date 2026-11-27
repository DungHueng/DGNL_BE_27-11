-- I3. Vé đã xác nhận của khách an.nguyen@example.com (xem đề). Viết MỘT câu SELECT bên dưới, kết thúc bằng dấu ;
SELECT b.id AS booking_id,
       s.start_time AS start_time,
       q.quantity AS quantity,
       t.amount AS total_amount
FROM bookings b
JOIN customers c ON b.customer_id = c.id
JOIN showtimes s ON b.showtime_id = s.id
JOIN movies m ON s.movie_id = m.id
JOIN booking_details q ON b.id = q.booking_id
JOIN total_amounts t ON b.id = t.booking_id
WHERE c.email = 'an.nguyen@example.com' AND b.status = 'CONFIRMED';