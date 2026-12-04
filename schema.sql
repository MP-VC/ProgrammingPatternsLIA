CREATE TABLE IF NOT EXISTS CONFERENCE (
                                          C_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                                          Title TEXT NOT NULL,
                                          Capacity INTEGER NOT NULL,
                                          C_Date TEXT NOT NULL,
                                          Start_Time TEXT NOT NULL,
                                          End_Time TEXT NOT NULL,
                                          Location TEXT
);

CREATE TABLE IF NOT EXISTS USER (
                                    U_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                                    FullName TEXT NOT NULL,
                                    Age INTEGER,
                                    Role TEXT NOT NULL DEFAULT 'USER' CHECK(Role IN ('ADMIN', 'USER'))
);

CREATE TABLE IF NOT EXISTS CREDENTIALS (
                                           Cred_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                                           U_ID INTEGER UNIQUE,
                                           Email TEXT UNIQUE NOT NULL,
                                           Password TEXT NOT NULL,
                                           FOREIGN KEY (U_ID) REFERENCES USER(U_ID) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS REGISTRATION (
                                            R_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                                            C_ID INTEGER,
                                            U_ID INTEGER,
                                            WaitingList INTEGER DEFAULT 0,
                                            Status TEXT CHECK(Status IN ('CONFIRMED', 'WAITLISTED')),
                                            WaitingListPosition INTEGER,
                                            FOREIGN KEY (C_ID) REFERENCES CONFERENCE(C_ID) ON DELETE CASCADE,
                                            FOREIGN KEY (U_ID) REFERENCES USER(U_ID) ON DELETE CASCADE,
                                            UNIQUE(C_ID, U_ID)
);