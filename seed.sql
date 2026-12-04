/*ADMIN: Email: admin@admin.ca | Password: 4Dm!n */

WITH seed(Title, Capacity, C_Date, Start_Time, End_Time, Location) AS (
    VALUES
        ('Python Conference', 3, '2026-12-19', '11:10', '13:10', 'Vanier College Auditorium'),
        ('Artificial Intelligence Conference', 4, '2026-12-15', '12:00', '14:30', NULL),
        ('Ethical Hacking Conference', 2, '2026-12-19', '10:15', '13:15', 'McGill University Auditorium'),
        ('Networking Conference', 3, '2026-12-19', '12:25', '14:25', NULL),
        ('Game Development Conference', 4, '2027-01-12', '17:20', '18:40', 'Concordia University Auditorium'),
        ('Computer Engineering Conference', 5, '2027-01-23', '10:10', '13:10', NULL)
)
INSERT INTO CONFERENCE (
    Title, Capacity, C_Date, Start_Time, End_Time, Location
)
SELECT s.Title, s.Capacity, s.C_Date, s.Start_Time, s.End_Time, s.Location
FROM seed s
WHERE NOT EXISTS (
    SELECT 1 FROM CONFERENCE c
    WHERE c.Title = s.Title
      AND c.C_Date = s.C_Date
      AND c.Start_Time = s.Start_Time
);

INSERT INTO USER (FullName, Age, Role)
SELECT 'ADMIN', 1, 'ADMIN'
WHERE NOT EXISTS (
    SELECT 1 FROM CREDENTIALS
    WHERE Email = 'admin@admin.ca'
)
  AND NOT EXISTS (
    SELECT 1 FROM USER u
    WHERE u.FullName = 'ADMIN'
      AND u.Role = 'ADMIN'
      AND NOT EXISTS (
        SELECT 1 FROM CREDENTIALS c
        WHERE c.U_ID = u.U_ID
    )
);

INSERT INTO CREDENTIALS (U_ID, Email, Password)
SELECT u.U_ID, 'admin@admin.ca', 'P4244522781000'
FROM USER u
WHERE u.FullName = 'ADMIN'
  AND u.Role = 'ADMIN'
  AND NOT EXISTS (
    SELECT 1 FROM CREDENTIALS
    WHERE Email = 'admin@admin.ca'
)
  AND NOT EXISTS (
    SELECT 1 FROM CREDENTIALS c
    WHERE c.U_ID = u.U_ID
)
ORDER BY u.U_ID
LIMIT 1;

INSERT INTO REGISTRATION (C_ID, U_ID, Status, WaitingList, WaitingListPosition)
SELECT c.C_ID, u.U_ID, 'CONFIRMED', 0, 0
FROM CONFERENCE c, USER u
WHERE c.Title = 'Python Conference'
  AND u.FullName = 'ADMIN'
  AND NOT EXISTS (
    SELECT 1 FROM REGISTRATION r
    WHERE r.C_ID = c.C_ID AND r.U_ID = u.U_ID
);

INSERT INTO REGISTRATION (C_ID, U_ID, Status, WaitingList, WaitingListPosition)
SELECT c.C_ID, u.U_ID, 'WAITLISTED', 1, 1
FROM CONFERENCE c, USER u
WHERE c.Title = 'Artificial Intelligence Conference'
  AND u.FullName = 'ADMIN'
  AND NOT EXISTS (
    SELECT 1 FROM REGISTRATION r
    WHERE r.C_ID = c.C_ID AND r.U_ID = u.U_ID
);

/* USER demo: user@example.test | UserDemo1 */
INSERT INTO USER (FullName, Age, Role)
SELECT 'Demo User', 20, 'USER'
WHERE NOT EXISTS (SELECT 1 FROM CREDENTIALS WHERE Email = 'user@example.test')
  AND NOT EXISTS (
      SELECT 1 FROM USER u WHERE u.FullName = 'Demo User' AND u.Role = 'USER'
      AND NOT EXISTS (SELECT 1 FROM CREDENTIALS c WHERE c.U_ID = u.U_ID)
  );

INSERT INTO CREDENTIALS (U_ID, Email, Password)
SELECT u.U_ID, 'user@example.test', 'P19103361571000'
FROM USER u
WHERE u.FullName = 'Demo User' AND u.Role = 'USER'
  AND NOT EXISTS (SELECT 1 FROM CREDENTIALS c WHERE c.U_ID = u.U_ID)
  AND NOT EXISTS (SELECT 1 FROM CREDENTIALS WHERE Email = 'user@example.test')
ORDER BY u.U_ID LIMIT 1;
