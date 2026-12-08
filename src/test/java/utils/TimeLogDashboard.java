package utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * TimeLogDashboard – converts a Redmine timelog CSV to a rich Excel dashboard.
 *
 * Sheets:
 *  1. Dashboard       – KPI cards, project & activity summary
 *  2. Monthly Summary – pivot: months × projects
 *  3. Daily Log       – full raw data with auto-filter
 *  4. By Project      – project drill-down by month
 *  5. By Activity     – activity breakdown
 *  6. By Date         – day-level totals (filter by month / year)
 *  7. Issues Log      – all tickets with total hours
 *
 * Run: right-click → Run 'main()'  (no Appium / device needed)
 */
public class TimeLogDashboard {

    private static final String DEFAULT_CSV =
        "d:\\Heli_data_10022026\\Downloads\\timelog (1).csv";
    private static final String OUTPUT_DIR  = "test-output";

    // ── Data record (named LogEntry to avoid clash with POI's Row) ──────────
    static class LogEntry {
        String project = "", dateStr = "", user = "",
               activity = "", issue = "", comment = "";
        double hours = 0;
        int day = 0, month = 0, year = 0;
        String monthLabel = "Unknown";
    }

    // ════════════════════════════════════════════════════════════════════════
    //  MAIN
    // ════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) throws Exception {
        String csv = args.length > 0 ? args[0] : DEFAULT_CSV;
        System.out.println("Input : " + csv);

        List<LogEntry> data = loadCsv(csv);
        System.out.println("Rows  : " + data.size());

