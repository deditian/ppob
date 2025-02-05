package com.tian.ppob.utils

import com.tian.ppob.model.Product
import org.apache.poi.hssf.usermodel.HSSFSheet
import org.apache.poi.hssf.usermodel.HSSFWorkbook
import org.apache.poi.ss.usermodel.Row
import java.io.File
import java.io.FileInputStream


class ExcelHelper {

    private var workbook: HSSFWorkbook? = null
    private var sheet: HSSFSheet? = null


    fun getInstance(filePath : String){
        val file = File(filePath)
        val fileIn = FileInputStream(file)
        workbook = HSSFWorkbook(fileIn)
        sheet = workbook!!.createSheet("Products")
    }


    fun getProducts(): List<Product> {
        val products: MutableList<Product> = ArrayList()
        try {
            val rowNum: Int = sheet!!.lastRowNum
            for (i in 1..rowNum) {
                val row: Row = sheet!!.getRow(i)
                if (row != null) {
                    val product = createProductFromRow(row)
                    products.add(product)
                }
            }
        } catch (e: Exception) {
            //   e.printStackTrace();
        }
        return products
    }


    private fun createProductFromRow(row: Row): Product {
        val name: String = row.getCell(0).stringCellValue
        val description: String = row.getCell(1).stringCellValue
        val price: Double = row.getCell(2).numericCellValue
        val qty: Double = row.getCell(3).numericCellValue
        val image: String = row.getCell(4).stringCellValue

        return Product(
            name = name,
            qty = qty,
            price = price,
            image = image,
            description = description
        )
    }
}