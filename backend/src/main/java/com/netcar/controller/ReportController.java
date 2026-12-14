package com.netcar.controller;

import com.netcar.common.Roles;
import com.netcar.mapper.DriverMapper;
import com.netcar.mapper.OrderMapper;
import com.netcar.mapper.PassengerMapper;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.util.List;
import java.util.Map;

/**
 * 运营报表导出：基于 Apache POI 生成 Excel（.xlsx）
 *
 * <p>复用数据看板的统计查询，不新增业务 SQL。管理端专用，
 * 由 AdminAuthInterceptor 与 Roles.requireAdmin 双重保护。</p>
 */
@RestController
@RequestMapping("/api/admin/report")
public class ReportController {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private DriverMapper driverMapper;
    @Autowired
    private PassengerMapper passengerMapper;

    @GetMapping("/export")
    public void export(HttpServletResponse response) throws Exception {
        Roles.requireAdmin();

        XSSFWorkbook workbook = new XSSFWorkbook();
        try {
            CellStyle head = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            head.setFont(font);

            // Sheet 1：运营概览
            Sheet overview = workbook.createSheet("运营概览");
            int r = 0;
            setRow(overview, head, r++, "指标", "数值");
            setRow(overview, null, r++, "累计订单", String.valueOf(orderMapper.countTotal()));
            setRow(overview, null, r++, "今日订单", String.valueOf(orderMapper.countToday()));
            setRow(overview, null, r++, "今日成交额", String.valueOf(orderMapper.sumTodayAmount()));
            setRow(overview, null, r++, "本月成交额", String.valueOf(orderMapper.sumMonthAmount()));
            setRow(overview, null, r++, "累计成交额", String.valueOf(orderMapper.sumTotalAmount()));
            setRow(overview, null, r++, "注册乘客", String.valueOf(passengerMapper.countAll()));
            setRow(overview, null, r++, "认证司机", String.valueOf(driverMapper.countApproved()));
            overview.autoSizeColumn(0);
            overview.autoSizeColumn(1);

            // Sheet 2：近 14 日订单与成交趋势
            Sheet trend = workbook.createSheet("近14日趋势");
            setRow(trend, head, 0, "日期", "订单量", "成交额");
            List<Map<String, Object>> trendData = orderMapper.trend(14);
            int i = 1;
            for (Map<String, Object> row : trendData) {
                setRow(trend, null, i++, str(row.get("day")), str(row.get("orders")), str(row.get("amount")));
            }
            for (int c = 0; c < 3; c++) {
                trend.autoSizeColumn(c);
            }

            // Sheet 3：司机服务排行
            Sheet drivers = workbook.createSheet("司机排行");
            setRow(drivers, head, 0, "司机", "订单量", "成交额");
            List<Map<String, Object>> top = orderMapper.topDrivers();
            i = 1;
            for (Map<String, Object> row : top) {
                setRow(drivers, null, i++, str(row.get("name")), str(row.get("orders")), str(row.get("amount")));
            }
            for (int c = 0; c < 3; c++) {
                drivers.autoSizeColumn(c);
            }

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            String fileName = URLEncoder.encode("悠悠网约车运营报表.xlsx", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + fileName);
            workbook.write(response.getOutputStream());
            response.flushBuffer();
        } finally {
            workbook.close();
        }
    }

    private static String str(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private static void setRow(Sheet sheet, CellStyle head, int rowIndex, String... values) {
        Row row = sheet.createRow(rowIndex);
        for (int i = 0; i < values.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(values[i]);
            if (head != null) {
                cell.setCellStyle(head);
            }
        }
    }
}