        new File(OUTPUT_DIR).mkdirs();
        String out = OUTPUT_DIR + "/TimeLog_Dashboard.xlsx";

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Styles st = new Styles(wb);
            buildDashboard     (wb, st, data);
            buildMonthly       (wb, st, data);
            buildDailyLog      (wb, st, data);
            buildByProject     (wb, st, data);
            buildByActivity    (wb, st, data);
            buildByDate        (wb, st, data);
            buildIssues        (wb, st, data);
            try (FileOutputStream fos = new FileOutputStream(out)) { wb.write(fos); }
        }
        System.out.println("✅ Saved → " + out);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  CSV LOADER
    // ════════════════════════════════════════════════════════════════════════
    private static List<LogEntry> loadCsv(String path) throws Exception {
        List<LogEntry> rows = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8))) {
            br.readLine(); // header
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] c = parseCsv(line);
                if (c.length < 7) continue;
                LogEntry e = new LogEntry();
                e.project  = c[0].trim();
                e.dateStr  = c[1].trim();
                e.user     = c[2].trim();
                e.activity = c[3].trim();
                e.issue    = c[4].trim();
                e.comment  = c[5].trim();
                try { e.hours = Double.parseDouble(c[6].trim()); } catch (NumberFormatException ex) { e.hours = 0; }
                try {
                    LocalDate d = LocalDate.parse(e.dateStr, fmt);
                    e.day = d.getDayOfMonth(); e.month = d.getMonthValue(); e.year = d.getYear();
                    e.monthLabel = d.format(DateTimeFormatter.ofPattern("MMM yyyy"));
                } catch (Exception ex) { /* leave defaults */ }
                rows.add(e);
            }
        }
        return rows;
    }

    private static String[] parseCsv(String line) {
        List<String> r = new ArrayList<>();
        boolean inQ = false;
        StringBuilder cur = new StringBuilder();
        for (char c : line.toCharArray()) {
            if (c == '"') { inQ = !inQ; }
            else if (c == ',' && !inQ) { r.add(cur.toString()); cur.setLength(0); }
            else cur.append(c);
        }
        r.add(cur.toString());
        return r.toArray(new String[0]);
    }


    // ════════════════════════════════════════════════════════════════════════
    //  SHEET 1 – DASHBOARD
    // ════════════════════════════════════════════════════════════════════════
    private static void buildDashboard(XSSFWorkbook wb, Styles s, List<LogEntry> data) {
        Sheet sh = wb.createSheet("Dashboard");
        sh.setColumnWidth(0, 600); sh.setColumnWidth(1, 8000); sh.setColumnWidth(2, 5000);
        sh.setColumnWidth(3, 4000); sh.setColumnWidth(4, 4000); sh.setColumnWidth(5, 4000);

        int ri = 0;
        // Title
        Row tRow = sh.createRow(ri++);
        wc(tRow, 1, "TIME LOG DASHBOARD  –  Suraj Ghevare", s.title);
        sh.addMergedRegion(new CellRangeAddress(ri-1, ri-1, 1, 5)); ri++;

        // KPIs
        double total  = sum(data); long days = data.stream().map(x->x.dateStr).distinct().count();
        double avgDay = days > 0 ? r2(total/days) : 0;

        Row kl = sh.createRow(ri++);
        wc(kl,1,"Total Hours",s.kpiLbl); wc(kl,2,"Working Days",s.kpiLbl);
        wc(kl,3,"Avg Hrs/Day",s.kpiLbl); wc(kl,4,"Entries",s.kpiLbl); wc(kl,5,"Unique Tickets",s.kpiLbl);
        Row kv = sh.createRow(ri++);
        wn(kv,1,r2(total),s.kpiVal); wn(kv,2,days,s.kpiVal); wn(kv,3,avgDay,s.kpiVal);
        wn(kv,4,data.size(),s.kpiVal);
        wn(kv,5,data.stream().map(x->x.issue).filter(i->!i.isEmpty()).distinct().count(),s.kpiVal);
        ri += 2;

        // By Project header
        Row ph = sh.createRow(ri++);
        wc(ph,1,"PROJECT",s.secHdr); wc(ph,2,"HOURS",s.secHdr); wc(ph,3,"ENTRIES",s.secHdr);
        wc(ph,4,"AVG/ENTRY",s.secHdr); wc(ph,5,"% SHARE",s.secHdr);
        grp(data, x->x.project).entrySet().stream()
            .sorted((a,b)->Double.compare(sum(b.getValue()),sum(a.getValue())))
            .forEach(e -> {
                double h = sum(e.getValue());
                Row row = sh.createRow(sh.getLastRowNum()+1);
                wc(row,1,e.getKey(),s.bLeft); wn(row,2,r2(h),s.bNum);
                wn(row,3,e.getValue().size(),s.bNum);
                wn(row,4,r2(h/e.getValue().size()),s.bNum);
                wc(row,5,String.format("%.1f%%", total>0 ? h/total*100 : 0),s.bCtr);
            });

        sh.createRow(sh.getLastRowNum()+2); // spacer

        // By Activity header
        Row ah = sh.createRow(sh.getLastRowNum()+1);
        wc(ah,1,"ACTIVITY",s.secHdr); wc(ah,2,"HOURS",s.secHdr);
        wc(ah,3,"ENTRIES",s.secHdr); wc(ah,4,"% SHARE",s.secHdr);
        grp(data, x->x.activity).entrySet().stream()
            .sorted((a,b)->Double.compare(sum(b.getValue()),sum(a.getValue())))
            .forEach(e -> {
                double h = sum(e.getValue());
                Row row = sh.createRow(sh.getLastRowNum()+1);
                wc(row,1,e.getKey(),s.bLeft); wn(row,2,r2(h),s.bNum);
                wn(row,3,e.getValue().size(),s.bNum);
                wc(row,4,String.format("%.1f%%", total>0 ? h/total*100 : 0),s.bCtr);
            });
    }

    // ════════════════════════════════════════════════════════════════════════
    //  SHEET 2 – MONTHLY SUMMARY
    // ════════════════════════════════════════════════════════════════════════
    private static void buildMonthly(XSSFWorkbook wb, Styles s, List<LogEntry> data) {
        Sheet sh = wb.createSheet("Monthly Summary");
        sh.setColumnWidth(0,600); sh.setColumnWidth(1,4500);

        List<String> months = sortedMonths(data);
        List<String> projects = data.stream().map(x->x.project).distinct().sorted().collect(Collectors.toList());
        for (int i=0; i<projects.size(); i++) sh.setColumnWidth(i+2, 4500);
        sh.setColumnWidth(projects.size()+2, 4500);

        int ri = 0;
        Row tRow = sh.createRow(ri++);
        wc(tRow,1,"MONTHLY HOURS BY PROJECT",s.title);
        sh.addMergedRegion(new CellRangeAddress(ri-1,ri-1,1,projects.size()+2)); ri++;

        Row hdr = sh.createRow(ri++);
        wc(hdr,1,"Month / Year",s.secHdr);
        for (int i=0;i<projects.size();i++) wc(hdr,i+2,projects.get(i),s.secHdr);
        wc(hdr,projects.size()+2,"TOTAL",s.kpiLbl);

        double[] pTot = new double[projects.size()]; double grand = 0;
        for (String mo : months) {
            Row row = sh.createRow(ri++);
            wc(row,1,mo,s.bLeft);
            List<LogEntry> md = data.stream().filter(d->mo.equals(d.monthLabel)).collect(Collectors.toList());
            double rt = 0;
            for (int i=0;i<projects.size();i++) {
                final int fi = i;
                double h = r2(md.stream().filter(d->projects.get(fi).equals(d.project)).mapToDouble(d->d.hours).sum());
                if (h>0) wn(row,i+2,h,s.bNum); else wc(row,i+2,"-",s.bCtr);
                pTot[i]+=h; rt+=h;
            }
            grand+=rt; wn(row,projects.size()+2,r2(rt),s.kpiVal);
        }
        ri++;
        Row tot = sh.createRow(ri);
        wc(tot,1,"TOTAL",s.kpiLbl);
        for (int i=0;i<projects.size();i++) wn(tot,i+2,r2(pTot[i]),s.kpiVal);
        wn(tot,projects.size()+2,r2(grand),s.kpiVal);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  SHEET 3 – DAILY LOG
    // ════════════════════════════════════════════════════════════════════════
    private static void buildDailyLog(XSSFWorkbook wb, Styles s, List<LogEntry> data) {
        Sheet sh = wb.createSheet("Daily Log");
        sh.setColumnWidth(0,600); sh.setColumnWidth(1,3500); sh.setColumnWidth(2,5500);
        sh.setColumnWidth(3,4000); sh.setColumnWidth(4,2500);
        sh.setColumnWidth(5,11000); sh.setColumnWidth(6,18000);

        Row hdr = sh.createRow(0);
        wc(hdr,1,"Date",s.secHdr); wc(hdr,2,"Project",s.secHdr); wc(hdr,3,"Activity",s.secHdr);
        wc(hdr,4,"Hours",s.secHdr); wc(hdr,5,"Issue",s.secHdr); wc(hdr,6,"Comment",s.secHdr);

        data.stream().sorted((a,b)-> {
            int y=Integer.compare(b.year,a.year); if(y!=0) return y;
            int m=Integer.compare(b.month,a.month); return m!=0?m:Integer.compare(b.day,a.day);
        }).forEach(d -> {
            Row row = sh.createRow(sh.getLastRowNum()+1);
            wc(row,1,d.dateStr,s.bLeft); wc(row,2,d.project,s.bLeft);
            wc(row,3,d.activity,s.bCtr); wn(row,4,d.hours,s.bNum);
            wc(row,5,d.issue,s.bLeft); wc(row,6,d.comment,s.bWrap);
        });
        sh.setAutoFilter(new CellRangeAddress(0,0,1,6));
        sh.createFreezePane(0,1);
    }


    // ════════════════════════════════════════════════════════════════════════
    //  SHEET 4 – BY PROJECT
    // ════════════════════════════════════════════════════════════════════════
    private static void buildByProject(XSSFWorkbook wb, Styles s, List<LogEntry> data) {
        Sheet sh = wb.createSheet("By Project");
        sh.setColumnWidth(0,600); sh.setColumnWidth(1,7000); sh.setColumnWidth(2,4000);
        sh.setColumnWidth(3,4000); sh.setColumnWidth(4,10000); sh.setColumnWidth(5,4000);
        int ri = 0;
        for (Map.Entry<String,List<LogEntry>> pe :
                grp(data,x->x.project).entrySet().stream()
                    .sorted((a,b)->Double.compare(sum(b.getValue()),sum(a.getValue())))
                    .collect(Collectors.toList())) {

            Row pr = sh.createRow(ri++);
            wc(pr,1,"▶ "+pe.getKey()+"   ["+r2(sum(pe.getValue()))+" hrs | "+pe.getValue().size()+" entries]",s.projHdr);
            sh.addMergedRegion(new CellRangeAddress(ri-1,ri-1,1,5));

            Row hdr = sh.createRow(ri++);
            wc(hdr,1,"Month",s.secHdr); wc(hdr,2,"Hours",s.secHdr); wc(hdr,3,"Entries",s.secHdr);
            wc(hdr,4,"Activity Breakdown",s.secHdr); wc(hdr,5,"Avg Hrs",s.secHdr);

            for (Map.Entry<String,List<LogEntry>> me :
                    grp(pe.getValue(),x->x.monthLabel).entrySet().stream()
                        .sorted(Comparator.comparingInt(e->monthIndex(e.getKey())))
                        .collect(Collectors.toList())) {
                double h = sum(me.getValue());
                String acts = grp(me.getValue(),x->x.activity).entrySet().stream()
                    .map(ae->ae.getKey()+":"+r2(sum(ae.getValue())))
                    .collect(Collectors.joining("  |  "));
                Row row = sh.createRow(ri++);
                wc(row,1,me.getKey(),s.bLeft); wn(row,2,r2(h),s.bNum);
                wn(row,3,me.getValue().size(),s.bNum); wc(row,4,acts,s.bLeft);
                wn(row,5,r2(h/me.getValue().size()),s.bNum);
            }
            ri++;
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  SHEET 5 – BY ACTIVITY
    // ════════════════════════════════════════════════════════════════════════
    private static void buildByActivity(XSSFWorkbook wb, Styles s, List<LogEntry> data) {
        Sheet sh = wb.createSheet("By Activity");
        sh.setColumnWidth(0,600); sh.setColumnWidth(1,6000); sh.setColumnWidth(2,4000);
        sh.setColumnWidth(3,4000); sh.setColumnWidth(4,8000);
        int ri = 0;
        Row tRow = sh.createRow(ri++);
        wc(tRow,1,"HOURS BY ACTIVITY TYPE",s.title);
        sh.addMergedRegion(new CellRangeAddress(0,0,1,4)); ri++;

        Row hdr = sh.createRow(ri++);
        wc(hdr,1,"Activity",s.secHdr); wc(hdr,2,"Total Hours",s.secHdr);
        wc(hdr,3,"Entries",s.secHdr); wc(hdr,4,"Top Project",s.secHdr);

        grp(data,x->x.activity).entrySet().stream()
            .sorted((a,b)->Double.compare(sum(b.getValue()),sum(a.getValue())))
            .forEach(e -> {
                String top = grp(e.getValue(),x->x.project).entrySet().stream()
                    .max(Comparator.comparingDouble(p->sum(p.getValue())))
                    .map(p->p.getKey()+" ("+r2(sum(p.getValue()))+" hrs)").orElse("-");
                Row row = sh.createRow(sh.getLastRowNum()+1);
                wc(row,1,e.getKey(),s.bLeft); wn(row,2,r2(sum(e.getValue())),s.bNum);
                wn(row,3,e.getValue().size(),s.bNum); wc(row,4,top,s.bLeft);
            });
    }

    // ════════════════════════════════════════════════════════════════════════
    //  SHEET 6 – BY DATE
    // ════════════════════════════════════════════════════════════════════════
    private static void buildByDate(XSSFWorkbook wb, Styles s, List<LogEntry> data) {
        Sheet sh = wb.createSheet("By Date");
        sh.setColumnWidth(0,600); sh.setColumnWidth(1,3500); sh.setColumnWidth(2,2800);
        sh.setColumnWidth(3,3000); sh.setColumnWidth(4,2500); sh.setColumnWidth(5,4000);
        sh.setColumnWidth(6,3500); sh.setColumnWidth(7,10000);

        int ri = 0;
        Row tRow = sh.createRow(ri++);
        wc(tRow,1,"DAILY LOG  –  Filter by Month / Year / Date",s.title);
        sh.addMergedRegion(new CellRangeAddress(0,0,1,7)); ri++;

        Row hdr = sh.createRow(ri++);
        wc(hdr,1,"Date",s.secHdr); wc(hdr,2,"Day",s.secHdr); wc(hdr,3,"Month",s.secHdr);
        wc(hdr,4,"Year",s.secHdr); wc(hdr,5,"Total Hours",s.secHdr);
        wc(hdr,6,"Entries",s.secHdr); wc(hdr,7,"Projects",s.secHdr);

        grp(data,x->x.dateStr).entrySet().stream()
            .filter(e->!e.getKey().isEmpty())
            .sorted((a,b)-> {
                LogEntry ra=a.getValue().get(0), rb=b.getValue().get(0);
                int y=Integer.compare(rb.year,ra.year); if(y!=0) return y;
                int m=Integer.compare(rb.month,ra.month); return m!=0?m:Integer.compare(rb.day,ra.day);
            }).forEach(e -> {
                LogEntry sp = e.getValue().get(0);
                String dow = "";
                try { dow = LocalDate.parse(sp.dateStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                                     .getDayOfWeek().name().substring(0,3); } catch (Exception ex) {}
                String projs = e.getValue().stream().map(d->d.project).distinct().collect(Collectors.joining(", "));
                Row row = sh.createRow(sh.getLastRowNum()+1);
                wc(row,1,sp.dateStr,s.bLeft); wc(row,2,dow,s.bCtr);
                String mon = sp.monthLabel.contains(" ") ? sp.monthLabel.split(" ")[0] : sp.monthLabel;
                wc(row,3,mon,s.bCtr); wn(row,4,sp.year,s.bCtr);
                wn(row,5,r2(sum(e.getValue())),s.bNum); wn(row,6,e.getValue().size(),s.bNum);
                wc(row,7,projs,s.bLeft);
            });
        sh.setAutoFilter(new CellRangeAddress(2,2,1,7));
        sh.createFreezePane(0,3);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  SHEET 7 – ISSUES LOG
    // ════════════════════════════════════════════════════════════════════════
    private static void buildIssues(XSSFWorkbook wb, Styles s, List<LogEntry> data) {
        Sheet sh = wb.createSheet("Issues Log");
        sh.setColumnWidth(0,600); sh.setColumnWidth(1,14000); sh.setColumnWidth(2,5000);
        sh.setColumnWidth(3,4000); sh.setColumnWidth(4,3000); sh.setColumnWidth(5,3000);

        Row hdr = sh.createRow(0);
        wc(hdr,1,"Issue / Ticket",s.secHdr); wc(hdr,2,"Project",s.secHdr);
        wc(hdr,3,"Activity",s.secHdr); wc(hdr,4,"Total Hours",s.secHdr); wc(hdr,5,"Entries",s.secHdr);

        grp(data,x->x.issue.isEmpty()?"(no issue)":x.issue).entrySet().stream()
            .sorted((a,b)->Double.compare(sum(b.getValue()),sum(a.getValue())))
            .forEach(e -> {
                String proj = e.getValue().stream().map(d->d.project).distinct().collect(Collectors.joining(", "));
                String act  = e.getValue().stream().map(d->d.activity).distinct().collect(Collectors.joining(", "));
                Row row = sh.createRow(sh.getLastRowNum()+1);
                wc(row,1,e.getKey(),s.bLeft); wc(row,2,proj,s.bLeft); wc(row,3,act,s.bCtr);
                wn(row,4,r2(sum(e.getValue())),s.bNum); wn(row,5,e.getValue().size(),s.bNum);
            });
        sh.setAutoFilter(new CellRangeAddress(0,0,1,5));
        sh.createFreezePane(0,1);
    }


    // ════════════════════════════════════════════════════════════════════════
    //  STYLES
    // ════════════════════════════════════════════════════════════════════════
    static class Styles {
        final CellStyle title, kpiLbl, kpiVal, secHdr, projHdr;
        final CellStyle bLeft, bCtr, bNum, bWrap;

        Styles(XSSFWorkbook wb) {
            title   = mk(wb,"FFFFFF","1F3864",14,true, HorizontalAlignment.CENTER,false);
            kpiLbl  = mk(wb,"FFFFFF","2E75B6",11,true, HorizontalAlignment.CENTER,false);
            kpiVal  = mk(wb,"1F3864","BDD7EE",12,true, HorizontalAlignment.CENTER,false);
            secHdr  = mk(wb,"FFFFFF","2F5496",10,true, HorizontalAlignment.CENTER,false);
            projHdr = mk(wb,"FFFFFF","375623",11,true, HorizontalAlignment.LEFT,  false);
            bLeft   = mk(wb,"000000","FFFFFF", 9,false,HorizontalAlignment.LEFT,  false);
            bCtr    = mk(wb,"000000","FFFFFF", 9,false,HorizontalAlignment.CENTER,false);
            bNum    = mk(wb,"000000","EBF3FB", 9,false,HorizontalAlignment.CENTER,false);
            bWrap   = mk(wb,"000000","FFFFFF", 8,false,HorizontalAlignment.LEFT,  true);
        }

        private CellStyle mk(XSSFWorkbook wb, String fg, String bg,
                               int sz, boolean bold, HorizontalAlignment align, boolean wrap) {
            XSSFCellStyle cs = wb.createCellStyle();
            XSSFFont f = wb.createFont();
            f.setColor(hex(wb,fg)); f.setFontHeightInPoints((short)sz); f.setBold(bold);
            cs.setFont(f);
            cs.setFillForegroundColor(hex(wb,bg));
            cs.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            cs.setAlignment(align);
            cs.setVerticalAlignment(VerticalAlignment.CENTER);
            cs.setBorderBottom(BorderStyle.THIN); cs.setBorderTop(BorderStyle.THIN);
            cs.setBorderLeft(BorderStyle.THIN);  cs.setBorderRight(BorderStyle.THIN);
            cs.setWrapText(wrap);
            return cs;
        }

        private XSSFColor hex(XSSFWorkbook wb, String hex) {
            java.awt.Color c = java.awt.Color.decode("#"+hex);
            return new XSSFColor(new byte[]{(byte)c.getRed(),(byte)c.getGreen(),(byte)c.getBlue()},null);
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  HELPERS
    // ════════════════════════════════════════════════════════════════════════

    // Write string cell
    private static void wc(Row r, int col, String v, CellStyle cs) {
        Cell c = r.createCell(col); c.setCellValue(v!=null?v:""); if(cs!=null)c.setCellStyle(cs);
    }
    // Write numeric cell
    private static void wn(Row r, int col, double v, CellStyle cs) {
        Cell c = r.createCell(col); c.setCellValue(v); if(cs!=null)c.setCellStyle(cs);
    }

    private static <K> Map<K,List<LogEntry>> grp(List<LogEntry> d, Function<LogEntry,K> kf) {
        return d.stream().collect(Collectors.groupingBy(kf, LinkedHashMap::new, Collectors.toList()));
    }

    private static double sum(List<LogEntry> rows) {
        return rows.stream().mapToDouble(r->r.hours).sum();
    }

    private static double r2(double v) { return Math.round(v*100.0)/100.0; }

    private static List<String> sortedMonths(List<LogEntry> data) {
        return data.stream().filter(r->r.year>0).map(r->r.monthLabel).distinct()
            .sorted(Comparator.comparingInt(TimeLogDashboard::monthIndex))
            .collect(Collectors.toList());
    }

    private static int monthIndex(String label) {
        if (label==null||!label.contains(" ")) return 0;
        String[] p = label.split(" ");
        int yr = 0; try { yr=Integer.parseInt(p[1]); } catch(Exception e){}
        int mo = Arrays.asList("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec").indexOf(p[0]);
        return yr*100 + mo;
    }
}
