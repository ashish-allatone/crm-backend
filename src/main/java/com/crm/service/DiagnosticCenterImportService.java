package com.crm.service;

import com.crm.entity.DiagnosticCenter;
import com.crm.repository.DiagnosticCenterRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.InputStream;

@Service
@RequiredArgsConstructor
public class DiagnosticCenterImportService {

    private final DiagnosticCenterRepository repo;

    public void importExcel(MultipartFile file) {

        try {

            InputStream is = file.getInputStream();

            Workbook workbook = WorkbookFactory.create(is);

            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {

                Row row = sheet.getRow(i);

                if (row == null) continue;

                DiagnosticCenter dc = new DiagnosticCenter();

                // 🔥 MAP EXCEL COLUMNS

//                dc.setDcCode(getCell(row.getCell(0)));
//
//                dc.setName(getCell(row.getCell(1)));
//
//                dc.setCountryCode(getCell(row.getCell(2)));
//
//                dc.setStateName(getCell(row.getCell(3)));
//
//                dc.setDistrictName(getCell(row.getCell(4)));
//
//                dc.setCityName(getCell(row.getCell(5)));
//
//                dc.setLocationName(getCell(row.getCell(6)));
//
//                // ✅ NEW PINCODE COLUMN
//                dc.setPincode(getCell(row.getCell(7)));
//
//                dc.setPrimaryAddress(getCell(row.getCell(8)));
//
//                dc.setLatitude(getCell(row.getCell(9)));
//
//                dc.setLongitude(getCell(row.getCell(10)));
//
//                dc.setIsHomeVisitAvailable(
//                        "true".equalsIgnoreCase(getCell(row.getCell(11)))
//                );
//
//                dc.setIsPaidHomeVisit(
//                        "true".equalsIgnoreCase(getCell(row.getCell(12)))
//                );
//
//                dc.setDcNameWithLocation(
//                        getCell(row.getCell(13))
//                );
                
             // 🔥 MAP EXCEL COLUMNS

                dc.setDcCode(getCell(row.getCell(0)));

                dc.setCountryCode(getCell(row.getCell(1)));

                dc.setLocationName(getCell(row.getCell(2)));

                dc.setName(getCell(row.getCell(3)));

                dc.setPincode(getCell(row.getCell(4)));

                // ✅ HOME VISIT
                dc.setIsHomeVisitAvailable(
                        "true".equalsIgnoreCase(
                                getCell(row.getCell(5))
                        )
                );

                // ✅ AUTO GENERATE
                dc.setDcNameWithLocation(
                        dc.getName()
                        + " - "
                        + dc.getLocationName()
                );

                dc.setStateName(getCell(row.getCell(6)));

                dc.setDistrictName(getCell(row.getCell(7)));

                dc.setCityName(getCell(row.getCell(8)));

                dc.setPrimaryAddress(getCell(row.getCell(9)));

                dc.setLatitude(getCell(row.getCell(10)));

                dc.setLongitude(getCell(row.getCell(11)));

                dc.setIsPaidHomeVisit(
                        "true".equalsIgnoreCase(
                                getCell(row.getCell(12))
                        )
                );

                dc.setActive(true);

                repo.save(dc);
            }

        } catch (Exception e) {
            throw new RuntimeException("Excel import failed");
        }
    }

    private String getCell(Cell cell) {

        if (cell == null) {
            return null;
        }

        DataFormatter formatter = new DataFormatter();

        return formatter.formatCellValue(cell).trim();
    }
}
