CREATE TABLE IF NOT EXISTS users (
 id INTEGER PRIMARY KEY,
 full_name TEXT NOT NULL,
 email TEXT NOT NULL,
 username TEXT NOT NULL UNIQUE,
 password TEXT NOT NULL,
 status TEXT NOT NULL DEFAULT 'user',
 points INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS movies (
 id INTEGER PRIMARY KEY,
 title TEXT NOT NULL,
 genre TEXT NOT NULL,
 duration_min INTEGER NOT NULL,
 age_rating INTEGER NOT NULL DEFAULT 0,
 premiere TEXT NOT NULL,
 description TEXT,
 poster TEXT
);

CREATE TABLE IF NOT EXISTS halls (
 id INTEGER PRIMARY KEY,
 name TEXT NOT NULL,
 type TEXT NOT NULL,
 rows_count INTEGER NOT NULL,
 seats_per_row INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS screenings (
 id INTEGER PRIMARY KEY,
 movie_id INTEGER NOT NULL REFERENCES movies(id),
 hall_id INTEGER NOT NULL REFERENCES halls(id),
 date TEXT NOT NULL,
 time TEXT NOT NULL,
 price REAL NOT NULL
);

CREATE TABLE IF NOT EXISTS tickets (
 id INTEGER PRIMARY KEY,
 user_id INTEGER NOT NULL REFERENCES users(id),
 screening_id INTEGER NOT NULL REFERENCES screenings(id),
 seat_row TEXT NOT NULL,
 seat_no INTEGER NOT NULL,
 price REAL NOT NULL,
 bought_at TEXT NOT NULL,
 UNIQUE (screening_id, seat_row, seat_no)
);

INSERT INTO users (full_name, email, username, password, status, points) VALUES
 ('Администратор', 'admin@cinemahub.bg', 'admin', 'admin123', 'admin', 0),
 ('Иван Петров', 'ivan.petrov@abv.bg', 'ivan', '1234', 'user', 60),
 ('Мария Георгиева', 'maria_g@gmail.com', 'maria', 'maria!23', 'user', 90),
 ('Петя Стоянова', 'petya2004@abv.bg', 'petya', 'petya2004', 'user', 70),
 ('Георги Иванов', 'georgi.ivanov92@abv.bg', 'georgi_92', 'gosho92', 'user', 70),
 ('Кристина Колева', 'kris.koleva@mail.bg', 'kristina.k', 'kris123', 'user', 60);

INSERT INTO movies (title, genre, duration_min, age_rating, premiere, description, poster) VALUES
 ('Нощен влак', 'Трилър', 112, 14, '2026-11-27', 'Последният нощен влак за Варна спира насред полето, а един от пътниците изчезва.', 'nosht_vlak.png'),
 ('Последният фар', 'Драма', 124, 12, '2026-11-20', 'Пазачът на стар фар получава писмо, което го връща 20 години назад.', 'far.png'),
 ('Код: Орион', 'Фантастика', 138, 12, '2026-11-26', 'Екипаж на изследователски кораб улавя сигнал от звезда, която вече не съществува.', 'orion.png'),
 ('Червеният балон', 'Анимация', 94, 0, '2026-11-13', 'Едно момиче и един балон тръгват на пътешествие из покривите на града.', 'balon.png'),
 ('Тиха река', 'Драма', 107, 16, '2026-11-06', 'Две сестри се връщат в родното село, за да продадат къщата на баща си.', 'reka.png'),
 ('Смях до зори', 'Комедия', 99, 12, '2026-10-30', 'Трима приятели, една сватба и една много дълга нощ.', 'smyah.png'),
 ('Сребърна планина', 'Приключения', 116, 0, '2026-12-19', 'Дядо и внук тръгват към върха, който никой в селото не е изкачвал.', 'planina.png'),
 ('Зимна приказка', 'Анимация', 88, 0, '2026-12-23', 'Малко снежно човече търси къде да прекара Коледа, преди да се стопи.', 'zima.png'),
 ('Сянката на Странджа', 'Трилър', 101, 16, '2026-11-29', NULL, NULL);

INSERT INTO halls (name, type, rows_count, seats_per_row) VALUES
 ('Зала 1', 'IMAX', 8, 10),
 ('Зала 2', '3D', 6, 10),
 ('Зала 3', '2D', 5, 8),
 ('Зала 4 (VIP)', '2D', 3, 8);

INSERT INTO screenings (movie_id, hall_id, date, time, price) VALUES
 (3, 1, '2026-12-02', '19:10', 14.50),
 (1, 2, '2026-12-02', '20:40', 9.90),
 (4, 3, '2026-12-03', '15:20', 7.50),
 (2, 1, '2026-12-03', '20:00', 14.50),
 (6, 4, '2026-12-04', '21:15', 12.00),
 (9, 2, '2026-12-04', '18:45', 9.90),
 (3, 1, '2026-12-14', '14:40', 14.50),
 (4, 3, '2026-12-14', '11:30', 7.50),
 (1, 2, '2026-12-14', '18:20', 9.90),
 (2, 1, '2026-12-14', '19:30', 14.50),
 (5, 3, '2026-12-14', '20:10', 9.90),
 (6, 2, '2026-12-14', '21:05', 9.90),
 (9, 4, '2026-12-15', '20:30', 12.00),
 (3, 1, '2026-12-15', '20:15', 14.50),
 (1, 2, '2026-12-15', '21:50', 9.90),
 (4, 3, '2026-12-15', '16:10', 7.50),
 (3, 1, '2026-12-16', '17:45', 14.50),
 (6, 2, '2026-12-16', '19:40', 9.90),
 (5, 3, '2026-12-16', '17:20', 9.90),
 (2, 4, '2026-12-16', '20:00', 12.00),
 (1, 1, '2026-12-17', '21:10', 14.50),
 (4, 3, '2026-12-17', '10:50', 7.50),
 (9, 2, '2026-12-18', '22:00', 9.90),
 (2, 2, '2026-12-18', '19:15', 9.90);

INSERT INTO tickets (user_id, screening_id, seat_row, seat_no, price, bought_at) VALUES
 (2, 1, 'D', 5, 14.50, '2026-11-30 22:41'),
 (3, 1, 'G', 2, 14.50, '2026-12-01 09:03'),
 (5, 1, 'E', 7, 14.50, '2026-12-02 17:55'),
 (6, 1, 'E', 8, 14.50, '2026-12-02 17:56'),
 (4, 2, 'C', 4, 9.90, '2026-12-01 13:12'),
 (5, 2, 'F', 10, 9.90, '2026-12-02 19:30'),
 (2, 3, 'B', 2, 7.50, '2026-12-03 08:47'),
 (6, 3, 'A', 7, 7.50, '2026-12-03 14:59'),
 (3, 4, 'F', 8, 14.50, '2026-12-03 11:20'),
 (4, 4, 'F', 9, 14.50, '2026-12-03 11:24'),
 (5, 4, 'A', 1, 14.50, '2026-12-03 19:41'),
 (3, 5, 'A', 4, 12.00, '2026-12-04 10:05'),
 (6, 6, 'B', 3, 9.90, '2026-12-04 17:02'),
 (2, 6, 'E', 6, 9.90, '2026-12-04 18:30'),
 (4, 7, 'F', 8, 14.50, '2026-12-05 09:40'),
 (3, 7, 'F', 7, 14.50, '2026-12-05 09:41'),
 (6, 8, 'C', 3, 7.50, '2026-12-04 21:18'),
 (2, 9, 'D', 1, 9.90, '2026-12-05 16:02'),
 (3, 9, 'A', 3, 9.90, '2026-12-05 12:10'),
 (3, 9, 'A', 4, 9.90, '2026-12-05 12:10'),
 (5, 9, 'A', 5, 9.90, '2026-12-05 13:37'),
 (2, 10, 'C', 4, 14.50, '2026-12-05 16:05'),
 (4, 11, 'B', 6, 9.90, '2026-12-04 23:12'),
 (3, 12, 'B', 9, 9.90, '2026-12-05 08:15'),
 (5, 13, 'C', 8, 12.00, '2026-12-05 11:11'),
 (2, 14, 'E', 5, 14.50, '2026-12-05 16:09'),
 (4, 15, 'C', 2, 9.90, '2026-12-05 14:44'),
 (3, 16, 'A', 1, 7.50, '2026-12-05 10:30'),
 (6, 17, 'H', 10, 14.50, '2026-12-05 15:51'),
 (4, 18, 'E', 4, 9.90, '2026-12-05 12:00'),
 (4, 18, 'E', 5, 9.90, '2026-12-05 12:00'),
 (5, 20, 'B', 6, 12.00, '2026-12-05 09:58'),
 (3, 21, 'A', 1, 14.50, '2026-12-05 15:20'),
 (6, 22, 'C', 8, 7.50, '2026-12-05 13:03'),
 (5, 24, 'F', 10, 9.90, '2026-12-05 16:40');