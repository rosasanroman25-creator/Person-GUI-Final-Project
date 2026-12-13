import java.io.Serializable;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;

public class OCCCDate implements Serializable {
    private static final long serialVersionUID = 1L;

    private int dayOfMonth;
    private int monthOfYear;
    private int year;
    private GregorianCalendar gc;

    private boolean dateFormat = FORMAT_US;
    private boolean dateStyle = STYLE_NUMBERS;
    private boolean dateDayName = SHOW_DAY_NAME;

    public static final boolean FORMAT_US = true;
    public static final boolean FORMAT_EURO = false;
    public static final boolean STYLE_NUMBERS = true;
    public static final boolean STYLE_NAMES = false;
    public static final boolean SHOW_DAY_NAME = true;
    public static final boolean HIDE_DAY_NAME = false;

    public OCCCDate() {
        this.gc = new GregorianCalendar();
        updateFields();
    }

    public OCCCDate(int day, int month, int year) {
        GregorianCalendar candidate = new GregorianCalendar();
        candidate.clear();
        candidate.setLenient(false);
        candidate.set(year, month - 1, day);

        try {
            candidate.getTime();
        } catch (IllegalArgumentException ex) {
            throw new OCCCDateException("Invalid date");
        }

        if (month < 1 || month > 12 || day < 1) {
            throw new OCCCDateException("Invalid date");
        }

        this.gc = candidate;
        updateFields();
    }

    public OCCCDate(GregorianCalendar gc) {
        GregorianCalendar copy = (GregorianCalendar) gc.clone();
        copy.setLenient(false);
        try {
            copy.getTime();
        } catch (IllegalArgumentException ex) {
            throw new OCCCDateException("Invalid date");
        }
        this.gc = copy;
        updateFields();
    }

    public OCCCDate(OCCCDate d) {
        this(d.dayOfMonth, d.monthOfYear, d.year);
        this.dateFormat = d.dateFormat;
        this.dateStyle = d.dateStyle;
        this.dateDayName = d.dateDayName;
    }

    private void updateFields() {
        this.dayOfMonth = gc.get(Calendar.DAY_OF_MONTH);
        this.monthOfYear = gc.get(Calendar.MONTH) + 1;
        this.year = gc.get(Calendar.YEAR);
    }

    public int getDayofMonth() { return dayOfMonth; }
    public int getMonthNumber() { return monthOfYear; }
    public int getYear() { return year; }

    public String getDayName() {
        return gc.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, Locale.US);
    }

    public String getMonthName() {
        return gc.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.US);
    }

    public void setDateFormat(boolean df) { dateFormat = df; }
    public void setStyleFormat(boolean sf) { dateStyle = sf; }
    public void setDayName(boolean nf) { dateDayName = nf; }

    public int getDifferenceInYears() {
        GregorianCalendar now = new GregorianCalendar();
        int diff = now.get(Calendar.YEAR) - year;
        if (now.get(Calendar.DAY_OF_YEAR) < gc.get(Calendar.DAY_OF_YEAR)) diff--;
        return diff;
    }

    public int getDifferenceInYears(OCCCDate d) {
        int diff = this.year - d.year;
        if (this.gc.get(Calendar.DAY_OF_YEAR) < d.gc.get(Calendar.DAY_OF_YEAR)) diff--;
        return diff;
    }

    public boolean equals(OCCCDate dob) {
        return dob != null &&
               this.dayOfMonth == dob.dayOfMonth &&
               this.monthOfYear == dob.monthOfYear &&
               this.year == dob.year;
    }

    @Override
    public String toString() {
        String dateStr;
        if (dateStyle == STYLE_NUMBERS) {
            if (dateFormat == FORMAT_US)
                dateStr = String.format("%02d/%02d/%04d", monthOfYear, dayOfMonth, year);
            else
                dateStr = String.format("%02d/%02d/%04d", dayOfMonth, monthOfYear, year);
        } else {
            if (dateFormat == FORMAT_US)
                dateStr = String.format("%s %d, %d", getMonthName(), dayOfMonth, year);
            else
                dateStr = String.format("%d %s %d", dayOfMonth, getMonthName(), year);
        }
        if (dateDayName == SHOW_DAY_NAME)
            return getDayName() + ", " + dateStr;
        return dateStr;
    }
}
