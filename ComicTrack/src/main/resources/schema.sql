CREATE TABLE IF NOT EXISTS users (
                                     id INTEGER PRIMARY KEY AUTOINCREMENT,
                                     identifiant TEXT NOT NULL UNIQUE,
                                     mot_de_passe TEXT NOT NULL
);
