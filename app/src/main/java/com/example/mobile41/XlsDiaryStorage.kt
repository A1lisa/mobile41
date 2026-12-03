package com.example.mobile41

import android.content.Context
import org.apache.poi.hssf.usermodel.HSSFWorkbook
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

data class DiaryEntry(
    val date: String,
    val dishName: String,
    val grams: Int,
    val caloriesPer100: Int
) {
    val kcal: Int get() = caloriesPer100 * grams / 100
}

class XlsDiaryStorage(context: Context) {

    private val file = File(context.filesDir, "diary.xls")

    fun add(entry: DiaryEntry) {
        val all = readAll().toMutableList()
        all.add(entry)
        writeAll(all)
    }

    fun readAll(): List<DiaryEntry> {
        if (!file.exists()) return emptyList()
        FileInputStream(file).use { input ->
            HSSFWorkbook(input).use { wb ->
                val sheet = wb.getSheetAt(0)
                return (1..sheet.lastRowNum).mapNotNull { r ->
                    val row = sheet.getRow(r) ?: return@mapNotNull null
                    DiaryEntry(
                        date = row.getCell(0)?.stringCellValue.orEmpty(),
                        dishName = row.getCell(1)?.stringCellValue.orEmpty(),
                        grams = row.getCell(2)?.numericCellValue?.toInt() ?: 0,
                        caloriesPer100 = row.getCell(3)?.numericCellValue?.toInt() ?: 0
                    )
                }
            }
        }
    }

    fun updateGrams(index: Int, grams: Int) {
        val all = readAll().toMutableList()
        if (index !in all.indices) return
        all[index] = all[index].copy(grams = grams)
        writeAll(all)
    }

    fun removeAt(index: Int) {
        val all = readAll().toMutableList()
        if (index !in all.indices) return
        all.removeAt(index)
        writeAll(all)
    }

    private fun writeAll(entries: List<DiaryEntry>) {
        HSSFWorkbook().use { wb ->
            val sheet = wb.createSheet("Дневник")
            val header = sheet.createRow(0)
            listOf("Дата", "Блюдо", "Порция (г)", "Ккал/100 г").forEachIndexed { i, title ->
                header.createCell(i).setCellValue(title)
            }
            entries.forEachIndexed { i, e ->
                val row = sheet.createRow(i + 1)
                row.createCell(0).setCellValue(e.date)
                row.createCell(1).setCellValue(e.dishName)
                row.createCell(2).setCellValue(e.grams.toDouble())
                row.createCell(3).setCellValue(e.caloriesPer100.toDouble())
            }
            FileOutputStream(file).use { wb.write(it) }
        }
    }
}
