package resources;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.util.NumberToTextConverter;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

public class DataDriven {



    // after you grab purchase testcase row = pull all the data of that row and feed into test

    public ArrayList<String> getData(String testCaseName) throws IOException {
        //fileInputStream argument is the path of the excel file
        ArrayList<String> arrayList = new ArrayList<>();

        FileInputStream fis = new FileInputStream("/Users/dede/Documents/upskill-repositories/api/documents/data.xlsx");
        XSSFWorkbook workbook = new XSSFWorkbook(fis);

        int sheets = workbook.getNumberOfSheets();
        for(int i = 0; i < sheets; i++) {
            if(workbook.getSheetName(i).equalsIgnoreCase("testdata")) {
                XSSFSheet sheet = workbook.getSheetAt(i);

                // Identify Testcases column by scanning the entire 1st row
                Iterator<Row> rows = sheet.iterator(); // sheet is collection of rows so we are iterating over rows
                Row firstRow = rows.next();
                Iterator<Cell> cells =  firstRow.cellIterator(); // row is collection of cells so we are iterating over cells

                int k = 0;
                int column = 0;
                while(cells.hasNext()) {
                    Cell value = cells.next();
                    if(value.getStringCellValue().equalsIgnoreCase("Testcases")) {
                        // desired column is identified now scan entire Testcases column to identify purchase testcase row
                        column = k;
                    }
                    k++;
                }
                System.out.println(column);
                // once column is identified then scan entire testcase column to identify purchase testcase row
                while(rows.hasNext()) {
                    Row r = rows.next();
                    if(r.getCell(column).getStringCellValue().equalsIgnoreCase(testCaseName)) {
                        // after you grab purchase testcase row = pull all the data of that row and feed into test
                        Iterator<Cell> cv = r.cellIterator();
                        while(cv.hasNext()) {
                            Cell c = cv.next();
                            if(c.getCellType() == CellType.STRING) {
                                arrayList.add(c.getStringCellValue());
                            } else {

                                arrayList.add(NumberToTextConverter.toText(c.getNumericCellValue()));
                            }
                        }
                    }
                }
            }
        }
        return arrayList;
    }

    public static void main(String[] args) throws IOException {

    }

}
