package de.nikki.mymealapp.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Version 1 -> 2: Rezept-Kategorie + eindeutige Rezeptnamen
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // 1. Neue Spalte; alle bestehenden Rezepte landen in "Sonstiges"
        db.execSQL("ALTER TABLE recipes ADD COLUMN category TEXT NOT NULL DEFAULT 'SONSTIGES'")

        // 2. Falls es doch doppelte Namen gibt: alle außer dem ältesten umbenennen,
        //      z.B. "Schnitzel (7)". Sonst würde Schritt 3 scheitern
        db.execSQL(
            """
               UPDATE recipes SET name = name || ' (' || id || ')' 
               WHERE id NOT IN (SELECT MIN(id) FROM recipes GROUP BY name)
            """
        )

        // 3. Der eindeutige Index auf den Namen
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS 'index_recipes_name' ON 'recipes' ('name')")
    }
}