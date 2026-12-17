package com.tekxai.tracker.util;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;

import com.tekxai.tracker.db.DatabaseHelper;
import com.tekxai.tracker.model.Attendance;
import com.tekxai.tracker.model.Report;
import com.tekxai.tracker.model.User;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Generates a monthly attendance PDF using the platform PdfDocument API (no extra library). */
public final class PdfReportGenerator {
    private PdfReportGenerator() {}

    private static final int W = 595, H = 842, M = 40;
    private static final int[] COL_X = {M, 130, 215, 300, 380, 460};

    private static class Writer {
        final PdfDocument doc = new PdfDocument();
        PdfDocument.Page page;
        Canvas cv;
        int y;
        int pageNo = 0;

        void newPage() {
            if (page != null) doc.finishPage(page);
            pageNo++;
            page = doc.startPage(new PdfDocument.PageInfo.Builder(W, H, pageNo).create());
            cv = page.getCanvas();
            y = M;
        }
    }

    public static File generate(Context ctx, User user, String startDate, String endDate) throws IOException {
        DatabaseHelper db = DatabaseHelper.getInstance(ctx);
        List<Attendance> list = db.getAttendanceRange(user.id, startDate, endDate);
        Collections.reverse(list); // oldest first

        long total = 0, brk = 0, idle = 0, productive = 0, lateCount = 0, lateMin = 0;
        for (Attendance a : list) {
            total += a.workedMs();
            brk += a.totalBreakMs();
            idle += a.idleMs;
            productive += a.productiveMs();
            long late = TimeUtils.lateMinutes(a.checkIn, user.shiftStart);
            if (late > 0) {
                lateCount++;
                lateMin += late;
            }
        }
        int reports = 0;
        for (Report r : db.getReports(user.id)) {
            if (r.isSubmitted() && r.date.compareTo(startDate) >= 0 && r.date.compareTo(endDate) <= 0) reports++;
        }

        Paint title = new Paint(Paint.ANTI_ALIAS_FLAG);
        title.setTextSize(20f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setColor(Color.rgb(11, 92, 213));
        Paint bold = new Paint(Paint.ANTI_ALIAS_FLAG);
        bold.setTextSize(11f);
        bold.setTypeface(Typeface.DEFAULT_BOLD);
        bold.setColor(Color.BLACK);
        Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        text.setTextSize(11f);
        text.setColor(Color.DKGRAY);
        Paint headBg = new Paint();
        headBg.setColor(Color.rgb(234, 242, 255));
        Paint line = new Paint();
        line.setColor(Color.LTGRAY);

        Writer w = new Writer();
        w.newPage();

        w.cv.drawText("TekXAI - Monthly Attendance Report", M, w.y + 20, title);
        w.y += 40;
        w.cv.drawText("Employee: " + user.name, M, w.y, bold);
        w.y += 16;
        w.cv.drawText("Department: " + user.department + "    Shift: " + user.shiftName
                + " (" + user.shiftStart + " - " + user.shiftEnd + ")", M, w.y, text);
        w.y += 16;
        w.cv.drawText("Period: " + TimeUtils.formatMonth(startDate), M, w.y, text);
        w.y += 26;

        w.cv.drawText("Summary", M, w.y, bold);
        w.y += 16;
        String[] summary = {
                "Working days: " + list.size() + "      Reports submitted: " + reports,
                "Total worked: " + TimeUtils.duration(total) + "      Break time: " + TimeUtils.duration(brk),
                "Idle time: " + TimeUtils.duration(idle) + "      Productive hours: " + TimeUtils.duration(productive),
                "Late count: " + lateCount + "      Late minutes: " + lateMin
        };
        for (String s : summary) {
            w.cv.drawText(s, M, w.y, text);
            w.y += 16;
        }
        w.y += 12;

        drawTableHeader(w, bold, headBg);
        for (Attendance a : list) {
            if (w.y + 35 > H - M - 30) {
                drawFooter(w, text);
                w.newPage();
                drawTableHeader(w, bold, headBg);
            }
            long late = TimeUtils.lateMinutes(a.checkIn, user.shiftStart);
            String status = a.isOpen() ? "In progress" : (late > 0 ? "Late " + late + "m" : "On time");
            String[] cols = {
                    TimeUtils.formatDay(a.date),
                    TimeUtils.formatTime(a.checkIn),
                    a.isOpen() ? "-" : TimeUtils.formatTime(a.checkOut),
                    TimeUtils.duration(a.totalBreakMs()),
                    TimeUtils.duration(a.workedMs()),
                    status
            };
            for (int i = 0; i < cols.length; i++) w.cv.drawText(cols[i], COL_X[i] + 4, w.y + 15, text);
            w.cv.drawLine(M, w.y + 22, W - M, w.y + 22, line);
            w.y += 22;
        }
        if (list.isEmpty()) {
            w.cv.drawText("No attendance records for this period.", M + 4, w.y + 16, text);
            w.y += 22;
        }

        drawFooter(w, text);
        w.doc.finishPage(w.page);

        File dir = new File(ctx.getCacheDir(), "reports");
        if (!dir.exists()) {
            boolean ignored = dir.mkdirs();
        }
        String safe = user.name.replaceAll("[^A-Za-z0-9]", "_");
        File file = new File(dir, "Attendance_" + safe + "_" + startDate.substring(0, 7) + ".pdf");
        try (FileOutputStream out = new FileOutputStream(file)) {
            w.doc.writeTo(out);
        } finally {
            w.doc.close();
        }
        return file;
    }

    private static void drawTableHeader(Writer w, Paint bold, Paint bg) {
        w.cv.drawRect(M, w.y, W - M, w.y + 22, bg);
        String[] heads = {"Date", "Check-in", "Check-out", "Break", "Worked", "Status"};
        for (int i = 0; i < heads.length; i++) w.cv.drawText(heads[i], COL_X[i] + 4, w.y + 15, bold);
        w.y += 22;
    }

    private static void drawFooter(Writer w, Paint text) {
        String generated = "Generated on " + new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(new Date());
        w.cv.drawText(generated, M, H - 24, text);
    }
}
