package qfind.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.*;

public class ExcelUtils {


//必填字段
    private static final Map<Integer, String> REQUIRED_COLUMNS = new LinkedHashMap<>();

    static {
        REQUIRED_COLUMNS.put(0, "投递人");
        REQUIRED_COLUMNS.put(1, "公司名称");
        REQUIRED_COLUMNS.put(2, "职位名称");
        REQUIRED_COLUMNS.put(3, "投递时间");
        REQUIRED_COLUMNS.put(4, "状态");
    }

    /**
     * 单元格转 String
     */
    private static String getCellValueAsString(Cell cell) {
        if (cell == null) return "";

        switch (cell.getCellType()) {

            case STRING:
                return cell.getStringCellValue().trim();

            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                            .format(cell.getDateCellValue());
                } else {
                    double value = cell.getNumericCellValue();
                    if (value == (long) value) {
                        return String.valueOf((long) value);
                    }
                    return String.valueOf(value);
                }

            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());

            case FORMULA:
                return cell.getCellFormula();

            default:
                return "";
        }
    }

    /**
     * 校验必填字段
     */
    private static void validateRequired(List<String> row, int excelRowNum) {
        for (Map.Entry<Integer, String> entry : REQUIRED_COLUMNS.entrySet()) {
            int index = entry.getKey();
            String fieldName = entry.getValue();

            if (index >= row.size() || row.get(index) == null || row.get(index).trim().isEmpty()) {
                throw new RuntimeException(
                        "第 " + excelRowNum + " 行【" + fieldName + "】不能为空"
                );
            }
        }
    }

    /**
     * Excel 导入
     */
    public static List<List<String>> importExcel(MultipartFile file) {
        List<List<String>> result = new ArrayList<>();

        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {

            Sheet sheet = workbook.getSheetAt(0);

            for (int rowIndex = 0; rowIndex <= sheet.getLastRowNum(); rowIndex++) {

                Row row = sheet.getRow(rowIndex);
                if (row == null) continue;

                List<String> rowData = new ArrayList<>();

                for (int col = 0; col < row.getLastCellNum(); col++) {
                    rowData.add(getCellValueAsString(row.getCell(col)));
                }

                // 跳过表头，校验数据行
                if (rowIndex > 0) {
                    validateRequired(rowData, rowIndex + 1);
                }

                result.add(rowData);
            }

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Excel 解析失败：" + e.getMessage());
        }

        return result;
    }

    /**
     * Excel 导出
     */
    public static void export(HttpServletResponse response,
                              String fileName,
                              String sheetName,
                              List<List<Object>> data) {

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet(sheetName);

        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        for (int i = 0; i < data.size(); i++) {
            Row row = sheet.createRow(i);
            List<Object> rowData = data.get(i);

            for (int j = 0; j < rowData.size(); j++) {
                Cell cell = row.createCell(j);
                if (rowData.get(j) != null) {
                    cell.setCellValue(rowData.get(j).toString());
                }
                cell.setCellStyle(style);
            }
        }

        // 自动列宽
        if (!data.isEmpty()) {
            for (int i = 0; i < data.get(0).size(); i++) {
                sheet.autoSizeColumn(i);
            }
        }

        try {
            response.setContentType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");

            String encodedFileName = URLEncoder.encode(fileName, "UTF-8");
            response.setHeader(
                    "Content-Disposition",
                    "attachment;filename=" + encodedFileName + ".xlsx"
            );
            int columnCount = sheet.getRow(0).getPhysicalNumberOfCells();

            for (int i = 0; i < columnCount; i++) {
                sheet.autoSizeColumn(i);
                int width = sheet.getColumnWidth(i);
                sheet.setColumnWidth(i, width * 12 / 10);
            }

            String[] statusList = {
                    "已投递",
                    "面试中",
                    "已拒绝",
                    "已录用"
            };

            DataValidationHelper helper = sheet.getDataValidationHelper();
            DataValidationConstraint constraint = helper.createExplicitListConstraint(statusList);


            CellRangeAddressList addressList =
                    new CellRangeAddressList(1, 1000, 4, 4);

            DataValidation validation =
                    helper.createValidation(constraint, addressList);


            validation.setSuppressDropDownArrow(true);
            validation.setShowErrorBox(true);

            sheet.addValidationData(validation);

            workbook.write(response.getOutputStream());
            workbook.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}