PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS cities (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    state_uf TEXT NOT NULL,
    region TEXT NOT NULL,
    founded_year INTEGER NOT NULL,
    summary TEXT NOT NULL,
    history_text TEXT NOT NULL,
    curiosities TEXT DEFAULT '',
    landmarks TEXT DEFAULT '',
    contributed_by TEXT NOT NULL DEFAULT 'Equipe Editorial',
    created_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS city_stories (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    city_id INTEGER NOT NULL,
    title TEXT NOT NULL,
    content TEXT NOT NULL,
    author_name TEXT NOT NULL DEFAULT 'Morador / Pesquisador',
    created_at TEXT NOT NULL,
    FOREIGN KEY (city_id) REFERENCES cities(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_cities_region ON cities(region);
CREATE INDEX IF NOT EXISTS idx_cities_uf ON cities(state_uf);
CREATE INDEX IF NOT EXISTS idx_stories_city ON city_stories(city_id);
