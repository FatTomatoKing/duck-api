package com.ebusiness.business.common.comparator;

import com.ebusiness.business.common.dto.DatesHourGroup;
import org.springframework.lang.NonNull;

import java.util.Comparator;

/**
 * @author suyh
 * @since 2025-06-05
 */
public class DatesHourComparator<T extends DatesHourGroup> implements Comparator<T> {

    @Override
    public int compare(@NonNull T left, @NonNull T right) {
        Integer datesLeft = left.getDates();
        Integer datesRight = right.getDates();
        int datesCompare = datesLeft - datesRight;
        if (datesCompare != 0) {
            return datesCompare;
        }

        Integer hourLeft = left.getHour();
        Integer hourRight = right.getHour();
        return hourLeft - hourRight;
    }
}
