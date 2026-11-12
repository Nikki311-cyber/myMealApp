package de.nikki.mymealapp

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import de.nikki.mymealapp.data.AppDatabase
import de.nikki.mymealapp.data.MIGRATION_1_2
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {
    // Eigene Test-Datenbank, deine echten Daten bleiben unberührt
    private val testDb = "migration-test"

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java
    )

    // Ein Rezept direkt per SQL anlegen, so wie die Tabelle in Version 1 aussah
    private fun recipeV1(id: Int, name: String, type: String = "MAIN") =
        "INSERT INTO recipes (id, name, type, includesSide, includesSauce, instructions, sourceUrl) " +
                "VALUES ($id, '$name', '$type', 0, 0, '', NULL)"

    @Test
    fun migration1zu2_behaeltRezepteUndSetztKategorie() {
        // Datenbank in Version 1 anlegen und füllen
        helper.createDatabase(testDb, 1).apply {
            execSQL(recipeV1(1, "Schnitzel"))
            execSQL(recipeV1(2, "Pommes", type = "SIDE"))
            close()
        }

        // Migration ausführen. Room prüft dabei automatisch,
        // ob das Ergebnis exakt zur 2.json passt.
        val db = helper.runMigrationsAndValidate(testDb, 2, true, MIGRATION_1_2)

        db.query("SELECT name, category FROM recipes ORDER BY id").use { cursor ->
            assertEquals(2, cursor.count)
            cursor.moveToFirst()
            assertEquals("Schnitzel", cursor.getString(0))
            assertEquals("SONSTIGES", cursor.getString(1))
        }
    }

    @Test
    fun migration1zu2_machtDoppelteNamenEindeutig() {
        // In Version 1 durfte es doppelte Namen noch geben
        helper.createDatabase(testDb, 1).apply {
            execSQL(recipeV1(1, "Schnitzel"))
            execSQL(recipeV1(2, "Schnitzel"))
            close()
        }

        val db = helper.runMigrationsAndValidate(testDb, 2, true, MIGRATION_1_2)

        db.query("SELECT name FROM recipes ORDER BY id").use { cursor ->
            cursor.moveToFirst()
            assertEquals("Schnitzel", cursor.getString(0))      // das Ältere bleibt
            cursor.moveToNext()
            assertEquals("Schnitzel (2)", cursor.getString(0))  // das Neuere wird umbenannt
        }
    }
}