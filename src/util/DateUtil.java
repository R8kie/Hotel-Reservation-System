package util;
import java.time.LocalDate;

//Shahina
//date helper used for overlap detection (also unit-tested)
public class DateUtil {
    private DateUtil() { }

//Two stays overlap if each one starts before the other ends
  //Check-out day is free, so a stay ending on the 10th does NOT clash with one starting on the 10th
    public static boolean overlaps(LocalDate in1, LocalDate out1, LocalDate in2, LocalDate out2) {
        return in1.isBefore(out2) && in2.isBefore(out1);
    }
}
